/* glassUP Web — Studio locale: focus, lo-fi, planner, appunti, lavagna, libri, AI, premi. */

/* ---------------- Stato Lo-Fi (audio sintetizzato, offline) ---------------- */

const lofiState = {
  playing: false,
  track: 'rain',
  ctx: null,
  master: null,
  nodi: [],
  intervallo: null,
};

const LOFI_TRACCE = {
  rain: { nome: 'Pioggia', emoji: '🌧️', sub: 'Rumore morbido' },
  cafe: { nome: 'Caffè', emoji: '☕', sub: 'Borbottio caldo' },
  space: { nome: 'Spazio', emoji: '🌌', sub: 'Pad profondo' },
  piano: { nome: 'Piano', emoji: '🎹', sub: 'Arpeggi lenti' },
};

function lofiCtx() {
  if (lofiState.ctx) return lofiState.ctx;
  const Ctx = window.AudioContext || window.webkitAudioContext;
  if (!Ctx) return null;
  const ctx = new Ctx();
  const master = ctx.createGain();
  master.gain.value = Math.max(0, Math.min(1, (state.settings.lofiVol ?? 35) / 100)) * 0.55;
  master.connect(ctx.destination);
  lofiState.ctx = ctx;
  lofiState.master = master;
  return ctx;
}

function lofiPulisci() {
  lofiState.nodi.forEach((n) => {
    try { if (n.stop) n.stop(); } catch {}
    try { n.disconnect(); } catch {}
  });
  lofiState.nodi = [];
  if (lofiState.intervallo) { clearInterval(lofiState.intervallo); lofiState.intervallo = null; }
}

function lofiRumore(ctx, { tipo = 'lowpass', freq = 900, q = 0.7, volume = 0.35, marrone = false } = {}) {
  const len = ctx.sampleRate * 4;
  const buffer = ctx.createBuffer(2, len, ctx.sampleRate);
  for (let ch = 0; ch < 2; ch++) {
    const data = buffer.getChannelData(ch);
    let ultimo = 0;
    for (let i = 0; i < len; i++) {
      const bianco = Math.random() * 2 - 1;
      if (marrone) { ultimo = (ultimo + 0.02 * bianco) / 1.02; data[i] = ultimo * 3.5; }
      else data[i] = bianco;
    }
  }
  const src = ctx.createBufferSource();
  src.buffer = buffer;
  src.loop = true;
  const filtro = ctx.createBiquadFilter();
  filtro.type = tipo;
  filtro.frequency.value = freq;
  filtro.Q.value = q;
  const gain = ctx.createGain();
  gain.gain.value = volume;
  src.connect(filtro).connect(gain).connect(lofiState.master);
  src.start();
  lofiState.nodi.push(src, filtro, gain);
}

function lofiPad(ctx, note = [110, 164.81, 220, 277.18]) {
  note.forEach((f, i) => {
    const osc = ctx.createOscillator();
    osc.type = i % 2 ? 'triangle' : 'sine';
    osc.frequency.value = f;
    const gain = ctx.createGain();
    gain.gain.value = 0.045;
    const lfo = ctx.createOscillator();
    lfo.frequency.value = 0.05 + i * 0.013;
    const lfoGain = ctx.createGain();
    lfoGain.gain.value = 0.025;
    lfo.connect(lfoGain).connect(gain.gain);
    const filtro = ctx.createBiquadFilter();
    filtro.type = 'lowpass';
    filtro.frequency.value = 900;
    osc.connect(filtro).connect(gain).connect(lofiState.master);
    osc.start(); lfo.start();
    lofiState.nodi.push(osc, lfo, gain, lfoGain, filtro);
  });
}

