/* glassUP Web — overlay: impostazioni, strumenti, compiti, focus, presenze, eventi, bacheca, dettaglio, buste. */

/* ---------------- Helper ---------------- */

function sheetHead(titolo, extra = '') {
  return `<div class="sheet-head">
    <button class="icon-btn" data-act="close-overlay" aria-label="Indietro">${icona('back')}</button>
    <h2>${esc(titolo)}</h2>
    ${extra || '<div class="spacer"></div>'}
  </div>`;
}

function openOverlay(kind, param = null) {
  state.overlay = kind;
  state.overlayParam = param;
  renderOverlay();
  const el = $('#overlay');
  el.classList.add('open');
  el.scrollTop = 0;
  document.body.style.overflow = 'hidden';
}

function closeOverlay() {
  fermaFocusSeNecessario();
  state.overlay = null;
  state.overlayParam = null;
  $('#overlay').classList.remove('open');
  $('#overlay').innerHTML = '';
  document.body.style.overflow = '';
  renderScreens();
  aggiornaBadgeBuste();
}

function renderOverlay() {
  const el = $('#overlay');
  if (!el || !state.overlay) return;
  const k = state.overlay;
  if (k === 'settings') el.innerHTML = htmlImpostazioni();
  else if (k === 'tools') el.innerHTML = htmlStrumenti();
  else if (k === 'homework') el.innerHTML = htmlCompiti();
  else if (k === 'focus') el.innerHTML = htmlFocus();
  else if (k === 'attendance') el.innerHTML = htmlPresenze();
  else if (k === 'dati') el.innerHTML = htmlDati();
  else if (k === 'calendario') el.innerHTML = htmlCalendario();
  else if (k === 'events') el.innerHTML = htmlEventi();
  else if (k === 'board') el.innerHTML = htmlBacheca();
  else if (k === 'subject') el.innerHTML = htmlMateria(state.overlayParam);
  else if (k === 'collega') el.innerHTML = htmlCollega();
  else if (k === 'nota') el.innerHTML = htmlNota(state.overlayParam);
  else if (k === 'wrapped') el.innerHTML = htmlWrapped();
  else el.innerHTML = '';
}

/* ---------------- Impostazioni ---------------- */

const ACCENTI = ['#FA2D48', '#FF375F', '#F97316', '#FBBF24', '#34D399', '#22D3EE', '#0A84FF', '#5E5CE6', '#BF5AF2', '#8B5CF6', '#EC4899', '#FFFFFF'];

function htmlImpostazioni() {
  const s = state.settings;
  const profili = DATA.profili || [];
  const dataAgg = new Date().toLocaleDateString('it-IT', { day: 'numeric', month: 'long', year: 'numeric' });
  const iconUrl = window.svgIconaApp ? window.svgIconaApp(s.iconVariant, s.iconCustom) : 'icons/icon-192.png';
  const slider = (id, label, min, max, step, value, suffix = '%') => `
    <div class="settings-row" style="display:block">
      <div class="rowflex"><div class="grow t">${label}</div><span class="muted tiny" id="${id}-label">${value}${suffix}</span></div>
      <input type="range" min="${min}" max="${max}" step="${step}" value="${value}" data-input="${id}" />
    </div>`;

  return `
    ${sheetHead('Personalizza')}
    <div class="sheet-body">

      <div class="settings-group">
        <div class="label">Design system</div>
        <div class="preset-grid">
          <button class="preset-card ${s.preset !== 'google' ? 'on' : ''}" data-act="preset" data-v="apple">
            <span class="preset-preview apple"><i></i><i></i><i></i><i></i></span>
            <span class="preset-name">Liquid Glass</span>
            <span class="preset-desc">Vetro, blur, molle iOS</span>
          </button>
          <button class="preset-card ${s.preset === 'google' ? 'on' : ''}" data-act="preset" data-v="google">
            <span class="preset-preview google"><i></i><i></i><i></i><i></i></span>
            <span class="preset-name">Material 3</span>
            <span class="preset-desc">Expressive, toni pieni</span>
          </button>
          <button class="preset-card ${s.preset === 'oneui' ? 'on' : ''}" data-act="preset" data-v="oneui">
            <span class="preset-preview oneui"><i></i><i></i><i></i><i></i></span>
            <span class="preset-name">One UI</span>
            <span class="preset-desc">Squircle, toni freddi</span>
          </button>
          <button class="preset-card ${s.preset === 'frosted' ? 'on' : ''}" data-act="preset" data-v="frosted">
            <span class="preset-preview frosted"><i></i><i></i><i></i><i></i></span>
            <span class="preset-name">Frosted</span>
            <span class="preset-desc">Vetro spesso e lucido</span>
          </button>
        </div>
      </div>

      <div class="settings-group">
        <div class="label">Vetro e materiali</div>
        <div class="box">
          ${slider('glass', 'Intensità vetro', 0, 100, 1, s.glass ?? 70)}
          ${slider('blur', 'Sfocatura', 0, 44, 1, s.blur ?? 26, 'px')}
          ${slider('opacity', 'Opacità superfici', 18, 99, 1, s.opacity ?? 62)}
          <div class="settings-row">
            <div class="grow"><div class="t">Riflessi sul bordo</div><div class="d">Luce e rifrazione del vetro</div></div>
            <button class="switch ${s.refract ? 'on' : ''}" data-act="toggle-refract" aria-label="Riflessi"></button>
          </div>
          ${slider('radius', 'Raggio dei bordi', 4, 34, 1, s.radius ?? 20, 'px')}
          ${slider('density', 'Densità elementi', 80, 120, 1, s.density ?? 100)}
          ${slider('icon-size', 'Dimensione icone', 18, 30, 1, s.iconSize ?? 23, 'px')}
          <div class="settings-row" style="display:block">
            <div class="t" style="margin-bottom:9px">Etichette nella barra</div>
            <div class="segmented">
              ${[['always', 'Sempre'], ['active', 'Solo attiva'], ['never', 'Solo icone']].map(([v, l]) => `<button class="${s.labels === v ? 'on' : ''}" data-act="labels" data-v="${v}">${l}</button>`).join('')}
            </div>
          </div>
        </div>
      </div>

      <div class="settings-group">
        <div class="label">Colori e tema</div>
        <div class="box">
          <div class="settings-row" style="display:block">
            <div class="t" style="margin-bottom:9px">Modalità</div>
            <div class="segmented">
              ${['system', 'light', 'dark'].map((v) => `<button class="${s.theme === v ? 'on' : ''}" data-act="theme" data-v="${v}">${v === 'system' ? 'Sistema' : v === 'light' ? 'Chiaro' : 'Scuro'}</button>`).join('')}
            </div>
          </div>
          <div class="settings-row">
            <div class="grow"><div class="t">AMOLED nero puro</div><div class="d">Nero assoluto, meno consumo</div></div>
            <button class="switch ${s.amoled ? 'on' : ''}" data-act="toggle-amoled" aria-label="AMOLED"></button>
          </div>
          <div class="settings-row" style="display:block">
            <div class="t" style="margin-bottom:9px">Colore accento</div>
            <div class="swatches">
              ${ACCENTI.map((c) => `<button class="swatch ${s.accent.toUpperCase() === c.toUpperCase() ? 'on' : ''}" style="background:${c}" data-act="accent" data-color="${c}" aria-label="${c}"></button>`).join('')}
              <label class="swatch custom" title="Personalizzato" style="background:conic-gradient(#ff3b30,#ffcc00,#34c759,#0a84ff,#bf5af2,#ff3b30)">
                <input type="color" data-input="accent-custom" value="${esc(s.accent)}" />
              </label>
            </div>
          </div>
          <div class="settings-row" style="display:block">
            <div class="t" style="margin-bottom:9px">Sfondo</div>
            <div class="segmented">
              ${[['aurora', 'Aurora'], ['tramonto', 'Tramonto'], ['mono', 'Mono'], ['neon', 'Neon'], ['ghiaccio', 'Ghiaccio']].map(([v, l]) => `<button class="${s.background === v ? 'on' : ''}" data-act="background" data-v="${v}">${l}</button>`).join('')}
            </div>
          </div>
          ${slider('font', 'Dimensione testo', 85, 130, 5, s.fontScale, '%')}
        </div>
      </div>

      <div class="settings-group">
        <div class="label">Icona app</div>
        <div class="box">
          <div class="icon-grid">
            ${[['default', 'Classica'], ['mono', 'Mono'], ['sunset', 'Sunset'], ['mint', 'Mint']].map(([v, l]) => `
              <button class="icon-chip ${s.iconVariant === v ? 'on' : ''}" data-act="icon-variant" data-v="${v}">
                <img src="${window.svgIconaApp ? window.svgIconaApp(v) : 'icons/icon-192.png'}" alt="" />
                <span>${l}</span>
              </button>`).join('')}
            <button class="icon-chip ${s.iconVariant === 'custom' ? 'on' : ''}" data-act="icon-upload">
              <img src="${s.iconCustom || iconUrl}" alt="" />
              <span>Carica PNG</span>
            </button>
          </div>
          <div class="settings-row">
            <div class="grow"><div class="d">Su iPhone l’icona nella Home si aggiorna dopo aver rimosso e riaggiunto il sito.</div></div>
          </div>
        </div>
      </div>

      <div class="settings-group">
        <div class="label">Prestazioni</div>
        <div class="box">
          <div class="settings-row" style="display:block">
            <div class="t" style="margin-bottom:4px">Profilo</div>
            <div class="d" style="margin-bottom:9px">Auto riduce il vetro quando la batteria è sotto il 20%.</div>
            <div class="segmented">
              ${[['auto', 'Auto'], ['on', 'Performance'], ['off', 'Qualità']].map(([v, l]) => `<button class="${s.performance === v ? 'on' : ''}" data-act="performance" data-v="${v}">${l}</button>`).join('')}
            </div>
          </div>
          <div class="settings-row">
            <div class="grow"><div class="t">Animazioni</div><div class="d">Transizioni, molle e coriandoli</div></div>
            <button class="switch ${s.animazioni ? 'on' : ''}" data-act="toggle-anim" aria-label="Animazioni"></button>
          </div>
          <div class="settings-row">
            <div class="grow"><div class="t">Molle elastiche</div><div class="d">Snap della lente e rimbalzi iOS</div></div>
            <button class="switch ${s.spring ? 'on' : ''}" data-act="toggle-spring" aria-label="Molle"></button>
          </div>
          <div class="settings-row">
            <div class="grow"><div class="t">Ripple Material</div><div class="d">Onda al tocco, stile Pixel</div></div>
            <button class="switch ${s.ripple ? 'on' : ''}" data-act="toggle-ripple" aria-label="Ripple"></button>
          </div>
          <div class="settings-row">
            <div class="grow"><div class="t">Vibrazione</div><div class="d">Feedback aptico sui tab</div></div>
            <button class="switch ${s.aptica ? 'on' : ''}" data-act="toggle-aptica" aria-label="Vibrazione"></button>
          </div>
          <div class="settings-row">
            <button class="btn ghost small" data-act="reset-aspetto">Ripristina aspetto consigliato</button>
          </div>
        </div>
      </div>

      <div class="settings-group">
        <div class="label">Account</div>
        <div class="box">
          <div class="settings-row">
            <div class="grow">
              <div class="t">${esc(DATA.nome)}${DATA.classe ? ' · ' + esc(DATA.classe) : ''}</div>
              <div class="d">${esc(DATA.scuola)} · ${esc(DATA.utente)}${esisteImport() ? ' · dati personali' : ' · dati demo'}</div>
            </div>
          </div>
          ${profili.length > 1 ? `<div class="settings-row">
            <div class="grow"><div class="t">Profili</div><div class="d">Tocca per cambiare</div></div>
          </div>
          <div style="padding:10px 15px 14px" class="rowflex">
            ${profili.map((p, i) => `<button class="chip ${s.profilo === i ? 'active' : ''}" data-act="profilo" data-i="${i}">${esc(p)}</button>`).join('')}
          </div>` : ''}
          <div class="settings-row" style="display:block">
            <div class="t" style="margin-bottom:8px">Soprannome mostrato in home</div>
            <input class="text-input" data-input="nome" maxlength="24" placeholder="${esc(DATA.nome)}" value="${esc(s.nome)}" />
          </div>
          <div class="settings-row" style="display:block">
            <div class="t" style="margin-bottom:4px">Dati reali</div>
            <div class="d" style="margin-bottom:10px">Accedi direttamente ad Argo con codice scuola, utente e password, oppure importa da segnalibro / file JSON.</div>
            <div class="rowflex" style="flex-wrap:wrap">
              <button class="btn small" data-act="dati" data-v="profilo">Modifica dati a mano</button>
              <button class="btn small ghost" data-act="collega">${loadArgoSession()?.refreshToken ? 'Aggiorna / Account' : 'Accedi ad Argo'}</button>
              <button class="btn small ghost" data-act="import">Importa JSON</button>
              <button class="btn small ghost" data-act="export">Esporta</button>
              <button class="btn small ghost" data-act="reset-data" style="color:#FF6B6B">Reset demo</button>
            </div>
          </div>
        </div>
      </div>

      <div class="settings-group">
        <div class="label">Privacy e media</div>
        <div class="box">
          <div class="settings-row">
            <div class="grow"><div class="t">Nascondi i voti</div><div class="d">Sostituisce ogni voto con •••</div></div>
            <button class="switch ${s.nascondiVoti ? 'on' : ''}" data-act="toggle-hide-grades"></button>
          </div>
          <div class="settings-row">
            <div class="grow"><div class="t">Nascondi la media</div><div class="d">La hero mostra •••</div></div>
            <button class="switch ${s.nascondiMedia ? 'on' : ''}" data-act="toggle-hide-avg"></button>
          </div>
          <div class="settings-row">
            <div class="grow"><div class="t">Media finta</div><div class="d">Mostra un valore scelto da te</div></div>
            <button class="switch ${s.mediaFinta ? 'on' : ''}" data-act="toggle-fake"></button>
          </div>
          <div class="settings-row" style="display:block;${s.mediaFinta ? '' : 'opacity:.45'}">
            <div class="rowflex"><div class="grow t">Valore della media finta</div><span class="muted tiny" id="finta-label">${fmt(s.finta)}</span></div>
            <input type="range" min="5" max="10" step="0.1" value="${s.finta}" data-input="finta" ${s.mediaFinta ? '' : 'disabled'} />
          </div>
          <div class="settings-row" style="display:block">
            <div class="t" style="margin-bottom:4px">Metodo della media</div>
            <div class="d" style="margin-bottom:10px">DiDiUP calcola la media delle medie di materia e la fornisce già pronta: usiamo lo stesso valore ufficiale.</div>
            <div class="segmented">
              <button class="${s.mediaDelleMedie ? 'on' : ''}" data-act="method" data-v="1">Media DiDiUP</button>
              <button class="${!s.mediaDelleMedie ? 'on' : ''}" data-act="method" data-v="0">Tutti i voti</button>
            </div>
          </div>
        </div>
      </div>

      <div class="settings-group">
        <div class="label">Notifiche</div>
        <div class="box">
          <div class="settings-row">
            <div class="grow"><div class="t">Promemoria del giorno prima</div><div class="d">Una notifica alle ${s.oraNotifica}:00 con gli impegni di domani</div></div>
            <button class="switch ${s.notifiche ? 'on' : ''}" data-act="toggle-notifiche"></button>
          </div>
          <div class="settings-row">
            <div class="grow"><div class="t">Ora della notifica</div><div class="d">Dalle 6 alle 23</div></div>
            <select class="select" data-input="ora">
              ${Array.from({ length: 18 }, (_, i) => i + 6).map((h) => `<option value="${h}" ${h === s.oraNotifica ? 'selected' : ''}>${String(h).padStart(2, '0')}:00</option>`).join('')}
            </select>
          </div>
          <div class="settings-row">
            <button class="btn ghost" data-act="test-notifica">Invia una notifica di prova</button>
          </div>
        </div>
      </div>

      <div class="settings-group">
        <div class="label">Informazioni</div>
        <div class="box">
          <div class="settings-row" style="display:block">
            <div class="t">glassUP 2.2 · web</div>
            <div class="d">Dati aggiornati: ${dataAgg} · ${(DATA.voti || []).length} voti</div>
          </div>
          <div class="settings-row" style="display:block">
            <div class="d" style="line-height:1.5">Progetto non ufficiale, non affiliato ad Argo Software. I dati restano sul dispositivo; le credenziali Argo passano solo dal Worker stateless che hai configurato e non vengono salvate.</div>
          </div>
          ${window._installPrompt ? `<div class="settings-row"><button class="btn" data-act="install-app">Installa sulla Home</button></div>` : ''}
        </div>
      </div>
    </div>
  `;
}

