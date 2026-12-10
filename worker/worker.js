/**
 * glassUP — Cloudflare Worker stateless per login diretto Argo/DidUP da browser (iPhone / desktop).
 *
 * Replica lato server il flusso OAuth2/PKCE di ArgoAuth.kt + DidUpApi.kt, aggirando
 * i blocchi CORS e il redirect custom `it.argosoft.didup.famiglia.new://login-callback`
 * che Safari/Chrome non possono gestire direttamente.
 *
 * Nessuna credenziale o dato scolastico viene salvato o loggato dal Worker.
 */

const API_BASE = 'https://didattica.portaleargo.it/famiglia/api/';
const OAUTH_AUTH = 'https://auth.portaleargo.it/oauth2/auth';
const OAUTH_TOKEN = 'https://auth.portaleargo.it/oauth2/token';
const SSO_LOGIN = 'https://www.portaleargo.it/auth/sso/login';
const CLIENT_ID = '72fd6dea-d0ab-4bb9-8eaa-3ac24c84886c';
const REDIRECT_URI = 'it.argosoft.didup.famiglia.new://login-callback';
const CLIENT_VERSION = '4.1.0';
const SCOPES = ['openid', 'offline', 'profile', 'user.roles', 'argo'];
const DATA_INIZIO = '2000-01-01 00:00:00.000';
const ALPHABET = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';

class ArgoError extends Error {
  constructor(message, status = 400) {
    super(message);
    this.status = status;
  }
}

/* ---------------- Crypto / PKCE / String utilities ---------------- */

function randomString(length) {
  const bytes = new Uint8Array(length);
  crypto.getRandomValues(bytes);
  let out = '';
  for (let i = 0; i < length; i++) {
    out += ALPHABET[bytes[i] % ALPHABET.length];
  }
  return out;
}

function base64UrlEncode(buffer) {
  const bytes = new Uint8Array(buffer);
  let bin = '';
  for (let i = 0; i < bytes.length; i++) bin += String.fromCharCode(bytes[i]);
  return btoa(bin).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/g, '');
}

async function pkceChallenge(verifier) {
  const data = new TextEncoder().encode(verifier);
  const digest = await crypto.subtle.digest('SHA-256', data);
  return base64UrlEncode(digest);
}

/* ---------------- Cookie Jar (compatibile con fetch manual redirect) ---------------- */

class MemoryCookieJar {
  constructor() {
    this.cookies = [];
  }

  saveFromResponse(urlStr, headers) {
    const rawList = typeof headers.getSetCookie === 'function'
      ? headers.getSetCookie()
      : splitSetCookieHeader(headers.get('set-cookie'));
    if (!rawList || !rawList.length) return;

    const url = new URL(urlStr);
    const reqHost = url.hostname.toLowerCase();

    for (const raw of rawList) {
      const parts = raw.split(';').map((p) => p.trim());
      if (!parts.length) continue;
      const eq = parts[0].indexOf('=');
      if (eq <= 0) continue;
      const name = parts[0].slice(0, eq).trim();
      const value = parts[0].slice(eq + 1).trim();

      let domain = reqHost;
      let hostOnly = true;
      let path = '/';
      let expires = null;

      for (let i = 1; i < parts.length; i++) {
        const attr = parts[i];
        const aeq = attr.indexOf('=');
        const k = (aeq >= 0 ? attr.slice(0, aeq) : attr).trim().toLowerCase();
        const v = aeq >= 0 ? attr.slice(aeq + 1).trim() : '';
        if (k === 'domain' && v) {
          domain = v.replace(/^\./, '').toLowerCase();
          hostOnly = false;
        } else if (k === 'path' && v) {
          path = v;
        } else if (k === 'max-age' && v !== '') {
          const sec = Number(v);
          if (!Number.isNaN(sec)) expires = Date.now() + sec * 1000;
        } else if (k === 'expires' && v && expires === null) {
          const t = Date.parse(v);
          if (!Number.isNaN(t)) expires = t;
        }
      }

      this.cookies = this.cookies.filter(
        (c) => !(c.name === name && c.domain === domain && c.path === path),
      );
      if (expires !== null && expires <= Date.now()) continue;
      this.cookies.push({ name, value, domain, hostOnly, path, expires });
    }
  }

