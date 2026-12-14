/* glassUP Web — rendering delle cinque sezioni. */

function coloreVoto(n) {
  const v = Number(n);
  if (v >= 9) return '#34D399';
  if (v >= 8) return '#4ADE80';
  if (v >= 6) return getComputedStyle(document.documentElement).getPropertyValue('--accent').trim() || '#FA2D48';
  if (v >= 5) return '#FBBF24';
  return '#F87171';
}

function classeVoto(n) {
  const v = Number(n);
  if (v >= 8) return 'ottimo';
  if (v >= 6) return 'buono';
  if (v >= 5) return 'suff';
  return 'insuff';
}

function gradienteMateria(m) {
  const c = (m && m.colore) || ['#3A3A3C', '#1C1C1E'];
  return `linear-gradient(150deg, ${c[0]}, ${c[1]})`;
}

function votoBadge(v, cls = '') {
  return `<div class="grade-badge ${classeVoto(v.numero)} ${cls}">
    <span class="n">${esc(votoVisibile(v))}</span>
    ${v.faMenoMedia ? '<span class="k">no media</span>' : ''}
  </div>`;
}

function cardArt(carta, { aperta = false, size = 136 } = {}) {
  if (!aperta) {
    return `<div class="art" style="width:${size}px;height:${size}px;background:
      radial-gradient(circle at 50% 28%, ${carta.rarita.colore}33, transparent 62%),
      linear-gradient(160deg, #1C1C20, #0D0D10)">
      <div style="font-size:${Math.round(size * 0.34)}px;line-height:1;filter:drop-shadow(0 8px 16px rgba(0,0,0,.5))">🎁</div>
      <div class="tag" style="background:${carta.rarita.colore};color:#0A0A0C">${carta.rarita.nome.toUpperCase()}</div>
    </div>`;
  }
  const m = materiaDi(carta);
  return `<div class="art" style="width:${size}px;height:${size}px;background:${gradienteMateria(m)}">
    <div class="grade" style="color:#fff;text-shadow:0 6px 18px rgba(0,0,0,.35)">${esc(votoVisibile(carta))}</div>
    <div class="tag" style="background:${carta.rarita.colore};color:#0A0A0C">${carta.rarita.emoji} ${carta.rarita.nome.toUpperCase()}</div>
  </div>`;
}

/* ---------------- Scopri ---------------- */

function renderScopri() {
  const st = statVoti();
  const chiuse = carteChiuse();
  const tutte = tutteCarte();
  const aperte = carteAperte().length;
  const media = mediaCorrente();
  const recenti = tutte.slice(0, 10);
  const oggiDomani = (DATA.eventi || [])
    .filter((e) => { const g = giorniA(e.data); return g >= 0 && g <= 3; })
    .sort((a, b) => a.data.localeCompare(b.data))
    .slice(0, 6);
  const compiti = (DATA.compiti || [])
    .slice()
    .sort((a, b) => a.consegna.localeCompare(b.consegna))
    .slice(0, 5);

  const metodo = state.settings.mediaFinta
    ? 'Media finta'
    : state.settings.mediaDelleMedie ? 'Media ufficiale DiDiUP' : 'Media di tutti i voti';

  const html = `
    <div class="page-head">
      <div class="titles">
        <h1>${saluto()}</h1>
        <p>${esc(nomeVisualizzato())}${DATA.classe ? ' · ' + esc(DATA.classe) : ''}${esisteImport() || DATA.classe ? '' : ' · dati demo'}</p>
      </div>
      <div class="head-actions">
        <button class="icon-btn" data-act="refresh" aria-label="Aggiorna">${icona('refresh')}</button>
        <button class="icon-btn" data-act="settings" aria-label="Impostazioni">${icona('gear')}</button>
      </div>
    </div>

    ${esisteImport() ? `<div class="demo-banner"><span>Dati personali sul dispositivo</span><span class="grow"></span>${loadArgoSession()?.refreshToken ? `<button data-act="refresh" style="margin-right:10px">Sincronizza</button>` : ''}<button data-act="dati" data-v="profilo" style="margin-right:10px">Modifica</button><button data-act="settings">Gestisci</button></div>` : `<div class="demo-banner"><span>Stai esplorando i dati demo</span><span class="grow"></span><button data-act="dati" data-v="profilo">Aggiungi i tuoi</button></div>`}

    <div class="hero" data-act="go-voti">
      <div class="eyebrow">${metodo}</div>
      <div class="value">${mediaVisualizzata()}</div>
      <div class="meta">${esc(fraseMedia(media))}</div>
      ${state.settings.mediaFinta ? `<div class="meta" style="margin-top:6px">La media reale è <strong>${fmt(mediaReale())}</strong></div>` : ''}
      <div class="hero-row" style="margin:16px 0 0">
        <div class="mini"><div class="k">Voti</div><div class="v">${st.voti}</div></div>
        <div class="mini"><div class="k">Materie</div><div class="v">${st.materie}</div></div>
        <div class="mini"><div class="k">Insufficienze</div><div class="v">${st.insuff}</div></div>
      </div>
      <div class="method">🎴 ${chiuse.length ? `${chiuse.length} carte da svelare · ${aperte}/${tutte.length} in raccolta` : `Tutto aperto · ${aperte}/${tutte.length} carte`}</div>
    </div>

    ${chiuse.length ? `
      <div class="section">
        <div class="section-head">
          <h2>Pacchetti da aprire</h2>
          <button class="more" data-act="go-buste">Vai alle buste ${icona('chev')}</button>
        </div>
        <div class="shelf">
          ${busteDisponibili().slice(0, 4).map((b) => `
            <button class="art-card" data-act="open-pack" data-i="${b.indice}">
              <div class="art pack-cover" style="--rar:${b.rarita.colore}">
                <span class="pc-count">${b.carte.length}</span>
                <span class="pc-icon">🎴</span>
                <span class="pc-rar">${b.rarita.emoji} ${b.rarita.nome}</span>
              </div>
              <div class="t">Pacchetto ${b.indice + 1}</div>
              <div class="s">${b.carte.length} carte</div>
            </button>`).join('')}
        </div>
      </div>` : ''}

    ${state.settings.nascondiVoti ? '' : `
      <div class="section">
        <div class="section-head">
          <h2>Ultimi voti</h2>
          <button class="more" data-act="go-voti">Tutti ${icona('chev')}</button>
        </div>
        <div class="shelf">
          ${recenti.map((c) => `
            <button class="art-card" data-act="reveal" data-key="${esc(c.chiave)}">
              ${cardArt(c, { aperta: state.progress.aperte[c.chiave], size: 136 })}
              <div class="t">${esc(c.desMateria)}</div>
              <div class="s">${state.progress.aperte[c.chiave] ? `${fmtData(c.data)} · ${esc(c.prova)}` : 'Da spacchettare'}</div>
            </button>`).join('')}
        </div>
      </div>`}

    <div class="section">
      <button class="banner" data-act="go-buste">
        <div class="b-icon">💭</div>
        <div class="grow">
          <div class="b-title">Un pensiero per oggi</div>
          <div class="b-text">${esc(fraseGiorno())}</div>
        </div>
        ${icona('chev')}
      </button>
    </div>

    <div class="section">
      <button class="banner" data-act="collega">
        <div class="b-icon">🔗</div>
        <div class="grow">
          <div class="b-title">${esisteImport() ? 'Aggiorna o cambia account' : 'Accedi al registro Argo'}</div>
          <div class="b-text">${esisteImport() ? 'Sincronizza i nuovi voti direttamente dal portale Argo.' : 'Inserisci codice scuola, utente e password — funziona anche da iPhone.'}</div>
        </div>
        ${icona('chev')}
      </button>
    </div>

    <div class="section">
      <div class="section-head"><h2>Scorciatoie</h2></div>
      <div class="shortcut-grid">
        ${[
          ['I miei dati', '📝', 'dati'],
          ['Calendario', '🗓️', 'calendario'],
          ['Compiti', '📚', 'homework'],
          ['Presenze', '🕐', 'attendance'],
          ['Eventi', '📅', 'events'],
          ['Bacheca', '📣', 'board'],
          ['Strumenti', '🧮', 'tools'],
          ['Studio', '🎧', 'go-studio'],
          ['Wrapped', '✨', 'wrapped'],
          ['Tutto', '🧭', 'go-tutto'],
        ].map(([label, emoji, act]) => `
          <button class="shortcut" data-act="${act}">
            <span class="s-emoji">${emoji}</span>
            <span class="s-label">${label}</span>
          </button>`).join('')}
      </div>
    </div>

    <div class="section">
      <div class="section-head">
        <h2>Oggi e domani</h2>
        <button class="more" data-act="events">Calendario ${icona('chev')}</button>
      </div>
      <div class="list-card">
        ${oggiDomani.length ? oggiDomani.map((e) => `
          <div class="row">
            <div class="grow">
              <div class="title">${esc(e.titolo)}</div>
              <div class="sub">${esc(e.materia || e.tipo)} · ${giornoRelativo(e.data)}</div>
            </div>
            <span class="trail">${esc(e.tipo)}</span>
          </div>`).join('') : `<div class="row"><div class="grow"><div class="sub">Nessun impegno nei prossimi giorni. Goditela.</div></div></div>`}
      </div>
    </div>

    <div class="section">
      <div class="section-head">
        <h2>Compiti</h2>
        <button class="more" data-act="homework">Apri ${icona('chev')}</button>
      </div>
      <div class="list-card">
        ${compiti.length ? compiti.map((c) => `
          <div class="row">
            <div class="grow">
              <div class="title">${esc(c.testo)}</div>
              <div class="sub">${esc(c.materia)} · consegna ${fmtData(c.consegna)}</div>
            </div>
            <span class="pill ${giorniA(c.consegna) <= 1 ? 'on' : ''}">${giorniA(c.consegna) < 0 ? 'scaduto' : giorniA(c.consegna) === 0 ? 'oggi' : giorniA(c.consegna) === 1 ? 'domani' : `${giorniA(c.consegna)}g`}</span>
          </div>`).join('') : `<div class="row"><div class="grow"><div class="sub">Nessun compito assegnato.</div></div></div>`}
      </div>
    </div>

    ${(DATA.note || []).length ? `
      <div class="section">
        <div class="section-head"><h2>Note disciplinari</h2></div>
        <div class="list-card">
          ${DATA.note.map((n) => `
            <div class="row">
              <div class="grow">
                <div class="title" style="color:#FF6B6B">${esc(n.testo)}</div>
                <div class="sub">${esc(n.docente)} · ${fmtData(n.data)}</div>
              </div>
            </div>`).join('')}
        </div>
      </div>` : ''}

    ${chiuse.length === 0 && st.voti === 0 ? `
      <div class="empty">
        <div class="e-icon">🎁</div>
        <div class="e-t">Nessun voto ancora</div>
        <div>Quando ne arriva uno diventa una busta da aprire.</div>
      </div>` : ''}
  `;
  $('#screen-scopri').innerHTML = html;
}

