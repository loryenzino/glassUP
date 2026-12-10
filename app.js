/* glassUP Web — bootstrap, navigazione, eventi e interazioni. */

(function () {
  const TAB_HASH = { scopri: 0, voti: 1, buste: 2, tutto: 3, cerca: 4 };
  let toastTimer = null;
  let dragMoved = false;

  /* ---------------- Aspetto ---------------- */

  function isDark() {
    const t = state.settings.theme;
    if (t === 'dark') return true;
    if (t === 'light') return false;
    return window.matchMedia('(prefers-color-scheme: dark)').matches;
  }

  function applicaTema() {
    const dark = isDark();
    document.documentElement.dataset.theme = dark ? 'dark' : 'light';
    const meta = document.querySelector('meta[name="theme-color"]');
    if (meta) meta.setAttribute('content', dark ? '#050507' : '#F4F4F7');
  }

  function hexToRgb(hex) {
    const h = hex.replace('#', '');
    const s = h.length === 3 ? h.split('').map((c) => c + c).join('') : h;
    return {
      r: parseInt(s.slice(0, 2), 16),
      g: parseInt(s.slice(2, 4), 16),
      b: parseInt(s.slice(4, 6), 16),
    };
  }

  function applicaAccento() {
    const hex = state.settings.accent || '#FA2D48';
    const { r, g, b } = hexToRgb(hex);
    const root = document.documentElement.style;
    root.setProperty('--accent', hex);
    root.setProperty('--accent-soft', `rgba(${r},${g},${b},0.16)`);
    const luminanza = (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255;
    root.setProperty('--on-accent', luminanza > 0.65 ? '#0A0A0C' : '#FFFFFF');
  }

  function applicaSfondo() {
    document.body.dataset.bg = state.settings.background || 'aurora';
  }

  function applicaFont() {
    document.documentElement.style.setProperty('--font-scale', String((state.settings.fontScale || 100) / 100));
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
    const bar = document.getElementById('tabbar');
    const tabs = document.getElementById('tabs');
    if (!bar || !tabs) return;

    let drag = null;

    bar.addEventListener('pointerdown', (e) => {
      drag = { x: e.clientX, id: e.pointerId };
    });

    bar.addEventListener('pointermove', (e) => {
      if (!drag || e.pointerId !== drag.id) return;
      const dx = e.clientX - drag.x;
      const soglia = bar.clientWidth / 5 * 0.55;
      if (Math.abs(dx) < soglia) return;
      const dir = dx > 0 ? 1 : -1;
      const nuovo = Math.max(0, Math.min(4, state.tab + dir));
      if (nuovo !== state.tab) {
        dragMoved = true;
        drag.x = e.clientX;
        mostraTab(nuovo);
        haptic();
      }
    });

    const fine = () => { drag = null; };
    bar.addEventListener('pointerup', fine);
    bar.addEventListener('pointercancel', fine);

    tabs.addEventListener('click', (e) => {
      const btn = e.target.closest('.tab');
      if (!btn) return;
      if (dragMoved) {
        dragMoved = false;
        e.preventDefault();
        e.stopPropagation();
        return;
      }
      haptic();
      mostraTab(Number(btn.dataset.tab));
    }, true);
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
        saveState(); renderOverlay();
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
      case 'events': openOverlay('events'); break;
      case 'board': openOverlay('board'); break;
      case 'focus': openOverlay('focus'); break;
      case 'focus-durata':
        state.focus = { durata: Number(el.dataset.v), rimanente: Number(el.dataset.v) * 60, running: false, fatto: false };
        state._focusPremiato = false;
        renderOverlay();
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
        break;
      }
      case 'focus-reset':
        state.focus = { durata: state.focus?.durata || 25, rimanente: (state.focus?.durata || 25) * 60, running: false, fatto: false };
        state._focusPremiato = false;
        fermaFocusSeNecessario();
        renderOverlay();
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

  function init() {
    applicaTema();
    applicaAccento();
    applicaSfondo();
    applicaFont();
    renderScreens();
    aggiornaBadgeBuste();
    inizializzaTabbar();
    collegaEventi();

    const h = location.hash.slice(1);
    mostraTab(TAB_HASH[h] ?? 0);

    if ('serviceWorker' in navigator && location.protocol.startsWith('http')) {
      navigator.serviceWorker.register('sw.js').catch(() => {});
    }
  }

  /* Utility condivise con overlays.js */
  window.toast = toast;
  window.haptic = haptic;
  window.confetti = confetti;

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
  else init();
})();