function lofiArpeggio(ctx) {
  const scala = [261.63, 293.66, 329.63, 392.0, 440.0, 523.25];
  let i = 0;
  const suona = () => {
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = 'triangle';
    osc.frequency.value = scala[i % scala.length];
    i++;
    const t = ctx.currentTime;
    gain.gain.setValueAtTime(0.0001, t);
    gain.gain.exponentialRampToValueAtTime(0.16, t + 0.02);
    gain.gain.exponentialRampToValueAtTime(0.0001, t + 2.4);
    const delay = ctx.createDelay();
    delay.delayTime.value = 0.42;
    const fb = ctx.createGain();
    fb.gain.value = 0.22;
    osc.connect(gain);
    gain.connect(lofiState.master);
    gain.connect(delay);
    delay.connect(fb).connect(delay);
    delay.connect(lofiState.master);
    osc.start(t);
    osc.stop(t + 2.6);
    lofiState.nodi.push(osc, gain, delay, fb);
  };
  suona();
  lofiState.intervallo = setInterval(suona, 1750);
}

function avviaLofi(traccia = lofiState.track) {
  const ctx = lofiCtx();
  if (!ctx) { toast('Audio non disponibile'); return false; }
  if (ctx.state === 'suspended') ctx.resume();
  lofiPulisci();
  lofiState.track = traccia;
  if (traccia === 'rain') {
    lofiRumore(ctx, { freq: 950, volume: 0.4 });
    lofiRumore(ctx, { tipo: 'bandpass', freq: 3200, q: 0.6, volume: 0.05 });
  } else if (traccia === 'cafe') {
    lofiRumore(ctx, { freq: 480, volume: 0.32, marrone: true });
    lofiRumore(ctx, { tipo: 'bandpass', freq: 1600, q: 0.8, volume: 0.06 });
  } else if (traccia === 'space') {
    lofiPad(ctx);
    lofiRumore(ctx, { freq: 260, volume: 0.14, marrone: true });
  } else {
    lofiPad(ctx, [130.81, 196.0, 261.63]);
    lofiArpeggio(ctx);
  }
  lofiState.playing = true;
  aggiornaMiniPlayer();
  if (state.tab === 4) renderStudio();
  return true;
}

function fermaLofi() {
  lofiPulisci();
  lofiState.playing = false;
  aggiornaMiniPlayer();
  if (state.tab === 4) renderStudio();
}

function toggleLofi(traccia) {
  if (lofiState.playing && (!traccia || traccia === lofiState.track)) fermaLofi();
  else avviaLofi(traccia || lofiState.track);
}

function impostaVolumeLofi(v) {
  state.settings.lofiVol = Number(v);
  if (lofiState.master) lofiState.master.gain.value = Math.max(0, Math.min(1, Number(v) / 100)) * 0.55;
  saveStateDebounced();
}

/* ---------------- Planner ---------------- */

function plannerItems() {
  return (state.study?.planner || []).slice().sort((a, b) => (a.data || '').localeCompare(b.data || ''));
}

function aggiungiPlanner() {
  const data = $('#planner-data')?.value || oggiISO();
  const titolo = ($('#planner-titolo')?.value || '').trim();
  if (!titolo) { toast('Scrivi cosa devi fare'); return; }
  state.study.planner.push({ id: 'p' + Date.now(), data, titolo, fatto: false });
  saveState();
  renderStudio();
  toast('Aggiunto al planner');
}

function togglePlanner(id) {
  const it = (state.study.planner || []).find((p) => p.id === id);
  if (!it) return;
  it.fatto = !it.fatto;
  if (it.fatto) aggiungiPunti(5, 'Impegno completato');
  saveState();
  renderStudio();
}

function rimuoviPlanner(id) {
  state.study.planner = (state.study.planner || []).filter((p) => p.id !== id);
  saveState();
  renderStudio();
}

/* ---------------- Appunti ---------------- */

function apriNota(id) {
  state.notaAperta = id || null;
  openOverlay('nota', id);
}

function salvaNota() {
  const titolo = ($('#nota-titolo')?.value || '').trim() || 'Senza titolo';
  const testo = $('#nota-testo')?.value || '';
  const id = state.notaAperta;
  if (id) {
    const n = (state.study.notes || []).find((x) => x.id === id);
    if (n) { n.titolo = titolo; n.testo = testo; n.data = oggiISO(); }
  } else {
    state.study.notes.unshift({ id: 'n' + Date.now(), titolo, testo, data: oggiISO() });
  }
  saveState();
  closeOverlay();
  renderStudio();
  toast('Appunto salvato');
}

