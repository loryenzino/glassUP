# glassUP

Il registro DiDiUP/Argo con un'altra faccia: media sempre in vista, voti come carte da collezione, buste animate, focus, compiti, presenze e bacheca in un'unica app vetrosa.

**Sito web:** apri `index.html` (o la versione pubblicata su GitHub Pages) da Safari/iPhone, Chrome o desktop.
**Android:** APK nella cartella `download/`, sorgenti in `android/`.

> Progetto **non ufficiale**, non affiliato ad Argo Software S.r.l. Non chiede e non salva credenziali.

## Cosa c'è

- **Scopri** — media ufficiale DiDiUP, saluto, ultimi voti, impegni di oggi e domani, compiti, pensiero del giorno.
- **Voti** — hero con anello della media, filtri per periodo, materie con medie, elenco voti con badge.
- **Buste** — pacchetti da 3 carte, apertura animata carta per carta, rarità con effetti, album filtrabile, busta del giorno con serie, probabilità.
- **Tutto** — timeline unica di voti, compiti, eventi, note, bacheca e diario, con filtri.
- **Studio** — timer di concentrazione con mini-player, musica Lo-Fi sintetizzata offline, planner con calendario, appunti locali, obiettivi, lavagna con export PNG, libri digitali, assistente AI BYOK (Gemini) e reward system.
- **Calendario** — vista mensile con navigazione, pallini per categoria e dettaglio del giorno selezionato; eventi, compiti, voti, presenze e impegni di Studio uniti. Si apre da *Scopri → Calendario* o da *Eventi → Apri calendario*.
- **Cerca** — ricerca in voti, materie, compiti, docenti, bacheca.
- **Extra** — calcolatrice, sufficienza, pagella, focus con XP, presenze, eventi, bacheca, dettaglio materia, **GlassUP Wrapped**.
- **I miei dati** — inserimento manuale di nome, scuola, classe, voti, presenze (assenze, ritardi, uscite), compiti ed eventi, con modifica ed eliminazione. Tutto resta in `localStorage` e non richiede account Argo.
- **Personalizza** — design system **Liquid Glass** o **Material 3**, vetro (blur, opacità, riflessi, raggio), densità, icone, etichette, tema chiaro/scuro/AMOLED, accento, sfondo, icona app, prestazioni automatiche; privacy (nascondi voti/media, media finta), media DiDiUP o tutti i voti.

## Taskbar Liquid Glass

La barra in basso usa una **lente di vetro trascinabile**: si può trascinare col dito (o col mouse), le icone si illuminano al passaggio e al rilascio la lente fa snap sulla sezione più vicina con una molla. Sopra la barra compare il **mini-player** con il timer di studio e la traccia Lo-Fi. Tutto è guidato da CSS variables e `data-*`, quindi ogni modifica si vede subito senza riavviare.

## Studio local-first

Tutto lo Studio vive in `localStorage`: planner, appunti (import `.txt`/`.md`), obiettivi, lavagna (canvas, export PNG), punti e serie. La musica Lo-Fi è **sintetizzata con Web Audio** (pioggia, caffè, spazio, piano): nessun file audio scaricato. L'AI è **BYOK**: la chiave Gemini resta sul dispositivo e le richieste partono dal browser verso Google, senza server glassUP.

## Conti e medie

La media predefinita è quella **ufficiale di DiDiUP** (campo `mediaGenerale` del registro). In alternativa l'app ricalcola la media delle medie di materia, rispettando `faMedia` ed escludendo Comportamento. C'è anche l'opzione "Tutti i voti".

## Dati veri sul sito

Il sito supporta **due modalità**:

1. **Login diretto (Codice scuola + Utente + Password, consigliato su iPhone)** — identico all'app Android, tramite il Cloudflare Worker gratuito in [`worker/worker.js`](./worker/worker.js) (stateless: aggira i blocchi CORS del browser e il redirect `it.argosoft.didup.famiglia.new://`, senza salvare password). Vedi [`worker/README.md`](./worker/README.md) per il deploy in 2 minuti.
2. **SPID/CIE o import manuale** — tramite **Segnalibro magico** da Safari su `portaleargo.it/famiglia` oppure **File JSON** esportato dall'app Android.
3. **Inserimento a mano** — da *Scopri → I miei dati* (o da *Personalizza → Account*) puoi aggiungere profilo, voti, presenze, compiti ed eventi senza collegare nulla; utile per provare l'app o per correggere singole voci.

## PWA

Il sito è una PWA: da Safari → *Condividi → Aggiungi alla schermata Home*. Funziona anche offline grazie al service worker.

## Android

Requisiti: JDK 17, Android SDK 35, Gradle 8.11.

```
gradle -p android assembleDebug
```

L'APK di debug finisce in `android/app/build/outputs/apk/debug/`.

## Struttura del sito

| File | Contenuto |
| --- | --- |
| `index.html` | shell, tab bar con lente, mini-player, manifest |
| `styles.css` | design system Apple/Material 3, componenti, animazioni |
| `data.js` | demo, stato, preset, medie, carte, rarità, reward |
| `study.js` | Studio: focus, Lo-Fi Web Audio, planner, appunti, lavagna, AI, Wrapped |
| `screens.js` | Scopri, Voti, Buste, Tutto, Studio, Cerca |
| `overlays.js` | impostazioni, strumenti, compiti, focus, presenze, eventi, bacheca, dettaglio, buste, appunti, Wrapped |
| `app.js` | bootstrap, eventi, aspetto, drag della taskbar, performance, service worker |
| `sw.js` | cache offline della shell |

## Privacy

Tutti i dati restano sul dispositivo (`localStorage`), nessun server, nessun tracciamento. L'import da segnalibro/file è locale. La repo non contiene dati personali reali: la demo usa nomi e voti inventati.