/* ---------------- Appunti / Wrapped ---------------- */

function htmlNota(id) {
  const n = (state.study?.notes || []).find((x) => x.id === id);
  return `
    ${sheetHead(n ? 'Appunto' : 'Nuovo appunto')}
    <div class="sheet-body">
      <input class="text-input" id="nota-titolo" placeholder="Titolo" maxlength="80" value="${esc(n?.titolo || '')}" />
      <textarea class="text-input" id="nota-testo" rows="14" placeholder="Scrivi o incolla il testo…" style="margin-top:10px;line-height:1.6">${esc(n?.testo || '')}</textarea>
      <div class="rowflex" style="margin-top:12px">
        <button class="btn" data-act="nota-save">Salva</button>
        ${n ? `<button class="btn ghost" data-act="nota-del" data-id="${esc(n.id)}" style="color:#FF6B6B">Elimina</button>` : ''}
      </div>
      <div class="disclaimer" style="margin-top:12px">Salvato in locale. Nessun upload.</div>
    </div>
  `;
}

function htmlWrapped() {
  const w = datiWrapped();
  const media = w.media == null ? '—' : fmt(w.media);
  return `
    ${sheetHead('GlassUP Wrapped')}
    <div class="wrapped">
      <div class="wr-bg"></div>
      <div class="wr-kicker">IL TUO PERIODO</div>
      <div class="wr-big"><span>${media}</span><small>media</small></div>
      <div class="wr-line">${esc(w.migliore?.materia?.nome || '—')} è la materia che ti ama di più${w.migliore?.media != null ? ` (${fmt(w.migliore.media)})` : ''}</div>
      <div class="wr-grid">
        <div><b>${w.voti}</b><span>voti</span></div>
        <div><b>${w.materie}</b><span>materie</span></div>
        <div><b>${w.dieci}</b><span>dieci</span></div>
        <div><b>${w.insuff}</b><span>insuff.</span></div>
      </div>
      <div class="wr-grid">
        <div><b>${w.carte}</b><span>carte</span></div>
        <div><b>${w.focus}</b><span>min focus</span></div>
        <div><b>${w.punti}</b><span>punti</span></div>
        <div><b>${w.streak}🔥</b><span>serie</span></div>
      </div>
      <div class="wr-foot">Livello ${w.livello} · glassUP 2.2</div>
      <div class="rowflex" style="margin-top:16px">
        <button class="btn" data-act="wrapped-save">Salva immagine</button>
        <button class="btn ghost" data-act="close-overlay">Chiudi</button>
      </div>
    </div>
  `;
}

function salvaWrapped() {
  const w = datiWrapped();
  const c = document.createElement('canvas');
  c.width = 1080; c.height = 1350;
  const g = c.getContext('2d');
  const acc = state.settings.accent || '#FA2D48';
  const grad = g.createLinearGradient(0, 0, 1080, 1350);
  grad.addColorStop(0, '#12060b');
  grad.addColorStop(0.55, '#1a0a12');
  grad.addColorStop(1, '#050507');
  g.fillStyle = grad; g.fillRect(0, 0, 1080, 1350);
  const glow = g.createRadialGradient(820, 120, 20, 820, 120, 720);
  glow.addColorStop(0, acc + '66');
  glow.addColorStop(1, 'transparent');
  g.fillStyle = glow; g.fillRect(0, 0, 1080, 1350);

  g.fillStyle = 'rgba(255,255,255,.55)';
  g.font = '600 34px -apple-system, Segoe UI, Roboto, sans-serif';
  g.fillText('IL TUO PERIODO', 90, 150);
  g.fillStyle = '#fff';
  g.font = '800 200px -apple-system, Segoe UI, Roboto, sans-serif';
  g.fillText(w.media == null ? '—' : fmt(w.media), 84, 360);
  g.font = '600 40px -apple-system, Segoe UI, Roboto, sans-serif';
  g.fillStyle = 'rgba(255,255,255,.7)';
  g.fillText('media', 90, 410);

  const righe = [
    ['Voti', w.voti], ['Materie', w.materie], ['Dieci', w.dieci], ['Insufficienze', w.insuff],
    ['Carte aperte', w.carte], ['Minuti di focus', w.focus], ['Punti', w.punti], ['Serie giorni', w.streak],
  ];
  let y = 560;
  righe.forEach(([k, v], i) => {
    g.fillStyle = 'rgba(255,255,255,.08)';
    g.beginPath(); g.roundRect(90, y - 46, 900, 92, 26); g.fill();
    g.fillStyle = 'rgba(255,255,255,.62)';
    g.font = '600 34px -apple-system, Segoe UI, Roboto, sans-serif';
    g.fillText(k, 130, y + 10);
    g.fillStyle = '#fff';
    g.font = '800 40px -apple-system, Segoe UI, Roboto, sans-serif';
    g.textAlign = 'right';
    g.fillText(String(v), 950, y + 12);
    g.textAlign = 'left';
    y += i === 3 ? 122 : 104;
  });
  g.fillStyle = acc;
  g.font = '800 38px -apple-system, Segoe UI, Roboto, sans-serif';
  g.fillText('glassUP', 90, 1250);
  g.fillStyle = 'rgba(255,255,255,.45)';
  g.font = '500 28px -apple-system, Segoe UI, Roboto, sans-serif';
  g.fillText(`Livello ${w.livello} · ${esc(w.migliore?.materia?.nome || '')}`, 90, 1298);

  const a = document.createElement('a');
  a.href = c.toDataURL('image/png');
  a.download = 'glassUP-wrapped.png';
  a.click();
  toast('Wrapped salvato');
}

/* ---------------- Strumenti ---------------- */

function htmlStrumenti() {
  const tab = state.toolsTab || 'calc';
  return `
    ${sheetHead('Strumenti')}
    <div class="sheet-body">
      <div class="tool-tabs">
        <div class="segmented">
          <button class="${tab === 'calc' ? 'on' : ''}" data-act="tools-tab" data-v="calc">Calcolatrice</button>
          <button class="${tab === 'suff' ? 'on' : ''}" data-act="tools-tab" data-v="suff">Sufficienza</button>
          <button class="${tab === 'pagella' ? 'on' : ''}" data-act="tools-tab" data-v="pagella">Pagella</button>
        </div>
      </div>
      ${tab === 'calc' ? htmlCalcolatrice() : tab === 'suff' ? htmlSufficienza() : htmlPagella()}
    </div>
  `;
}

function htmlCalcolatrice() {
  const c = state.calc || { expr: '', res: '0' };
  return `
    <div class="calc-display">
      <div class="expr">${esc(c.expr || ' ')}</div>
      <div class="res">${esc(c.res)}</div>
    </div>
    <div class="calc-grid">
      ${[
        ['C', 'fn'], ['(', 'fn'], [')', 'fn'], ['÷', 'op'],
        ['7', ''], ['8', ''], ['9', ''], ['×', 'op'],
        ['4', ''], ['5', ''], ['6', ''], ['−', 'op'],
        ['1', ''], ['2', ''], ['3', ''], ['+', 'op'],
        ['√', 'fn'], ['0', ''], [',', ''], ['=', 'eq'],
        ['^', 'fn'], ['%', 'fn'], ['sin', 'fn'], ['cos', 'fn'],
        ['ln', 'fn'], ['abs', 'fn'], ['tan', 'fn'], ['⌫', 'fn'],
      ].map(([k, cls]) => `<button class="calc-key ${cls}" data-act="calc-key" data-k="${esc(k)}">${k}</button>`).join('')}
    </div>
    <div style="padding:12px 16px;color:var(--text-3);font-size:11px;text-align:center">
      Supporta + − × ÷ % ^ ( ), radice, sin, cos, tan, ln, abs. Virgola o punto.
    </div>
  `;
}