/* ---------------- Voti ---------------- */

function renderVoti() {
  const periodo = state.periodo || 'TUTTI';
  const voti = votiPeriodo(periodo);
  const st = statVoti(periodo);
  const media = state.settings.mediaFinta ? mediaCorrente() : calcolaMedia(voti, state.settings.mediaDelleMedie, periodo === 'TUTTI' && state.settings.mediaDelleMedie ? mediaUfficiale() : null);
  const mediaR = media == null ? null : Math.round(media * 100) / 100;
  const pct = mediaR == null ? 0 : clamp(mediaR / 10, 0, 1);
  const R = 34, C = 2 * Math.PI * R;
  const materie = materieConMedia(periodo);

  const metodo = state.settings.mediaFinta
    ? 'Media finta'
    : state.settings.mediaDelleMedie ? 'Media ufficiale DiDiUP' : 'Media di tutti i voti';

  const html = `
    <div class="page-head">
      <div class="titles">
        <h1>Voti</h1>
        <p>${st.voti} voti · ${st.materie} materie · ${st.insuff} insufficienze</p>
      </div>
      <div class="head-actions">
        <button class="icon-btn" data-act="tools" aria-label="Strumenti">${icona('gear')}</button>
      </div>
    </div>

    <div class="hero" style="display:flex;gap:18px;align-items:center">
      <div style="flex:1;min-width:0">
        <div class="eyebrow">${metodo}</div>
        <div class="value" style="font-size:48px">${state.settings.nascondiMedia ? '•••' : (mediaR == null ? '—' : fmt(mediaR))}</div>
        <div class="meta">${esc(fraseMedia(mediaR))}</div>
        <div class="method" style="margin-top:10px">${st.voti} voti · ${st.insuff} insuff.</div>
      </div>
      <svg width="86" height="86" viewBox="0 0 86 86" style="flex:0 0 auto">
        <circle cx="43" cy="43" r="${R}" fill="none" stroke="rgba(255,255,255,.12)" stroke-width="7"/>
        <circle cx="43" cy="43" r="${R}" fill="none" stroke="var(--accent)" stroke-width="7" stroke-linecap="round"
          stroke-dasharray="${C}" stroke-dashoffset="${C * (1 - pct)}" transform="rotate(-90 43 43)"/>
        <text x="43" y="49" text-anchor="middle" fill="var(--text)" font-size="19" font-weight="800">${mediaR == null ? '—' : fmt(mediaR)}</text>
        <text x="43" y="60" text-anchor="middle" fill="var(--text-3)" font-size="8" letter-spacing="1">/10</text>
      </svg>
    </div>

    <div class="chip-scroll" style="padding-top:10px">
      <button class="chip ${state.settings.mediaFinta ? 'active' : ''}" data-act="toggle-fake">🎭 Media finta</button>
      <button class="chip ${state.settings.nascondiVoti ? 'active' : ''}" data-act="toggle-hide-grades">🙈 Nascondi voti</button>
      <button class="chip ${state.settings.nascondiMedia ? 'active' : ''}" data-act="toggle-hide-avg">🫣 Nascondi media</button>
      <button class="chip" data-act="tools">🧮 Strumenti</button>
    </div>

    <div class="chip-scroll" style="padding-top:4px">
      <button class="chip ${periodo === 'TUTTI' ? 'active' : ''}" data-act="period" data-period="TUTTI">Tutti</button>
      ${DATA.periodi.map((p, i) => `
        <button class="chip ${periodo === (i === 0 ? '1Q' : '2Q') ? 'active' : ''}" data-act="period" data-period="${i === 0 ? '1Q' : '2Q'}">${esc(p.nome)}</button>
      `).join('')}
    </div>

    <div class="section">
      <div class="section-head"><h2>Materie</h2></div>
      <div class="subject-grid">
        ${materie.map((m) => `
          <button class="subject-card" data-act="subject" data-pk="${esc(m.materia.pk)}">
            <div class="cover" style="background:${gradienteMateria(m.materia)}">
              <div class="nvotes">${m.voti.length} VOTI</div>
              <div class="smedia">${state.settings.nascondiMedia ? '•••' : fmt(m.media)}</div>
              ${m.materia.faMedia === false ? '<div class="nomed">NO MEDIA</div>' : ''}
            </div>
            <div class="sname">${esc(m.materia.nome)}</div>
            <div class="ssub">media ${fmt(m.media)} · ${m.voti.length} prove${m.insuff ? ` · ${m.insuff} insuff.` : ''}</div>
          </button>`).join('')}
      </div>
    </div>

    <div class="section">
      <div class="section-head"><h2>Tutti i voti</h2></div>
      <div class="list-card">
        ${voti.slice().sort((a, b) => (b.data || '').localeCompare(a.data || '')).map((v) => `
          <div class="row" data-act="reveal" data-key="${esc(chiaveCarta(v))}">
            ${votoBadge(v)}
            <div class="grow">
              <div class="title">${esc(v.desMateria)}</div>
              <div class="sub">${esc(v.prova)} · ${fmtData(v.data)}${v.commento ? ' · ' + esc(v.commento) : ''}</div>
            </div>
            ${v.faMenoMedia ? '<span class="trail">no media</span>' : ''}
          </div>`).join('')}
      </div>
    </div>
  `;
  $('#screen-voti').innerHTML = html;
}

