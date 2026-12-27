# BoothTally — Craft Fair POS &amp; Live-Stand-Break-even-Tracker

**Tippe jeden Verkauf offline ab. Erreiche deine Standgebühren im Live-Ticker.**

BoothTally ist eine Android-App, die speziell für Kunsthandwerker, Töpfer, Kerzenzieher, Juweliere und Wochenmarkt-Händler entwickelt wurde, die in Funklöchern auf Märkten arbeiten.

## Hauptmerkmale
- **Ein-Daumen-Haptik-Gitter**: Kontrastreiche taktile SKU-Tippkacheln mit sofortiger atomarer Lagerbestandsreduzierung und 1-Tipp-Widerruf.
- **Live-Standgebühren-Break-even-Thermometer**: Benutzerdefinierte Compose-`Canvas`-Anzeige zur Verfolgung von Meilensteinen von `Gebühr &amp; Reise gedeckt` -> `COGS gedeckt` -> `Nettogewinnzone`.
- **100% Offline-Gratisstufe**: Kein Zwangsanmeldezwang, keine Werbung, sofortiger Kaltstart, Bar / Karte / Venmo-Aufteilung, Bestands-Warnungen und CSV-Export.
- **Pro-Stufe (Google Play Billing v8)**:
  - **Gemini 2.5 Flash Bestands- &amp; Preisberater** (analysiert Verkaufsgeschwindigkeit und optionales Standfoto mit offline-deterministischem Fallback).
  - **Optionaler Google-Login &amp; Cloud-Sync** über Helfer-Geräte hinweg.
  - **Steuerberater-fertige Saison-GuV &amp; MwSt.-Bericht**.
- **Native Android-Superkräfte**: Jetpack Glance Startbildschirm-Widget &amp; App-Verknüpfungen.

## Build &amp; Verifizierung
Die Cloud-CI führt `./gradlew spotlessCheck detekt lintDebug testDebugUnitTest` auf GitHub Actions aus.