  headerFor(urlStr) {
    const url = new URL(urlStr);
    const host = url.hostname.toLowerCase();
    const path = url.pathname || '/';
    const now = Date.now();
    const matched = this.cookies.filter((c) => {
      if (c.expires !== null && c.expires <= now) return false;
      const domainMatch = c.hostOnly
        ? host === c.domain
        : host === c.domain || host.endsWith('.' + c.domain);
      if (!domainMatch) return false;
      return path.startsWith(c.path);
    });
    return matched.map((c) => `${c.name}=${c.value}`).join('; ');
  }
}

function splitSetCookieHeader(header) {
  if (!header) return [];
  // Separa Set-Cookie multipli concatenati, ignorando la virgola dentro Expires=Wed, 21 Oct ...
  return header.split(/,(?=[^;,=\s]+=[^;,]+)/g).map((s) => s.trim()).filter(Boolean);
}

async function fetchWithJar(jar, url, options = {}) {
  const headers = new Headers(options.headers || {});
  const cookieHeader = jar.headerFor(url);
  if (cookieHeader) headers.set('Cookie', cookieHeader);
  if (!headers.has('User-Agent')) {
    headers.set('User-Agent', 'Mozilla/5.0 (iPhone; CPU iPhone OS 18_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Mobile/15E148');
  }
  const resp = await fetch(url, {
    ...options,
    headers,
    redirect: 'manual',
  });
  jar.saveFromResponse(url, resp.headers);
  return resp;
}

/* ---------------- HTML intermediate step parser (port di ArgoAuth.parseHtmlStep) ---------------- */