function evalExpr(src) {
  const s = src.replace(/,/g, '.').replace(/×/g, '*').replace(/÷/g, '/').replace(/−/g, '-').replace(/\s+/g, '');
  let i = 0;
  const peek = () => s[i];
  const eat = (c) => { if (s[i] === c) { i++; return true; } return false; };
  function parseExpr() {
    let v = parseTerm();
    while (peek() === '+' || peek() === '-') {
      const op = s[i++];
      const r = parseTerm();
      v = op === '+' ? v + r : v - r;
    }
    return v;
  }
  function parseTerm() {
    let v = parsePower();
    while (peek() === '*' || peek() === '/' || peek() === '%') {
      const op = s[i++];
      const r = parsePower();
      if (op === '*') v *= r;
      else if (op === '/') { if (r === 0) throw new Error('Divisione per zero'); v /= r; }
      else v %= r;
    }
    return v;
  }
  function parsePower() {
    let v = parseUnary();
    if (eat('^')) v = Math.pow(v, parsePower());
    return v;
  }
  function parseUnary() {
    if (eat('+')) return parseUnary();
    if (eat('-')) return -parseUnary();
    return parsePrimary();
  }
  function parsePrimary() {
    if (eat('(')) { const v = parseExpr(); if (!eat(')')) throw new Error('Parentesi non chiusa'); return v; }
    const fn = s.slice(i).match(/^(sqrt|sin|cos|tan|ln|abs)/);
    if (fn) {
      i += fn[0].length;
      if (!eat('(')) throw new Error('Manca parentesi');
      const v = parseExpr();
      if (!eat(')')) throw new Error('Parentesi non chiusa');
      switch (fn[0]) {
        case 'sqrt': return Math.sqrt(v);
        case 'sin': return Math.sin(v);
        case 'cos': return Math.cos(v);
        case 'tan': return Math.tan(v);
        case 'ln': return Math.log(v);
        case 'abs': return Math.abs(v);
      }
    }
    const num = s.slice(i).match(/^\d+(\.\d+)?|^\.\d+/);
    if (!num) throw new Error('Espressione non valida');
    i += num[0].length;
    return parseFloat(num[0]);
  }
  const v = parseExpr();
  if (i < s.length) throw new Error('Espressione non valida');
  if (!isFinite(v)) throw new Error('Risultato non valido');
  return Math.round(v * 1e6) / 1e6;
}

function htmlSufficienza() {
  const target = state.suffTarget ?? 6;
  const materia = state.suffMateria || 'Generale';
  let voti;
  if (materia === 'Generale') {
    voti = (DATA.voti || []).filter((v) => !v.faMenoMedia).map((v) => Number(v.numero));
  } else {
    voti = (DATA.voti || []).filter((v) => materiaDi(v).pk === materia && !v.faMenoMedia).map((v) => Number(v.numero));
  }
  const r = calcolaSufficienza(target, voti);
  const nomeMat = materia === 'Generale' ? 'Generale' : (DATA.materie.find((m) => m.pk === materia)?.nome || '');
  return `
    <div class="list-card" style="margin:0 0 14px">
      <div class="settings-row" style="display:block">
        <div class="rowflex"><div class="grow t">Obiettivo</div><span class="pill on">${target}</span></div>
        <input type="range" min="6" max="9" step="0.5" value="${target}" data-input="suff-target" />
      </div>
      <div class="settings-row" style="display:block">
        <div class="t" style="margin-bottom:8px">Materia</div>
        <div class="chip-scroll" style="padding:0">
          <button class="chip ${materia === 'Generale' ? 'active' : ''}" data-act="suff-materia" data-pk="Generale">Generale</button>
          ${(DATA.materie || []).map((m) => `<button class="chip ${materia === m.pk ? 'active' : ''}" data-act="suff-materia" data-pk="${esc(m.pk)}">${esc(m.nome)}</button>`).join('')}
        </div>
      </div>
    </div>
    <div class="result-box">
      <div class="rb-k">${esc(nomeMat)} · obiettivo ${fmtVoto(target)}</div>
      <div class="rb-v" style="color:${r.ok ? 'var(--accent)' : '#FF6B6B'}">${esc(r.testo)}</div>
      <div class="rb-s">${voti.length ? `${voti.length} voti · media attuale ${fmt(avg(voti))}` : 'Nessun voto disponibile'}</div>
    </div>
    <div class="settings-group" style="margin-top:16px">
      <div class="label">Come funziona</div>
      <div class="box"><div class="settings-row" style="display:block"><div class="d" style="line-height:1.5;font-size:12.5px">Calcoliamo il numero minimo di voti (da 6 a 10) che ti serve per raggiungere l'obiettivo. La strada più corta è quella con meno voti necessari.</div></div></div>
    </div>
  `;
}

function htmlPagella() {
  const materie = materieConMedia('TUTTI');
  return `
    <div class="settings-group" style="margin-bottom:10px">
      <div class="label">Voto proposto</div>
      <div class="box">
        ${materie.map((m) => {
          const r = arrotondaPagella(m.media);
          return `<div class="pagella-row">
            <div class="pg-name">${esc(m.materia.nome)}</div>
            <div class="pg-media">media ${fmt(m.media)}</div>
            <div class="pg-round">${r == null ? '—' : r}</div>
          </div>`;
        }).join('')}
      </div>
    </div>
    <div class="settings-group">
      <div class="label">Regola</div>
      <div class="box"><div class="settings-row" style="display:block"><div class="d" style="line-height:1.5;font-size:12.5px">Si arrotonda la media delle medie di materia: sotto ,50 si scende, da ,50 in su si sale. La condotta e i crediti non entrano nella media.</div></div></div>
    </div>
  `;
}

/* ---------------- Compiti ---------------- */

function htmlCompiti() {
  const tab = state.homeworkTab || 'materia';
  const compiti = (DATA.compiti || []).slice().sort((a, b) => a.consegna.localeCompare(b.consegna));
  const diario = (DATA.diario || []).slice();

  if (tab === 'diario') {
    const giorni = new Map();
    diario.forEach((d) => { if (!giorni.has(d.data)) giorni.set(d.data, []); giorni.get(d.data).push(d); });
    return `
      ${sheetHead('Compiti')}
      <div class="sheet-body">
        <div class="sheet-title">Compiti</div>
        <div class="sheet-sub">Lezioni, attività e compiti assegnati.</div>
        <div class="segmented" style="margin-bottom:16px">
          <button data-act="homework-tab" data-v="materia">Per materia</button>
          <button class="on" data-act="homework-tab" data-v="diario">Diario</button>
        </div>
        ${[...giorni.entries()].map(([data, list]) => `
          <div class="tl-group" style="margin-top:12px">
            <div class="tl-day" style="padding-left:2px">${esc(fmtDataLunga(data))}</div>
            <div class="list-card" style="margin:0">
              ${list.map((d) => `<div class="row" style="display:block">
                <div class="title">${esc(d.materia)} · ${esc(d.attivita)}</div>
                <div class="sub">Compiti: ${esc(d.compiti || 'nessuno')}</div>
              </div>`).join('')}
            </div>
          </div>`).join('')}
      </div>
    `;
  }

  return `
    ${sheetHead('Compiti')}
    <div class="sheet-body">
      <div class="sheet-title">Compiti</div>
      <div class="sheet-sub">${compiti.length} compiti assegnati · ${compiti.filter((c) => giorniA(c.consegna) <= 2 && giorniA(c.consegna) >= 0).length} in scadenza</div>
      <div class="segmented" style="margin-bottom:16px">
        <button class="on" data-act="homework-tab" data-v="materia">Per materia</button>
        <button data-act="homework-tab" data-v="diario">Diario</button>
      </div>
      <button class="btn small ghost" data-act="dati" data-v="compiti" style="margin:0 0 12px">+ Aggiungi compito</button>
      <div class="list-card" style="margin:0">
        ${compiti.map((c) => `<div class="row" style="display:block">
          <div class="rowflex">
            <div class="title grow">${esc(c.materia)}</div>
            <span class="pill ${giorniA(c.consegna) <= 1 ? 'on' : ''}">${giorniA(c.consegna) < 0 ? '⚠️ scaduto' : giorniA(c.consegna) === 0 ? 'oggi' : giorniA(c.consegna) === 1 ? 'domani' : 'consegna ' + fmtData(c.consegna)}</span>
          </div>
          <div class="sub" style="white-space:normal">${esc(c.testo)}</div>
        </div>`).join('')}
      </div>
    </div>
  `;
}

/* ---------------- Focus ---------------- */

function htmlFocus() {
  const f = state.focus || (state.focus = { durata: 25, rimanente: 25 * 60, running: false, fatto: false });
  const min = Math.floor(f.rimanente / 60);
  const sec = f.rimanente % 60;
  const pct = 1 - f.rimanente / (f.durata * 60);
  const R = 112, C = 2 * Math.PI * R;
  return `
    ${sheetHead('Focus')}
    <div class="focus-sheet">
      <div class="focus-kicker">NOW PLAYING</div>
      <div class="focus-title">Tempo di studio</div>
      <div class="focus-sub">Ogni minuto vale 2 XP. Niente distrazioni.</div>
      <div class="focus-ring">
        <svg width="250" height="250" viewBox="0 0 250 250">
          <circle cx="125" cy="125" r="${R}" fill="none" stroke="rgba(255,255,255,.10)" stroke-width="12"/>
          <circle cx="125" cy="125" r="${R}" fill="none" stroke="var(--accent)" stroke-width="12" stroke-linecap="round"
            stroke-dasharray="${C}" stroke-dashoffset="${C * (1 - pct)}" id="focus-ring-fill"/>
        </svg>
        <div class="focus-time">
          <b id="focus-clock">${String(min).padStart(2, '0')}:${String(sec).padStart(2, '0')}</b>
          <span>${f.fatto ? 'Fatto!' : f.running ? 'In corso…' : 'In pausa'}</span>
        </div>
      </div>

      <div class="focus-durations">
        ${[15, 25, 50].map((m) => `<button class="chip ${f.durata === m ? 'active' : ''}" data-act="focus-durata" data-v="${m}">${m} min</button>`).join('')}
      </div>

      <div class="rowflex" style="margin-top:18px;gap:10px">
        <button class="btn" data-act="focus-toggle">${f.running ? 'Pausa' : f.fatto ? 'Ancora' : 'Inizia'}</button>
        <button class="btn ghost" style="width:auto;padding:13px 18px" data-act="focus-reset">Reset</button>
      </div>

      <div class="focus-stats">
        <div><b>${state.progress.focusMinuti || 0}</b><span>MINUTI TOTALI</span></div>
        <div><b>${state.progress.focusStreak || 0}</b><span>GIORNI DI FILA</span></div>
        <div><b>${(state.progress.focusMinuti || 0) * 2}</b><span>XP DA FOCUS</span></div>
      </div>
    </div>
  `;
}

let focusTimer = null;

function avviaFocusTimer() {
  if (focusTimer) clearInterval(focusTimer);
  focusTimer = setInterval(() => {
    const f = state.focus;
    if (!f || !f.running) return;
    if (f.rimanente > 0) f.rimanente--;
    if (f.rimanente <= 0) {
      f.running = false;
      f.fatto = true;
      completaFocus();
    }
    aggiornaFocusUI();
  }, 1000);
}

function aggiornaFocusUI() {
  const f = state.focus;
  if (!f) return;
  const min = Math.floor(f.rimanente / 60);
  const sec = f.rimanente % 60;
  const testo = `${String(min).padStart(2, '0')}:${String(sec).padStart(2, '0')}`;
  const clock = $('#focus-clock');
  if (clock) clock.textContent = testo;
  const studioClock = $('#studio-clock');
  if (studioClock) studioClock.textContent = testo;
  const pct = 1 - f.rimanente / (f.durata * 60);
  const R = 112, C = 2 * Math.PI * R;
  const ring = $('#focus-ring-fill');
  if (ring) ring.setAttribute('stroke-dashoffset', String(C * (1 - pct)));
  const ring2 = $('#studio-ring');
  if (ring2) {
    const R2 = 54, C2 = 2 * Math.PI * R2;
    ring2.setAttribute('stroke-dashoffset', String(C2 * (1 - pct)));
  }
  if (typeof aggiornaMiniPlayer === 'function') aggiornaMiniPlayer();
}