/* ---------------- Buste ---------------- */

function renderBuste() {
  const chiuse = carteChiuse();
  const tutte = tutteCarte();
  const aperte = carteAperte();
  const ob = obiettivi();
  const sbloccati = ob.filter((o) => o.sbloccato).length;
  const sett = settimana();
  const lv = livello();
  const pct = percentualeLivello();
  const R = 34, C = 2 * Math.PI * R;
  const top = tutte.slice().sort((a, b) => b.rarita.xp - a.rarita.xp)[0];
  const buste = busteDisponibili();

  const html = `
    <div class="page-head">
      <div class="titles">
        <h1>La tua raccolta</h1>
        <p>${chiuse.length ? `${chiuse.length} carte da svelare · ${tutte.length} in totale` : `Tutto aperto · ${tutte.length} carte`}</p>
      </div>
      <div class="head-actions">
        <button class="icon-btn" data-act="settings" aria-label="Personalizza">${icona('gear')}</button>
      </div>
    </div>

    <div class="level-card">
      <div class="lv-left">
        <svg width="96" height="96" viewBox="0 0 96 96">
          <circle cx="48" cy="48" r="${R}" fill="none" stroke="rgba(255,255,255,.22)" stroke-width="7"/>
          <circle cx="48" cy="48" r="${R}" fill="none" stroke="#fff" stroke-width="7" stroke-linecap="round"
            stroke-dasharray="${C}" stroke-dashoffset="${C * (1 - pct)}" transform="rotate(-90 48 48)"/>
          <text x="48" y="53" text-anchor="middle" fill="#fff" font-size="27" font-weight="850">${lv}</text>
          <text x="48" y="65" text-anchor="middle" fill="rgba(255,255,255,.65)" font-size="7.5" letter-spacing="1.2">LIVELLO</text>
        </svg>
      </div>
      <div class="lv-right">
        <div class="lv-kicker">LIVELLO ${lv} · ${titoloLivello(lv).toUpperCase()}</div>
        <div class="lv-xp">${xpTotale()} XP</div>
        <div class="lv-sub">Ancora ${xpAlProssimo()} XP per il livello ${lv + 1}</div>
        <div class="lv-bar"><i style="width:${Math.round(pct * 100)}%"></i></div>
        <div class="lv-pills">
          <span>🔥 ${state.progress.focusStreak || 0} giorni</span>
          <span>🃏 ${aperte.length}/${tutte.length}</span>
          ${top ? `<span>${top.rarita.emoji} ${top.rarita.nome}</span>` : ''}
        </div>
      </div>
    </div>

    <div class="daily-wrap">
      <button class="daily-card ${bustaGiornalieraDisponibile() ? 'ready' : ''}" data-act="daily-pack" ${chiuse.length || bustaGiornalieraDisponibile() ? '' : 'disabled'}>
        <div class="daily-rays" aria-hidden="true"></div>
        <div class="daily-body">
          <div class="daily-kicker">BUSTA DEL GIORNO</div>
          <div class="daily-title">${bustaGiornalieraDisponibile() ? 'Pronta da aprire' : 'Torna domani'}</div>
          <div class="daily-sub">${state.progress.streakBuste ? `🔥 ${state.progress.streakBuste} giorn${state.progress.streakBuste === 1 ? 'o' : 'i'} di fila` : 'Apri una busta al giorno per la serie'}</div>
        </div>
        <div class="daily-icon">${bustaGiornalieraDisponibile() ? '🎁' : '✅'}</div>
      </button>
    </div>

    <div class="rowflex" style="padding:14px 14px 0">
      <button class="btn" data-act="open-next-pack" ${chiuse.length ? '' : 'disabled'}>Apri pacchetto · ${Math.min(chiuse.length, CARTE_PER_BUSTA)} carte</button>
      <button class="btn ghost" style="width:auto;padding:13px 18px" data-act="focus">Focus</button>
    </div>

    <div class="section">
      <div class="section-head">
        <h2>Pacchetti</h2>
        <span class="muted tiny">${buste.length} disponibili</span>
      </div>
      ${buste.length ? `
        <div class="pack-grid">
          ${buste.slice(0, 6).map((b) => `
            <button class="pack pack-booster" data-act="open-pack" data-i="${b.indice}" style="--pack-glow:${b.rarita.colore}44;--pack-color:${b.rarita.colore}">
              <div class="pack-shine" aria-hidden="true"></div>
              <div class="pack-art">
                <span class="p-count">${b.carte.length}</span>
                <span class="p-icon">🎴</span>
              </div>
              <div class="p-name">Pacchetto ${b.indice + 1}</div>
              <div class="p-sub">${b.rarita.emoji} fino a ${b.rarita.nome}</div>
            </button>`).join('')}
        </div>` : `
        <div class="empty" style="padding:28px">
          <div class="e-icon">✨</div>
          <div class="e-t">Hai aperto tutte le carte</div>
          <div>Arrivano nuove con i prossimi voti.</div>
        </div>`}
      <div class="odds">
        <span class="odds-k">Probabilità</span>
        ${probabilitaRarita().map((o) => `<span class="odds-chip" style="color:${o.rarita.colore}">${o.rarita.emoji} ${o.pct}%</span>`).join('')}
      </div>
    </div>

    <div class="section">
      <div class="section-head">
        <h2>Album</h2>
        <span class="muted tiny">${aperte.length}/${tutte.length}</span>
      </div>
      <div class="album-bar"><i style="width:${tutte.length ? Math.round((aperte.length / tutte.length) * 100) : 0}%"></i></div>
      <div class="chip-scroll" style="padding:12px 0 12px">
        ${['Tutte', ...new Set(tutte.map((c) => c.rarita.nome))].map((r) => `<button class="chip ${(state.filtroAlbum || 'Tutte') === r ? 'active' : ''}" data-act="album-filter" data-v="${esc(r)}">${esc(r)}</button>`).join('')}
      </div>
      <div class="album-grid">
        ${tutte.filter((c) => (state.filtroAlbum || 'Tutte') === 'Tutte' || c.rarita.nome === state.filtroAlbum).map((c) => {
          const aperta = !!state.progress.aperte[c.chiave];
          const m = materiaDi(c);
          return `<button class="album-card ${aperta ? '' : 'locked'}" style="--rar:${c.rarita.colore}" data-act="reveal" data-key="${esc(c.chiave)}">
            ${aperta
              ? `<span class="ac-voto">${esc(votoVisibile(c))}</span>
                 <span class="ac-mat">${esc(m.abbreviazione || m.nome).slice(0, 12)}</span>`
              : `<span class="ac-lock">?</span>`}
            <span class="ac-rar">${aperta ? c.rarita.emoji : '🎁'}</span>
          </button>`;
        }).join('')}
      </div>
    </div>

    <div class="section">
      <div class="section-head">
        <h2>Obiettivi</h2>
        <span class="muted tiny">${sbloccati}/${ob.length}</span>
      </div>
      <div class="ach-grid">
        ${ob.map((o) => {
          const perc = o.target === 0 ? (o.sbloccato ? 100 : 0) : clamp((o.valore / o.target) * 100, 0, 100);
          const val = o.decimal ? fmt(o.valore) : o.valore;
          return `<div class="ach ${o.sbloccato ? 'done' : ''}">
            <div class="ach-emoji">${o.emoji}</div>
            <div class="ach-body">
              <div class="ach-top"><span class="ach-title">${esc(o.titolo)}</span><span class="ach-val">${val}${o.target ? '/' + o.target : ''}</span></div>
              <div class="ach-desc">${esc(o.desc)}</div>
              <div class="ach-bar"><i style="width:${o.inverso ? (o.sbloccato ? 100 : 40) : perc}%"></i></div>
            </div>
          </div>`;
        }).join('')}
      </div>
    </div>

    <div class="section">
      <div class="section-head"><h2>La tua settimana</h2></div>
      <div class="week-card">
        <div class="week-head">
          <span>I tuoi ultimi 7 giorni</span>
          <span class="pill on">+${xpTotale()} XP</span>
        </div>
        <div class="week-bars">
          ${sett.giorni.map((g) => `
            <div class="wb">
              <div class="wb-bar"><i style="height:${clamp(12 + g.voti * 22, 8, 100)}%"></i></div>
              <div class="wb-day">${GIORNI[g.data.getDay()].charAt(0)}</div>
            </div>`).join('')}
        </div>
        <div class="week-stats">
          <div><span>VOTI</span><b>${sett.giorni.reduce((s, g) => s + g.voti, 0)}</b></div>
          <div><span>MEDIA</span><b>${sett.media == null ? '—' : fmt(sett.media)}</b></div>
          <div><span>MINUTI</span><b>${state.progress.focusMinuti || 0}</b></div>
        </div>
      </div>
    </div>
  `;
  $('#screen-buste').innerHTML = html;
}

