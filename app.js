/* glassUP Web — bootstrap, navigazione, eventi e interazioni. */

(function () {
  const TAB_HASH = { scopri: 0, voti: 1, buste: 2, tutto: 3, studio: 4, cerca: 5 };
  let toastTimer = null;
  let dragMoved = false;

  /* ---------------- Aspetto / design system ---------------- */

  function isDark() {
    const t = state.settings.theme;
    if (t === 'dark') return true;
    if (t === 'light') return false;
    return window.matchMedia('(prefers-color-scheme: dark)').matches;
  }

  function clamp(n, a, b) { return Math.max(a, Math.min(b, n)); }

  let batteriaAuto = false;

  function prestazioniForzate() {
    const p = state.settings.performance;
    if (p === 'on') return true;
    if (p === 'off') return false;
    if (!state.settings.animazioni) return true;
    return batteriaAuto;
  }

  function hexToRgb(hex) {
    const h = String(hex || '#FA2D48').replace('#', '');
    const s = h.length === 3 ? h.split('').map((c) => c + c).join('') : h;
    return {
      r: parseInt(s.slice(0, 2), 16) || 250,
      g: parseInt(s.slice(2, 4), 16) || 45,
      b: parseInt(s.slice(4, 6), 16) || 72,
    };
  }

  function applicaAspetto() {
    const s = state.settings;
    const dark = isDark();
    const root = document.documentElement;
    root.dataset.theme = dark ? 'dark' : 'light';
    root.dataset.preset = ['google', 'oneui', 'frosted'].includes(s.preset) ? s.preset : 'apple';
    root.dataset.labels = s.labels || 'always';
    root.dataset.amoled = s.amoled ? 'true' : 'false';
    root.dataset.perf = prestazioniForzate() ? 'on' : 'off';

    const { r, g, b } = hexToRgb(s.accent);
    root.style.setProperty('--accent', s.accent || '#FA2D48');
    root.style.setProperty('--accent-soft', `rgba(${r},${g},${b},0.16)`);
    const luminanza = (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255;
    root.style.setProperty('--on-accent', luminanza > 0.65 ? '#0A0A0C' : '#FFFFFF');

    const alpha = clamp((s.opacity ?? 62) / 100, 0.18, 0.99);
    const glass = clamp((s.glass ?? 70) / 100, 0, 1);
    const amoled = !!(s.amoled && dark);
    const base = dark ? (amoled ? [0, 0, 0] : [24, 24, 28]) : [255, 255, 255];
    const mix = amoled ? 0 : glass * 0.16;
    const bg = [
      Math.round(base[0] * (1 - mix) + r * mix),
      Math.round(base[1] * (1 - mix) + g * mix),
      Math.round(base[2] * (1 - mix) + b * mix),
    ];
    root.style.setProperty('--ui-blur', `${Math.round(s.blur ?? 26)}px`);
    root.style.setProperty('--ui-glass', glass.toFixed(2));
    root.style.setProperty('--ui-radius', `${Math.round(s.radius ?? 20)}px`);
    root.style.setProperty('--ui-density', (clamp(s.density ?? 100, 80, 120) / 100).toFixed(2));
    root.style.setProperty('--ui-icon', `${Math.round(s.iconSize ?? 23)}px`);
    root.style.setProperty('--glass-bg', `rgba(${bg[0]},${bg[1]},${bg[2]},${(amoled ? Math.max(alpha, 0.72) : alpha).toFixed(2)})`);
    root.style.setProperty('--glass-border', s.refract ? `rgba(255,255,255,${(0.08 + glass * 0.14).toFixed(2)})` : (dark ? 'rgba(255,255,255,0.07)' : 'rgba(0,0,0,0.07)'));
    root.style.setProperty('--glass-hi', s.refract ? `rgba(255,255,255,${(0.24 + glass * 0.36).toFixed(2)})` : 'transparent');
    root.style.setProperty('--spring', s.spring && !prestazioniForzate() ? 'cubic-bezier(0.22, 1.35, 0.36, 1)' : 'cubic-bezier(0.2, 0.8, 0.2, 1)');
    root.style.setProperty('--font-scale', String((s.fontScale || 100) / 100));

    document.body.dataset.bg = s.background || 'aurora';
    document.body.classList.toggle('has-mini', !!state.focus?.running || !!lofiState.playing);

    requestAnimationFrame(() => window.aggiornaLenteTab?.(state.tab || 0));

    const meta = document.querySelector('meta[name="theme-color"]');
    if (meta) meta.setAttribute('content', dark ? (s.amoled ? '#000000' : '#050507') : '#F4F4F7');

    applicaIconaApp();
  }

  function applicaTema() { applicaAspetto(); }
  function applicaAccento() { applicaAspetto(); }
  function applicaSfondo() { applicaAspetto(); }
  function applicaFont() { applicaAspetto(); }

  /* ---------------- Icona app dinamica ---------------- */

  const ICONE_APP = {
    default: ['#FA2D48', '#7A1030', '#FFFFFF'],
    mono: ['#F5F5F7', '#C9C9CE', '#0A0A0C'],
    sunset: ['#FF9F0A', '#FF375F', '#FFFFFF'],
    mint: ['#34D399', '#0A84FF', '#04231A'],
  };

  function svgIconaApp(variant = 'default', custom = '') {
    if (variant === 'custom' && custom) return custom;
    const [a, b, fg] = ICONE_APP[variant] || ICONE_APP.default;
    const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512">
      <defs>
        <linearGradient id="g" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stop-color="${a}"/><stop offset="1" stop-color="${b}"/>
        </linearGradient>
        <radialGradient id="s" cx="30%" cy="18%" r="70%">
          <stop offset="0" stop-color="rgba(255,255,255,.55)"/><stop offset="1" stop-color="rgba(255,255,255,0)"/>
        </radialGradient>
      </defs>
      <rect width="512" height="512" rx="118" fill="url(#g)"/>
      <rect width="512" height="512" rx="118" fill="url(#s)"/>
      <path d="M150 352c0-96 44-176 106-176s106 80 106 176" fill="none" stroke="${fg}" stroke-width="34" stroke-linecap="round" opacity=".92"/>
      <circle cx="256" cy="176" r="30" fill="${fg}" opacity=".95"/>
      <text x="256" y="392" font-family="-apple-system,Segoe UI,Roboto,sans-serif" font-size="86" font-weight="800" fill="${fg}" text-anchor="middle">g</text>
    </svg>`;
    return 'data:image/svg+xml;charset=utf-8,' + encodeURIComponent(svg);
  }

  function applicaIconaApp() {
    const href = svgIconaApp(state.settings.iconVariant || 'default', state.settings.iconCustom || '');
    document.querySelectorAll('link[rel="icon"], link[rel="apple-touch-icon"]').forEach((l) => l.setAttribute('href', href));
  }


  function haptic() {
    if (state.settings.aptica && navigator.vibrate) navigator.vibrate(8);
  }

  function toast(msg) {
    const el = document.getElementById('toast');
    if (!el) return;
    el.textContent = msg;
    el.classList.add('show');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.classList.remove('show'), 2400);
  }

  function confetti() {
    if (!state.settings.animazioni) return;
    const box = document.createElement('div');
    box.className = 'confetti';
    const colori = ['#FA2D48', '#FFD60A', '#34D399', '#0A84FF', '#BF5AF2', '#FF9F0A'];
    for (let i = 0; i < 80; i++) {
      const p = document.createElement('i');
      p.style.left = `${Math.random() * 100}vw`;
      p.style.background = colori[Math.floor(Math.random() * colori.length)];
      p.style.setProperty('--dx', `${Math.random() * 180 - 90}px`);
      p.style.animationDuration = `${1.4 + Math.random() * 1.5}s`;
      p.style.animationDelay = `${Math.random() * 0.25}s`;
      p.style.width = `${5 + Math.random() * 6}px`;
      p.style.height = `${8 + Math.random() * 9}px`;
      box.appendChild(p);
    }
    document.body.appendChild(box);
    setTimeout(() => box.remove(), 3400);
  }

  function refreshUI() {
    renderScreens();
    aggiornaBadgeBuste();
    if (state.overlay) renderOverlay();
  }

  /* ---------------- Tab bar ---------------- */

  function inizializzaTabbar() {
    const shell = document.getElementById('bar-shell');
    const tabs = document.getElementById('tabs');
    const lens = document.getElementById('glass-lens');
    if (!shell || !tabs || !lens) return;

    let centri = [];
    let drag = null;
    let hotIdx = -1;

    const misura = () => {
      centri = [...tabs.children].map((t) => t.offsetLeft + t.offsetWidth / 2);
    };

    const posiziona = (i, animato = true) => {
      if (!centri.length) misura();
      const x = centri[Math.max(0, Math.min(centri.length - 1, i))] || 0;
      if (!animato) lens.style.setProperty('--lx', `${x}px`);
      else lens.style.setProperty('--lx', `${x}px`);
    };

    window.aggiornaLenteTab = (i) => posiziona(i);
    window.misuraTabbar = () => { misura(); posiziona(state.tab || 0); };

    const evidenzia = (idx) => {
      if (idx === hotIdx) return;
      hotIdx = idx;
      [...tabs.children].forEach((t, k) => t.classList.toggle('hot', k === idx));
    };

    const indicePiuVicino = (x) => {
      let best = 0;
      let dist = Infinity;
      centri.forEach((c, i) => {
        const d = Math.abs(c - x);
        if (d < dist) { dist = d; best = i; }
      });
      return best;
    };

    shell.addEventListener('pointerdown', (e) => {
      if (e.button !== undefined && e.button !== 0) return;
      if (!centri.length) misura();
      const startLx = centri[state.tab || 0] || 0;
      drag = { id: e.pointerId, x0: e.clientX, lx: startLx, mosso: false, idx: state.tab || 0 };
    });

    shell.addEventListener('pointermove', (e) => {
      if (!drag || e.pointerId !== drag.id) return;
      const dx = e.clientX - drag.x0;
      if (!drag.mosso && Math.abs(dx) < 6) return;
      if (!drag.mosso) {
        drag.mosso = true;
        shell.classList.add('dragging');
        try { shell.setPointerCapture(drag.id); } catch {}
      }
      const min = centri[0] || 0;
      const max = centri[centri.length - 1] || 0;
      const x = Math.max(min, Math.min(max, drag.lx + dx));
      lens.style.setProperty('--lx', `${x.toFixed(1)}px`);
      const idx = indicePiuVicino(x);
      if (idx !== drag.idx) {
        drag.idx = idx;
        evidenzia(idx);
        haptic();
      }
    });

    const fine = (e) => {
      if (!drag || (e && e.pointerId !== drag.id)) return;
      const d = drag;
      drag = null;
      if (!d.mosso) return;
      dragMoved = true;
      setTimeout(() => { dragMoved = false; }, 280);
      shell.classList.remove('dragging');
      shell.classList.add('snapping');
      posiziona(d.idx);
      evidenzia(-1);
      hotIdx = -1;
      setTimeout(() => shell.classList.remove('snapping'), 460);
      if (d.idx !== state.tab) {
        mostraTab(d.idx);
        haptic();
      }
    };
    shell.addEventListener('pointerup', fine);
    shell.addEventListener('pointercancel', fine);

    tabs.addEventListener('click', (e) => {
      const btn = e.target.closest('.tab');
      if (!btn) return;
      if (dragMoved) {
        dragMoved = false;
        e.preventDefault();
        e.stopPropagation();
        return;
      }
      const i = Number(btn.dataset.tab);
      if (i === state.tab) { haptic(); return; }
      haptic();
      mostraTab(i);
    }, true);

    window.addEventListener('resize', () => {
      misura();
      posiziona(state.tab || 0);
    }, { passive: true });

    document.fonts?.ready?.then(() => { misura(); posiziona(state.tab || 0); }).catch(() => {});

    misura();
    posiziona(state.tab || 0);
    setTimeout(() => { misura(); posiziona(state.tab || 0); }, 400);
  }

  /* ---------------- Ripple Material ---------------- */

  function inizializzaRipple() {
    document.addEventListener('pointerdown', (e) => {
      if (!state.settings.ripple) return;
      const el = e.target.closest('button, .row-btn, .shortcut, .lofi-card, .book-card');
      if (!el || el.disabled) return;
      const rect = el.getBoundingClientRect();
      const d = Math.max(rect.width, rect.height);
      const span = document.createElement('span');
      span.className = 'rip';
      span.style.width = span.style.height = `${d}px`;
      span.style.left = `${e.clientX - rect.left}px`;
      span.style.top = `${e.clientY - rect.top}px`;
      const pos = getComputedStyle(el).position;
      if (pos === 'static') el.style.position = 'relative';
      el.style.overflow = 'hidden';
      el.appendChild(span);
      setTimeout(() => span.remove(), 600);
    }, { passive: true });
  }

  /* ---------------- Azioni ---------------- */

  function installaFileInput() {
    let inp = document.getElementById('file-import');
    if (!inp) {
      inp = document.createElement('input');
      inp.type = 'file';
      inp.accept = '.json,application/json';
      inp.id = 'file-import';
      inp.style.display = 'none';
      inp.addEventListener('change', () => {
        if (inp.files && inp.files[0]) importaFile(inp.files[0]);
        inp.value = '';
      });
      document.body.appendChild(inp);
    }
    inp.click();
  }

  function installaIconaCustom() {
    const inp = document.createElement('input');
    inp.type = 'file';
    inp.accept = 'image/png,image/webp,image/svg+xml,image/jpeg';
    inp.addEventListener('change', () => {
      const file = inp.files && inp.files[0];
      if (!file) return;
      if (file.size > 2.5 * 1024 * 1024) { toast('Immagine troppo grande (max 2,5 MB)'); return; }
      const reader = new FileReader();
      reader.onload = () => {
        state.settings.iconCustom = String(reader.result || '');
        state.settings.iconVariant = 'custom';
        saveState();
        applicaAspetto();
        renderOverlay();
        toast('Icona aggiornata · rimuovi e riaggiungi dalla Home');
      };
      reader.readAsDataURL(file);
    });
    inp.click();
  }

  function installaNotaInput() {
    const inp = document.createElement('input');
    inp.type = 'file';
    inp.accept = 'text/plain,.txt,.md,.markdown,text/markdown';
    inp.addEventListener('change', () => {
      const file = inp.files && inp.files[0];
      if (file) importaAppunto(file);
    });
    inp.click();
  }

  function calcKey(k) {
    const c = state.calc || (state.calc = { expr: '', res: '0' });
    const formatta = (n) => String(Math.round(n * 1e6) / 1e6).replace('.', ',');
    const mappa = { '÷': '/', '×': '*', '−': '-', '√': 'sqrt(', 'sin': 'sin(', 'cos': 'cos(', 'tan': 'tan(', 'ln': 'ln(', 'abs': 'abs(' };
    if (k === 'C') {
      c.expr = '';
      c.res = '0';
    } else if (k === '⌫') {
      c.expr = c.expr.slice(0, -1);
      try { c.res = formatta(evalExpr(c.expr)); } catch { c.res = c.expr ? c.res : '0'; }
    } else if (k === '=' || k === '') {
      try { c.res = formatta(evalExpr(c.expr)); } catch { c.res = 'Errore'; }
    } else {
      c.expr += mappa[k] ?? k;
      try { c.res = formatta(evalExpr(c.expr)); } catch {}
    }
    renderOverlay();
  }

  /* ---------------- Login / Sync Argo ---------------- */

  function applicaDatiImportati(obj, { keepProgress = false } = {}) {
    const prevKey = `${DATA.scuola || ''}:${DATA.utente || ''}`;
    const nextKey = `${obj.scuola || ''}:${obj.utente || ''}`;
    const stessoAccount = esisteImport() && prevKey === nextKey && nextKey !== ':';
    DATA = normalizzaImport(obj);
    state.settings.profilo = 0;
    saveImported();
    if (!keepProgress && !stessoAccount) {
      state.progress.aperte = {};
      state.progress.focusMinuti = 0;
      state.progress.focusStreak = 0;
      state.progress.bustaGiorno = '';
      state.progress.streakBuste = 0;
    }
    saveState();
  }

  async function chiamaWorker(path, payload) {
    const base = getArgoApiUrl();
    if (!base) {
      throw new Error('Configura prima l’URL del server ponte (Cloudflare Worker).');
    }
    const resp = await fetch(`${base}${path}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    });
    let json = null;
    try { json = await resp.json(); } catch {}
    if (!resp.ok || !json?.ok) {
      const err = new Error(json?.error || `Errore del server (HTTP ${resp.status})`);
      err.status = resp.status;
      throw err;
    }
    return json;
  }

  async function eseguiLoginArgo() {
    if (state.loginLoading) return;
    const scuola = (document.getElementById('argo-scuola')?.value || state.loginDraft?.scuola || '').trim().toUpperCase();
    const utente = (document.getElementById('argo-utente')?.value || state.loginDraft?.utente || '').trim();
    const password = document.getElementById('argo-password')?.value ?? state.loginDraft?.password ?? '';
    const remember = document.getElementById('argo-remember')?.checked ?? (state.loginDraft?.remember !== false);

    state.loginDraft = { scuola, utente, password, remember };

    if (!getArgoApiUrl()) {
      state.loginError = 'Inserisci prima l’URL del server ponte qui sopra.';
      renderOverlay();
      return;
    }
    if (!scuola || !utente || !password) {
      state.loginError = 'Compila codice scuola, utente e password.';
      renderOverlay();
      return;
    }

    state.loginLoading = true;
    state.loginError = '';
    renderOverlay();

    try {
      const res = await chiamaWorker('/login', { codiceScuola: scuola, username: utente, password });
      applicaDatiImportati(res.data, { keepProgress: false });
      if (remember && res.refreshToken) {
        saveArgoSession({
          refreshToken: res.refreshToken,
          expiresAt: res.expiresAt,
          scuola,
          utente,
        });
      } else {
        clearArgoSession();
      }
      state.loginDraft = null;
      state.loginError = '';
      state.loginShowPw = false;
      closeOverlay();
      refreshUI();
      toast(`Accesso riuscito · ${DATA.voti.length} voti caricati`);
    } catch (err) {
      state.loginError = err?.message || 'Accesso fallito. Controlla i dati e riprova.';
    } finally {
      state.loginLoading = false;
      if (state.overlay === 'collega') renderOverlay();
    }
  }

  async function sincronizzaArgo({ fromButton = false } = {}) {
    if (state.loginLoading) return;
    const sess = loadArgoSession();
    const apiUrl = getArgoApiUrl();
    if (!sess?.refreshToken || !apiUrl) {
      if (fromButton) {
        openOverlay('collega');
        return;
      }
      toast('Dati aggiornati');
      refreshUI();
      return;
    }

    state.loginLoading = true;
    state.loginError = '';
    if (state.overlay === 'collega') renderOverlay();
    else toast('Sincronizzo con Argo…');

    try {
      const res = await chiamaWorker('/refresh', {
        refreshToken: sess.refreshToken,
        codiceScuola: sess.scuola || DATA.scuola || '',
        username: sess.utente || DATA.utente || '',
      });
      applicaDatiImportati(res.data, { keepProgress: true });
      saveArgoSession({
        ...sess,
        refreshToken: res.refreshToken || sess.refreshToken,
        expiresAt: res.expiresAt || sess.expiresAt,
      });
      if (state.overlay === 'collega') closeOverlay();
      refreshUI();
      toast(`Dati aggiornati · ${DATA.voti.length} voti`);
    } catch (err) {
      if (err?.status === 401) {
        clearArgoSession();
        state.loginError = 'Sessione scaduta: reinserisci la password.';
        if (state.overlay !== 'collega') openOverlay('collega');
        else renderOverlay();
      } else {
        const msg = err?.message || 'Impossibile aggiornare da Argo.';
        if (state.overlay === 'collega') {
          state.loginError = msg;
          renderOverlay();
        } else {
          toast(msg);
        }
      }
    } finally {
      state.loginLoading = false;
      if (state.overlay === 'collega') renderOverlay();
    }
  }

  async function salvaVerificaApiUrl() {
    const inp = document.getElementById('argo-api-url');
    const raw = (inp?.value || '').trim().replace(/\/+$/, '');
    if (!raw) {
      state.loginError = 'Incolla l’URL del Worker (es. https://glassup-auth.tuonome.workers.dev).';
      renderOverlay();
      return;
    }
    if (!/^https?:\/\//i.test(raw)) {
      state.loginError = 'L’URL deve iniziare con https://';
      renderOverlay();
      return;
    }
    state.loginLoading = true;
    state.loginError = '';
    renderOverlay();
    try {
      const resp = await fetch(`${raw}/health`);
      const json = await resp.json();
      if (!resp.ok || !json?.ok) throw new Error('Risposta non valida dal server');
      setArgoApiUrl(raw);
      toast('Server ponte collegato');
    } catch {
      setArgoApiUrl(raw);
      state.loginError = 'URL salvato, ma /health non risponde ancora. Verifica che il Worker sia deployato.';
    } finally {
      state.loginLoading = false;
      renderOverlay();
    }
  }

  function gestisciAzione(act, el) {
    switch (act) {
      case 'refresh':
        sincronizzaArgo({ fromButton: false });
        break;
      case 'settings': openOverlay('settings'); break;
      case 'close-overlay': closeOverlay(); break;
      case 'go-voti': mostraTab(1); break;
      case 'go-buste': mostraTab(2); break;
      case 'go-tutto': mostraTab(3); break;
      case 'reveal': apriCarta(el.dataset.key); break;
      case 'pack-all': apriTutte(); break;
      case 'open-pack': apriPacchetto(Number(el.dataset.i || 0)); break;
      case 'open-next-pack': apriPacchetto(0); break;
      case 'daily-pack': apriBustaGiornaliera(); break;
      case 'album-filter':
        state.filtroAlbum = el.dataset.v;
        saveState();
        renderBuste();
        break;
      case 'subject': openOverlay('subject', el.dataset.pk); break;
      case 'period':
        state.periodo = el.dataset.period;
        renderVoti();
        break;
      case 'periodo':
        state.periodo = el.dataset.period;
        renderVoti();
        break;
      case 'toggle-fake':
        state.settings.mediaFinta = !state.settings.mediaFinta;
        saveState(); refreshUI();
        break;
      case 'toggle-hide-grades':
        state.settings.nascondiVoti = !state.settings.nascondiVoti;
        saveState(); refreshUI();
        break;
      case 'toggle-hide-avg':
        state.settings.nascondiMedia = !state.settings.nascondiMedia;
        saveState(); refreshUI();
        break;
      case 'method':
        state.settings.mediaDelleMedie = el.dataset.v === '1';
        saveState(); refreshUI();
        toast(state.settings.mediaDelleMedie ? 'Media DiDiUP' : 'Media di tutti i voti');
        break;
      case 'theme':
        state.settings.theme = el.dataset.v;
        saveState(); applicaTema(); renderOverlay();
        break;
      case 'accent':
        state.settings.accent = el.dataset.color;
        saveState(); applicaAccento(); renderOverlay();
        break;
      case 'background':
        state.settings.background = el.dataset.v;
        saveState(); applicaSfondo(); renderOverlay();
        break;
      case 'toggle-anim':
        state.settings.animazioni = !state.settings.animazioni;
        saveState(); applicaAspetto(); renderOverlay();
        break;
      case 'toggle-spring':
        state.settings.spring = !state.settings.spring;
        saveState(); applicaAspetto(); renderOverlay();
        break;
      case 'toggle-aptica':
        state.settings.aptica = !state.settings.aptica;
        saveState(); haptic(); renderOverlay();
        break;
      case 'toggle-notifiche':
        state.settings.notifiche = !state.settings.notifiche;
        saveState(); renderOverlay();
        if (state.settings.notifiche) testNotifica(true);
        break;
      case 'profilo': {
        const i = Number(el.dataset.i);
        state.settings.profilo = i;
        state.settings.nome = '';
        if (Array.isArray(DATA.profiliData) && DATA.profiliData[i]) {
          const allProfili = DATA.profili;
          const allData = DATA.profiliData;
          DATA = { ...DATA, ...allData[i], profili: allProfili, profiliData: allData };
          saveImported();
        } else {
          DATA.nome = (DATA.profili || [])[i] || DATA.nome;
        }
        saveState(); refreshUI();
        toast('Profilo: ' + DATA.nome);
        break;
      }
      case 'import': installaFileInput(); break;
      case 'collega':
        state.loginError = '';
        openOverlay('collega');
        break;
      case 'collega-tab':
        state.collegaTab = el.dataset.v;
        state.loginError = '';
        renderOverlay();
        break;
      case 'toggle-pw': {
        const d = state.loginDraft || (state.loginDraft = { scuola: '', utente: '', password: '', remember: true });
        d.scuola = (document.getElementById('argo-scuola')?.value ?? d.scuola).toUpperCase();
        d.utente = document.getElementById('argo-utente')?.value ?? d.utente;
        d.password = document.getElementById('argo-password')?.value ?? d.password;
        d.remember = document.getElementById('argo-remember')?.checked ?? d.remember;
        state.loginShowPw = !state.loginShowPw;
        renderOverlay();
        break;
      }
      case 'argo-login':
        eseguiLoginArgo();
        break;
      case 'argo-sync':
        sincronizzaArgo({ fromButton: true });
        break;
      case 'argo-logout':
        clearArgoSession();
        state.loginError = '';
        toast('Sessione disconnessa');
        renderOverlay();
        refreshUI();
        break;
      case 'save-api-url':
        salvaVerificaApiUrl();
        break;
      case 'clear-api-url':
        setArgoApiUrl('');
        state.loginError = '';
        toast('URL server rimosso');
        renderOverlay();
        break;
      case 'copy-bookmarklet': {
        const code = codiceBookmarklet();
        if (navigator.clipboard?.writeText) {
          navigator.clipboard.writeText(code).then(
            () => toast('Codice copiato · crea il segnalibro'),
            () => { const t = document.getElementById('bookmarklet-code'); t?.select(); toast('Copia il testo selezionato'); },
          );
        } else {
          const t = document.getElementById('bookmarklet-code');
          t?.select();
          toast('Copia il testo selezionato');
        }
        break;
      }
      case 'import-paste': importaIncollato(); break;
      case 'export': esportaDati(); break;
      case 'reset-data':
        if (confirm('Azzerare dati importati e progressi? L’app torna ai dati demo.')) {
          try {
            localStorage.removeItem(LS_KEY);
            localStorage.removeItem('glassup-web-data');
            clearArgoSession();
          } catch {}
          location.reload();
        }
        break;
      case 'test-notifica': testNotifica(false); break;
      case 'install-app':
        if (window._installPrompt) {
          window._installPrompt.prompt();
          window._installPrompt.userChoice.then(() => { window._installPrompt = null; });
        } else {
          toast('Già installata o non disponibile su questo browser');
        }
        break;
      case 'tools': openOverlay('tools'); break;
      case 'tools-tab':
        state.toolsTab = el.dataset.v;
        renderOverlay();
        break;
      case 'calc-key': calcKey(el.dataset.k); break;
      case 'suff-materia':
        state.suffMateria = el.dataset.pk;
        renderOverlay();
        break;
      case 'homework-tab':
        state.homeworkTab = el.dataset.v;
        renderOverlay();
        break;
      case 'homework': openOverlay('homework'); break;
      case 'attendance': openOverlay('attendance'); break;
      case 'calendario': openOverlay('calendario'); break;
      case 'cal-prev': calSpostaMese(-1); break;
      case 'cal-next': calSpostaMese(1); break;
      case 'cal-oggi':
        state.calGiorno = oggiISO();
        state.calMese = state.calGiorno.slice(0, 7);
        renderOverlay();
        break;
      case 'cal-giorno':
        state.calGiorno = el.dataset.d;
        state.calMese = state.calGiorno.slice(0, 7);
        renderOverlay();
        break;
      case 'cal-add':
        state.datiTab = 'eventi';
        state.datiEventoData = state.calGiorno || oggiISO();
        state.datiRitorno = 'calendario';
        openOverlay('dati');
        break;
      case 'dati':
        state.datiTab = el.dataset.v || state.datiTab || 'profilo';
        openOverlay('dati');
        break;
      case 'dati-tab':
        state.datiTab = el.dataset.v;
        renderOverlay();
        break;
      case 'dati-add-presenza': aggiungiPresenzaManuale(); break;
      case 'dati-add-voto': aggiungiVotoManuale(); break;
      case 'dati-add-compito': aggiungiCompitoManuale(); break;
      case 'dati-add-evento': aggiungiEventoManuale(); break;
      case 'dato-giust': toggleGiustificataDato(el.dataset.id); break;
      case 'dato-del': {
        const nomi = { voti: 'questo voto', presenze: 'questa presenza', compiti: 'questo compito', eventi: 'questo evento' };
        if (!confirm(`Eliminare ${nomi[el.dataset.lista] || 'questa voce'}?`)) break;
        if (eliminaDatoManuale(el.dataset.lista, el.dataset.id)) {
          renderOverlay();
          renderScreens(true);
          aggiornaBadgeBuste();
          toast('Voce eliminata');
        }
        break;
      }
      case 'dati-media':
        state.settings.mediaDelleMedie = el.dataset.v === '1';
        saveState();
        renderOverlay();
        refreshUI();
        toast(state.settings.mediaDelleMedie ? 'Media ufficiale DiDiUP' : 'Media calcolata dai tuoi voti');
        break;
      case 'events': openOverlay('events'); break;
      case 'board': openOverlay('board'); break;
      case 'focus': openOverlay('focus'); break;
      case 'focus-durata':
        state.focus = { durata: Number(el.dataset.v), rimanente: Number(el.dataset.v) * 60, running: false, fatto: false };
        state._focusPremiato = false;
        renderOverlay();
        aggiornaMiniPlayer();
        if (state.tab === 4) renderStudio();
        break;
      case 'focus-toggle': {
        const f = state.focus || (state.focus = { durata: 25, rimanente: 25 * 60, running: false, fatto: false });
        if (!f.running) {
          if (f.fatto) { f.fatto = false; state._focusPremiato = false; f.rimanente = f.durata * 60; }
          f.running = true;
          avviaFocusTimer();
        } else {
          f.running = false;
        }
        renderOverlay();
        aggiornaMiniPlayer();
        if (state.tab === 4) renderStudio();
        break;
      }
      case 'focus-reset':
        state.focus = { durata: state.focus?.durata || 25, rimanente: (state.focus?.durata || 25) * 60, running: false, fatto: false };
        state._focusPremiato = false;
        fermaFocusSeNecessario();
        renderOverlay();
        aggiornaMiniPlayer();
        if (state.tab === 4) renderStudio();
        break;
      case 'pres-filtro':
        state.presFiltro = el.dataset.v;
        renderOverlay();
        break;
      case 'bacheca-letta':
        state.letti = state.letti || {};
        state.letti[el.dataset.id] = true;
        saveState();
        renderOverlay();
        break;
      case 'filtro-tutto':
        state.filtroTutto = el.dataset.tipo;
        renderTutto();
        mostraTab(3);
        break;
      case 'clear-search':
        state.query = '';
        renderCerca();
        setTimeout(() => document.getElementById('search-input')?.focus(), 60);
        break;
      case 'reveal-flip': rivelaCarta(); break;
      case 'reveal-tear': {
        const booster = document.querySelector('.rev-booster');
        if (booster) {
          booster.classList.add('scartando');
          haptic();
          setTimeout(() => {
            state.revealStage = 'cards';
            state.revealFlipped = false;
            state.revealIndex = 0;
            renderReveal();
          }, 460);
        } else {
          state.revealStage = 'cards';
          state.revealFlipped = false;
          renderReveal();
        }
        break;
      }
      case 'reveal-next': prossimaCarta(); break;
      case 'reveal-skip': apriTutteRimanenti(); break;
      case 'reveal-summary': mostraRiepilogo(); break;
      case 'reveal-close': chiudiReveal(); break;
      /* ---- Design system ---- */
      case 'preset':
        applicaPresetValori(el.dataset.v);
        applicaAspetto();
        renderOverlay();
        toast(`${PRESET[el.dataset.v]?.nome || 'Stile'} attivato`);
        break;
      case 'toggle-refract':
        state.settings.refract = !state.settings.refract;
        saveState(); applicaAspetto(); renderOverlay();
        break;
      case 'toggle-amoled':
        state.settings.amoled = !state.settings.amoled;
        saveState(); applicaAspetto(); renderOverlay();
        break;
      case 'toggle-ripple':
        state.settings.ripple = !state.settings.ripple;
        saveState(); renderOverlay();
        break;
      case 'performance':
        state.settings.performance = el.dataset.v;
        saveState(); applicaAspetto(); renderOverlay();
        toast(el.dataset.v === 'auto' ? 'Prestazioni automatiche' : el.dataset.v === 'on' ? 'Modalità prestazioni' : 'Qualità massima');
        break;
      case 'icon-variant':
        state.settings.iconVariant = el.dataset.v;
        saveState(); applicaAspetto(); renderOverlay();
        break;
      case 'icon-upload':
        installaIconaCustom();
        break;
      case 'reset-aspetto':
        applicaPresetValori(state.settings.preset || 'apple');
        state.settings.background = 'aurora';
        state.settings.fontScale = 100;
        state.settings.amoled = false;
        state.settings.performance = 'auto';
        state.settings.iconVariant = 'default';
        state.settings.iconCustom = '';
        saveState(); applicaAspetto(); renderOverlay();
        toast('Aspetto ripristinato');
        break;
      /* ---- Studio ---- */
      case 'go-studio': mostraTab(4); break;
      case 'studio-tab':
        state.studioTab = el.dataset.v || 'focus';
        renderStudio();
        break;
      case 'wrapped': openOverlay('wrapped'); break;
      case 'wrapped-save': salvaWrapped(); break;
      case 'labels':
        state.settings.labels = el.dataset.v;
        saveState(); applicaAspetto(); renderOverlay();
        break;
      case 'lofi-play':
        toggleLofi(el.dataset.v);
        break;
      case 'lofi-toggle':
        toggleLofi();
        break;
      case 'planner-add': aggiungiPlanner(); break;
      case 'planner-toggle': togglePlanner(el.dataset.id); break;
      case 'planner-del': rimuoviPlanner(el.dataset.id); break;
      case 'nota-new': apriNota(null); break;
      case 'nota-open': apriNota(el.dataset.id); break;
      case 'nota-save': salvaNota(); break;
      case 'nota-del': rimuoviNota(el.dataset.id); break;
      case 'nota-import': installaNotaInput(); break;
      case 'goal-add': aggiungiObiettivoStudio(); break;
      case 'goal-avanza': avanzaObiettivo(el.dataset.id); break;
      case 'goal-del': rimuoviObiettivo(el.dataset.id); break;
      case 'lavagna-colore': cambiaStrumentoLavagna(el.dataset.c); break;
      case 'lavagna-pulisci': pulisciLavagna(); break;
      case 'lavagna-export': esportaLavagna(); break;
      case 'ai-save':
        setAiKey(($('#ai-key')?.value || '').trim());
        toast('Chiave salvata sul dispositivo');
        break;
      case 'ai-ask': chiediAi(); break;
      case 'reward': {
        const res = riscattaRicompensa(el.dataset.id);
        toast(res.msg);
        if (res.ok) { applicaAspetto(); renderStudio(); }
        break;
      }
      default:
        break;
    }
  }

  async function testNotifica(silenzioso) {
    if (!('Notification' in window)) {
      if (!silenzioso) toast('Questo browser non supporta le notifiche');
      return;
    }
    try {
      let perm = Notification.permission;
      if (perm === 'default') perm = await Notification.requestPermission();
      if (perm !== 'granted') {
        if (!silenzioso) toast('Permesso notifiche negato');
        return;
      }
      const oggi = new Date().toISOString().slice(0, 10);
      const domani = new Date(Date.now() + 86400000).toISOString().slice(0, 10);
      const impegni = (DATA.eventi || []).filter((e) => e.data === domani || (e.data === oggi && !silenzioso));
      new Notification('glassUP', {
        body: impegni.length ? `Domani: ${impegni[0].titolo}` : 'Nessun impegno domani. Respira.',
        icon: 'icons/icon-192.png',
      });
      if (!silenzioso) toast('Notifica inviata');
    } catch {
      if (!silenzioso) toast('Notifiche non disponibili');
    }
  }

  /* ---------------- Eventi ---------------- */

  function collegaEventi() {
    document.addEventListener('click', (e) => {
      const tabBtn = e.target.closest('#tabs .tab');
      if (tabBtn) return; // gestito in inizializzaTabbar
      const el = e.target.closest('[data-act]');
      if (!el) return;
      if (el.disabled) return;
      gestisciAzione(el.dataset.act, el);
    });

    document.addEventListener('input', (e) => {
      const inp = e.target;
      if (!(inp instanceof HTMLElement)) return;
      const field = inp.dataset.input;
      if (inp.id === 'search-input') {
        state.query = inp.value;
        const body = document.getElementById('search-body');
        if (body) body.innerHTML = searchBodyHtml(state.query);
        return;
      }
      if (inp.dataset.loginField) {
        const k = inp.dataset.loginField;
        const d = state.loginDraft || (state.loginDraft = { scuola: '', utente: '', password: '', remember: true });
        if (k === 'remember') d.remember = !!inp.checked;
        else if (k === 'scuola') d.scuola = inp.value.toUpperCase();
        else d[k] = inp.value;
        return;
      }
      if (field === 'nome') {
        state.settings.nome = inp.value;
        saveState();
      } else if (['dati-nome', 'dati-scuola', 'dati-classe'].includes(field)) {
        const chiave = field === 'dati-nome' ? 'nome' : field === 'dati-scuola' ? 'scuola' : 'classe';
        DATA[chiave] = inp.value;
        salvaDatiManualiDebounced();
        const titolo = document.querySelector('#overlay .list-card .row .title');
        if (chiave === 'nome' && titolo) titolo.textContent = inp.value.trim() || 'Il tuo nome';
      } else if (field === 'font') {
        state.settings.fontScale = Number(inp.value);
        applicaFont();
        const l = document.getElementById('font-label');
        if (l) l.textContent = inp.value + '%';
        saveState();
      } else if (field === 'finta') {
        state.settings.finta = Number(inp.value);
        const l = document.getElementById('finta-label');
        if (l) l.textContent = Number(inp.value).toFixed(2).replace('.', ',');
        saveState();
        if (state.overlay === 'settings') {
          renderScopri();
          renderVoti();
        }
      } else if (field === 'suff-target') {
        state.suffTarget = Number(inp.value);
        renderOverlay();
      } else if (field === 'accent-custom') {
        state.settings.accent = inp.value;
        applicaAccento();
        saveState();
      } else if (['glass', 'blur', 'opacity', 'radius', 'density', 'icon-size'].includes(field)) {
        const chiave = field === 'icon-size' ? 'iconSize' : field;
        state.settings[chiave] = Number(inp.value);
        applicaAspetto();
        const l = document.getElementById(`${field}-label`);
        if (l) l.textContent = field === 'icon-size' ? `${inp.value}px` : field === 'blur' ? `${inp.value}px` : `${inp.value}%`;
        saveStateDebounced();
      } else if (field === 'lofi-vol') {
        impostaVolumeLofi(inp.value);
        const l = document.getElementById('lofi-vol-label');
        if (l) l.textContent = `${inp.value}%`;
      } else if (field === 'lavagna-spessore') {
        cambiaStrumentoLavagna(null, inp.value);
      }
    });

    document.addEventListener('change', (e) => {
      const inp = e.target;
      if (!(inp instanceof HTMLElement)) return;
      if (inp.dataset.loginField === 'remember') {
        const d = state.loginDraft || (state.loginDraft = { scuola: '', utente: '', password: '', remember: true });
        d.remember = !!inp.checked;
      }
      if (inp.dataset.input === 'ora') {
        state.settings.oraNotifica = Number(inp.value);
        saveState();
        toast(`Promemoria alle ${inp.value}:00`);
      }
      if (inp.dataset.input === 'suff-target') {
        state.suffTarget = Number(inp.value);
        renderOverlay();
      }
    });

    document.addEventListener('keydown', (e) => {
      if (e.key === 'Escape') {
        const rev = document.getElementById('reveal');
        if (rev?.classList.contains('open')) { chiudiReveal(); return; }
        if (state.overlay) closeOverlay();
      }
      if (e.key === 'Enter' && e.target?.id === 'search-input') e.target.blur();
      if (e.key === 'Enter' && e.target?.dataset?.loginField) {
        e.preventDefault();
        eseguiLoginArgo();
      }
    });

    const reveal = document.getElementById('reveal');
    reveal?.addEventListener('click', (e) => {
      if (e.target === reveal) chiudiReveal();
    });

    window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', () => {
      if (state.settings.theme === 'system') applicaTema();
    });

    window.addEventListener('beforeinstallprompt', (e) => {
      e.preventDefault();
      window._installPrompt = e;
      if (state.overlay === 'settings') renderOverlay();
    });

    window.addEventListener('hashchange', () => {
      const h = location.hash.slice(1);
      if (TAB_HASH[h] != null) mostraTab(TAB_HASH[h]);
    });

    document.addEventListener('visibilitychange', () => {
      if (document.visibilityState === 'visible' && state.focus?.running && !focusTimer) avviaFocusTimer();
    });
  }

  /* ---------------- Avvio ---------------- */

  async function avviaBatteriaAuto() {
    try {
      if (!navigator.getBattery) return;
      const b = await navigator.getBattery();
      const aggiorna = () => {
        const prima = batteriaAuto;
        batteriaAuto = b.level <= 0.2 && !b.charging;
        if (prima !== batteriaAuto) { applicaAspetto(); if (state.overlay === 'settings') renderOverlay(); }
      };
      aggiorna();
      b.addEventListener('levelchange', aggiorna);
      b.addEventListener('chargingchange', aggiorna);
    } catch {}
  }

  function init() {
    applicaAspetto();
    inizializzaTabbar();
    collegaEventi();
    inizializzaRipple();
    aggiornaMiniPlayer();
    aggiornaBadgeBuste();
    avviaBatteriaAuto();

    const h = location.hash.slice(1);
    mostraTab(TAB_HASH[h] ?? 0);

    if ('serviceWorker' in navigator && location.protocol.startsWith('http')) {
      navigator.serviceWorker.register('sw.js').catch(() => {});
    }
  }

  /* Utility condivise con overlays.js e study.js */
  window.toast = toast;
  window.haptic = haptic;
  window.confetti = confetti;
  window.aggiornaMiniPlayer = aggiornaMiniPlayer;
  window.aggiornaAspetto = applicaAspetto;
  window.applicaAspetto = applicaAspetto;
  window.svgIconaApp = svgIconaApp;
  window.prestazioniForzate = prestazioniForzate;

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
  else init();
})();