function rimuoviNota(id) {
  state.study.notes = (state.study.notes || []).filter((n) => n.id !== id);
  saveState();
  closeOverlay();
  renderStudio();
}

function importaAppunto(file) {
  const reader = new FileReader();
  reader.onload = () => {
    const testo = String(reader.result || '').slice(0, 200000);
    const titolo = file.name.replace(/\.[^.]+$/, '');
    state.study.notes.unshift({ id: 'n' + Date.now(), titolo, testo, data: oggiISO() });
    saveState();
    renderStudio();
    toast('Appunto importato');
  };
  reader.readAsText(file);
}

/* ---------------- Obiettivi studio ---------------- */

function aggiungiObiettivoStudio() {
  const testo = ($('#goal-testo')?.value || '').trim();
  const scadenza = $('#goal-data')?.value || '';
  const target = Number($('#goal-target')?.value || 1) || 1;
  if (!testo) { toast('Scrivi l’obiettivo'); return; }
  state.study.goals.push({ id: 'g' + Date.now(), testo, scadenza, target, fatto: 0 });
  saveState();
  renderStudio();
  toast('Obiettivo creato');
}

function avanzaObiettivo(id) {
  const g = (state.study.goals || []).find((x) => x.id === id);
  if (!g) return;
  g.fatto = Math.min(g.target, (g.fatto || 0) + 1);
  if (g.fatto >= g.target) aggiungiPunti(15, 'Obiettivo raggiunto');
  saveState();
  renderStudio();
}

function rimuoviObiettivo(id) {
  state.study.goals = (state.study.goals || []).filter((g) => g.id !== id);
  saveState();
  renderStudio();
}

/* ---------------- Lavagna ---------------- */

const lavagna = { ctx: null, canvas: null, disegno: false, ultimo: null, colore: '#FA2D48', spessore: 4, salvato: null };

function inizializzaLavagna() {
  const canvas = document.getElementById('whiteboard');
  if (!canvas) return;
  const rect = canvas.getBoundingClientRect();
  const dpr = Math.min(2, window.devicePixelRatio || 1);
  canvas.width = Math.max(1, Math.round(rect.width * dpr));
  canvas.height = Math.max(1, Math.round(rect.height * dpr));
  const ctx = canvas.getContext('2d');
  ctx.scale(dpr, dpr);
  ctx.lineCap = 'round';
  ctx.lineJoin = 'round';
  lavagna.ctx = ctx;
  lavagna.canvas = canvas;
  const salvata = state.study?.whiteboard;
  if (salvata) {
    const img = new Image();
    img.onload = () => ctx.drawImage(img, 0, 0, rect.width, rect.height);
    img.src = salvata;
  }

  const punto = (e) => {
    const r = canvas.getBoundingClientRect();
    return { x: e.clientX - r.left, y: e.clientY - r.top };
  };
  canvas.onpointerdown = (e) => {
    e.preventDefault();
    canvas.setPointerCapture(e.pointerId);
    lavagna.disegno = true;
    lavagna.ultimo = punto(e);
    ctx.strokeStyle = lavagna.colore;
    ctx.lineWidth = lavagna.spessore;
    ctx.beginPath();
    ctx.moveTo(lavagna.ultimo.x, lavagna.ultimo.y);
    ctx.lineTo(lavagna.ultimo.x + 0.1, lavagna.ultimo.y + 0.1);
    ctx.stroke();
  };
  canvas.onpointermove = (e) => {
    if (!lavagna.disegno) return;
    e.preventDefault();
    const p = punto(e);
    ctx.strokeStyle = lavagna.colore;
    ctx.lineWidth = lavagna.spessore;
    ctx.beginPath();
    ctx.moveTo(lavagna.ultimo.x, lavagna.ultimo.y);
    ctx.lineTo(p.x, p.y);
    ctx.stroke();
    lavagna.ultimo = p;
  };
  const fine = () => {
    if (!lavagna.disegno) return;
    lavagna.disegno = false;
    salvaLavagna();
  };
  canvas.onpointerup = fine;
  canvas.onpointercancel = fine;
  canvas.onpointerleave = fine;
}