/* ---------------- Tutto ---------------- */

function renderTutto() {
  const filtro = state.filtroTutto || 'Tutti';
  let items = timeline();
  if (filtro !== 'Tutti') items = items.filter((i) => i.tipo === filtro);
  if (state.settings.nascondiVoti) items = items.filter((i) => i.tipo !== 'Voti');

  const gruppi = new Map();
  for (const it of items) {
    const g = giornoRelativo(it.data);
    if (!gruppi.has(g)) gruppi.set(g, []);
    gruppi.get(g).push(it);
  }

  const html = `
    <div class="page-head">
      <div class="titles">
        <h1>Tutto</h1>
        <p>${items.length} eventi · voti, compiti, presenze, pagamenti</p>
      </div>
    </div>

    <div class="chip-scroll" style="padding-top:6px">
      ${TIPI_TUTTO.map(([t, e]) => `
        <button class="chip ${filtro === t ? 'active' : ''}" data-act="filtro-tutto" data-tipo="${esc(t)}">${e} ${esc(t)}</button>
      `).join('')}
    </div>

    ${items.length ? [...gruppi.entries()].map(([giorno, list]) => `
      <div class="tl-group">
        <div class="tl-day">${esc(giorno)}</div>
        <div class="list-card">
          ${list.map((it) => `
            <div class="tl-item">
              <div class="dot" style="background:${it.tipo === 'Note' ? '#FF453A' : it.tipo === 'Voti' ? coloreVoto(it.voto) : 'var(--accent)'}"></div>
              <div class="grow">
                <div class="what">${it.emoji} ${esc(it.titolo)}</div>
                <div class="desc">${esc(it.sub)}</div>
                <div class="when" style="margin-top:4px">${esc(it.tipo)} · ${fmtDataLunga(it.data)}</div>
              </div>
              ${it.tipo === 'Voti' && !state.settings.nascondiVoti ? `<span class="tl-voto" style="color:${coloreVoto(it.voto)}">${esc(fmtVoto(it.voto))}</span>` : ''}
            </div>`).join('')}
        </div>
      </div>`).join('') : `
      <div class="empty"><div class="e-icon">🧭</div><div class="e-t">Niente da mostrare</div><div>Prova un altro filtro.</div></div>`}
  `;
  $('#screen-tutto').innerHTML = html;
}

