# Worker ponte Argo per glassUP Web

Questo Cloudflare Worker permette il **login diretto (Codice scuola + Utente + Password)** dal sito `glassUP` (anche su Safari iPhone / PWA), aggirando i blocchi CORS del browser e il redirect `it.argosoft.didup.famiglia.new://login-callback`.

- **Gratuito:** rientra nel piano Free di Cloudflare Workers (100.000 richieste/giorno).
- **Stateless:** non salva password, token o voti sul server; fa solo da ponte verso i server ufficiali `portaleargo.it`.

## Deploy rapido (2 minuti, anche dal browser)

1. Crea un account gratuito su [dash.cloudflare.com](https://dash.cloudflare.com).
2. Vai su **Workers & Pages → Create → Create Worker**, dai un nome (es. `glassup-auth`) e clicca **Deploy**.
3. Clicca **Edit code**, incolla tutto il contenuto di [`worker.js`](./worker.js) e clicca **Deploy**.
4. Copia l'URL del tuo Worker (es. `https://glassup-auth.tuonome.workers.dev`).

Oppure da terminale nella cartella `worker/`:

```bash
npx wrangler login
npx wrangler deploy
```

## Collegarlo al sito glassUP

Hai due modi:

- **Per tutti gli utenti del tuo sito:** incolla l'URL del Worker in `GLASSUP_DEFAULT_API` dentro `data.js` (riga 4) e fai push su GitHub. Così chi apre il sito da iPhone fa subito login senza configurare nulla.
- **Solo sul tuo dispositivo:** apri `glassUP → Collega il registro → Impostazioni server`, incolla l'URL del Worker e salva.