function completaFocus() {
  const f = state.focus;
  if (!f || f.fatto !== true) return;
  if (state._focusPremiato) return;
  state._focusPremiato = true;
  state.progress.focusMinuti = (state.progress.focusMinuti || 0) + f.durata;
  const oggi = new Date().toISOString().slice(0, 10);
  const ieri = new Date(Date.now() - 86400000).toISOString().slice(0, 10);
  if (state.progress.ultimoFocus === ieri) state.progress.focusStreak = (state.progress.focusStreak || 0) + 1;
  else if (state.progress.ultimoFocus !== oggi) state.progress.focusStreak = 1;
  state.progress.ultimoFocus = oggi;
  aggiungiPunti(Math.max(10, f.durata), 'Sessione di studio');
  saveState();
  if (focusTimer) { clearInterval(focusTimer); focusTimer = null; }
  confetti();
  toast(`Sessione completata · +${f.durata * 2} XP · +${Math.max(10, f.durata)} punti`);
  renderOverlay();
  if (typeof aggiornaMiniPlayer === 'function') aggiornaMiniPlayer();
  if (state.tab === 4) renderStudio();
  aggiornaBadgeBuste();
}

function fermaFocusSeNecessario() {
  if (state.focus?.running) return; // il timer continua anche fuori dall'overlay
  if (focusTimer) { clearInterval(focusTimer); focusTimer = null; }
}

/* ---------------- Calendario mensile ---------------- */

function calIso(anno, mese, giorno) {
  return `${anno}-${String(mese).padStart(2, '0')}-${String(giorno).padStart(2, '0')}`;
}

function eventiDelGiorno(iso) {
  const out = [];
  (DATA.eventi || []).filter((e) => e.data === iso).forEach((e) => out.push({
    tipo: 'evento', titolo: e.titolo || 'Evento',
    sub: [e.tipo, e.materia].filter(Boolean).join(' · ') || 'Evento',
    colore: '#0A84FF',
  }));
  (DATA.compiti || []).filter((c) => c.consegna === iso).forEach((c) => out.push({
    tipo: 'compito', titolo: c.testo || 'Compito', sub: c.materia || 'Consegna', colore: '#FF9F0A',
  }));
  (DATA.voti || []).filter((v) => v.data === iso).forEach((v) => out.push({
    tipo: 'voto', titolo: `${v.desMateria} · ${votoVisibile(v)}`, sub: v.prova || 'Prova',
    colore: '#30D158', act: 'reveal', key: chiaveCarta(v),
  }));
  (DATA.presenze || []).filter((p) => p.data === iso).forEach((p) => out.push({
    tipo: 'presenza', titolo: p.tipo,
    sub: p.nota || (p.giustificata ? 'giustificata' : 'da giustificare'), colore: '#BF5AF2',
  }));
  (state.study?.planner || []).filter((p) => p.data === iso).forEach((p) => out.push({
    tipo: 'studio', titolo: p.titolo || 'Impegno', sub: p.fatto ? 'fatto' : 'da fare', colore: '#FF375F',
  }));
  return out;
}

function calSpostaMese(delta) {
  const mese = state.calMese || oggiISO().slice(0, 7);
  const [a, m] = mese.split('-').map(Number);
  const d = new Date(a, m - 1 + delta, 1);
  state.calMese = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
  renderOverlay();
}

function htmlCalendario() {
  const oggi = oggiISO();
  const mese = state.calMese || oggi.slice(0, 7);
  const [anno, mm] = mese.split('-').map(Number);
  const primo = new Date(anno, mm - 1, 1);
  const offset = (primo.getDay() + 6) % 7;
  const giorniMese = new Date(anno, mm, 0).getDate();
  const celle = [];
  for (let i = 0; i < offset; i++) celle.push('<span class="gcal-cell gcal-vuota"></span>');
  for (let g = 1; g <= giorniMese; g++) {
    const iso = calIso(anno, mm, g);
    const tipi = [...new Set(eventiDelGiorno(iso).map((x) => x.tipo))];
    celle.push(`<button class="gcal-cell ${iso === oggi ? 'gcal-oggi' : ''} ${iso === (state.calGiorno || oggi) ? 'gcal-sel' : ''}" data-act="cal-giorno" data-d="${iso}">
      <span class="gcal-num">${g}</span>
      <span class="gcal-dots">${tipi.map((t) => `<i class="gcal-${t}"></i>`).join('')}</span>
    </button>`);
  }
  const giorno = state.calGiorno || oggi;
  const lista = eventiDelGiorno(giorno);
  return `
    ${sheetHead('Calendario')}
    <div class="sheet-body">
      <div class="sheet-title">Calendario</div>
      <div class="sheet-sub">Eventi, compiti, voti, presenze e impegni di studio in un unico mese.</div>
      <div class="gcal-top">
        <button class="icon-btn" data-act="cal-prev" aria-label="Mese precedente">${icona('back')}</button>
        <div class="gcal-mese">${esc(primo.toLocaleDateString('it-IT', { month: 'long', year: 'numeric' }))}</div>
        <button class="icon-btn" data-act="cal-next" aria-label="Mese successivo">${icona('chev')}</button>
      </div>
      <button class="btn small ghost" data-act="cal-oggi" style="margin:0 0 10px">Vai a oggi</button>
      <div class="gcal-week">${['L', 'M', 'M', 'G', 'V', 'S', 'D'].map((x) => `<span>${x}</span>`).join('')}</div>
      <div class="gcal-grid">${celle.join('')}</div>
      <div class="section-head" style="margin-top:20px"><h2>${esc(fmtDataLunga(giorno))}</h2><span class="muted tiny">${lista.length}</span></div>
      <div class="list-card" style="margin:0">
        ${lista.length ? lista.map((x) => `<div class="row" ${x.act ? `data-act="${x.act}" data-key="${esc(x.key)}"` : ''}>
          <span class="gcal-marker" style="background:${x.colore}"></span>
          <div class="grow"><div class="title">${esc(x.titolo)}</div><div class="sub">${esc(x.tipo)} · ${esc(x.sub)}</div></div>
        </div>`).join('') : `<div class="row"><div class="grow"><div class="sub">Nessun impegno in questo giorno.</div></div></div>`}
      </div>
      <button class="btn small" data-act="cal-add" style="width:100%;margin-top:14px">+ Aggiungi evento il ${esc(fmtData(giorno))}</button>
      <p class="muted tiny" style="margin:12px 2px 0;line-height:1.5">Tocca un giorno per vedere il dettaglio. I puntini mostrano i tipi di voce presenti.</p>
    </div>
  `;
}

/* ---------------- I miei dati (inserimento manuale) ---------------- */

const DATI_TABS = [
  ['profilo', 'Profilo'],
  ['presenze', 'Presenze'],
  ['voti', 'Voti'],
  ['compiti', 'Compiti'],
  ['eventi', 'Eventi'],
];

function iconaEliminaDato(lista, id) {
  return `<button class="icon-btn tiny" data-act="dato-del" data-lista="${esc(lista)}" data-id="${esc(id)}" aria-label="Elimina">${icona('close')}</button>`;
}

function htmlDati() {
  const tab = state.datiTab || 'profilo';
  return `
    ${sheetHead('I tuoi dati')}
    <div class="sheet-body">
      <div class="sheet-title">I tuoi dati</div>
      <div class="sheet-sub">Aggiungi o correggi a mano profilo, voti, presenze (assenze, ritardi, uscite), compiti ed eventi. Tutto resta solo su questo dispositivo.</div>
      <div class="segmented scroll-x studio-tabs" style="margin:0 0 16px">
        ${DATI_TABS.map(([k, l]) => `<button class="${tab === k ? 'on' : ''}" data-act="dati-tab" data-v="${k}">${l}</button>`).join('')}
      </div>
      ${tab === 'profilo' ? htmlDatiProfilo()
        : tab === 'presenze' ? htmlDatiPresenze()
        : tab === 'voti' ? htmlDatiVoti()
        : tab === 'compiti' ? htmlDatiCompiti()
        : htmlDatiEventi()}
    </div>
  `;
}

function htmlDatiProfilo() {
  return `
    <div class="form-card" style="margin:0">
      <label class="field-label" for="dato-nome">Nome e cognome</label>
      <input class="text-input" id="dato-nome" data-input="dati-nome" maxlength="40" value="${esc(DATA.nome || '')}" placeholder="Il tuo nome" />
      <label class="field-label" for="dato-scuola" style="margin-top:12px">Scuola</label>
      <input class="text-input" id="dato-scuola" data-input="dati-scuola" maxlength="60" value="${esc(DATA.scuola || '')}" placeholder="Es. Liceo Scientifico Galileo Galilei" />
      <label class="field-label" for="dato-classe" style="margin-top:12px">Classe</label>
      <input class="text-input" id="dato-classe" data-input="dati-classe" maxlength="30" value="${esc(DATA.classe || '')}" placeholder="Es. 4B" />
      <p class="muted tiny" style="margin:12px 2px 0;line-height:1.5">Questi dati compaiono in home. Il soprannome si imposta in Personalizza → Account.</p>
    </div>
    <div class="section-head" style="margin-top:20px"><h2>Anteprima</h2></div>
    <div class="list-card" style="margin:0">
      <div class="row">
        <div class="b-icon" style="width:42px;height:42px;border-radius:13px;display:grid;place-items:center;background:var(--accent-soft);font-size:20px">👤</div>
        <div class="grow">
          <div class="title">${esc(DATA.nome || 'Il tuo nome')}</div>
          <div class="sub">${esc([DATA.classe, DATA.scuola].filter(Boolean).join(' · ') || 'Classe e scuola non impostate')}</div>
        </div>
      </div>
    </div>
  `;
}

function htmlDatiPresenze() {
  const list = (DATA.presenze || []).slice().sort((a, b) => String(b.data || '').localeCompare(String(a.data || '')));
  return `
    <div class="form-card" style="margin:0">
      <div class="field-label">Nuova voce</div>
      <div class="rowflex" style="gap:8px;flex-wrap:wrap">
        <select class="select" id="dato-pres-tipo" style="flex:1;min-width:112px">
          <option value="Assenza">Assenza</option>
          <option value="Ritardo">Ritardo</option>
          <option value="Uscita">Uscita</option>
        </select>
        <input class="text-input" type="date" id="dato-pres-data" value="${oggiISO()}" style="flex:1;min-width:130px;width:auto" />
      </div>
      <input class="text-input" id="dato-pres-nota" maxlength="80" placeholder="Nota (facoltativa)" style="margin-top:8px" />
      <label class="check-row" style="margin:11px 0"><input type="checkbox" id="dato-pres-giust" /> Già giustificata</label>
      <button class="btn small" data-act="dati-add-presenza" style="width:100%">Aggiungi presenza</button>
    </div>
    <div class="section-head" style="margin-top:20px"><h2>Registrate</h2><span class="muted tiny">${list.length}</span></div>
    <div class="list-card" style="margin:0">
      ${list.length ? list.map((p) => `<div class="row">
        <div class="grow">
          <div class="title">${esc(p.tipo)}</div>
          <div class="sub">${fmtDataLunga(p.data)}${p.nota ? ' · ' + esc(p.nota) : ''}</div>
        </div>
        <button class="pill ${p.giustificata ? '' : 'on'}" data-act="dato-giust" data-id="${esc(p.id)}">${p.giustificata ? 'giustificata' : 'da giustificare'}</button>
        ${iconaEliminaDato('presenze', p.id)}
      </div>`).join('') : `<div class="row"><div class="grow"><div class="sub">Nessuna voce. Aggiungine una qui sopra.</div></div></div>`}
    </div>
  `;
}