/* ---------------- Cerca ---------------- */

function risultatiRicerca(q) {
  const query = q.trim().toLowerCase();
  if (query.length < 2) return [];
  const out = [];
  (DATA.voti || []).forEach((v) => {
    const hay = `${v.desMateria} ${v.prova} ${v.argomento} ${v.docente} ${v.commento} ${v.numero}`.toLowerCase();
    if (hay.includes(query)) out.push({ emoji: '📊', tipo: 'Voto', titolo: `${v.desMateria} · ${v.prova}`, sub: `${fmtData(v.data)}${v.argomento ? ' · ' + v.argomento : ''}`, voto: v.numero });
  });
  (DATA.compiti || []).forEach((c) => {
    if (`${c.materia} ${c.testo}`.toLowerCase().includes(query)) out.push({ emoji: '📚', tipo: 'Compito', titolo: `${c.materia} · ${c.testo}`, sub: 'Consegna ' + fmtData(c.consegna) });
  });
  (DATA.bacheca || []).forEach((b) => {
    if (`${b.autore} ${b.categoria} ${b.messaggio}`.toLowerCase().includes(query)) out.push({ emoji: '📣', tipo: 'Bacheca', titolo: b.categoria, sub: `${b.autore} · ${fmtData(b.data)}` });
  });
  (DATA.diario || []).forEach((d) => {
    if (`${d.materia} ${d.attivita} ${d.compiti}`.toLowerCase().includes(query)) out.push({ emoji: '📖', tipo: 'Diario', titolo: `${d.materia} · ${d.attivita}`, sub: fmtData(d.data) });
  });
  (DATA.materie || []).forEach((m) => {
    if (m.nome.toLowerCase().includes(query)) out.push({ emoji: '🏫', tipo: 'Materia', titolo: m.nome, sub: 'Apri la materia', pk: m.pk });
  });
  (DATA.voti || []).forEach((v) => {
    if (v.docente && v.docente.toLowerCase().includes(query) && !out.some((o) => o.tipo === 'Docente' && o.titolo === v.docente)) {
      out.push({ emoji: '👩‍🏫', tipo: 'Docente', titolo: v.docente, sub: 'Insegnante' });
    }
  });
  return out.slice(0, 30);
}

