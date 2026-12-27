# BoothTally (`booth-tally`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #40 of 150 (Wave 2 · Position #10/30)
- **Package ID:** `com.northfield.boothtally`
- **Google Play Title (`<= 30` chars):** `BoothTally: Craft Fair POS`
- **Cluster & Pillar:** `A5` — Independent Logistics, Events, Hospitality, Rental & Service Solopreneurs (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **92/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `booth-tally-u0yzk`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `booth-tally`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#booth-tally`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Tap every sale offline. Watch booth fees break even live.
- **Competitor Gap Verified:** Craft-fair makers complain that general POS apps fail in dead fairground cell zones, craft pricing calculators have cramped UI buttons and rigid material fields, and inventory trackers lack live per-event booth-fee, travel, and sales-tax breakeven tracking.
- **Primary ASO Keyword:** `craft fair inventory tracker`
- **Secondary ASO Keywords:** `pop up market sales counter`, `craft booth profit calculator`, `vendor show sku tally offline`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **One-Thumb Haptic Grid Pad (high-contrast tactile SKU tap-tile matrix with live floating booth-fee breakeven progress ribbon)**
- **Design Archetype:** Artisan Market Tap-Board — warm kraft cardstock surfaces, kiln-brick terracotta tap tiles, and teal breakeven indicators
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FFFDF8` · Dark Surface: `#171412`
  - Primary Accent: `#C84B31` · Secondary Accent: `#2B7A78`
- **Typography Pairing:** Outfit SemiBold + JetBrains Mono Medium (tabular SKU prices & counts) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Compose Canvas Booth-Fee Breakeven Thermometer Gauge with milestone ticks (Fee Covered -> COGS Covered -> Net Profit Zone)
- **Native Android Superpower:** App Shortcuts & Lock-Screen-Friendly Quick-Tap Glance Widget showing live Gross Sales vs. Booth Breakeven remaining without opening full menus
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Market-Day P&L & Inventory Engine: tracks instantaneous cash/card/Venmo SKU taps with atomic stock decrement; computes live net_booth_profit = gross_sales - sum(item_cogs * qty_sold) - booth_fee - travel_expense - card_processing_fees; calculates exact remaining_dollars_to_breakeven and per-SKU sell-through velocity (units/hr).

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline one-thumb SKU tap counter for active market days with zero cell signal, zero login wall, and zero ads
- Live booth-fee + travel + COGS breakeven progress bar with haptic sale confirmation and undo
- Cash vs. Card/QR tender split & instant low-stock booth table badge alerts
- End-of-day plain-text & CSV market settlement ledger export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`boothtally_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`boothtally_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`boothtally_pro_lifetime`): `$49.99`
- **Pro Features:**
- Gemini 2.5 Flash booth-table photo audit & post-market restock/pricing elasticity recommendations
- Multi-device stall-helper sync & cloud inventory backup via Google Sign-In & Cloud Firestore
- Accountant-ready Multi-Market Season P&L PDF + State Sales Tax Breakdown report
- Unlimited multi-fair season analytics, variant matrix (size/colorway) & wholesale-vs-retail margin comparison
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Post-Market Restock & Pricing Advisor (gemini-2.5-flash): analyzes booth sell-through velocity and photographed booth-table layout to recommend restock batch priorities, bundle price nudges, and slow-mover clearance alerts.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`market_events`, `maker_skus`, `booth_sales_logs`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `e2e-feature-qa`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-tap-booth-sku-sales-offline.yaml`
- `.maestro/02-verify-booth-fee-breakeven.yaml`
- `.maestro/03-export-market-day-csv.yaml`