function htmlDatiVoti() {
  const materie = (DATA.materie || []).slice().sort((a, b) => a.nome.localeCompare(b.nome));
  const voti = (DATA.voti || []).slice().sort((a, b) => String(b.data || '').localeCompare(String(a.data || '')));
  return `
    ${state.settings.mediaDelleMedie ? `<div class="demo-banner" style="margin:0 0 12px"><span>La media in home usa il valore DiDiUP</span><span class="grow"></span><button data-act="dati-media" data-v="0">Usa i miei voti</button></div>` : ''}
    <div class="form-card" style="margin:0">
      <div class="field-label">Nuovo voto</div>
      <select class="select" id="dato-voto-materia" style="width:100%">
        ${materie.map((m) => `<option value="${esc(m.pk)}">${esc(m.nome)}</option>`).join('')}
        <option value="__nuova">+ Nuova materia…</option>
      </select>
      <input class="text-input" id="dato-voto-nuova" maxlength="40" placeholder="Nome nuova materia (opzionale)" style="margin-top:8px" />
      <div class="rowflex" style="margin-top:8px;gap:8px">
        <input class="text-input" id="dato-voto-numero" type="text" inputmode="decimal" autocomplete="off" placeholder="Voto (es. 8 o 7,5)" style="flex:1;min-width:0;width:auto" />
        <input class="text-input" id="dato-voto-data" type="date" value="${oggiISO()}" style="flex:1;min-width:0;width:auto" />
      </div>
      <input class="text-input" id="dato-voto-prova" maxlength="40" placeholder="Tipo di prova" value="Verifica" style="margin-top:8px" />
      <label class="check-row" style="margin:11px 0"><input type="checkbox" id="dato-voto-nomedia" /> Non conta nella media</label>
      <button class="btn small" data-act="dati-add-voto" style="width:100%">Aggiungi voto</button>
    </div>
    <div class="section-head" style="margin-top:20px"><h2>Tutti i voti</h2><span class="muted tiny">${voti.length}</span></div>
    <div class="list-card" style="margin:0">
      ${voti.length ? voti.map((v) => `<div class="row">
        ${votoBadge(v)}
        <div class="grow">
          <div class="title">${esc(v.desMateria)}</div>
          <div class="sub">${esc(v.prova || 'Prova')} · ${fmtData(v.data)}${v.faMenoMedia ? ' · no media' : ''}</div>
        </div>
        ${iconaEliminaDato('voti', v.id)}
      </div>`).join('') : `<div class="row"><div class="grow"><div class="sub">Nessun voto. Aggiungine uno qui sopra.</div></div></div>`}
    </div>
  `;
}

function htmlDatiCompiti() {
  const list = (DATA.compiti || []).slice().sort((a, b) => String(a.consegna || '').localeCompare(String(b.consegna || '')));
  return `
    <div class="form-card" style="margin:0">
      <div class="field-label">Nuovo compito</div>
      <input class="text-input" id="dato-compito-materia" maxlength="40" placeholder="Materia (es. Matematica)" />
      <input class="text-input" id="dato-compito-testo" maxlength="120" placeholder="Compito (es. Esercizi pag. 214)" style="margin-top:8px" />
      <div class="rowflex" style="margin-top:8px;gap:8px">
        <input class="text-input" id="dato-compito-data" type="date" value="${oggiISO()}" style="flex:1;min-width:0;width:auto" />
        <button class="btn small" data-act="dati-add-compito">Aggiungi</button>
      </div>
    </div>
    <div class="section-head" style="margin-top:20px"><h2>Assegnati</h2><span class="muted tiny">${list.length}</span></div>
    <div class="list-card" style="margin:0">
      ${list.length ? list.map((c) => `<div class="row">
        <div class="grow">
          <div class="title">${esc(c.materia || 'Compito')}</div>
          <div class="sub">${esc(c.testo || '')} · ${fmtData(c.consegna)}</div>
        </div>
        ${iconaEliminaDato('compiti', c.id)}
      </div>`).join('') : `<div class="row"><div class="grow"><div class="sub">Nessun compito. Aggiungine uno qui sopra.</div></div></div>`}
    </div>
  `;
}

function htmlDatiEventi() {
  const list = (DATA.eventi || []).slice().sort((a, b) => String(a.data || '').localeCompare(String(b.data || '')));
  const tipi = ['Evento', 'Verifica', 'Interrogazione', 'Compito', 'Gita', 'Uscita'];
  return `
    <div class="form-card" style="margin:0">
      <div class="field-label">Nuovo evento</div>
      <input class="text-input" id="dato-evento-titolo" maxlength="80" placeholder="Titolo (es. Uscita al museo)" />
      <div class="rowflex" style="margin-top:8px;gap:8px;flex-wrap:wrap">
        <input class="text-input" id="dato-evento-data" type="date" value="${state.datiEventoData || oggiISO()}" style="flex:1;min-width:130px;width:auto" />
        <select class="select" id="dato-evento-tipo" style="flex:1;min-width:112px">
          ${tipi.map((t) => `<option value="${t}">${t}</option>`).join('')}
        </select>
      </div>
      <input class="text-input" id="dato-evento-materia" maxlength="40" placeholder="Materia (facoltativa)" style="margin-top:8px" />
      <button class="btn small" data-act="dati-add-evento" style="width:100%;margin-top:10px">Aggiungi evento</button>
    </div>
    <div class="section-head" style="margin-top:20px"><h2>In calendario</h2><span class="muted tiny">${list.length}</span></div>
    <div class="list-card" style="margin:0">
      ${list.length ? list.map((e) => `<div class="row">
        <div class="grow">
          <div class="title">${esc(e.titolo)}</div>
          <div class="sub">${fmtDataLunga(e.data)} · ${esc(e.tipo || 'Evento')}${e.materia ? ' · ' + esc(e.materia) : ''}</div>
        </div>
        ${iconaEliminaDato('eventi', e.id)}
      </div>`).join('') : `<div class="row"><div class="grow"><div class="sub">Nessun evento. Aggiungine uno qui sopra.</div></div></div>`}
    </div>
  `;
}

/* ---------------- Azioni inserimento manuale ---------------- */

function aggiungiPresenzaManuale() {
  const tipo = document.getElementById('dato-pres-tipo')?.value || 'Assenza';
  const data = document.getElementById('dato-pres-data')?.value || oggiISO();
  const nota = (document.getElementById('dato-pres-nota')?.value || '').trim();
  const giustificata = !!document.getElementById('dato-pres-giust')?.checked;
  DATA.presenze = Array.isArray(DATA.presenze) ? DATA.presenze : [];
  DATA.presenze.unshift({ id: nuovoIdDato('pres'), tipo, data, giustificata, nota });
  salvaDatiManuali();
  state.datiTab = 'presenze';
  renderOverlay();
  renderScreens(true);
  toast('Presenza aggiunta');
}

function aggiungiVotoManuale() {
  const eraDemo = !esisteImport();
  const sel = document.getElementById('dato-voto-materia');
  const nuova = (document.getElementById('dato-voto-nuova')?.value || '').trim();
  const raw = (document.getElementById('dato-voto-numero')?.value || '').replace(',', '.');
  const numero = Number(raw);
  if (!raw || Number.isNaN(numero) || numero < 0 || numero > 10) {
    toast('Inserisci un voto tra 0 e 10');
    return;
  }
  let pk = sel?.value || '';
  let nome = '';
  DATA.materie = Array.isArray(DATA.materie) ? DATA.materie : [];
  if (nuova) {
    const esistente = DATA.materie.find((m) => m.nome.trim().toLowerCase() === nuova.toLowerCase());
    if (esistente) {
      pk = esistente.pk;
      nome = esistente.nome;
    } else {
      nome = nuova;
      pk = nuovoIdMateria(nuova);
      const colori = ['#5E5CE6', '#FF375F', '#0A84FF', '#FF9F0A', '#30D158', '#BF5AF2'];
      DATA.materie.push({ pk, nome, faMedia: true, colore: [colori[DATA.materie.length % colori.length], '#1C1C22'] });
    }
  } else {
    const materia = (DATA.materie || []).find((m) => m.pk === pk);
    if (!materia) { toast('Scegli o scrivi una materia'); return; }
    nome = materia.nome;
  }
  const data = document.getElementById('dato-voto-data')?.value || oggiISO();
  const prova = (document.getElementById('dato-voto-prova')?.value || 'Verifica').trim() || 'Verifica';
  const faMenoMedia = !!document.getElementById('dato-voto-nomedia')?.checked;
  const mese = Number(data.slice(5, 7));
  const periodo = mese >= 8 || mese === 1 ? (mese >= 8 ? '1Q' : '2Q') : '2Q';
  DATA.voti = Array.isArray(DATA.voti) ? DATA.voti : [];
  DATA.voti.push({
    id: nuovoIdDato('voto'),
    pkMateria: pk,
    desMateria: nome,
    numero,
    prova,
    argomento: '',
    tipo: '',
    data,
    docente: '',
    commento: '',
    faMenoMedia,
    periodo,
    manuale: true,
  });
  const primoInserimento = eraDemo && !loadArgoSession()?.refreshToken && state.settings.mediaDelleMedie;
  salvaDatiManuali();
  if (primoInserimento) {
    state.settings.mediaDelleMedie = false;
    saveState();
    toast('Voto aggiunto · media calcolata dai tuoi voti');
  } else {
    toast('Voto aggiunto');
  }
  state.datiTab = 'voti';
  renderOverlay();
  renderScreens(true);
  aggiornaBadgeBuste();
}

function aggiungiCompitoManuale() {
  const materia = (document.getElementById('dato-compito-materia')?.value || '').trim();
  const testo = (document.getElementById('dato-compito-testo')?.value || '').trim();
  if (!testo) { toast('Scrivi il compito da svolgere'); return; }
  const consegna = document.getElementById('dato-compito-data')?.value || oggiISO();
  DATA.compiti = Array.isArray(DATA.compiti) ? DATA.compiti : [];
  DATA.compiti.push({ id: nuovoIdDato('compito'), materia: materia || 'Compito', testo, consegna });
  salvaDatiManuali();
  state.datiTab = 'compiti';
  renderOverlay();
  renderScreens(true);
  toast('Compito aggiunto');
}

function aggiungiEventoManuale() {
  const titolo = (document.getElementById('dato-evento-titolo')?.value || '').trim();
  if (!titolo) { toast('Scrivi il titolo dell’evento'); return; }
  const data = document.getElementById('dato-evento-data')?.value || state.datiEventoData || oggiISO();
  const tipo = document.getElementById('dato-evento-tipo')?.value || 'Evento';
  const materia = (document.getElementById('dato-evento-materia')?.value || '').trim();
  DATA.eventi = Array.isArray(DATA.eventi) ? DATA.eventi : [];
  DATA.eventi.push({ id: nuovoIdDato('evento'), titolo, data, tipo, materia });
  salvaDatiManuali();
  if (state.datiRitorno === 'calendario') {
    state.calGiorno = data;
    state.calMese = data.slice(0, 7);
    state.datiRitorno = null;
    state.datiEventoData = null;
    openOverlay('calendario');
    toast('Evento aggiunto al calendario');
    return;
  }
  state.datiTab = 'eventi';
  renderOverlay();
  renderScreens(true);
  toast('Evento aggiunto');
}

function toggleGiustificataDato(id) {
  const p = (DATA.presenze || []).find((x) => String(x.id) === String(id));
  if (!p) return;
  p.giustificata = !p.giustificata;
  salvaDatiManuali();
  renderOverlay();
  renderScreens(true);
}

/* ---------------- Presenze ---------------- */