function salvaLavagna() {
  if (!lavagna.canvas) return;
  try {
    state.study.whiteboard = lavagna.canvas.toDataURL('image/png');
    saveStateDebounced();
  } catch {}
}

function cambiaStrumentoLavagna(colore, spessore) {
  if (colore) lavagna.colore = colore;
  if (spessore) lavagna.spessore = Number(spessore);
  document.querySelectorAll('[data-lavagna-colore]').forEach((b) => b.classList.toggle('on', b.dataset.lavagnaColore === lavagna.colore));
}

function pulisciLavagna() {
  if (!lavagna.ctx || !lavagna.canvas) return;
  const r = lavagna.canvas.getBoundingClientRect();
  lavagna.ctx.clearRect(0, 0, r.width, r.height);
  state.study.whiteboard = '';
  saveState();
}

function esportaLavagna() {
  if (!lavagna.canvas) return;
  const dark = state.settings.theme === 'dark' || (state.settings.theme === 'system' && window.matchMedia('(prefers-color-scheme: dark)').matches);
  if (dark) {
    // sfondo scuro per non perdere il tratto bianco
    const tmp = document.createElement('canvas');
    tmp.width = lavagna.canvas.width;
    tmp.height = lavagna.canvas.height;
    const c = tmp.getContext('2d');
    c.fillStyle = '#0b0b0e';
    c.fillRect(0, 0, tmp.width, tmp.height);
    c.drawImage(lavagna.canvas, 0, 0);
    scaricaPng(tmp, 'glassUP-lavagna.png');
  } else {
    scaricaPng(lavagna.canvas, 'glassUP-lavagna.png');
  }
  toast('Lavagna esportata');
}

function scaricaPng(canvas, nome) {
  const a = document.createElement('a');
  a.href = canvas.toDataURL('image/png');
  a.download = nome;
  a.click();
}

/* ---------------- AI BYOK ---------------- */

const AI_KEY = 'glassup-ai-key';

function getAiKey() {
  try { return localStorage.getItem(AI_KEY) || ''; } catch { return ''; }
}

function setAiKey(k) {
  try { if (k) localStorage.setItem(AI_KEY, k); else localStorage.removeItem(AI_KEY); } catch {}
}

