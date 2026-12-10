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
- **Cerca** — ricerca in voti, materie, compiti, docenti, bacheca.
- **Extra** — calcolatrice, sufficienza, pagella, focus con XP, presenze, eventi, bacheca, dettaglio materia.
- **Personalizza** — tema chiaro/scuro/sistema, accento, sfondo, dimensione testo, privacy (nascondi voti/media, media finta), media DiDiUP o tutti i voti.

## Conti e medie

La media predefinita è quella **ufficiale di DiDiUP** (campo `mediaGenerale` del registro). In alternativa l'app ricalcola la media delle medie di materia, rispettando `faMedia` ed escludendo Comportamento. C'è anche l'opzione "Tutti i voti".

## Dati veri sul sito

Il sito supporta **due modalità**:

1. **Login diretto (Codice scuola + Utente + Password, consigliato su iPhone)** — identico all'app Android, tramite il Cloudflare Worker gratuito in [`worker/worker.js`](./worker/worker.js) (stateless: aggira i blocchi CORS del browser e il redirect `it.argosoft.didup.famiglia.new://`, senza salvare password). Vedi [`worker/README.md`](./worker/README.md) per il deploy in 2 minuti.
2. **SPID/CIE o import manuale** — tramite **Segnalibro magico** da Safari su `portaleargo.it/famiglia` oppure **File JSON** esportato dall'app Android.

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
| `index.html` | shell, tab bar, manifest |
| `styles.css` | design system, componenti, animazioni |
| `data.js` | demo, stato, medie, carte, rarità, obiettivi |
| `screens.js` | Scopri, Voti, Buste, Tutto, Cerca |
| `overlays.js` | impostazioni, strumenti, compiti, focus, presenze, eventi, bacheca, dettaglio, buste |
| `app.js` | bootstrap, eventi, tema, swipe, service worker |

## Privacy

Tutti i dati restano sul dispositivo (`localStorage`), nessun server, nessun tracciamento. L'import da segnalibro/file è locale. La repo non contiene dati personali reali: la demo usa nomi e voti inventati.
