# glassUP 1.2

Client **non ufficiale** per DiDUP / Argo Famiglia (Android), con interfaccia in stile iOS/ConvX "liquid glass".

> Progetto non affiliato ad Argo Software S.r.l. Le API non sono pubbliche e possono cambiare senza preavviso.
> Non inserire le credenziali in questa app se non ti fidi: il login ufficiale avviene nella pagina di portaleargo.it.

## Installazione

1. Copia `glassUP-1.2.apk` sul telefono.
2. Apri il file e consenti l'installazione da origini sconosciute.
3. Accetta il permesso notifiche (serve per i promemoria del giorno prima).

APK firmato in debug: va bene per uso personale, non per il Play Store.

## Login

- **Accedi sul sito Argo**: apre la pagina ufficiale di portaleargo.it dentro l'app (WebView). Funziona con codice scuola + utente + password.
- SPID/CIE: alcuni provider bloccano i browser incorporati. Se il provider rifiuta la WebView, usa la pagina ufficiale in un browser oppure il login con password.
- **Esplora con dati di esempio**: modalità demo, nessuna credenziale e nessuna rete.

Le credenziali, se scegli "Ricorda", restano cifrate sul dispositivo con Android Keystore. Nessun dato viene inviato a terzi.

## Funzioni

- Home con saluto, messaggio motivazionale del giorno, media, voti, compiti e promemoria di oggi/domani.
- **Voti**: media reale, media per materia, voti per materia, commenti ironici sui voti insufficienti e complimenti sui voti alti.
- **Tutto**: timeline unica con voti, compiti, diario, assenze, ritardi, uscite, circolari, note, fuori classe e pagamenti. Filtri per tipo.
- **Presenze**: assenze, ritardi, uscite e stato delle giustificazioni.
- **Eventi**: calendario con tutti gli impegni futuri, prossimo impegno e riepilogo della settimana.
- **Compiti**: sezione dedicata con "Per materia" e "Diario di classe".
- **Bacheca**: circolari e comunicazioni, con evidenza di quelle da leggere.
- **Strumenti**:
  - calcolatrice integrata (parser completo, parentesi, potenze, funzioni);
  - sufficienza: quanti 6/7/8/9/10 servono per raggiungere l'obiettivo, materia per materia;
  - pagella: media delle medie e voto proposto con arrotondamento (< ,50 scende, ≥ ,50 sale).
- **Privacy**: nascondi voti, nascondi media, media finta con valore personalizzabile.
- **Notifiche locali**: ogni sera (ora configurabile) un promemoria con gli impegni di domani (compiti, verifiche, assenze da giustificare, pagamenti…).
- **Personalizzazione**: tema chiaro/scuro/sistema, 12 accenti + **color picker HSV completo**, 5 sfondi animati, trasparenza, angoli, sfocatura, dimensione testo, bordi, granulosità, animazioni, soprannome e cambio profilo figlio.

## Note tecniche

- Kotlin 2.0.21, Jetpack Compose Material 3, minSdk 26, targetSdk 35.
- Font Plus Jakarta Sans, superfici in vetro, barra inferiore flottante, gruppi in stile iOS.
- Notifiche con WorkManager.
- Build: `gradle assembleDebug`.