async function chiediAi() {
  const chiave = ($('#ai-key')?.value || getAiKey()).trim();
  const modello = $('#ai-model')?.value || 'gemini-2.5-flash';
  const prompt = ($('#ai-prompt')?.value || '').trim();
  const out = $('#ai-out');
  if (!chiave) { toast('Inserisci la tua API key'); return; }
  if (!prompt) { toast('Scrivi una domanda'); return; }
  setAiKey(chiave);
  if (out) out.innerHTML = '<div class="ai-loading"><i></i><i></i><i></i> Sto pensando…</div>';
  try {
    const r = await fetch(`https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(modello)}:generateContent?key=${encodeURIComponent(chiave)}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        contents: [{ role: 'user', parts: [{ text: prompt }] }],
        systemInstruction: { parts: [{ text: 'Sei un tutor scolastico italiano. Rispondi chiaro, conciso, con esempi. Non inventare dati sul registro.' }] },
        generationConfig: { temperature: 0.4, maxOutputTokens: 900 },
      }),
    });
    const j = await r.json();
    if (!r.ok) throw new Error(j?.error?.message || 'Errore API');
    const testo = j?.candidates?.[0]?.content?.parts?.map((p) => p.text).join('') || 'Nessuna risposta.';
    if (out) out.innerHTML = `<div class="ai-answer">${esc(testo)}</div>`;
    aggiungiPunti(2, 'Sessione AI');
  } catch (e) {
    if (out) out.innerHTML = `<div class="ai-error">${esc(e.message || 'Errore di rete')}</div>`;
  }
}

/* ---------------- Wrapped ---------------- */

function datiWrapped() {
  const tutti = (DATA.voti || []);
  const media = mediaCorrente();
  const perMateria = new Map();
  tutti.forEach((v) => {
    const n = Number(v.numero);
    if (isNaN(n)) return;
    const k = v.desMateria || 'Materia';
    perMateria.set(k, (perMateria.get(k) || 0) + n);
  });
  let migliore = null;
  let peggiore = null;
  materieConMedia('TUTTI').forEach((m) => {
    if (m.media == null) return;
    if (!migliore || m.media > migliore.media) migliore = m;
    if (!peggiore || m.media < peggiore.media) peggiore = m;
  });
  const dieci = tutti.filter((v) => Number(v.numero) >= 10).length;
  const insuff = tutti.filter((v) => Number(v.numero) < 6 && !v.faMenoMedia).length;
  return {
    media,
    voti: tutti.length,
    materie: materieConMedia('TUTTI').length,
    dieci,
    insuff,
    migliore,
    peggiore,
    carte: carteAperte().length,
    focus: state.progress.focusMinuti || 0,
    livello: livello(),
    punti: state.rewards?.punti || 0,
    streak: state.rewards?.streak || 0,
  };
}

/* ---------------- Mini-player ---------------- */

function aggiornaMiniPlayer() {
  const el = document.getElementById('mini-player');
  if (!el) return;
  const f = state.focus;
  const focusAttivo = !!(f && (f.running || (f.rimanente > 0 && f.rimanente < (f.durata || 25) * 60)));
  const lofiAttivo = lofiState.playing;
  if (!focusAttivo && !lofiAttivo) {
    el.classList.remove('on');
    el.innerHTML = '';
    document.body.classList.remove('has-mini');
    return;
  }
  const parti = [];
  if (focusAttivo) {
    const min = Math.floor((f.rimanente || 0) / 60);
    const sec = (f.rimanente || 0) % 60;
    parti.push(`<span class="mini-dot" style="${f.running ? '' : 'animation:none;opacity:.5'}"></span>
      <div class="mini-txt">
        <div class="mini-text">${f.running ? 'Focus' : 'Focus in pausa'} ${String(min).padStart(2, '0')}:${String(sec).padStart(2, '0')}</div>
        <div class="mini-sub">${lofiAttivo ? LOFI_TRACCE[lofiState.track]?.emoji + ' ' + LOFI_TRACCE[lofiState.track]?.nome : 'Tocca play per riprendere'}</div>
      </div>
      <button class="mini-btn" data-act="focus-toggle" aria-label="Play o pausa">${f.running
        ? '<svg viewBox="0 0 24 24" width="15" height="15" fill="currentColor"><rect x="6" y="5" width="4" height="14" rx="1.4"/><rect x="14" y="5" width="4" height="14" rx="1.4"/></svg>'
        : '<svg viewBox="0 0 24 24" width="15" height="15" fill="currentColor"><path d="M8 5.5v13a1 1 0 0 0 1.5.86l10-6.5a1 1 0 0 0 0-1.72l-10-6.5A1 1 0 0 0 8 5.5z"/></svg>'}</button>`);
  }
  if (lofiAttivo) {
    parti.push(`<button class="mini-btn" data-act="lofi-toggle" aria-label="Ferma Lo-Fi">${focusAttivo
      ? '<svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M6 6l12 12M18 6L6 18"/></svg>'
      : LOFI_TRACCE[lofiState.track]?.emoji}</button>`);
    if (!focusAttivo) {
      parti.splice(0, 0, `<span class="mini-dot" style="animation:none"></span>
        <div class="mini-txt">
          <div class="mini-text">${LOFI_TRACCE[lofiState.track]?.nome || 'Lo-Fi'}</div>
          <div class="mini-sub">${LOFI_TRACCE[lofiState.track]?.sub || 'Studio'} · volume ${state.settings.lofiVol ?? 35}%</div>
        </div>`);
    }
  }
  el.innerHTML = parti.join('');
  el.classList.add('on');
  document.body.classList.add('has-mini');
}