function searchBodyHtml(q) {
  const tutte = tutteCarte();
  const risultati = risultatiRicerca(q);
  const evidenza = tutte.slice(0, 8);
  return `
      ${q.trim().length < 2 ? `
        <div class="section">
          <div class="section-head"><h2>Esplora</h2></div>
          <div class="explore-grid">
            ${[
              ['Voti', '📊', (DATA.voti || []).length, 'filtro', 'Voti'],
              ['Compiti', '📚', (DATA.compiti || []).length, 'homework', ''],
              ['Bacheca', '📣', (DATA.bacheca || []).length, 'board', ''],
              ['Diario', '📖', (DATA.diario || []).length, 'filtro', 'Diario'],
              ['Presenze', '🕐', (DATA.presenze || []).length, 'attendance', ''],
              ['Docenti', '👩‍🏫', new Set((DATA.voti || []).map((v) => v.docente).filter(Boolean)).size, 'none', ''],
            ].map(([label, emoji, count, act, tipo]) => `
              <button class="explore" data-act="${act}" data-tipo="${esc(tipo)}">
                <div class="ex-emoji">${emoji}</div>
                <div class="ex-label">${label}</div>
                <div class="ex-count">${count}</div>
              </button>`).join('')}
          </div>
        </div>

        <div class="section">
          <div class="section-head">
            <h2>In evidenza</h2>
            <button class="more" data-act="go-buste">Tutte ${icona('chev')}</button>
          </div>
          <div class="shelf">
            ${evidenza.map((c) => `
              <button class="art-card" data-act="reveal" data-key="${esc(c.chiave)}">
                ${cardArt(c, { aperta: state.progress.aperte[c.chiave], size: 136 })}
                <div class="t">${esc(c.desMateria)}</div>
                <div class="s">${c.rarita.emoji} ${c.rarita.nome}</div>
              </button>`).join('')}
          </div>
        </div>

        <div class="section">
          <div class="section-head"><h2>Cerca per materia</h2></div>
          <div class="chip-scroll">
            ${(DATA.materie || []).map((m) => `<button class="chip" data-act="subject" data-pk="${esc(m.pk)}">${esc(m.nome)}</button>`).join('')}
          </div>
        </div>
      ` : risultati.length ? `
        <div class="section">
          <div class="section-head"><h2>Risultati</h2><span class="muted tiny">${risultati.length}</span></div>
          <div class="list-card">
            ${risultati.map((r) => `
              <button class="row" data-act="${r.pk ? 'subject' : 'none'}" data-pk="${esc(r.pk || '')}">
                <div class="r-emoji">${r.emoji}</div>
                <div class="grow">
                  <div class="title">${esc(r.titolo)}</div>
                  <div class="sub">${esc(r.sub)}</div>
                </div>
                <span class="trail">${esc(r.tipo)}</span>
              </button>`).join('')}
          </div>
        </div>` : `
        <div class="empty"><div class="e-icon">🔍</div><div class="e-t">Nessun risultato</div><div>Prova con un'altra parola.</div></div>`}
  `;
}

function renderCerca() {
  const tutte = tutteCarte();
  const q = state.query || '';
  $('#screen-cerca').innerHTML = `
    <div class="page-head" style="padding-bottom:0">
      <div class="titles"><h1>Cerca</h1><p>${tutte.length} elementi tra voti, compiti, bacheca e diario</p></div>
    </div>

    <div class="search-wrap">
      <div class="search">
        ${icona('search')}
        <input id="search-input" type="search" placeholder="Voti, materie, compiti, docenti…" value="${esc(q)}" autocomplete="off" />
        ${q ? `<button class="icon-btn" style="width:26px;height:26px" data-act="clear-search">${icona('close')}</button>` : ''}
      </div>
    </div>

    <div id="search-body">${searchBodyHtml(q)}</div>
  `;
}

/* ---------------- Studio ---------------- */

function renderStudio() {
  const tab = state.studioTab || 'focus';
  const f = state.focus || { durata: 25, rimanente: 25 * 60, running: false };
  const r = state.rewards || {};
  const html = `
    <div class="page-head">
      <div class="titles">
        <h1>Studio</h1>
        <p>Timer, planner, appunti e lavagna · tutto sul dispositivo</p>
      </div>
      <div class="head-actions">
        <button class="icon-btn" data-act="settings" aria-label="Personalizza">${icona('gear')}</button>
      </div>
    </div>

    <div class="studio-stats">
      <div class="ss"><b>${r.punti || 0}</b><span>PUNTI</span></div>
      <div class="ss"><b>${r.streak || 0}🔥</b><span>SERIE</span></div>
      <div class="ss"><b>${state.progress.focusMinuti || 0}</b><span>MINUTI</span></div>
      <div class="ss"><b>${livello()}</b><span>LIVELLO</span></div>
    </div>

    <div class="section" style="padding-top:2px">
      <div class="segmented scroll-x studio-tabs">
        ${[['focus', '⏱️ Focus'], ['planner', '🗓️ Planner'], ['note', '📝 Appunti'], ['lavagna', '🖌️ Lavagna'], ['libri', '📚 Libri'], ['ai', '🤖 AI'], ['premi', '🏆 Premi']]
          .map(([k, l]) => `<button class="${tab === k ? 'on' : ''}" data-act="studio-tab" data-v="${k}">${l}</button>`).join('')}
      </div>
    </div>

    <div id="studio-body">${htmlStudioTab(tab)}</div>

    ${tab === 'focus' && f.running ? `<div class="studio-live"><span class="mini-dot"></span> Sessione in corso · il timer continua anche cambiando sezione</div>` : ''}
  `;
  $('#screen-studio').innerHTML = html;
  if (tab === 'lavagna') requestAnimationFrame(inizializzaLavagna);
}

function htmlStudioTab(tab) {
  if (tab === 'planner') return htmlStudioPlanner();
  if (tab === 'note') return htmlStudioNote();
  if (tab === 'lavagna') return htmlStudioLavagna();
  if (tab === 'libri') return htmlStudioLibri();
  if (tab === 'ai') return htmlStudioAi();
  if (tab === 'premi') return htmlStudioPremi();
  return htmlStudioFocus();
}

function htmlStudioFocus() {
  const f = state.focus || { durata: 25, rimanente: 25 * 60, running: false, fatto: false };
  const min = Math.floor(f.rimanente / 60);
  const sec = f.rimanente % 60;
  const pct = 1 - f.rimanente / (f.durata * 60);
  const R = 54, C = 2 * Math.PI * R;
  return `
    <div class="section">
      <div class="focus-hero">
        <div class="focus-ring small">
          <svg width="148" height="148" viewBox="0 0 148 148">
            <circle cx="74" cy="74" r="${R}" fill="none" stroke="color-mix(in srgb, var(--text) 10%, transparent)" stroke-width="9"/>
            <circle cx="74" cy="74" r="${R}" fill="none" stroke="var(--accent)" stroke-width="9" stroke-linecap="round"
              stroke-dasharray="${C}" stroke-dashoffset="${C * (1 - pct)}" id="studio-ring"/>
          </svg>
          <div class="focus-time">
            <b id="studio-clock">${String(min).padStart(2, '0')}:${String(sec).padStart(2, '0')}</b>
            <span>${f.fatto ? 'Completato' : f.running ? 'In corso' : 'Pronto'}</span>
          </div>
        </div>
        <div class="focus-actions">
          <div class="segmented">
            ${[15, 25, 50].map((m) => `<button class="${f.durata === m ? 'on' : ''}" data-act="focus-durata" data-v="${m}">${m}m</button>`).join('')}
          </div>
          <div class="rowflex" style="gap:10px;margin-top:10px">
            <button class="btn" data-act="focus-toggle">${f.running ? 'Pausa' : f.fatto ? 'Ricomincia' : 'Inizia'}</button>
            <button class="btn ghost" style="width:auto;padding:13px 18px" data-act="focus-reset">Reset</button>
          </div>
          <div class="focus-hint">Ogni minuto vale 2 XP e ${state.settings.animazioni ? '' : ''}+5 punti al completamento.</div>
        </div>
      </div>
    </div>

    <div class="section">
      <div class="section-head">
        <h2>Musica Lo-Fi</h2>
        <span class="muted tiny">sintetizzata offline</span>
      </div>
      <div class="lofi-grid">
        ${Object.entries(LOFI_TRACCE).map(([k, t]) => `
          <button class="lofi-card ${lofiState.playing && lofiState.track === k ? 'on' : ''}" data-act="lofi-play" data-v="${k}">
            <span class="lofi-emoji">${t.emoji}</span>
            <span class="lofi-name">${t.nome}</span>
            <span class="lofi-sub">${t.sub}</span>
            <span class="lofi-eq"><i></i><i></i><i></i></span>
          </button>`).join('')}
      </div>
      <div class="settings-row" style="border:0;padding:12px 4px 0">
        <div class="grow"><div class="t">Volume</div></div>
        <span class="muted tiny" id="lofi-vol-label">${state.settings.lofiVol ?? 35}%</span>
      </div>
      <input type="range" min="0" max="100" step="5" value="${state.settings.lofiVol ?? 35}" data-input="lofi-vol" />
      <div class="rowflex" style="margin-top:10px">
        <button class="btn ghost" data-act="lofi-toggle">${lofiState.playing ? 'Ferma' : 'Riproduci'}</button>
        <button class="btn ghost" data-act="focus">Apri Focus a schermo intero</button>
      </div>
    </div>

    <div class="section">
      <div class="section-head"><h2>Oggi</h2><button class="more" data-act="studio-tab" data-v="planner">Planner ${icona('chev')}</button></div>
      <div class="list-card">
        ${plannerItems().filter((p) => !p.fatto).slice(0, 5).map((p) => `
          <div class="row">
            <div class="grow"><div class="title">${esc(p.titolo)}</div><div class="sub">${gioRel(p.data)}</div></div>
            <button class="icon-btn tiny" data-act="planner-toggle" data-id="${esc(p.id)}" aria-label="Completa">✓</button>
          </div>`).join('') || `<div class="row"><div class="grow"><div class="sub">Niente in programma. Aggiungi un impegno nel planner.</div></div></div>`}
      </div>
    </div>
  `;
}

function gioRel(iso) {
  const g = giorniA(iso);
  if (g === 0) return 'Oggi';
  if (g === 1) return 'Domani';
  if (g === -1) return 'Ieri';
  return fmtData(iso);
}

function htmlStudioPlanner() {
  const items = plannerItems();
  const oggi = new Date();
  const y = oggi.getFullYear();
  const m = oggi.getMonth();
  const primo = new Date(y, m, 1);
  const offset = (primo.getDay() + 6) % 7;
  const giorniMese = new Date(y, m + 1, 0).getDate();
  const perGiorno = new Map();
  items.forEach((p) => {
    if (!perGiorno.has(p.data)) perGiorno.set(p.data, []);
    perGiorno.get(p.data).push(p);
  });
  const cells = [];
  for (let i = 0; i < offset; i++) cells.push('<span class="cal-day vuoto"></span>');
  for (let d = 1; d <= giorniMese; d++) {
    const iso = `${y}-${String(m + 1).padStart(2, '0')}-${String(d).padStart(2, '0')}`;
    const lista = perGiorno.get(iso) || [];
    const isOggi = iso === oggiISO();
    cells.push(`<span class="cal-day ${isOggi ? 'today' : ''} ${lista.length ? 'has' : ''}" title="${lista.length} impegni">${d}${lista.length ? '<i></i>' : ''}</span>`);
  }
  return `
    <div class="section">
      <div class="cal-card">
        <div class="cal-head">${oggi.toLocaleDateString('it-IT', { month: 'long', year: 'numeric' })}</div>
        <div class="cal-week"><span>L</span><span>M</span><span>M</span><span>G</span><span>V</span><span>S</span><span>D</span></div>
        <div class="cal-grid">${cells.join('')}</div>
      </div>
    </div>

    <div class="section">
      <div class="section-head"><h2>Nuovo impegno</h2></div>
      <div class="form-card">
        <input class="text-input" id="planner-titolo" placeholder="Es. Ripassare le derivate" maxlength="80" />
        <div class="rowflex" style="margin-top:10px;gap:10px">
          <input class="text-input" type="date" id="planner-data" value="${oggiISO()}" style="flex:1" />
          <button class="btn small" data-act="planner-add">Aggiungi</button>
        </div>
      </div>
    </div>

    <div class="section">
      <div class="section-head"><h2>In programma</h2><span class="muted tiny">${items.filter((p) => !p.fatto).length} da fare</span></div>
      <div class="list-card">
        ${items.length ? items.map((p) => `
          <div class="row ${p.fatto ? 'done' : ''}">
            <button class="check ${p.fatto ? 'on' : ''}" data-act="planner-toggle" data-id="${esc(p.id)}" aria-label="Fatto"></button>
            <div class="grow"><div class="title">${esc(p.titolo)}</div><div class="sub">${gioRel(p.data)}</div></div>
            <button class="icon-btn tiny" data-act="planner-del" data-id="${esc(p.id)}" aria-label="Elimina">${icona('close')}</button>
          </div>`).join('') : `<div class="row"><div class="grow"><div class="sub">Planner vuoto.</div></div></div>`}
      </div>
    </div>

    <div class="section">
      <div class="section-head"><h2>Obiettivi di studio</h2><span class="muted tiny">${(state.study?.goals || []).length} attivi</span></div>
      <div class="list-card">
        ${(state.study?.goals || []).length ? (state.study.goals).map((g) => `
          <div class="row ${g.fatto >= g.target ? 'done' : ''}">
            <div class="grow">
              <div class="title">${esc(g.testo)}</div>
              <div class="sub">${g.fatto || 0}/${g.target}${g.scadenza ? ' · ' + gioRel(g.scadenza) : ''}</div>
              <div class="rw-bar" style="margin:8px 0 2px"><i style="width:${Math.round(((g.fatto || 0) / g.target) * 100)}%"></i></div>
            </div>
            <button class="icon-btn tiny" data-act="goal-avanza" data-id="${esc(g.id)}" aria-label="Aggiungi progresso">+1</button>
            <button class="icon-btn tiny" data-act="goal-del" data-id="${esc(g.id)}" aria-label="Elimina">${icona('close')}</button>
          </div>`).join('') : `<div class="row"><div class="grow"><div class="sub">Nessun obiettivo. Aggiungine uno qui sotto.</div></div></div>`}
      </div>
      <div class="form-card" style="margin-top:10px">
        <input class="text-input" id="goal-testo" placeholder="Es. Ripassare 3 capitoli di storia" maxlength="90" />
        <div class="rowflex" style="margin-top:10px;gap:10px">
          <input class="text-input" type="date" id="goal-data" style="flex:1" />
          <input class="text-input" type="number" id="goal-target" min="1" max="99" value="5" style="width:76px" aria-label="Passi" />
          <button class="btn small" data-act="goal-add">Crea</button>
        </div>
      </div>
    </div>
  `;
}

function htmlStudioNote() {
  const note = state.study?.notes || [];
  return `
    <div class="section">
      <div class="rowflex">
        <button class="btn small" data-act="nota-new">Nuovo appunto</button>
        <button class="btn small ghost" data-act="nota-import">Importa file</button>
      </div>
    </div>
    <div class="section">
      <div class="section-head"><h2>Archivio locale</h2><span class="muted tiny">${note.length} file</span></div>
      <div class="list-card">
        ${note.length ? note.map((n) => `
          <button class="row row-btn" data-act="nota-open" data-id="${esc(n.id)}">
            <span class="note-ico">📄</span>
            <div class="grow" style="text-align:left">
              <div class="title">${esc(n.titolo)}</div>
              <div class="sub">${fmtData(n.data)} · ${esc((n.testo || '').slice(0, 60))}${(n.testo || '').length > 60 ? '…' : ''}</div>
            </div>
            ${icona('chev')}
          </button>`).join('') : `<div class="row"><div class="grow"><div class="sub">Nessun appunto. Importa un PDF convertito in testo o scrivine uno.</div></div></div>`}
      </div>
    </div>
    <div class="section">
      <div class="disclaimer">Gli appunti restano in <b>localStorage</b> sul dispositivo. Per file grandi usa l’import come testo: nessun cloud, nessun upload.</div>
    </div>
  `;
}

function htmlStudioLavagna() {
  return `
    <div class="section">
      <div class="lavagna-bar">
        <div class="lavagna-colori">
          ${['#FA2D48', '#FFD60A', '#34D399', '#0A84FF', '#BF5AF2', '#F5F5F7'].map((c) => `
            <button class="lavagna-dot ${c === '#FA2D48' ? 'on' : ''}" data-act="lavagna-colore" data-lavagna-colore="${c}" data-c="${c}" style="background:${c}" aria-label="${c}"></button>`).join('')}
        </div>
        <input type="range" min="1" max="18" step="1" value="4" data-input="lavagna-spessore" style="max-width:90px" />
        <button class="btn small ghost" data-act="lavagna-pulisci">Pulisci</button>
        <button class="btn small" data-act="lavagna-export">PNG</button>
      </div>
      <div class="lavagna-wrap">
        <canvas id="whiteboard"></canvas>
      </div>
      <div class="disclaimer" style="margin-top:10px">Disegno fluido su canvas, salvato automaticamente. Esporta in PNG con un tocco.</div>
    </div>
  `;
}

const LIBRI = [
  { nome: 'Hub Scuola', emoji: '📗', url: 'https://www.hubscuola.it/', sub: 'Libri digitali e esercizi' },
  { nome: 'Hub Test', emoji: '📝', url: 'https://www.hubtest.it/', sub: 'Verifiche e palestre' },
  { nome: 'Google Classroom', emoji: '🎒', url: 'https://classroom.google.com/', sub: 'Corsi e materiali' },
  { nome: 'Teams', emoji: '💬', url: 'https://teams.microsoft.com/', sub: 'Lezioni e chat' },
  { nome: 'Portale Argo', emoji: '🏫', url: 'https://portaleargo.it/famiglia/', sub: 'Registro ufficiale' },
];

function htmlStudioLibri() {
  return `
    <div class="section">
      <div class="section-head"><h2>Libri e piattaforme</h2></div>
      <div class="books-grid">
        ${LIBRI.map((l) => `
          <a class="book-card" href="${l.url}" target="_blank" rel="noopener noreferrer">
            <span class="book-emoji">${l.emoji}</span>
            <span class="book-name">${l.nome}</span>
            <span class="book-sub">${l.sub}</span>
            <span class="book-open">Apri ↗</span>
          </a>`).join('')}
      </div>
    </div>
    <div class="section">
      <div class="disclaimer">Le piattaforme scolastiche bloccano l’incorporamento in una pagina esterna per sicurezza: si aprono nel browser o nell’app installata. La PWA resta installata e i tuoi dati restano qui.</div>
    </div>
  `;
}

function htmlStudioAi() {
  const key = getAiKey();
  return `
    <div class="section">
      <div class="section-head"><h2>Assistente AI</h2><span class="muted tiny">BYOK</span></div>
      <div class="form-card">
        <div class="settings-row" style="border:0;padding:0 0 10px">
          <div class="grow"><div class="t">Gemini API key</div><div class="d">Resta solo su questo dispositivo</div></div>
        </div>
        <input class="text-input" id="ai-key" type="password" placeholder="AIza…" value="${esc(key)}" autocomplete="off" />
        <div class="rowflex" style="margin-top:10px;gap:10px">
          <select class="select" id="ai-model" style="flex:1">
            <option value="gemini-2.5-flash">Gemini 2.5 Flash</option>
            <option value="gemini-2.5-pro">Gemini 2.5 Pro</option>
            <option value="gemini-2.0-flash">Gemini 2.0 Flash</option>
          </select>
          <button class="btn small ghost" data-act="ai-save">Salva</button>
        </div>
        <textarea class="text-input" id="ai-prompt" rows="4" placeholder="Es. Spiegami la fotosintesi con un esempio semplice" style="margin-top:10px"></textarea>
        <button class="btn" data-act="ai-ask" style="margin-top:10px">Chiedi</button>
        <div id="ai-out" class="ai-out"></div>
      </div>
    </div>
    <div class="section">
      <div class="disclaimer">La richiesta parte direttamente dal tuo browser verso Google con la tua chiave: nessun server glassUP in mezzo. Non incollare dati personali del registro.</div>
    </div>
  `;
}

function htmlStudioPremi() {
  const r = state.rewards || {};
  return `
    <div class="section">
      <button class="banner" data-act="wrapped">
        <div class="b-icon">✨</div>
        <div class="grow">
          <div class="b-title">GlassUP Wrapped</div>
          <div class="b-text">La tua media, le materie e i momenti di studio in un poster da salvare.</div>
        </div>
        ${icona('chev')}
      </button>
    </div>
    <div class="section">
      <div class="reward-hero">
        <div class="rw-points">${r.punti || 0}<small>punti</small></div>
        <div class="rw-sub">Serie ${r.streak || 0} giorni · Livello ${livello()} ${titoloLivello()}</div>
        <div class="rw-bar"><i style="width:${Math.round(percentualeLivello() * 100)}%"></i></div>
        <div class="rw-xp">${xpTotale()} XP · ${xpAlProssimo()} al prossimo livello</div>
      </div>
    </div>
    <div class="section">
      <div class="section-head"><h2>Ricompense</h2></div>
      <div class="reward-grid">
        ${RICOMPENSE.map((x) => {
          const preso = r.riscattati?.[x.id];
          const puoi = (r.punti || 0) >= x.costo && !preso;
          return `<button class="reward-card ${preso ? 'done' : ''}" data-act="reward" data-id="${x.id}" ${preso || !puoi ? 'disabled' : ''}>
            <span class="rw-emoji">${x.emoji}</span>
            <span class="rw-name">${x.nome}</span>
            <span class="rw-cost">${preso ? 'Sbloccato' : x.costo + ' pt'}</span>
          </button>`;
        }).join('')}
      </div>
    </div>
    <div class="section">
      <div class="section-head"><h2>Badge</h2></div>
      <div class="badge-grid">
        ${obiettivi().slice(0, 9).map((o) => `<div class="badge-card ${o.sbloccato ? 'on' : ''}">
          <span>${o.emoji}</span><b>${esc(o.titolo)}</b><small>${o.sbloccato ? 'Sbloccato' : esc(o.desc)}</small>
        </div>`).join('')}
      </div>
    </div>
  `;
}

/* ---------------- Render principale ---------------- */

function renderScreens(forceAll = false) {
  const mappa = [renderScopri, renderVoti, renderBuste, renderTutto, renderStudio, renderCerca];
  const schermi = $$('.screen');
  if (forceAll) {
    mappa.forEach((fn, i) => {
      fn();
      if (schermi[i]) schermi[i].dataset.rev = String(uiRevision);
    });
    return;
  }
  const i = state.tab || 0;
  const scr = schermi[i];
  if (scr && scr.dataset.rev === String(uiRevision)) return;
  const fn = mappa[i];
  if (fn) fn();
  if (scr) scr.dataset.rev = String(uiRevision);
}

function mostraTab(i) {
  state.tab = i;
  $$('.screen').forEach((s, k) => s.classList.toggle('active', k === i));
  $$('#tabbar .tab').forEach((t, k) => t.classList.toggle('active', k === i));
  renderScreens();
  if (window.aggiornaLenteTab) window.aggiornaLenteTab(i);
  const bar = $('#tabbar');
  if (bar) bar.dataset.tab = String(i);
  window.scrollTo({ top: 0, behavior: state.settings.animazioni && !prestazioniForzate() ? 'smooth' : 'auto' });
  if (i === 5) setTimeout(() => $('#search-input')?.focus(), 120);
}

function aggiornaBadgeBuste() {
  const tab = $$('#tabbar .tab')[2];
  if (!tab) return;
  const n = carteChiuse().length;
  let b = tab.querySelector('.badge');
  if (!n) { b?.remove(); return; }
  if (!b) {
    b = document.createElement('span');
    b.className = 'badge';
    tab.appendChild(b);
  }
  b.textContent = n > 9 ? '9+' : String(n);
}