function htmlPresenze() {
  const filtro = state.presFiltro || 'Tutti';
  const tutte = DATA.presenze || [];
  const list = filtro === 'Tutti' ? tutte : tutte.filter((p) => p.tipo === filtro);
  const stat = {
    Assenze: tutte.filter((p) => p.tipo === 'Assenza').length,
    Ritardi: tutte.filter((p) => p.tipo === 'Ritardo').length,
    Uscite: tutte.filter((p) => p.tipo === 'Uscita').length,
  };
  return `
    ${sheetHead('Presenze')}
    <div class="sheet-body">
      <div class="sheet-title">Presenze</div>
      <div class="sheet-sub">Assenze, ritardi e uscite.</div>
      <div class="hero-row" style="margin:0 0 14px">
        ${Object.entries(stat).map(([k, v]) => `<div class="mini"><div class="k">${k}</div><div class="v">${v}</div></div>`).join('')}
      </div>
      <button class="btn small ghost" data-act="dati" data-v="presenze" style="margin:0 0 12px">+ Aggiungi a mano</button>
      <div class="chip-scroll" style="padding:0 0 12px">
        ${['Tutti', 'Assenza', 'Ritardo', 'Uscita'].map((t) => `<button class="chip ${filtro === t ? 'active' : ''}" data-act="pres-filtro" data-v="${t}">${t === 'Tutti' ? 'Tutti' : t + 'e'}</button>`).join('')}
      </div>
      <div class="list-card" style="margin:0">
        ${list.length ? list.map((p) => `<div class="row">
          <div class="grow">
            <div class="title">${esc(p.tipo)}</div>
            <div class="sub">${fmtDataLunga(p.data)}${p.nota ? ' · ' + esc(p.nota) : ''}</div>
          </div>
          <span class="pill ${p.giustificata ? '' : 'on'}">${p.giustificata ? 'giustificata' : 'da giustificare'}</span>
        </div>`).join('') : `<div class="row"><div class="grow"><div class="sub">Nessuna voce.</div></div></div>`}
      </div>
    </div>
  `;
}

/* ---------------- Eventi ---------------- */

function htmlEventi() {
  const eventi = (DATA.eventi || []).slice().sort((a, b) => a.data.localeCompare(b.data));
  const prossimi = eventi.filter((e) => giorniA(e.data) >= 0);
  const oggi = prossimi.filter((e) => giorniA(e.data) === 0).length;
  const sette = prossimi.filter((e) => giorniA(e.data) <= 7).length;
  const compiti = (DATA.compiti || []).filter((c) => giorniA(c.consegna) >= 0).length;
  const daGiust = (DATA.presenze || []).filter((p) => !p.giustificata).length;
  const next = prossimi[0];
  const gruppi = new Map();
  prossimi.forEach((e) => {
    const k = giornoRelativo(e.data);
    if (!gruppi.has(k)) gruppi.set(k, []);
    gruppi.get(k).push(e);
  });
  return `
    ${sheetHead('Eventi')}
    <div class="sheet-body">
      <div class="sheet-title">Eventi</div>
      <div class="sheet-sub">Il tuo calendario scolastico.</div>
      <div class="hero-row" style="margin:0 0 14px">
        <div class="mini"><div class="k">Oggi</div><div class="v">${oggi}</div></div>
        <div class="mini"><div class="k">7 giorni</div><div class="v">${sette}</div></div>
        <div class="mini"><div class="k">Compiti</div><div class="v">${compiti}</div></div>
        <div class="mini"><div class="k">Da giust.</div><div class="v">${daGiust}</div></div>
      </div>
      <div class="rowflex" style="margin:0 0 12px;gap:8px">
        <button class="btn small ghost" data-act="calendario">🗓️ Apri calendario</button>
        <button class="btn small ghost" data-act="dati" data-v="eventi">+ Aggiungi evento</button>
      </div>
      ${next ? `<div class="hero" style="margin:0 0 8px">
        <div class="eyebrow">PROSSIMO IMPEGNO</div>
        <div style="font-size:24px;font-weight:800;letter-spacing:-.8px;margin-top:6px">${esc(next.titolo)}</div>
        <div class="meta" style="margin-top:4px">${esc(next.materia || next.tipo)} · ${esc(giornoRelativo(next.data))} ${fmtData(next.data)}</div>
      </div>` : ''}
      ${[...gruppi.entries()].map(([giorno, list]) => `
        <div class="tl-group" style="margin-top:14px">
          <div class="tl-day" style="padding-left:2px">${esc(giorno)}</div>
          <div class="list-card" style="margin:0">
            ${list.map((e) => `<div class="row">
              <div class="grow"><div class="title">${esc(e.titolo)}</div><div class="sub">${esc(e.materia || e.tipo)}</div></div>
              <span class="trail">${esc(e.tipo)}</span>
            </div>`).join('')}
          </div>
        </div>`).join('')}
      <button class="list-card" style="margin:16px 0 0;display:flex;align-items:center;gap:12px;padding:14px 16px;width:100%;text-align:left" data-act="attendance">
        <div style="font-size:22px">🕐</div>
        <div class="grow"><div class="title">Presenze</div><div class="sub">${daGiust ? `${daGiust} voci da giustificare` : 'Tutto in ordine'}</div></div>
        ${icona('chev')}
      </button>
    </div>
  `;
}

/* ---------------- Bacheca ---------------- */

function htmlBacheca() {
  const list = (DATA.bacheca || []).slice().sort((a, b) => b.data.localeCompare(a.data));
  const letta = (b) => !!(b.letta || state.letti?.[b.id]);
  const nonLette = list.filter((b) => !letta(b)).length;
  return `
    ${sheetHead('Bacheca')}
    <div class="sheet-body">
      <div class="sheet-title">Bacheca</div>
      <div class="sheet-sub">Comunicazioni e circolari.</div>
      ${nonLette ? `<div class="demo-banner" style="margin:0 0 14px">${nonLette} comunicazion${nonLette === 1 ? 'e' : 'i'} da leggere</div>` : ''}
      <div class="stack">
        ${list.map((b) => `
          <div class="settings-group" style="margin:0">
            <div class="box" style="padding:16px">
              <div class="rowflex">
                <div class="grow">
                  <div class="title" style="font-size:14px">${esc(b.autore || 'Scuola')}</div>
                  <div class="sub">${fmtData(b.data)} · ${esc(b.categoria)}</div>
                </div>
                ${!letta(b) ? '<span class="pill on">da leggere</span>' : '<span class="pill">letta</span>'}
              </div>
              <div style="font-size:13.5px;line-height:1.5;color:var(--text-2);margin-top:10px;white-space:normal">${esc(b.messaggio)}</div>
              ${!letta(b) ? `<button class="btn ghost" style="margin-top:12px;padding:9px" data-act="bacheca-letta" data-id="${esc(b.id)}">Segna come letta</button>` : ''}
            </div>
          </div>`).join('')}
      </div>
    </div>
  `;
}

/* ---------------- Dettaglio materia ---------------- */

function htmlMateria(pk) {
  const m = (DATA.materie || []).find((x) => x.pk === pk);
  if (!m) return sheetHead('Materia');
  const voti = (DATA.voti || []).filter((v) => materiaDi(v).pk === pk);
  const media = calcolaMedia(voti, state.settings.mediaDelleMedie, null);
  const insuff = voti.filter((v) => !v.faMenoMedia && Number(v.numero) < 6).length;
  const ecc = voti.filter((v) => Number(v.numero) >= 9).length;
  const R = 34, C = 2 * Math.PI * R;
  const pct = media == null ? 0 : clamp(media / 10, 0, 1);
  return `
    ${sheetHead(m.nome)}
    <div class="sheet-body">
      <div class="hero" style="margin:0 0 18px;background:${gradienteMateria(m)};min-height:170px;display:flex;align-items:flex-end">
        <div>
          <div class="eyebrow" style="color:rgba(255,255,255,.7)">${voti.length} VOTI · ${m.faMedia === false ? 'NON IN MEDIA' : 'IN MEDIA'}</div>
          <div style="font-size:30px;font-weight:800;letter-spacing:-1px;color:#fff;margin-top:4px">${esc(m.nome)}</div>
          <div style="color:rgba(255,255,255,.75);font-size:13px;margin-top:2px">media ${fmt(media)}</div>
        </div>
        <div style="flex:1"></div>
        <svg width="86" height="86" viewBox="0 0 86 86">
          <circle cx="43" cy="43" r="${R}" fill="none" stroke="rgba(255,255,255,.25)" stroke-width="7"/>
          <circle cx="43" cy="43" r="${R}" fill="none" stroke="#fff" stroke-width="7" stroke-linecap="round"
            stroke-dasharray="${C}" stroke-dashoffset="${C * (1 - pct)}" transform="rotate(-90 43 43)"/>
          <text x="43" y="49" text-anchor="middle" fill="#fff" font-size="19" font-weight="800">${media == null ? '—' : fmt(media)}</text>
        </svg>
      </div>
      <div class="list-card" style="margin:0">
        ${voti.slice().sort((a, b) => (b.data || '').localeCompare(a.data || '')).map((v) => `<div class="row" data-act="reveal" data-key="${esc(chiaveCarta(v))}">
          ${votoBadge(v)}
          <div class="grow">
            <div class="title">${esc(v.prova)}${v.argomento ? ' · ' + esc(v.argomento) : ''}</div>
            <div class="sub">${fmtData(v.data)} · ${esc(v.tipo)}${v.commento ? ' · ' + esc(v.commento) : ''}</div>
          </div>
        </div>`).join('')}
      </div>
      <div class="center muted tiny" style="margin-top:14px">${insuff} insufficienze · ${ecc} eccellenze</div>
    </div>
  `;
}

/* ---------------- Buste / reveal ---------------- */

function preparaReveal(chiavi, modalita, stage = 'pack') {
  state.revealQueue = chiavi.slice();
  state.revealIndex = 0;
  state.revealFlipped = false;
  state.revealStage = stage;
  state.revealGains = [];
  state.revealModo = modalita || 'pack';
  state.revealLivelloPrima = livello();
  state.revealEraAperta = {};
  tutteCarte().forEach((c) => { if (state.progress.aperte[c.chiave]) state.revealEraAperta[c.chiave] = true; });
  renderReveal();
  $('#reveal').classList.add('open');
  document.body.style.overflow = 'hidden';
}

function apriPacchetto(indice = 0) {
  const buste = busteDisponibili();
  if (!buste.length) { toast('Nessuna carta da aprire'); return; }
  const b = buste[indice] || buste[0];
  preparaReveal(b.chiavi, 'pack', 'pack');
}

function apriCarta(key) {
  const carta = tutteCarte().find((c) => c.chiave === key);
  if (!carta) return;
  preparaReveal([key], 'single', 'cards');
  // Se la carta è già in raccolta la mostriamo subito
  state.revealFlipped = !!state.progress.aperte[key];
  renderReveal();
}

function apriTutte() {
  const chiuse = carteChiuse();
  if (!chiuse.length) { toast('Nessuna carta da aprire'); return; }
  preparaReveal(chiuse.map((c) => c.chiave), 'all', 'pack');
}

function apriBustaGiornaliera() {
  const oggi = oggiISO();
  if (state.progress.bustaGiorno === oggi) { toast('Busta di oggi già aperta'); return; }
  const ieri = new Date(Date.now() - 86400000).toISOString().slice(0, 10);
  state.progress.streakBuste = state.progress.ultimoGiornoBusta === ieri
    ? (state.progress.streakBuste || 0) + 1
    : 1;
  state.progress.ultimoGiornoBusta = oggi;
  state.progress.bustaGiorno = oggi;

  const chiuse = carteChiuse();
  if (!chiuse.length) {
    state.progress.xpExtra = (state.progress.xpExtra || 0) + 40;
    saveState();
    toast('Nessuna carta nuova · +40 XP');
    renderScreens();
    aggiornaBadgeBuste();
    return;
  }
  saveState();
  preparaReveal([chiuse[0].chiave], 'daily', 'pack');
}

function renderReveal() {
  const box = $('#reveal-card');
  if (!box) return;
  const stage = state.revealStage || 'cards';
  if (stage === 'summary') { box.innerHTML = htmlRiepilogo(); return; }
  if (stage === 'pack') { box.innerHTML = htmlBustaChiusa(); return; }

  const key = state.revealQueue?.[state.revealIndex];
  const carta = tutteCarte().find((c) => c.chiave === key);
  if (!carta) { chiudiReveal(); return; }
  box.innerHTML = state.revealFlipped ? htmlCartaRivelata(carta) : htmlCartaCoperta(carta);
}

