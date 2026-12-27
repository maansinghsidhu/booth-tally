# BoothTally — POS per Artigianato &amp; Tracker Pareggio Stand

**Registra ogni vendita offline. Guarda le spese dello stand andare in pareggio live.**

BoothTally è un'app Android progettata specificamente per artigiani, ceramisti, produttori di candele, gioiellieri e venditori di mercatini che lavorano in zone con segnale debole.

## Caratteristiche Principali
- **Tastierino tattile a un pollice**: Matrice di tasti SKU ad alto contrasto con decremento atomico delle scorte e annullamento con 1 tocco.
- **Termometro Pareggio Spese**: Indicatore personalizzato in Compose `Canvas` per monitorare le soglie di copertura da `Spese e Viaggio` -> `COGS` -> `Zona Utile Netto`.
- **Versione Gratuita 100% Offline**: Nessun login forzato, zero pubblicità, avvio immediato, divisione contanti/carte/Venmo, avvisi scorte e export CSV.
- **Livello Pro (Google Play Billing v8)**:
  - **Consulente Prezzi e Rifornimenti Gemini 2.5 Flash** (analizza la velocità di vendita e foto del banco).
  - **Google Sign-In opzionale e Sincronizzazione Cloud** tra dispositivi.
  - **PDF GuV Stagionale e Registro IVA per commercialista**.
- **Superpoteri Android**: Widget Glance per schermata iniziale e scorciatoie rapide.

## Compilazione e Verifica
La CI esegue `./gradlew spotlessCheck detekt lintDebug testDebugUnitTest` su GitHub Actions.
