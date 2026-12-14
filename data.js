/* glassUP Web — dati demo, stato e calcoli condivisi. */

const LS_KEY = 'glassup-web-v1';
const LS_ARGO_API_KEY = 'glassup-argo-api';
const LS_ARGO_SESSION_KEY = 'glassup-argo-session';

/* Inserisci qui l'URL del tuo Cloudflare Worker (vedi worker/README.md) per abilitare
   il login diretto a tutti gli utenti senza configurazione manuale. */
const GLASSUP_DEFAULT_API = 'https://glassup-argo-proxy.lorenzo-quartarone.workers.dev';

function getArgoApiUrl() {
  try {
    const saved = (localStorage.getItem(LS_ARGO_API_KEY) || '').trim();
    if (saved) return saved.replace(/\/+$/, '');
  } catch {}
  return GLASSUP_DEFAULT_API.trim().replace(/\/+$/, '');
}

function setArgoApiUrl(url) {
  try {
    const clean = String(url || '').trim().replace(/\/+$/, '');
    if (clean) localStorage.setItem(LS_ARGO_API_KEY, clean);
    else localStorage.removeItem(LS_ARGO_API_KEY);
  } catch {}
}

function loadArgoSession() {
  try {
    const raw = localStorage.getItem(LS_ARGO_SESSION_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

function saveArgoSession(session) {
  try {
    if (session && session.refreshToken) {
      localStorage.setItem(LS_ARGO_SESSION_KEY, JSON.stringify(session));
    } else {
      localStorage.removeItem(LS_ARGO_SESSION_KEY);
    }
  } catch {}
}

function clearArgoSession() {
  try { localStorage.removeItem(LS_ARGO_SESSION_KEY); } catch {}
}

/* ---------------- Dati demo (allineati a DemoData.kt) ---------------- */

const DEMO = {
  scuola: 'SC12345',
  utente: 'demo',
  classe: '',
  profili: ['Lorenzo Rossi', 'Giulia Rossi'],
  nome: 'Lorenzo Rossi',
  mediaGenerale: 7.35,
  periodo: 'Primo quadrimestre',
  periodi: [
    { pk: 'p1', nome: 'Primo quadrimestre' },
    { pk: 'p2', nome: 'Secondo quadrimestre' },
  ],
  materie: [
    { pk: 'm1', nome: 'Matematica', faMedia: true, colore: ['#5E5CE6', '#2B2B5E'] },
    { pk: 'm2', nome: 'Italiano', faMedia: true, colore: ['#FF375F', '#5E1030'] },
    { pk: 'm3', nome: 'Inglese', faMedia: true, colore: ['#0A84FF', '#0B2E55'] },
    { pk: 'm4', nome: 'Storia', faMedia: true, colore: ['#FF9F0A', '#5E3A05'] },
    { pk: 'm5', nome: 'Scienze', faMedia: true, colore: ['#30D158', '#0D3B1E'] },
    { pk: 'm6', nome: 'Educazione fisica', faMedia: false, colore: ['#8E8E93', '#2C2C2E'] },
  ],
  voti: [
    { id: 'v1', pkMateria: 'm1', desMateria: 'Matematica', numero: 8, prova: 'Verifica', argomento: 'Derivate', tipo: 'Scritto', data: '2026-12-05', docente: 'Prof. Bianchi', commento: 'Buona padronanza delle regole di derivazione.' },
    { id: 'v2', pkMateria: 'm1', desMateria: 'Matematica', numero: 7.5, prova: 'Compito', argomento: 'Limiti', tipo: 'Scritto', data: '2026-11-27', docente: 'Prof. Bianchi', commento: '' },
    { id: 'v3', pkMateria: 'm2', desMateria: 'Italiano', numero: 7, prova: 'Interrogazione', argomento: 'Leopardi', tipo: 'Orale', data: '2026-12-03', docente: 'Prof.ssa Verdi', commento: 'Esposizione chiara, approfondire il contesto storico.' },
    { id: 'v4', pkMateria: 'm2', desMateria: 'Italiano', numero: 6.5, prova: 'Tema', argomento: 'Il viaggio', tipo: 'Scritto', data: '2026-11-20', docente: 'Prof.ssa Verdi', commento: '' },
    { id: 'v5', pkMateria: 'm3', desMateria: 'Inglese', numero: 9, prova: 'Speaking', argomento: 'Environment', tipo: 'Orale', data: '2026-12-02', docente: 'Prof.ssa Green', commento: 'Excellent fluency and vocabulary.' },
    { id: 'v6', pkMateria: 'm3', desMateria: 'Inglese', numero: 8.5, prova: 'Writing', argomento: 'Essay', tipo: 'Scritto', data: '2026-11-25', docente: 'Prof.ssa Green', commento: '' },
    { id: 'v7', pkMateria: 'm4', desMateria: 'Storia', numero: 6, prova: 'Verifica', argomento: 'Risorgimento', tipo: 'Scritto', data: '2026-11-18', docente: 'Prof. Neri', commento: '' },
    { id: 'v8', pkMateria: 'm4', desMateria: 'Storia', numero: 5.5, prova: 'Interrogazione', argomento: 'Prima guerra mondiale', tipo: 'Orale', data: '2026-12-04', docente: 'Prof. Neri', commento: 'Rivedere le cause del conflitto.' },
    { id: 'v9', pkMateria: 'm5', desMateria: 'Scienze', numero: 8, prova: 'Verifica', argomento: 'Genetica', tipo: 'Scritto', data: '2026-11-29', docente: 'Prof.ssa Riva', commento: '' },
    { id: 'v10', pkMateria: 'm5', desMateria: 'Scienze', numero: 7, prova: 'Laboratorio', argomento: 'Microscopia', tipo: 'Orale', data: '2026-12-01', docente: 'Prof.ssa Riva', commento: '' },
    { id: 'v11', pkMateria: 'm6', desMateria: 'Educazione fisica', numero: 9, prova: 'Prova pratica', argomento: 'Navetta', tipo: 'Orale', data: '2026-11-22', docente: 'Prof. Sala', commento: 'Ottima resistenza.', faMenoMedia: true },
  ],
  compiti: [
    { materia: 'Matematica', testo: 'Esercizi pag. 214 n. 12-18', consegna: '2026-12-12' },
    { materia: 'Matematica', testo: 'Studiare le derivate composte per la verifica', consegna: '2026-12-11' },
    { materia: 'Italiano', testo: 'Leggere capitoli 3-4 de "Il piacere"', consegna: '2026-12-15' },
    { materia: 'Inglese', testo: 'Scrivere un essay di 200 parole', consegna: '2026-12-11' },
    { materia: 'Scienze', testo: 'Ripassare genetica mendeliana', consegna: '2026-12-14' },
  ],
  presenze: [
    { tipo: 'Assenza', data: '2026-12-09', giustificata: false, nota: '' },
    { tipo: 'Assenza', data: '2026-11-30', giustificata: true, nota: 'Visita medica' },
    { tipo: 'Ritardo', data: '2026-12-03', giustificata: true, nota: '' },
    { tipo: 'Uscita', data: '2026-12-05', giustificata: true, nota: 'Uscita anticipata' },
  ],
  eventi: [
    { data: '2026-12-11', titolo: 'Verifica di Matematica', tipo: 'Verifica', materia: 'Matematica' },
    { data: '2026-12-11', titolo: 'Consegna essay di Inglese', tipo: 'Compito', materia: 'Inglese' },
    { data: '2026-12-12', titolo: 'Interrogazione di Storia', tipo: 'Interrogazione', materia: 'Storia' },
    { data: '2026-12-15', titolo: 'Assemblea studentesca', tipo: 'Evento', materia: '' },
    { data: '2026-12-17', titolo: 'Colloqui con le famiglie', tipo: 'Evento', materia: '' },
    { data: '2026-12-20', titolo: 'Gita al museo di Roma', tipo: 'Gita', materia: '' },
  ],
  note: [
    { data: '2026-12-02', testo: 'Disturbo durante la lezione.', docente: 'Prof. Neri' },
  ],
  bacheca: [
    { id: 'b1', data: '2026-12-09', autore: 'Segreteria', categoria: 'Circolare', messaggio: "Assemblea studentesca il 15 dicembre in aula magna. Le lezioni riprenderanno regolarmente nel pomeriggio.", letta: false },
    { id: 'b2', data: '2026-12-06', autore: 'Prof.ssa Riva', categoria: 'Gita', messaggio: 'Gita al museo di Roma il 20 dicembre. Consegnare l’autorizzazione firmata entro il 15.', letta: false },
    { id: 'b3', data: '2026-11-28', autore: 'Segreteria', categoria: 'Colloqui', messaggio: 'Colloqui con le famiglie il 17 dicembre dalle 15:00 alle 18:00.', letta: true },
  ],
  pagamenti: [
    { descrizione: 'Quota gita a Roma', importo: 65, stato: 'Da pagare', scadenza: '2026-12-15' },
    { descrizione: 'Contributo laboratorio', importo: 15, stato: 'Pagato', scadenza: '2026-11-20' },
  ],
  promemoria: [
    { data: '2026-12-11', testo: 'Portare il compasso per la verifica' },
    { data: '2026-12-12', testo: 'Restituire il libro di storia' },
    { data: '2026-12-15', testo: 'Firma dei genitori per la gita' },
  ],
  fuoriclasse: [
    { data: '2026-12-02', descrizione: 'Uscita didattica al teatro', docente: 'Prof.ssa Verdi' },
  ],
  diario: [
    { data: '2026-12-09', materia: 'Matematica', attivita: 'Esercizi sulle derivate', compiti: 'Esercizi pag. 214 n. 12-18' },
    { data: '2026-12-09', materia: 'Italiano', attivita: 'Leopardi: L’infinito', compiti: 'Leggere capitoli 3-4' },
    { data: '2026-12-08', materia: 'Inglese', attivita: 'Essay structure', compiti: 'Scrivere un essay di 200 parole' },
    { data: '2026-12-08', materia: 'Scienze', attivita: 'Laboratorio di microscopia', compiti: '' },
  ],
  messaggi: [
    'Respira. Una verifica non definisce chi sei.',
    'Piccoli passi oggi, grandi risultati domani.',
    'Il voto più bello è quello che ti fa dire: ce l’ho fatta.',
    'Studia con curiosità, non con paura.',
    'Anche il 6 più sudato vale come un 10.',
    'Concentrati su ciò che puoi controllare.',
    'La costanza batte il talento, sempre.',
  ],
};

/* ---------------- Stato persistente ---------------- */

function defaultState() {
  return {
    settings: {
      theme: 'system',
      accent: '#FA2D48',
      background: 'aurora',
      mediaDelleMedie: true,
      mediaFinta: false,
      finta: 8.0,
      nascondiVoti: false,
      nascondiMedia: false,
      nome: '',
      fontScale: 100,
      animazioni: true,
      aptica: true,
      notifiche: true,
      oraNotifica: 18,
      profilo: 0,
      /* Design system e personalizzazione granulare */
      preset: 'apple',          // apple | google | oneui | frosted
      glass: 70,                // intensità vetro 0-100
      blur: 26,                 // px di sfocatura
      opacity: 62,              // opacità superfici 0-100
      refract: true,            // riflessi/bordo rifrangente
      radius: 20,               // raggio base in px
      density: 100,             // densità 80-120
      iconSize: 23,             // px icone taskbar
      labels: 'always',         // always | active | never
      amoled: false,
      spring: true,
      performance: 'auto',      // auto | on | off
      ripple: false,            // ripple Material
      iconVariant: 'default',   // default | mono | sunset | mint | custom
      iconCustom: '',
      lofiVol: 35,
    },
    progress: {
      aperte: {},
      focusMinuti: 0,
      focusStreak: 0,
      ultimoFocus: '',
      xpExtra: 0,
      bustaGiorno: '',
      streakBuste: 0,
      ultimoGiornoBusta: '',
      pity: 0,
      carteTotali: 0,
    },
    letti: {},
    /* Studio locale: planner, appunti, obiettivi, lavagna, lo-fi */
    study: {
      planner: [],
      notes: [],
      goals: [],
      whiteboard: '',
      lofi: 'rain',
    },
    /* Reward system locale */
    rewards: {
      punti: 0,
      streak: 0,
      ultimoGiorno: '',
      badge: {},
      riscattati: {},
    },
  };
}

function loadState() {
  try {
    const raw = localStorage.getItem(LS_KEY);
    if (!raw) return defaultState();
    const parsed = JSON.parse(raw);
    const base = defaultState();
    return {
      settings: { ...base.settings, ...(parsed.settings || {}) },
      progress: { ...base.progress, ...(parsed.progress || {}) },
      letti: parsed.letti || {},
      study: { ...base.study, ...(parsed.study || {}) },
      rewards: { ...base.rewards, ...(parsed.rewards || {}) },
    };
  } catch {
    return defaultState();
  }
}

let uiRevision = 0;

function saveState() {
  try { localStorage.setItem(LS_KEY, JSON.stringify(state)); } catch {}
  uiRevision++;
}

let _saveTimer = null;
function saveStateDebounced(ms = 220) {
  if (_saveTimer) clearTimeout(_saveTimer);
  _saveTimer = setTimeout(() => { _saveTimer = null; saveState(); }, ms);
}

window.addEventListener('pagehide', () => {
  if (_saveTimer) { clearTimeout(_saveTimer); _saveTimer = null; }
  saveState();
});

let state = loadState();

/* Dati correnti (demo oppure importati) */
function giornoShift(iso, offset) {
  if (!iso || !offset) return iso;
  const d = new Date(iso + 'T12:00:00');
  d.setDate(d.getDate() + offset);
  return d.toISOString().slice(0, 10);
}

/* Mantiene la demo "viva": le date vengono traslate di pari passo col calendario. */
function traslaDateDemo(demo) {
  const base = new Date('2026-12-10T12:00:00');
  const oggi = new Date(); oggi.setHours(12, 0, 0, 0);
  const off = Math.round((oggi - base) / 86400000);
  if (!off) return demo;
  const campi = {
    voti: ['data'], compiti: ['consegna'], presenze: ['data'], eventi: ['data'],
    note: ['data'], bacheca: ['data'], pagamenti: ['scadenza'], promemoria: ['data'],
    fuoriclasse: ['data'], diario: ['data'],
  };
  for (const [lista, keys] of Object.entries(campi)) {
    (demo[lista] || []).forEach((item) => keys.forEach((k) => { item[k] = giornoShift(item[k], off); }));
  }
  return demo;
}

let DATA = DEMO;
try {
  const imported = localStorage.getItem('glassup-web-data');
  if (imported) DATA = { ...DEMO, ...JSON.parse(imported) };
  else DATA = traslaDateDemo(JSON.parse(JSON.stringify(DEMO)));
} catch {
  DATA = DEMO;
}

function saveImported() { try { localStorage.setItem('glassup-web-data', JSON.stringify(DATA)); } catch {} }

/* ---------------- Dati inseriti a mano ---------------- */

function nuovoIdDato(prefisso = 'dato') {
  return `${prefisso}-${Date.now().toString(36)}-${Math.random().toString(36).slice(2, 6)}`;
}

/* Assegna un id stabile alle voci che non ce l'hanno (demo e import vecchi). */
function assicuraIdsDati() {
  const liste = ['voti', 'presenze', 'compiti', 'eventi'];
  for (const lista of liste) {
    const arr = Array.isArray(DATA[lista]) ? DATA[lista] : [];
    arr.forEach((item, i) => {
      if (!item.id) item.id = `${lista}-${i + 1}`;
    });
  }
}

assicuraIdsDati();

function salvaDatiManuali() {
  assicuraIdsDati();
  saveImported();
  uiRevision++;
  saveState();
}

let _saveDatiTimer = null;
function salvaDatiManualiDebounced(ms = 350) {
  if (_saveDatiTimer) clearTimeout(_saveDatiTimer);
  _saveDatiTimer = setTimeout(() => {
    _saveDatiTimer = null;
    salvaDatiManuali();
    if (typeof renderScreens === 'function') renderScreens(true);
  }, ms);
}

function eliminaDatoManuale(lista, id) {
  if (!Array.isArray(DATA[lista])) return false;
  const prima = DATA[lista].length;
  DATA[lista] = DATA[lista].filter((item) => String(item.id) !== String(id));
  if (DATA[lista].length === prima) return false;
  salvaDatiManuali();
  return true;
}

function nuovoIdMateria(nome) {
  const base = String(nome || 'materia').toLowerCase()
    .normalize('NFD').replace(/[\u0300-\u036f]/g, '')
    .replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '').slice(0, 24) || 'materia';
  let pk = `man-${base}`;
  let n = 2;
  while ((DATA.materie || []).some((m) => m.pk === pk)) pk = `man-${base}-${n++}`;
  return pk;
}

/* ---------------- Utility ---------------- */

const $ = (sel, root = document) => root.querySelector(sel);
const $$ = (sel, root = document) => [...root.querySelectorAll(sel)];

const esc = (s) => String(s ?? '').replace(/[&<>"']/g, (c) => ({
  '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;',
}[c]));

const clamp = (v, a, b) => Math.min(b, Math.max(a, v));
const avg = (arr) => arr.length ? arr.reduce((a, b) => a + b, 0) / arr.length : null;
const fmt = (n) => n == null ? '—' : n.toFixed(2).replace('.', ',');
const fmtVoto = (n) => n == null ? '—' : (Number.isInteger(n) ? String(n) : n.toFixed(1).replace('.', ','));

const MESI = ['gen', 'feb', 'mar', 'apr', 'mag', 'giu', 'lug', 'ago', 'set', 'ott', 'nov', 'dic'];
const GIORNI = ['dom', 'lun', 'mar', 'mer', 'gio', 'ven', 'sab'];

function parseDate(d) { return new Date(d + 'T12:00:00'); }
function fmtData(d) {
  if (!d) return '';
  const dt = parseDate(d);
  return `${dt.getDate()} ${MESI[dt.getMonth()]}`;
}
function fmtDataLunga(d) {
  if (!d) return '';
  const dt = parseDate(d);
  return `${GIORNI[dt.getDay()]} ${dt.getDate()} ${MESI[dt.getMonth()]}`;
}
function giornoRelativo(d) {
  const today = new Date(); today.setHours(12, 0, 0, 0);
  const dt = parseDate(d);
  const diff = Math.round((dt - today) / 86400000);
  if (diff === 0) return 'Oggi';
  if (diff === 1) return 'Domani';
  if (diff === -1) return 'Ieri';
  if (diff > 1 && diff < 7) return GIORNI[dt.getDay()].charAt(0).toUpperCase() + GIORNI[dt.getDay()].slice(1);
  return fmtData(d);
}
function giorniA(d) {
  const today = new Date(); today.setHours(12, 0, 0, 0);
  return Math.round((parseDate(d) - today) / 86400000);
}

function saluto() {
  const h = new Date().getHours();
  if (h < 6) return 'Buonanotte';
  if (h < 13) return 'Buongiorno';
  if (h < 18) return 'Buon pomeriggio';
  return 'Buonasera';
}

function nomeVisualizzato() {
  return state.settings.nome?.trim() || DATA.nome || 'Studente';
}

function fraseMedia(m) {
  if (m == null) return 'Aggiungi il primo voto per iniziare.';
  if (m >= 9) return 'Sei una leggenda. Continua così.';
  if (m >= 8) return 'Stai volando. Zona eccellenza.';
  if (m >= 7) return 'Sopra la media, bel lavoro.';
  if (m >= 6) return 'Sei sulla buona strada.';
  if (m >= 5) return 'Serve una spinta, ma puoi farcela.';
  return 'Momento difficile. Un passo alla volta.';
}

function fraseGiorno() {
  const day = Math.floor(Date.now() / 86400000) % DATA.messaggi.length;
  return DATA.messaggi[day];
}

/* ---------------- Media / materie ---------------- */

function materiaDi(v) {
  return DATA.materie.find((m) => m.pk === v.pkMateria) || { pk: v.pkMateria, nome: v.desMateria, faMedia: true };
}

function votiPeriodo(periodo) {
  const tutti = DATA.voti || [];
  if (!periodo || periodo === 'TUTTI') return tutti;
  return tutti.filter((v) => (v.periodo || '1Q') === periodo);
}

function calcolaMedia(voti, delleMedie, ufficiale = null) {
  const validi = voti.filter((v) => !v.faMenoMedia && v.numero != null);
  if (!validi.length) return null;
  if (delleMedie && ufficiale != null) return ufficiale;

  if (!delleMedie) return avg(validi.map((v) => Number(v.numero)));

  const per = new Map();
  for (const v of validi) {
    const m = materiaDi(v);
    if (m.faMedia === false) continue;
    if (/comportament/i.test(m.nome) || /comportament/i.test(v.desMateria || '')) continue;
    const key = m.pk || v.desMateria;
    if (!per.has(key)) per.set(key, []);
    per.get(key).push(Number(v.numero));
  }
  const medie = [...per.values()].map(avg);
  return medie.length ? avg(medie) : null;
}

function mediaUfficiale() {
  return Math.round((DATA.mediaGenerale ?? 7.35) * 100) / 100;
}

function mediaCorrente() {
  const s = state.settings;
  if (s.mediaFinta) return Number(s.finta);
  const m = calcolaMedia(DATA.voti, s.mediaDelleMedie, s.mediaDelleMedie ? mediaUfficiale() : null);
  return m == null ? null : Math.round(m * 100) / 100;
}

function mediaReale() {
  const m = calcolaMedia(DATA.voti, state.settings.mediaDelleMedie, state.settings.mediaDelleMedie ? mediaUfficiale() : null);
  return m == null ? null : Math.round(m * 100) / 100;
}

function mediaVisualizzata() {
  if (state.settings.nascondiMedia) return '•••';
  const m = mediaCorrente();
  return m == null ? '—' : fmt(m);
}

function votoVisibile(v) {
  return state.settings.nascondiVoti ? '•••' : fmtVoto(v.numero);
}

function materieConMedia(periodo = 'TUTTI') {
  const voti = votiPeriodo(periodo);
  const map = new Map();
  for (const v of voti) {
    if (v.numero == null) continue;
    const m = materiaDi(v);
    const key = m.pk || v.desMateria;
    if (!map.has(key)) map.set(key, { materia: m, voti: [] });
    map.get(key).voti.push(v);
  }
  return [...map.values()]
    .map((x) => ({
      ...x,
      media: calcolaMedia(x.voti, state.settings.mediaDelleMedie, null),
      conteggiati: x.voti.filter((v) => !v.faMenoMedia).length,
      insuff: x.voti.filter((v) => !v.faMenoMedia && Number(v.numero) < 6).length,
    }))
    .sort((a, b) => a.materia.nome.localeCompare(b.materia.nome));
}

function statVoti(periodo = 'TUTTI') {
  const voti = votiPeriodo(periodo).filter((v) => v.numero != null);
  return {
    voti: voti.length,
    materie: new Set(voti.map((v) => materiaDi(v).pk)).size,
    insuff: voti.filter((v) => !v.faMenoMedia && Number(v.numero) < 6).length,
    eccellenze: voti.filter((v) => Number(v.numero) >= 9).length,
  };
}

/* ---------------- Carte, rarità, XP ---------------- */

const RARITA = {
  leggenda: { nome: 'Leggendaria', emoji: '👑', xp: 120, colore: '#FF9F0A', classe: 'r-leggenda' },
  epica: { nome: 'Epica', emoji: '💎', xp: 80, colore: '#BF5AF2', classe: 'r-epica' },
  rara: { nome: 'Rara', emoji: '⭐', xp: 50, colore: '#0A84FF', classe: 'r-rara' },
  noncomune: { nome: 'Non comune', emoji: '🍀', xp: 30, colore: '#34C759', classe: 'r-non-comune' },
  comune: { nome: 'Comune', emoji: '📘', xp: 15, colore: '#8E8E93', classe: 'r-comune' },
  recupero: { nome: 'Da recuperare', emoji: '🔥', xp: 10, colore: '#FF453A', classe: 'r-comune' },
};

function raritaPerVoto(n) {
  if (n >= 10) return RARITA.leggenda;
  if (n >= 9) return RARITA.epica;
  if (n >= 8) return RARITA.rara;
  if (n >= 7) return RARITA.noncomune;
  if (n >= 6) return RARITA.comune;
  return RARITA.recupero;
}

function chiaveCarta(v) {
  return [v.data, v.desMateria, v.prova, v.numero, v.docente].join('|');
}

function tutteCarte() {
  const seen = new Set();
  return (DATA.voti || [])
    .filter((v) => v.numero != null)
    .slice()
    .sort((a, b) => (b.data || '').localeCompare(a.data || ''))
    .filter((v) => {
      const k = chiaveCarta(v);
      if (seen.has(k)) return false;
      seen.add(k);
      return true;
    })
    .map((v) => ({ ...v, chiave: chiaveCarta(v), rarita: raritaPerVoto(Number(v.numero)) }));
}

function carteAperte() {
  return tutteCarte().filter((c) => state.progress.aperte[c.chiave]);
}

function carteChiuse() {
  return tutteCarte().filter((c) => !state.progress.aperte[c.chiave]);
}

/* ---------------- Pacchetti stile buste ---------------- */

const CARTE_PER_BUSTA = 3;

function busteDisponibili() {
  const chiuse = carteChiuse();
  const out = [];
  for (let i = 0; i < chiuse.length; i += CARTE_PER_BUSTA) {
    const carte = chiuse.slice(i, i + CARTE_PER_BUSTA);
    out.push({
      indice: out.length,
      chiavi: carte.map((c) => c.chiave),
      carte,
      // la busta mostra la rarità più alta che contiene, come un booster
      rarita: carte.reduce((best, c) => (ORDINE_RARITA[c.rarita.classe] > ORDINE_RARITA[best.classe] ? c.rarita : best), carte[0].rarita),
    });
  }
  return out;
}

const ORDINE_RARITA = {
  'r-comune': 1,
  'r-non-comune': 2,
  'r-rara': 3,
  'r-epica': 4,
  'r-leggenda': 5,
};

function oggiISO() {
  return new Date().toISOString().slice(0, 10);
}

function bustaGiornalieraDisponibile() {
  return state.progress.bustaGiorno !== oggiISO();
}

function probabilitaRarita() {
  const tutte = tutteCarte();
  if (!tutte.length) return [];
  const gruppi = new Map();
  tutte.forEach((c) => {
    if (!gruppi.has(c.rarita.nome)) gruppi.set(c.rarita.nome, { rarita: c.rarita, n: 0 });
    gruppi.get(c.rarita.nome).n++;
  });
  return [...gruppi.values()]
    .sort((a, b) => (ORDINE_RARITA[b.rarita.classe] || 0) - (ORDINE_RARITA[a.rarita.classe] || 0))
    .map((g) => ({ ...g, pct: Math.round((g.n / tutte.length) * 100) }));
}

function xpCarte() {
  return carteAperte().reduce((s, c) => s + c.rarita.xp, 0) + (state.progress.xpExtra || 0);
}

function xpTotale() {
  return xpCarte() + (state.progress.focusMinuti || 0) * 2;
}

const TITOLI = [
  [1, 'Novizio'], [2, 'Curioso'], [3, 'Studioso'], [5, 'Secchione'],
  [7, 'Genio'], [9, 'Mito'], [12, 'Leggenda'],
];

function livello() {
  return Math.floor(xpTotale() / 300) + 1;
}

function titoloLivello(l = livello()) {
  let t = 'Novizio';
  for (const [min, nome] of TITOLI) if (l >= min) t = nome;
  return t;
}

function xpAlProssimo() {
  return 300 - (xpTotale() % 300);
}

function percentualeLivello() {
  return (xpTotale() % 300) / 300;
}

/* ---------------- Obiettivi ---------------- */

function obiettivi() {
  const aperte = carteAperte();
  const tutti = tutteCarte();
  const media = mediaCorrente();
  const insuff = (DATA.voti || []).filter((v) => !v.faMenoMedia && Number(v.numero) < 6).length;
  return [
    { emoji: '🎁', titolo: 'Prima carta', desc: 'Apri la tua prima busta', valore: aperte.length, target: 1 },
    { emoji: '🗂️', titolo: 'Collezionista', desc: 'Apri 5 buste', valore: aperte.length, target: 5 },
    { emoji: '📚', titolo: 'Archivista', desc: 'Apri 25 buste', valore: aperte.length, target: 25 },
    { emoji: '👑', titolo: 'Mano d’oro', desc: 'Trova una carta leggendaria', valore: aperte.filter((c) => c.rarita === RARITA.leggenda).length, target: 1 },
    { emoji: '💯', titolo: 'Dieci e lode', desc: 'Ottieni un voto da 10', valore: tutti.filter((c) => Number(c.numero) >= 10).length, target: 1 },
    { emoji: '📈', titolo: 'Sopra la media', desc: 'Media almeno 7', valore: media ?? 0, target: 7, decimal: true },
    { emoji: '🏆', titolo: 'Zona eccellenza', desc: 'Media almeno 8', valore: media ?? 0, target: 8, decimal: true },
    { emoji: '🧼', titolo: 'Pulizia perfetta', desc: 'Zero insufficienze', valore: insuff, target: 0, inverso: true },
    { emoji: '🔥', titolo: 'In ritmo', desc: '3 giorni di fila di studio', valore: state.progress.focusStreak || 0, target: 3 },
    { emoji: '⚡', titolo: 'Costanza', desc: '7 giorni di fila di studio', valore: state.progress.focusStreak || 0, target: 7 },
    { emoji: '🎖️', titolo: 'Veterano', desc: 'Accumula 500 XP', valore: xpTotale(), target: 500 },
    { emoji: '🎧', titolo: 'Testa bassa', desc: '120 minuti di Focus', valore: state.progress.focusMinuti || 0, target: 120 },
  ].map((o) => ({ ...o, sbloccato: o.inverso ? o.valore <= o.target : o.valore >= o.target }));
}

/* ---------------- Timeline ---------------- */

function timeline() {
  const items = [];
  const push = (tipo, emoji, titolo, sub, data, extra = {}) =>
    items.push({ tipo, emoji, titolo, sub, data, ...extra });

  (DATA.voti || []).forEach((v) => {
    const m = materiaDi(v);
    push('Voti', '📊', `${v.desMateria} · ${v.prova}`, `${v.argomento || ''}${v.argomento && v.docente ? ' · ' : ''}${v.docente || ''}`, v.data, { voto: v.numero, faMenoMedia: v.faMenoMedia });
    void m;
  });
  (DATA.compiti || []).forEach((c) => push('Compiti', '📚', `${c.materia} · ${c.testo}`, 'Consegna ' + fmtDataLunga(c.consegna), c.consegna));
  (DATA.presenze || []).forEach((p) => push(p.tipo === 'Assenza' ? 'Assenze' : 'Uscite', p.tipo === 'Assenza' ? '🕐' : '🚪', p.tipo, `${p.giustificata ? 'Giustificata' : 'Da giustificare'}${p.nota ? ' · ' + p.nota : ''}`, p.data));
  (DATA.note || []).forEach((n) => push('Note', '📝', 'Nota disciplinare', n.testo, n.data));
  (DATA.bacheca || []).forEach((b) => push('Bacheca', '📣', b.categoria || 'Comunicazione', b.messaggio, b.data));
  (DATA.pagamenti || []).forEach((p) => push('Pagamenti', '💳', p.descrizione, `${p.importo} € · ${p.stato}`, p.scadenza));
  (DATA.promemoria || []).forEach((p) => push('Promemoria', '🔔', 'Promemoria', p.testo, p.data));
  (DATA.fuoriclasse || []).forEach((f) => push('Fuori classe', '🏃', 'Fuori classe', f.descrizione, f.data));
  (DATA.diario || []).forEach((d) => push('Diario', '📖', `${d.materia} · ${d.attivita}`, d.compiti ? 'Compiti: ' + d.compiti : 'Nessun compito', d.data));

  return items.sort((a, b) => (b.data || '').localeCompare(a.data || ''));
}

const TIPI_TUTTO = [
  ['Tutti', '✨'], ['Voti', '📊'], ['Compiti', '📚'], ['Diario', '📖'],
  ['Assenze', '🕐'], ['Uscite', '🚪'], ['Promemoria', '🔔'], ['Bacheca', '📣'],
  ['Note', '📝'], ['Fuori classe', '🏃'], ['Pagamenti', '💳'],
];

/* ---------------- Settimana / XP da focus ---------------- */

function settimana() {
  const giorni = [];
  const today = new Date(); today.setHours(12, 0, 0, 0);
  for (let i = 6; i >= 0; i--) {
    const d = new Date(today); d.setDate(d.getDate() - i);
    const iso = d.toISOString().slice(0, 10);
    const voti = (DATA.voti || []).filter((v) => v.data === iso);
    giorni.push({ data: d, voti: voti.length, media: avg(voti.map((v) => Number(v.numero)).filter((n) => !isNaN(n))) });
  }
  const media = avg(giorni.map((g) => g.media).filter((m) => m != null));
  return { giorni, media };
}

/* ---------------- Sufficienza / pagella ---------------- */

function calcolaSufficienza(obiettivo, voti) {
  const somma = voti.reduce((a, b) => a + b, 0);
  const n = voti.length;
  if (!n) return { ok: false, testo: 'Nessun voto selezionato' };
  const media = somma / n;
  if (media >= obiettivo) return { ok: true, media, testo: 'Già sufficiente' };
  for (let voto = 6; voto <= 10; voto++) {
    const k = Math.ceil((obiettivo * n - somma) / (voto - obiettivo));
    if (k <= 0) return { ok: true, media, testo: 'Già sufficiente' };
    if (k <= 12) return { ok: true, media, k, voto, testo: `${k} vot${k === 1 ? 'o' : 'i'} da ${voto}` };
  }
  return { ok: false, media, testo: 'Non basta con voti fino a 10' };
}

function arrotondaPagella(m) {
  if (m == null) return null;
  const intero = Math.floor(m);
  const dec = m - intero;
  return dec >= 0.5 ? intero + 1 : intero;
}

/* ---------------- Privacy / formattazione ---------------- */

function mediaPerMateria(periodo = 'TUTTI') {
  return materieConMedia(periodo);
}

function mittenteNotifica() {
  return state.settings.nome?.trim() || DATA.nome;
}

/* ---------------- Icone ---------------- */

const ICON = {
  refresh: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20.5 12a8.5 8.5 0 1 1-2.6-6.1"/><path d="M20.5 4.2v5h-5"/></svg>',
  gear: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3.1"/><path d="M19.4 15a1.7 1.7 0 0 0 .34 1.87l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.7 1.7 0 0 0-1.87-.34 1.7 1.7 0 0 0-1 1.56V21a2 2 0 1 1-4 0v-.09a1.7 1.7 0 0 0-1.1-1.56 1.7 1.7 0 0 0-1.88.34l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06A1.7 1.7 0 0 0 4.6 15a1.7 1.7 0 0 0-1.56-1H3a2 2 0 1 1 0-4h.09A1.7 1.7 0 0 0 4.65 8.9a1.7 1.7 0 0 0-.34-1.88l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06A1.7 1.7 0 0 0 9 4.6h.08A1.7 1.7 0 0 0 10.1 3.04V3a2 2 0 1 1 4 0v.09a1.7 1.7 0 0 0 1 1.56 1.7 1.7 0 0 0 1.88-.34l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06A1.7 1.7 0 0 0 19.4 9v.08a1.7 1.7 0 0 0 1.56 1.02H21a2 2 0 1 1 0 4h-.09a1.7 1.7 0 0 0-1.51 1z"/></svg>',
  back: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M15 19l-7-7 7-7"/></svg>',
  chev: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round"><path d="M9 6l6 6-6 6"/></svg>',
  search: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round"><circle cx="10.8" cy="10.8" r="7.1"/><path d="m16.2 16.2 4.4 4.4"/></svg>',
  close: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M6 6l12 12M18 6L6 18"/></svg>',
  plus: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>',
  eye: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M2.5 12s3.5-6.5 9.5-6.5S21.5 12 21.5 12s-3.5 6.5-9.5 6.5S2.5 12 2.5 12Z"/><circle cx="12" cy="12" r="2.8"/></svg>',
  eyeOff: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M3 3l18 18"/><path d="M10.6 10.6a2.8 2.8 0 0 0 3.8 3.8"/><path d="M9.9 5.2A10.3 10.3 0 0 1 12 5c6 0 9.5 7 9.5 7a16.5 16.5 0 0 1-3.3 4.3"/><path d="M6.4 6.5C3.9 8.3 2.5 12 2.5 12s3.5 7 9.5 7c1.7 0 3.2-.4 4.5-1.1"/></svg>',
};

function icona(nome) { return ICON[nome] || ''; }

/* ---------------- Design system: preset ---------------- */

const PRESET = {
  apple: {
    nome: 'Apple · Liquid Glass',
    glass: 78, blur: 30, opacity: 58, refract: true, radius: 22,
    density: 100, iconSize: 23, labels: 'always', ripple: false, spring: true,
  },
  google: {
    nome: 'Google · Material 3 Expressive',
    glass: 0, blur: 0, opacity: 96, refract: false, radius: 18,
    density: 96, iconSize: 24, labels: 'active', ripple: true, spring: true,
  },
  oneui: {
    nome: 'Samsung · One UI',
    glass: 52, blur: 16, opacity: 80, refract: false, radius: 26,
    density: 100, iconSize: 22, labels: 'active', ripple: true, spring: true,
  },
  frosted: {
    nome: 'Frosted Glass',
    glass: 94, blur: 38, opacity: 34, refract: true, radius: 30,
    density: 104, iconSize: 22, labels: 'always', ripple: false, spring: true,
  },
};

function applicaPresetValori(nome) {
  const p = PRESET[nome] || PRESET.apple;
  Object.assign(state.settings, { preset: nome, ...p });
  saveState();
}

/* ---------------- Reward system locale ---------------- */

function rewardGiorno() {
  return oggiISO();
}

function rewardStreak() {
  const oggi = rewardGiorno();
  const r = state.rewards;
  if (r.ultimoGiorno === oggi) return r.streak;
  const ieri = new Date(Date.now() - 86400000).toISOString().slice(0, 10);
  r.streak = r.ultimoGiorno === ieri ? (r.streak || 0) + 1 : 1;
  r.ultimoGiorno = oggi;
  return r.streak;
}

function aggiungiPunti(n, motivo = '') {
  const r = state.rewards;
  r.punti = Math.max(0, (r.punti || 0) + n);
  if (n > 0) rewardStreak();
  if (motivo) r.ultimoMotivo = motivo;
  saveState();
  return r.punti;
}

const RICOMPENSE = [
  { id: 'tema-neon', nome: 'Sfondo Neon', costo: 100, emoji: '🌌', background: 'neon' },
  { id: 'tema-ghiaccio', nome: 'Sfondo Ghiaccio', costo: 100, emoji: '🧊', background: 'ghiaccio' },
  { id: 'accento-viola', nome: 'Accento Viola', costo: 150, emoji: '🟣', colore: '#BF5AF2' },
  { id: 'accento-ciano', nome: 'Accento Ciano', costo: 150, emoji: '🩵', colore: '#22D3EE' },
  { id: 'stile-google', nome: 'Stile Pixel', costo: 250, emoji: '🤖', preset: 'google' },
  { id: 'stile-apple', nome: 'Stile Liquid Glass', costo: 250, emoji: '🍎', preset: 'apple' },
  { id: 'stile-oneui', nome: 'Stile One UI', costo: 250, emoji: '📱', preset: 'oneui' },
  { id: 'stile-frosted', nome: 'Stile Frosted Glass', costo: 250, emoji: '❄️', preset: 'frosted' },
];

function riscattaRicompensa(id) {
  const ric = RICOMPENSE.find((r) => r.id === id);
  if (!ric) return { ok: false, msg: 'Ricompensa sconosciuta' };
  state.rewards.riscattati = state.rewards.riscattati || {};
  if (state.rewards.riscattati[id]) return { ok: false, msg: 'Già riscattata' };
  if ((state.rewards.punti || 0) < ric.costo) return { ok: false, msg: `Ti servono ${ric.costo - (state.rewards.punti || 0)} punti` };
  state.rewards.punti -= ric.costo;
  state.rewards.riscattati[id] = true;
  if (ric.preset) applicaPresetValori(ric.preset);
  if (ric.colore) state.settings.accent = ric.colore;
  if (ric.background) state.settings.background = ric.background;
  saveState();
  return { ok: true, msg: `${ric.nome} sbloccato` };
}