function decodeHtmlEntities(s) {
  return String(s || '')
    .replace(/&amp;/gi, '&')
    .replace(/&quot;/gi, '"')
    .replace(/&#39;|&apos;/gi, "'")
    .replace(/&lt;/gi, '<')
    .replace(/&gt;/gi, '>');
}

function parseAttributes(tag) {
  const attrs = {};
  const re = /([a-zA-Z_:][-a-zA-Z0-9_:.]*)(?:\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s"'=<>`]+)))?/g;
  let m;
  while ((m = re.exec(tag)) !== null) {
    const key = m[1].toLowerCase();
    const val = m[2] ?? m[3] ?? m[4] ?? '';
    attrs[key] = decodeHtmlEntities(val);
    attrs['__has_' + key] = true;
  }
  return attrs;
}

function resolveUrl(base, target) {
  if (!target) return base;
  if (target.startsWith(REDIRECT_URI)) return target;
  try {
    return new URL(target, base).toString();
  } catch {
    return target;
  }
}

function queryParam(urlStr, name) {
  const qIdx = urlStr.indexOf('?');
  if (qIdx < 0) return null;
  const query = urlStr.slice(qIdx + 1).split('#')[0];
  for (const part of query.split('&')) {
    const eq = part.indexOf('=');
    const k = eq >= 0 ? part.slice(0, eq) : part;
    if (k === name) {
      const rawVal = eq >= 0 ? part.slice(eq + 1) : '';
      try {
        return decodeURIComponent(rawVal.replace(/\+/g, ' '));
      } catch {
        return rawVal;
      }
    }
  }
  return null;
}

function parseHtmlStep(html, currentUrl) {
  const appRedirectRe = new RegExp(
    REDIRECT_URI.replace(/[.*+?^${}()|[\]\\]/g, '\\$&') + '\\?[^\\s"\'<>`]+',
    'i',
  );
  const appMatch = html.match(appRedirectRe);
  if (appMatch) {
    return { url: decodeHtmlEntities(appMatch[0]), method: 'GET', body: null };
  }

  // meta http-equiv="refresh"
  const metaRe = /<meta\b[^>]*http-equiv\s*=\s*["']?refresh["']?[^>]*>/i;
  const metaMatch = html.match(metaRe);
  if (metaMatch) {
    const attrs = parseAttributes(metaMatch[0]);
    const urlMatch = (attrs.content || '').match(/url\s*=\s*['"]?([^'";]+)/i);
    if (urlMatch) {
      return { url: resolveUrl(currentUrl, urlMatch[1].trim()), method: 'GET', body: null };
    }
  }

  // JS redirect
  const jsMatch = html.match(
    /location(?:\.href)?\s*=\s*["'`]([^"'`]+)["'`]|location\.(?:replace|assign)\(\s*["'`]([^"'`]+)["'`]/i,
  );
  if (jsMatch) {
    const dest = decodeHtmlEntities(jsMatch[1] || jsMatch[2] || '');
    if (dest && !dest.startsWith('#') && !dest.startsWith('javascript:')) {
      return { url: resolveUrl(currentUrl, dest), method: 'GET', body: null };
    }
  }

  const negative = /rifiut|nega|deny|reject|annull|cancel|indietro/i;
  const formRe = /<form\b([^>]*)>([\s\S]*?)<\/form>/gi;
  let fm;
  while ((fm = formRe.exec(html)) !== null) {
    const formAttrs = parseAttributes(fm[1]);
    const formBody = fm[2];
    if (/<input\b[^>]*type\s*=\s*["']?password["']?/i.test(formBody)) continue;

    const fields = [];
    const inputRe = /<input\b([^>]*)>/gi;
    let im;
    while ((im = inputRe.exec(formBody)) !== null) {
      const a = parseAttributes(im[1]);
      const type = (a.type || 'text').toLowerCase();
      const name = a.name || '';
      const val = a.value || '';
      if (!name) continue;
      if (type === 'submit' || type === 'image') {
        fields.push([name, val]);
      } else if (type === 'checkbox' || type === 'radio') {
        if (a.__has_checked || /scope/i.test(name)) {
          fields.push([name, val || 'on']);
        }
      } else if (type !== 'button' && type !== 'reset' && type !== 'file') {
        fields.push([name, val]);
      }
    }

    const btnRe = /<button\b([^>]*)>([\s\S]*?)<\/button>/gi;
    let bm;
    while ((bm = btnRe.exec(formBody)) !== null) {
      const a = parseAttributes(bm[1]);
      const t = (a.type || 'submit').toLowerCase();
      const text = bm[2].replace(/<[^>]+>/g, ' ').trim();
      const checkStr = `${text} ${a.name || ''} ${a.value || ''}`;
      if (t === 'submit' && !negative.test(checkStr)) {
        if (a.name) fields.push([a.name, a.value || '']);
        break;
      }
    }

    const action = formAttrs.action || '';
    if (!fields.length && !action) continue;
    const target = resolveUrl(currentUrl, action || currentUrl);
    const method = (formAttrs.method || 'GET').toUpperCase();
    if (method === 'POST') {
      const params = new URLSearchParams();
      fields.forEach(([k, v]) => params.append(k, v));
      return { url: target, method: 'POST', body: params.toString() };
    }
    const u = new URL(target);
    fields.forEach(([k, v]) => u.searchParams.append(k, v));
    return { url: u.toString(), method: 'GET', body: null };
  }

  // Positive <a> link
  const positive = /continu|prosegui|avanti|accedi all|apri/i;
  const linkRe = /<a\b([^>]*)>([\s\S]*?)<\/a>/gi;
  let lm;
  while ((lm = linkRe.exec(html)) !== null) {
    const a = parseAttributes(lm[1]);
    const text = lm[2].replace(/<[^>]+>/g, ' ').trim();
    if (a.href && positive.test(text)) {
      return { url: resolveUrl(currentUrl, a.href), method: 'GET', body: null };
    }
  }

  const consent = queryParam(currentUrl, 'consent_challenge');
  if (consent) {
    const params = new URLSearchParams();
    params.append('challenge', consent);
    SCOPES.forEach((s) => params.append('grant_scope', s));
    params.append('consent', 'Accetta');
    return { url: currentUrl.split('?')[0], method: 'POST', body: params.toString() };
  }

  return null;
}

/* ---------------- Argo OAuth2 + SSO Flow ---------------- */

async function createLoginLink() {
  const verifier = randomString(43);
  const state = randomString(22);
  const nonce = randomString(22);
  const challenge = await pkceChallenge(verifier);

  const params = new URLSearchParams({
    redirect_uri: REDIRECT_URI,
    client_id: CLIENT_ID,
    response_type: 'code',
    prompt: 'login',
    state,
    nonce,
    scope: SCOPES.join(' '),
    code_challenge: challenge,
    code_challenge_method: 'S256',
  });
  return { url: `${OAUTH_AUTH}?${params.toString()}`, verifier, state, nonce };
}

async function exchangeCode(jar, code, verifier) {
  const form = new URLSearchParams({
    code,
    grant_type: 'authorization_code',
    redirect_uri: REDIRECT_URI,
    code_verifier: verifier,
    client_id: CLIENT_ID,
  });
  const resp = await fetchWithJar(jar, OAUTH_TOKEN, {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: form.toString(),
  });
  const text = await resp.text();
  if (!resp.ok) {
    throw new ArgoError(`Scambio token fallito (HTTP ${resp.status})`, 502);
  }
  let json;
  try {
    json = JSON.parse(text);
  } catch {
    throw new ArgoError('Risposta token OAuth non leggibile', 502);
  }
  if (!json.access_token) {
    throw new ArgoError(json.error_description || 'Token non presente nella risposta OAuth', 401);
  }
  const expiresIn = Number(json.expires_in || 3600);
  return {
    accessToken: json.access_token,
    refreshToken: json.refresh_token || null,
    expiresAt: Date.now() + expiresIn * 1000,
  };
}

async function refreshAccessToken(refreshToken) {
  const form = new URLSearchParams({
    grant_type: 'refresh_token',
    refresh_token: refreshToken,
    client_id: CLIENT_ID,
  });
  const resp = await fetch(OAUTH_TOKEN, {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: form.toString(),
  });
  const text = await resp.text();
  if (!resp.ok) {
    throw new ArgoError(`Sessione scaduta (HTTP ${resp.status}), accedi di nuovo.`, 401);
  }
  let json;
  try {
    json = JSON.parse(text);
  } catch {
    throw new ArgoError('Risposta refresh token non valida', 502);
  }
  if (!json.access_token) {
    throw new ArgoError('Sessione scaduta, accedi di nuovo.', 401);
  }
  const expiresIn = Number(json.expires_in || 3600);
  return {
    accessToken: json.access_token,
    refreshToken: json.refresh_token || refreshToken,
    expiresAt: Date.now() + expiresIn * 1000,
  };
}

async function loginWithCredentials(codiceScuola, username, password) {
  const jar = new MemoryCookieJar();
  const link = await createLoginLink();

  // 1) Apertura OAuth -> redirect con login_challenge
  const r0 = await fetchWithJar(jar, link.url, { method: 'GET' });
  const loc0 = r0.headers.get('location');
  if (!loc0) {
    throw new ArgoError(`Avvio OAuth fallito (HTTP ${r0.status})`, 502);
  }
  const loginChallenge = queryParam(loc0, 'login_challenge');
  if (!loginChallenge) {
    throw new ArgoError('login_challenge non trovato nella risposta Argo', 502);
  }

  // 2) Invio credenziali al form SSO
  const form = new URLSearchParams({
    challenge: loginChallenge,
    client_id: CLIENT_ID,
    prefill: 'false',
    famiglia_customer_code: codiceScuola,
    username,
    password,
    login: 'true',
  });
  const r1 = await fetchWithJar(jar, SSO_LOGIN, {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: form.toString(),
  });
  let url = r1.headers.get('location');
  if (!url) {
    if (r1.status >= 200 && r1.status < 300) {
      throw new ArgoError('Codice scuola, utente o password errati.', 401);
    }
    throw new ArgoError(`Login SSO fallito (HTTP ${r1.status})`, 502);
  }

  // 3) Seguiamo redirect e pagine HTML intermedie fino a REDIRECT_URI
  let method = 'GET';
  let body = null;
  let reached = url.startsWith(REDIRECT_URI);

  for (let step = 0; step < 15 && !reached; step++) {
    const opts = { method };
    if (method === 'POST') {
      opts.headers = { 'Content-Type': 'application/x-www-form-urlencoded' };
      opts.body = body || '';
    }
    const resp = await fetchWithJar(jar, url, opts);
    const next = resp.headers.get('location');

    if (resp.status >= 300 && resp.status < 400 && next) {
      url = resolveUrl(url, next);
      method = 'GET';
      body = null;
      reached = url.startsWith(REDIRECT_URI);
      continue;
    }

    if (resp.status >= 200 && resp.status < 300) {
      const html = await resp.text();
      const nextStep = parseHtmlStep(html, url);
      if (!nextStep) {
        throw new ArgoError(`Flusso OAuth interrotto al passo ${step} (pagina non riconosciuta)`, 502);
      }
      url = nextStep.url;
      method = nextStep.method;
      body = nextStep.body;
      reached = url.startsWith(REDIRECT_URI);
      continue;
    }

    throw new ArgoError(`Flusso OAuth interrotto (HTTP ${resp.status})`, 502);
  }

  if (!reached) {
    throw new ArgoError('Login Argo non completato (troppi passaggi).', 502);
  }

  const code = queryParam(url, 'code');
  if (!code) {
    const err = queryParam(url, 'error_description') || queryParam(url, 'error');
    throw new ArgoError(err ? `Accesso rifiutato: ${err}` : 'Codice di autorizzazione mancante.', 401);
  }

  return exchangeCode(jar, code, link.verifier);
}

/* ---------------- DidUP Famiglia API ---------------- */

function baseHeaders(accessToken) {
  return {
    accept: 'application/json',
    'argo-client-version': CLIENT_VERSION,
    'content-type': 'application/json; charset=utf-8',
    'os-type': 'WEB',
    authorization: `Bearer ${accessToken}`,
  };
}

async function apiPost(path, headers, bodyObj) {
  const resp = await fetch(API_BASE + path, {
    method: 'POST',
    headers,
    body: JSON.stringify(bodyObj),
  });
  const text = await resp.text();
  if (!resp.ok) {
    throw new ArgoError(`HTTP ${resp.status} su ${path}`, resp.status === 401 ? 401 : 502);
  }
  let json;
  try {
    json = JSON.parse(text);
  } catch {
    throw new ArgoError(`Risposta non JSON da ${path}`, 502);
  }
  if (json.success === false) {
    throw new ArgoError(json.msg || 'Richiesta rifiutata da Argo', 400);
  }
  return json;
}

async function apiGet(path, headers) {
  const resp = await fetch(API_BASE + path, {
    method: 'GET',
    headers,
  });
  const text = await resp.text();
  if (!resp.ok) {
    throw new ArgoError(`HTTP ${resp.status} su ${path}`, resp.status === 401 ? 401 : 502);
  }
  try {
    return JSON.parse(text);
  } catch {
    throw new ArgoError(`Risposta non JSON da ${path}`, 502);
  }
}

function serializeOpzioni(arr) {
  const map = {};
  if (Array.isArray(arr)) {
    for (const o of arr) {
      if (o && o.chiave) map[o.chiave] = o.valore;
    }
  }
  return JSON.stringify(map);
}

async function fetchAppProfiles(accessToken) {
  const json = await apiPost('login', baseHeaders(accessToken), {
    'lista-opzioni-notifiche': '{}',
    'lista-x-auth-token': '[]',
    clientID: randomString(163),
  });
  const lista = Array.isArray(json.data) ? json.data : [];
  if (!lista.length) {
    throw new ArgoError('Nessun profilo studente trovato per questo account.', 404);
  }
  return lista.map((o, indice) => ({
    indice,
    token: o.token || '',
    codMin: o.codMin || null,
    disabilitato: !!o.profiloDisabilitato,
    opzioni: serializeOpzioni(o.opzioni),
  }));
}

async function fetchProfileName(accessToken, profilo) {
  const headers = baseHeaders(accessToken);
  if (profilo.token) headers['x-auth-token'] = profilo.token;
  if (profilo.codMin) headers['x-cod-min'] = profilo.codMin;
  try {
    const json = await apiGet('profilo', headers);
    const alunno = json?.data?.alunno;
    if (!alunno) return '';
    const nome = [alunno.nome, alunno.cognome].filter(Boolean).join(' ').trim();
    return nome || (alunno.nominativo || '').trim();
  } catch {
    return '';
  }
}

async function fetchDashboard(accessToken, profilo) {
  const headers = baseHeaders(accessToken);
  if (profilo.token) headers['x-auth-token'] = profilo.token;
  if (profilo.codMin) headers['x-cod-min'] = profilo.codMin;
  const json = await apiPost('dashboard/dashboard', headers, {
    dataultimoaggiornamento: DATA_INIZIO,
    opzioni: profilo.opzioni || '{}',
  });
  const first = json?.data?.dati?.[0];
  if (!first) throw new ArgoError('Dashboard Argo vuota', 502);
  return first;
}

/* ---------------- Mapping Dashboard Argo -> formato glassUP Web ---------------- */

function readField(obj, key) {
  if (!obj || typeof obj !== 'object') return undefined;
  if (obj[key] !== undefined && obj[key] !== null) return obj[key];
  const snake = key.replace(/[A-Z]/g, (m) => '_' + m.toLowerCase());
  if (obj[snake] !== undefined && obj[snake] !== null) return obj[snake];
  return undefined;
}

function asArray(obj, key) {
  const v = readField(obj, key);
  if (Array.isArray(v)) return v;
  if (v && typeof v === 'object') return v.dati || v.data || [];
  return [];
}

function asBool(v) {
  if (typeof v === 'boolean') return v;
  if (typeof v === 'number') return v !== 0;
  if (typeof v === 'string') return ['S', 'SI', 'TRUE', '1', 'Y', 'YES'].includes(v.trim().toUpperCase());
  return false;
}

function asNum(v) {
  if (typeof v === 'number' && !Number.isNaN(v)) return v;
  if (typeof v === 'string') {
    const n = Number(v.replace(',', '.').trim());
    if (!Number.isNaN(n)) return n;
  }
  return null;
}

function parseVotoNumero(v) {
  const val = asNum(readField(v, 'valore'));
  if (val !== null) return val;
  const cod = String(readField(v, 'codCodice') || '').trim();
  if (!cod) return null;
  const clean = cod.replace(/-/g, '').replace(',', '.');
  const parsed = Number(clean);
  return Number.isNaN(parsed) ? null : parsed;
}

function tipoVoto(v) {
  const p = String(readField(v, 'codVotoPratico') || '').toUpperCase();
  if (p === 'S') return 'Scritto';
  if (p === 'N') return 'Orale';
  if (p === 'P') return 'Pratico';
  return 'Voto';
}

function mapDashboardToGlassUp(dash, meta) {
  const materieRaw = asArray(dash, 'listaMaterie');
  const materie = materieRaw.map((m) => ({
    pk: String(readField(m, 'pk') || ''),
    nome: String(readField(m, 'materia') || 'Materia'),
    abbreviazione: String(readField(m, 'abbreviazione') || ''),
    faMedia: asBool(readField(m, 'faMedia')),
  }));

  const votiRaw = asArray(dash, 'voti');
  const voti = votiRaw
    .map((v) => {
      const numero = parseVotoNumero(v);
      if (numero === null) return null;
      return {
        pkMateria: String(readField(v, 'pkMateria') || ''),
        desMateria: String(readField(v, 'desMateria') || 'Materia'),
        numero,
        codice: String(readField(v, 'codCodice') || ''),
        prova: String(readField(v, 'descrizioneProva') || 'Prova'),
        argomento: String(readField(v, 'descrizioneVoto') || ''),
        tipo: tipoVoto(v),
        data: String(readField(v, 'datEvento') || readField(v, 'datGiorno') || '').slice(0, 10),
        docente: String(readField(v, 'docente') || ''),
        periodo: String(readField(v, 'pkPeriodo') || ''),
        faMenoMedia: asBool(readField(v, 'faMenoMedia')),
        numMedia: asNum(readField(v, 'numMedia')),
      };
    })
    .filter(Boolean);

  const registroRaw = asArray(dash, 'registro');
  const compiti = [];
  const diario = [];
  for (const r of registroRaw) {
    const dataGiorno = String(readField(r, 'datGiorno') || readField(r, 'datEvento') || '').slice(0, 10);
    const materia = String(readField(r, 'materia') || '');
    const attivita = String(readField(r, 'attivita') || '');
    const compList = asArray(r, 'compiti');
    for (const c of compList) {
      const testo = String(readField(c, 'compito') || '').trim();
      if (!testo) continue;
      compiti.push({
        materia,
        testo,
        consegna: String(readField(c, 'dataConsegna') || dataGiorno).slice(0, 10),
      });
    }
    diario.push({
      data: dataGiorno,
      materia,
      attivita,
      compiti: compList.map((c) => String(readField(c, 'compito') || '').trim()).filter(Boolean).join(' · '),
    });
  }

  const presenze = asArray(dash, 'appello').map((a) => {
    const cod = String(readField(a, 'codEvento') || '').toUpperCase();
    const tipo = cod === 'A' ? 'Assenza' : cod === 'I' ? 'Ritardo' : cod === 'U' ? 'Uscita' : 'Evento';
    return {
      data: String(readField(a, 'datEvento') || readField(a, 'data') || '').slice(0, 10),
      tipo,
      giustificata: String(readField(a, 'giustificata') || '').toUpperCase() === 'S',
      nota: String(readField(a, 'nota') || readField(a, 'descrizione') || ''),
    };
  });

  const note = asArray(dash, 'noteDisciplinari').map((n) => ({
    data: String(
      readField(n, 'datNota') ||
        readField(n, 'datGiorno') ||
        readField(n, 'data') ||
        readField(n, 'datEvento') ||
        '',
    ).slice(0, 10),
    testo: String(readField(n, 'desDescrizione') || readField(n, 'desNota') || readField(n, 'descrizione') || ''),
    docente: String(readField(n, 'docente') || ''),
  }));

  const bacheca = asArray(dash, 'bacheca').map((b) => {
    const pvRichiesta = asBool(readField(b, 'pvRichiesta'));
    const isPresaVisione = asBool(readField(b, 'isPresaVisione'));
    return {
      id: String(readField(b, 'pk') || ''),
      data: String(readField(b, 'datEvento') || readField(b, 'data') || '').slice(0, 10),
      autore: String(readField(b, 'autore') || ''),
      categoria: String(readField(b, 'categoria') || 'Circolare'),
      messaggio: String(readField(b, 'messaggio') || ''),
      letta: !(pvRichiesta && !isPresaVisione),
    };
  });

  const promemoriaRaw = asArray(dash, 'promemoria');
  const promemoria = [];
  const eventi = [];
  for (const p of promemoriaRaw) {
    const data = String(readField(p, 'datEvento') || readField(p, 'datGiorno') || '').slice(0, 10);
    const testo = String(readField(p, 'desAnnotazioni') || '');
    promemoria.push({ data, testo });
    eventi.push({ data, titolo: testo, tipo: 'Promemoria', materia: '' });
  }

  const fuoriclasse = asArray(dash, 'fuoriClasse').map((f) => ({
    data: String(readField(f, 'data') || readField(f, 'datEvento') || '').slice(0, 10),
    descrizione: String(readField(f, 'descrizione') || ''),
    docente: String(readField(f, 'docente') || ''),
  }));

  const pagamentiRaw = asArray(dash, 'pagamenti');
  const listaPagRaw = pagamentiRaw.length ? pagamentiRaw : asArray(dash, 'listaPagamenti');
  const pagamenti = listaPagRaw.map((p) => ({
    descrizione: String(readField(p, 'desCausale') || readField(p, 'descrizione') || 'Pagamento'),
    importo: asNum(readField(p, 'impDebito') ?? readField(p, 'importo')) ?? 0,
    stato: asBool(readField(p, 'flgPagato')) ? 'Pagato' : String(readField(p, 'stato') || 'Da pagare'),
    scadenza: String(readField(p, 'datScadenza') || readField(p, 'scadenza') || '').slice(0, 10),
  }));

  const periodi = asArray(dash, 'listaPeriodi').map((p) => ({
    pk: String(readField(p, 'pkPeriodo') || ''),
    nome: String(readField(p, 'descrizione') || readField(p, 'codPeriodo') || 'Periodo'),
  }));

  const mediaGenerale = asNum(readField(dash, 'mediaGenerale'));

  return {
    app: 'glassUP',
    versione: '1.8-web',
    esportato: new Date().toISOString().slice(0, 10),
    nome: meta.nome || 'Studente',
    scuola: meta.scuola || '',
    utente: meta.utente || '',
    ...(mediaGenerale !== null ? { mediaGenerale } : {}),
    ...(periodi.length ? { periodi, periodo: periodi[0].nome } : {}),
    materie,
    voti,
    compiti,
    diario,
    presenze,
    note,
    bacheca,
    promemoria,
    eventi,
    fuoriclasse,
    ...(pagamenti.length ? { pagamenti } : {}),
  };
}

async function buildSessionData(token, scuola, utente) {
  const rawProfiles = await fetchAppProfiles(token.accessToken);
  const attivi = rawProfiles.filter((p) => !p.disabilitato);
  const targetProfiles = attivi.length ? attivi : [rawProfiles[0]];

  const profilesOut = [];
  for (const p of targetProfiles) {
    const [nome, dash] = await Promise.all([
      fetchProfileName(token.accessToken, p),
      fetchDashboard(token.accessToken, p),
    ]);
    profilesOut.push(
      mapDashboardToGlassUp(dash, {
        nome: nome || utente || 'Studente',
        scuola,
        utente,
      }),
    );
  }

  const primary = { ...profilesOut[0] };
  primary.profili = profilesOut.map((p) => p.nome);
  if (profilesOut.length > 1) {
    primary.profiliData = profilesOut;
  }
  return primary;
}

/* ---------------- HTTP Handler + CORS ---------------- */

const CORS_HEADERS = {
  'Access-Control-Allow-Origin': '*',
  'Access-Control-Allow-Methods': 'GET, POST, OPTIONS',
  'Access-Control-Allow-Headers': 'Content-Type',
  'Access-Control-Max-Age': '86400',
};

function jsonResponse(payload, status = 200) {
  return new Response(JSON.stringify(payload), {
    status,
    headers: {
      'Content-Type': 'application/json; charset=utf-8',
      'Cache-Control': 'no-store',
      ...CORS_HEADERS,
    },
  });
}

export async function handleRequest(request) {
  if (request.method === 'OPTIONS') {
    return new Response(null, { status: 204, headers: CORS_HEADERS });
  }

  const url = new URL(request.url);
  const path = url.pathname.replace(/\/+$/, '') || '/';

  if (request.method === 'GET' && (path === '/' || path === '/health')) {
    return jsonResponse({ ok: true, service: 'glassup-argo-proxy', version: '1.0' });
  }

  if (request.method === 'POST' && path === '/login') {
    let body;
    try {
      body = await request.json();
    } catch {
      return jsonResponse({ ok: false, error: 'Richiesta JSON non valida.' }, 400);
    }

    const codiceScuola = String(body.codiceScuola || body.scuola || '').trim().toUpperCase();
    const username = String(body.username || body.utente || '').trim();
    const password = String(body.password || '');

    if (!codiceScuola || !username || !password) {
      return jsonResponse({ ok: false, error: 'Compila codice scuola, utente e password.' }, 400);
    }

    try {
      const token = await loginWithCredentials(codiceScuola, username, password);
      const data = await buildSessionData(token, codiceScuola, username);
      return jsonResponse({
        ok: true,
        data,
        refreshToken: token.refreshToken,
        expiresAt: token.expiresAt,
      });
    } catch (err) {
      const status = err instanceof ArgoError ? err.status : 500;
      return jsonResponse({ ok: false, error: err?.message || 'Errore durante il login ad Argo.' }, status);
    }
  }

  if (request.method === 'POST' && path === '/refresh') {
    let body;
    try {
      body = await request.json();
    } catch {
      return jsonResponse({ ok: false, error: 'Richiesta JSON non valida.' }, 400);
    }

    const refreshToken = String(body.refreshToken || '').trim();
    const codiceScuola = String(body.codiceScuola || body.scuola || '').trim().toUpperCase();
    const username = String(body.username || body.utente || '').trim();

    if (!refreshToken) {
      return jsonResponse({ ok: false, error: 'Refresh token mancante.' }, 400);
    }

    try {
      const token = await refreshAccessToken(refreshToken);
      const data = await buildSessionData(token, codiceScuola, username);
      return jsonResponse({
        ok: true,
        data,
        refreshToken: token.refreshToken,
        expiresAt: token.expiresAt,
      });
    } catch (err) {
      const status = err instanceof ArgoError ? err.status : 500;
      return jsonResponse({ ok: false, error: err?.message || 'Errore durante il refresh.' }, status);
    }
  }

  return jsonResponse({ ok: false, error: 'Endpoint non trovato.' }, 404);
}

export default {
  fetch: handleRequest,
};

export const _test = {
  MemoryCookieJar,
  parseHtmlStep,
  queryParam,
  mapDashboardToGlassUp,
  pkceChallenge,
};
