# BoothTally — Craft Fair POS & Live Booth Breakeven Tracker

**Tap every sale offline. Watch booth fees break even live.**

BoothTally is an Android app engineered specifically for craft-fair makers, ceramicists, candlemakers, jewelers, and farmers market vendors working in dead fairground cell zones.

## Key Features
- **One-Thumb Haptic Grid Pad**: High-contrast tactile SKU tap-tile matrix with instant atomic stock decrement and 1-tap Undo.
- **Live Booth-Fee Breakeven Thermometer**: Custom Compose `Canvas` gauge tracking milestones from `Fee + Travel Covered` -> `COGS Covered` -> `Net Profit Zone`.
- **100% Offline Free Tier**: Zero forced login, zero ads, instant cold launch, Cash / Card / Venmo tender split, low-stock badges, and CSV / Plain-Text settlement export.
- **Pro Tier (Google Play Billing v8)**:
  - **Gemini 2.5 Flash Restock & Pricing Advisor** (analyzes SKU sell-through velocity and optional booth-table photo, with deterministic offline fallback).
  - **Optional Google Sign-In & Multi-Tenant Cloud Sync** across helper devices.
  - **Accountant-Ready Season P&L PDF & Sales Tax Report**.
- **Native Android Superpowers**: Jetpack Glance Home/Lock-Screen Widget + App Shortcuts.

## Build & Verification
Cloud CI runs `./gradlew spotlessCheck detekt lintDebug testDebugUnitTest` and KVM Maestro E2E on GitHub Actions.