function htmlBustaChiusa() {
  const n = state.revealQueue?.length || 1;
  const raritaMax = (state.revealQueue || [])
    .map((k) => tutteCarte().find((c) => c.chiave === k)?.rarita)
    .filter(Boolean)
    .reduce((best, r) => (!best || (ORDINE_RARITA[r.classe] || 0) > (ORDINE_RARITA[best.classe] || 0) ? r : best), null);
  const colore = raritaMax?.colore || 'var(--accent)';
  return `
    <div class="rev-kicker">${state.revealModo === 'daily' ? 'BUSTA DEL GIORNO' : 'NUOVO PACCHETTO'}</div>
    <div class="rev-title">${n === 1 ? 'Una carta ti aspetta' : `${n} carte dentro`}</div>
    <div class="rev-stage">
      <div class="rev-aura" style="--rar:${colore}"></div>
      <button class="rev-booster" data-act="reveal-tear" style="--rar:${colore}">
        <span class="rev-booster-glow"></span>
        <span class="rev-booster-art">🎴</span>
        <span class="rev-booster-count">${n}</span>
      </button>
    </div>
    <div class="rev-hint">Tocca per scartare</div>
    <div class="rev-actions">
      <button class="btn" data-act="reveal-tear">Scarta</button>
      <button class="btn ghost" data-act="reveal-close">Più tardi</button>
    </div>
  `;
}

function htmlCartaCoperta(carta) {
  const i = state.revealIndex, n = state.revealQueue.length;
  return `
    ${puntiReveal()}
    <div class="rev-kicker">CARTA ${i + 1} DI ${n}</div>
    <div class="rev-stage">
      <button class="rev-back" data-act="reveal-flip" style="--rar:${carta.rarita.colore}">
        <span class="rev-back-pattern"></span>
        <span class="rev-back-logo">glass<span>UP</span></span>
      </button>
    </div>
    <div class="rev-hint">Tocca per girare la carta</div>
    <div class="rev-actions">
      <button class="btn" data-act="reveal-flip">Gira la carta</button>
      <button class="btn ghost" data-act="reveal-skip">Apri tutte</button>
    </div>
  `;
}

function htmlCartaRivelata(carta) {
  const i = state.revealIndex, n = state.revealQueue.length;
  const aperta = !!state.revealEraAperta?.[carta.chiave];
  const m = materiaDi(carta);
  const ultima = i + 1 >= n;
  return `
    ${puntiReveal()}
    <div class="rev-kicker">${aperta ? 'GIÀ IN RACCOLTA' : `CARTA ${i + 1} DI ${n}`}</div>
    <div class="rev-stage">
      <div class="rev-flip-in" style="--rar:${carta.rarita.colore}">
        <div class="glow-card holo" style="--rar:${carta.rarita.colore};background:${gradienteMateria(m)};border-color:${carta.rarita.colore}">
          <span class="holo-sheen"></span>
          <span class="gc-voto">${esc(votoVisibile(carta))}</span>
          <span class="gc-mat">${esc(m.nome)}</span>
          <span class="gc-rar" style="color:${carta.rarita.colore}">${carta.rarita.emoji} ${carta.rarita.nome}</span>
        </div>
      </div>
      ${(ORDINE_RARITA[carta.rarita.classe] || 0) >= 4 ? `<div class="rev-rays" style="--rar:${carta.rarita.colore}" aria-hidden="true"></div>` : ''}
    </div>
    <span class="rarity-chip" style="background:${carta.rarita.colore}22;color:${carta.rarita.colore}">
      ${carta.rarita.emoji} ${carta.rarita.nome.toUpperCase()} ${aperta ? '' : `· +${carta.rarita.xp} XP`}
    </span>
    <div class="rev-materia">${esc(carta.desMateria)}</div>
    <div class="rev-prova">${esc(carta.prova)} · ${fmtData(carta.data)} ${carta.docente ? '· ' + esc(carta.docente) : ''}</div>
    ${carta.commento ? `<div class="rev-comment">${esc(carta.commento)}</div>` : ''}
    <div class="rev-actions">
      ${ultima
        ? `<button class="btn" data-act="reveal-summary">${n > 1 ? 'Riepilogo' : 'Fine'}</button>`
        : `<button class="btn" data-act="reveal-next">Prossima carta</button>`}
      <button class="btn ghost" data-act="${ultima ? 'reveal-close' : 'reveal-skip'}">${ultima ? 'Chiudi' : 'Apri tutte'}</button>
    </div>
  `;
}

function puntiReveal() {
  const n = state.revealQueue?.length || 0;
  if (n <= 1) return '';
  return `<div class="rev-dots">${Array.from({ length: n }, (_, k) => {
    const kk = state.revealQueue[k];
    const fatta = k < state.revealIndex || (k === state.revealIndex && state.revealFlipped);
    const attiva = k === state.revealIndex;
    const rar = tutteCarte().find((c) => c.chiave === kk)?.rarita;
    return `<i class="${fatta ? 'done' : ''} ${attiva ? 'on' : ''}" style="--rar:${rar?.colore || 'var(--accent)'}"></i>`;
  }).join('')}</div>`;
}

function htmlRiepilogo() {
  const gains = state.revealGains || [];
  const xp = gains.reduce((s, g) => s + g.xp, 0);
  const lvPrima = state.revealLivelloPrima || 1;
  const lvDopo = livello();
  const salito = lvDopo > lvPrima;
  const rimaste = carteChiuse().length;
  return `
    <div class="rev-kicker">PACCHETTO APERTO</div>
    <div class="rev-title">${gains.length ? `+${xp} XP` : 'Nessuna novità'}</div>
    ${salito ? `<div class="levelup">⬆️ Livello ${lvDopo} · ${titoloLivello(lvDopo)}</div>` : ''}
    <div class="summary-list">
      ${gains.map((g) => {
        const c = tutteCarte().find((x) => x.chiave === g.chiave);
        return c ? `<div class="summary-row">
          <span class="sr-dot" style="background:${c.rarita.colore}"></span>
          <span class="grow">${esc(c.desMateria)} <b style="color:${c.rarita.colore}">${esc(votoVisibile(c))}</b></span>
          <span class="sr-xp">+${g.xp}</span>
        </div>` : '';
      }).join('')}
    </div>
    <div class="rev-actions">
      ${rimaste ? `<button class="btn" data-act="open-next-pack">Apri un altro pacchetto</button>` : ''}
      <button class="btn ${rimaste ? 'ghost' : ''}" data-act="reveal-close">Torna alla raccolta</button>
    </div>
  `;
}

function rivelaCarta() {
  const key = state.revealQueue?.[state.revealIndex];
  if (!key) return;
  const carta = tutteCarte().find((c) => c.chiave === key);
  if (!carta) return;
  const eraAperta = !!state.progress.aperte[key];
  if (!eraAperta) {
    state.progress.aperte[key] = true;
    state.progress.carteTotali = (state.progress.carteTotali || 0) + 1;
    if ((ORDINE_RARITA[carta.rarita.classe] || 0) >= 3) state.progress.pity = 0;
    else state.progress.pity = (state.progress.pity || 0) + 1;
    state.revealGains.push({ chiave: key, xp: carta.rarita.xp });
    saveState();
  }
  state.revealFlipped = true;
  renderReveal();
  fxRarita(carta.rarita);
  haptic();
  renderScreens();
  aggiornaBadgeBuste();
}

function fxRarita(rarita) {
  const ordine = ORDINE_RARITA[rarita.classe] || 1;
  if (ordine >= 4) {
    confetti();
    if (navigator.vibrate && state.settings.aptica) navigator.vibrate([12, 60, 12, 60, 20]);
  } else if (ordine === 3) {
    if (navigator.vibrate && state.settings.aptica) navigator.vibrate([10, 40, 10]);
  }
}

function prossimaCarta() {
  state.revealIndex++;
  state.revealFlipped = false;
  const key = state.revealQueue?.[state.revealIndex];
  if (key && state.progress.aperte[key] && state.revealModo !== 'single') state.revealFlipped = true;
  renderReveal();
}

function apriTutteRimanenti() {
  let guardia = 0;
  while (state.revealIndex < state.revealQueue.length && guardia++ < 200) {
    const key = state.revealQueue[state.revealIndex];
    if (key && !state.progress.aperte[key]) {
      const carta = tutteCarte().find((c) => c.chiave === key);
      if (carta) {
        state.progress.aperte[key] = true;
        state.progress.carteTotali = (state.progress.carteTotali || 0) + 1;
        state.revealGains.push({ chiave: key, xp: carta.rarita.xp });
      }
    }
    state.revealIndex++;
  }
  saveState();
  state.revealStage = 'summary';
  renderReveal();
  confetti();
  renderScreens();
  aggiornaBadgeBuste();
}

function mostraRiepilogo() {
  state.revealStage = 'summary';
  renderReveal();
}

function chiudiReveal() {
  $('#reveal')?.classList.remove('open');
  state.revealQueue = null;
  state.revealIndex = 0;
  state.revealFlipped = false;
  state.revealStage = 'cards';
  state.revealGains = [];
  document.body.style.overflow = '';
  renderScreens();
  aggiornaBadgeBuste();
}

/* ---------------- Collega il registro ---------------- */

function codiceBookmarklet() {
  const c = [
    "(function(){",
    "var out={app:'glassUP',versione:'web-link',voti:[],materie:[]};var mats={};",
    "function T(e){return((e&&(e.innerText||e.textContent))||'').trim();}",
    "function iso(s){var m=(s||'').match(/(\\d{1,2})[\\/.-](\\d{1,2})[\\/.-](\\d{2,4})/);if(!m)return new Date().toISOString().slice(0,10);var y=m[3].length===2?'20'+m[3]:m[3];return y+'-'+('0'+m[2]).slice(-2)+'-'+('0'+m[1]).slice(-2);}",
    "var tb=document.querySelectorAll('table');",
    "for(var ti=0;ti<tb.length;ti++){var rows=tb[ti].rows;if(!rows||rows.length<2)continue;",
    "var cols=[];for(var c=0;c<rows[0].cells.length;c++)cols.push(T(rows[0].cells[c]).toLowerCase());",
    "function f(re){for(var i=0;i<cols.length;i++){if(re.test(cols[i]))return i;}return -1;}",
    "var iM=f(/materia|disciplina/),iV=f(/voto|valutazione|esito/),iD=f(/data/),iP=f(/descrizione|prova|argomento|tipologia|attivit/),iT=f(/tipo/);",
    "if(iV<0)continue;",
    "for(var r=1;r<rows.length;r++){var cs=rows[r].cells;if(!cs||cs.length<=iV)continue;",
    "var raw=T(cs[iV]).replace(',','.');var num=parseFloat(raw.replace(/[^\\d.]/g,''));",
    "if(isNaN(num)||num<1||num>10)continue;var mat=iM>=0?T(cs[iM]):'';",
    "out.voti.push({desMateria:mat,numero:num,prova:iP>=0?T(cs[iP]):'Voto',tipo:iT>=0?T(cs[iT]):'',data:iso(iD>=0?T(cs[iD]):''),faMenoMedia:false});",
    "if(mat&&!mats[mat])mats[mat]=1;}}",
    "if(!out.voti.length){alert('Qui non ci sono voti. Apri la sezione Voti del registro e tocca di nuovo il segnalibro.');return;}",
    "out.materie=Object.keys(mats).map(function(n){return{pk:n,nome:n,faMedia:true};});",
    "var mv=document.body.innerText.match(/media[^\\d]{0,25}(\\d{1,2}[.,]\\d{1,2})/i);if(mv)out.mediaGenerale=parseFloat(mv[1].replace(',','.'));",
    "var s=JSON.stringify(out);",
    "function ok(){alert('Fatto: '+out.voti.length+' voti copiati. Ora apri glassUP e incolla in Collega il registro.');}",
    "if(navigator.clipboard&&navigator.clipboard.writeText){navigator.clipboard.writeText(s).then(ok,function(){prompt('Copia questi dati:',s);});}else{prompt('Copia questi dati:',s);}",
    "})();",
  ].join('');
  return 'javascript:' + c;
}

