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

Il login diretto al registro dentro una pagina web non è possibile: la procedura di Argo finisce su un indirizzo `it.argosoft.didup.famiglia.new://…`, che solo l'app sa aprire, e il browser blocca le chiamate cross-origin alle API del registro. glassUP quindi **non ti chiede mai le credenziali**.

Ci sono due strade sicure:

1. **Segnalibro magico (iPhone/Safari e desktop)** — da *Collega il registro*:
   accedi tu al portale ufficiale `portaleargo.it/famiglia`, installa il segnalibro fornito dal sito, aprilo sulla pagina dei voti: i dati vengono copiati negli appunti e poi incollati in glassUP. Nessuna credenziale passa da glassUP.
2. **File JSON** — l'app Android (dalla 1.7) esporta i dati in *Personalizza → Dati e backup*; il sito li importa da file.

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