function htmlCollega() {
  const tab = state.collegaTab || 'login';
  const apiUrl = getArgoApiUrl();
  const sess = loadArgoSession();
  const draft = state.loginDraft || { scuola: sess?.scuola || '', utente: sess?.utente || '', password: '', remember: true };
  const loading = !!state.loginLoading;
  const showPw = !!state.loginShowPw;
  const code = codiceBookmarklet();

  const serverBox = (openInline) => `
    <div class="${openInline ? 'step-card' : ''}" style="${openInline ? 'display:block' : ''}">
      <div class="t" style="font-size:13.5px;font-weight:750">${openInline ? '⚙️ Server ponte richiesto (una volta sola)' : 'Indirizzo server ponte (Cloudflare Worker)'}</div>
      <div class="d" style="font-size:12px;color:var(--text-2);line-height:1.45;margin:4px 0 10px">
        GitHub Pages è un sito statico: per far funzionare il login diretto da Safari/iPhone serve l'URL del tuo Worker gratuito (vedi <code>worker/README.md</code>).
      </div>
      <input class="text-input" id="argo-api-url" type="url" inputmode="url" autocapitalize="none" autocorrect="off"
        placeholder="https://glassup-auth.tuonome.workers.dev" value="${esc(apiUrl)}" />
      <div class="rowflex" style="margin-top:10px;flex-wrap:wrap">
        <button class="btn small" data-act="save-api-url" ${loading ? 'disabled' : ''}>Salva e verifica</button>
        ${apiUrl && !GLASSUP_DEFAULT_API ? `<button class="btn ghost small" data-act="clear-api-url">Rimuovi</button>` : ''}
      </div>
    </div>
  `;

  return `
    ${sheetHead('Accedi ad Argo')}
    <div class="sheet-body">
      <div class="segmented" style="margin-bottom:16px">
        <button class="${tab === 'login' ? 'on' : ''}" data-act="collega-tab" data-v="login">Login diretto</button>
        <button class="${tab === 'manual' ? 'on' : ''}" data-act="collega-tab" data-v="manual">Segnalibro / JSON</button>
      </div>

      ${tab === 'login' ? `
        <div class="sheet-title">I tuoi voti veri, anche da iPhone</div>
        <div class="sheet-sub">Stesso accesso dell'app Android: inserisci codice scuola, utente e password di Argo DidUP (senza SPID/CIE).</div>

        ${sess?.refreshToken && esisteImport() ? `
          <div class="ok-box">
            <strong>Sessione attiva:</strong> ${esc(DATA.nome)} (${esc(DATA.scuola || sess.scuola || 'Argo')})
            <div class="rowflex" style="margin-top:10px;flex-wrap:wrap">
              <button class="btn small" data-act="argo-sync" ${loading ? 'disabled' : ''}>${loading ? 'Aggiorno…' : 'Aggiorna voti adesso'}</button>
              <button class="btn ghost small" data-act="argo-logout" ${loading ? 'disabled' : ''}>Esci</button>
            </div>
          </div>
        ` : ''}

        ${!apiUrl ? serverBox(true) : ''}

        <div class="login-card">
          <div class="field-group">
            <label class="field-label" for="argo-scuola">Codice scuola</label>
            <input class="text-input" id="argo-scuola" data-login-field="scuola" maxlength="12"
              autocapitalize="characters" autocorrect="off" autocomplete="organization"
              placeholder="es. SC12345" value="${esc(draft.scuola)}" />
          </div>
          <div class="field-group">
            <label class="field-label" for="argo-utente">Utente</label>
            <input class="text-input" id="argo-utente" data-login-field="utente"
              autocapitalize="none" autocorrect="off" autocomplete="username"
              placeholder="nome.cognome" value="${esc(draft.utente)}" />
          </div>
          <div class="field-group">
            <label class="field-label" for="argo-password">Password</label>
            <div class="pw-wrap">
              <input class="text-input" id="argo-password" data-login-field="password"
                type="${showPw ? 'text' : 'password'}" autocomplete="current-password" enterkeyhint="go"
                placeholder="••••••••" value="${esc(draft.password)}" />
              <button type="button" class="pw-toggle" data-act="toggle-pw" aria-label="Mostra o nascondi password">
                ${showPw ? icona('eyeOff') : icona('eye')}
              </button>
            </div>
          </div>

          <label class="check-row">
            <input type="checkbox" id="argo-remember" data-login-field="remember" ${draft.remember !== false ? 'checked' : ''} />
            <span>Resta connesso su questo dispositivo (salva solo il token di sessione, mai la password)</span>
          </label>

          ${state.loginError ? `<div class="err-box">${esc(state.loginError)}</div>` : ''}

          <button class="btn" data-act="argo-login" ${loading ? 'disabled' : ''}>
            ${loading ? 'Accesso ad Argo in corso…' : 'Accedi al registro'}
          </button>
        </div>

        ${apiUrl ? `
          <details class="server-details">
            <summary>Server ponte configurato ▾</summary>
            ${serverBox(false)}
          </details>
        ` : ''}
      ` : `
        <div class="sheet-title">Import manuale o SPID / CIE</div>
        <div class="sheet-sub">Se accedi con SPID/CIE o preferisci non usare il server ponte, usa il segnalibro su Safari oppure importa il JSON dall'app Android.</div>

        <div class="step-card">
          <div class="step-n">1</div>
          <div class="step-body">
            <div class="t">Apri il registro ufficiale</div>
            <div class="d">Accedi con SPID, CIE o credenziali e vai nella sezione <b>Voti</b>.</div>
            <a class="btn ghost small" style="margin-top:10px" href="https://portaleargo.it/famiglia/" target="_blank" rel="noopener">Apri portaleargo.it</a>
          </div>
        </div>

        <div class="step-card">
          <div class="step-n">2</div>
          <div class="step-body">
            <div class="t">Installa il segnalibro magico</div>
            <div class="d">Copia il codice qui sotto e crea un segnalibro con quel codice al posto dell'indirizzo. Su iPhone: <b>Condividi → Aggiungi segnalibro</b>, poi <b>Modifica</b> e incolla il codice.</div>
            <div class="code-box"><textarea id="bookmarklet-code" readonly>${esc(code)}</textarea></div>
            <button class="btn small" style="margin-top:10px" data-act="copy-bookmarklet">Copia il codice</button>
          </div>
        </div>

        <div class="step-card">
          <div class="step-n">3</div>
          <div class="step-body">
            <div class="t">Torna sul registro e tocca il segnalibro</div>
            <div class="d">Con la pagina dei voti aperta, tocca il segnalibro: i voti vengono copiati negli appunti.</div>
          </div>
        </div>

        <div class="step-card">
          <div class="step-n">4</div>
          <div class="step-body">
            <div class="t">Incolla o carica un file JSON</div>
            <div class="d">Torna su glassUP, incolla nel riquadro qui sotto oppure importa il JSON esportato dall'app Android.</div>
            <textarea class="text-input" id="incolla-dati" rows="5" placeholder='Incolla qui il testo copiato (inizia con {"app":"glassUP"…)'></textarea>
            <div class="rowflex" style="margin-top:10px">
              <button class="btn small" data-act="import-paste">Importa</button>
              <button class="btn ghost small" data-act="import">Da file JSON</button>
            </div>
          </div>
        </div>
      `}

      ${esisteImport() ? `<div class="demo-banner" style="margin:14px 0 0">Stai già usando dati reali salvati sul dispositivo.</div>` : ''}
    </div>
  `;
}

function normalizzaProfiloSingolo(obj) {
  const col = ['#FA2D48', '#0A84FF', '#30D158', '#FF9F0A', '#BF5AF2', '#22D3EE'];
  const materie = (obj.materie || obj.listaMaterie || []).map((m, i) => ({
    pk: m.pk || m.pkMateria || `m${i + 1}`,
    nome: m.nome || m.materia || `Materia ${i + 1}`,
    faMedia: m.faMedia !== false,
    colore: [col[i % col.length], '#1C1C22'],
  }));
  const voti = (obj.voti || []).map((v, i) => ({
    id: `i${i}`,
    pkMateria: v.pkMateria || (materie.find((m) => m.nome === (v.desMateria || v.materia))?.pk) || '',
    desMateria: v.desMateria || v.materia || 'Materia',
    numero: Number(v.numero ?? v.voto ?? v.valore),
    prova: v.prova || v.tipoProva || 'Prova',
    argomento: v.argomento || v.descrizione || '',
    tipo: v.tipo || '',
    data: (v.data || v.datEvento || '').slice(0, 10) || new Date().toISOString().slice(0, 10),
    docente: v.docente || '',
    commento: v.commento || '',
    faMenoMedia: !!v.faMenoMedia,
    periodo: v.periodo || '1Q',
  })).filter((v) => !isNaN(v.numero));
  return {
    ...DEMO,
    nome: obj.nome || obj.studente || DEMO.nome,
    scuola: obj.scuola || DEMO.scuola,
    classe: obj.classe || DEMO.classe || '',
    utente: obj.utente || DEMO.utente,
    mediaGenerale: obj.mediaGenerale ?? obj.mediaVera ?? null,
    periodo: obj.periodo || (obj.periodi?.[0]?.nome) || DEMO.periodo,
    periodi: (obj.periodi && obj.periodi.length) ? obj.periodi : DEMO.periodi,
    materie: materie.length ? materie : DEMO.materie,
    voti,
    compiti: obj.compiti ?? DEMO.compiti,
    presenze: obj.presenze ?? obj.assenze ?? DEMO.presenze,
    eventi: obj.eventi ?? DEMO.eventi,
    note: obj.note ?? DEMO.note,
    bacheca: obj.bacheca ?? DEMO.bacheca,
    pagamenti: obj.pagamenti ?? DEMO.pagamenti,
    promemoria: obj.promemoria ?? DEMO.promemoria,
    fuoriclasse: obj.fuoriclasse ?? DEMO.fuoriclasse,
    diario: obj.diario ?? obj.registro ?? DEMO.diario,
  };
}

function importaIncollato() {
  const area = $('#incolla-dati');
  const testo = (area?.value || '').trim();
  if (!testo) { toast('Incolla prima i dati'); return; }
  try {
    const obj = JSON.parse(testo);
    if (!obj || !Array.isArray(obj.voti) || !obj.voti.length) throw new Error('no-voti');
    DATA = normalizzaImport(obj);
    saveImported();
    state.progress.aperte = {};
    state.progress.focusMinuti = 0;
    state.progress.focusStreak = 0;
    state.progress.bustaGiorno = '';
    state.progress.streakBuste = 0;
    saveState();
    toast('Importati ' + DATA.voti.length + ' voti');
    closeOverlay();
    mostraTab(1);
  } catch {
    toast('Dati non riconosciuti');
  }
}

/* ---------------- Import / export ---------------- */

function esisteImport() {
  try { return !!localStorage.getItem('glassup-web-data'); } catch { return false; }
}

function esportaDati() {
  const blob = new Blob([JSON.stringify({ app: 'glassUP', versione: '1.6', esportato: new Date().toISOString(), ...DATA }, null, 2)], { type: 'application/json' });
  const a = document.createElement('a');
  a.href = URL.createObjectURL(blob);
  a.download = 'glassUP-dati.json';
  a.click();
  setTimeout(() => URL.revokeObjectURL(a.href), 4000);
  toast('Dati esportati');
}

function normalizzaImport(obj) {
  const base = normalizzaProfiloSingolo(obj);
  const profiliData = Array.isArray(obj.profiliData) && obj.profiliData.length
    ? obj.profiliData.map(normalizzaProfiloSingolo)
    : null;
  base.profili = Array.isArray(obj.profili) && obj.profili.length
    ? obj.profili
    : (profiliData ? profiliData.map((p) => p.nome) : [base.nome]);
  if (profiliData) base.profiliData = profiliData;
  return base;
}

function importaFile(file) {
  const reader = new FileReader();
  reader.onload = () => {
    try {
      const obj = JSON.parse(String(reader.result));
      DATA = normalizzaImport(obj);
      saveImported();
      state.progress.aperte = {};
      state.progress.focusMinuti = 0;
      state.progress.focusStreak = 0;
      saveState();
      toast('Dati importati · ' + DATA.voti.length + ' voti');
      closeOverlay();
    } catch (e) {
      toast('File non valido');
    }
  };
  reader.readAsText(file);
}
