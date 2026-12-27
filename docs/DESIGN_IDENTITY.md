# BoothTally — Design Identity & Visual Craft Specification

## 1. Design Archetype
**Artisan Market Tap-Board** — Inspired by physical kraft-cardstock booth tally sheets, kiln-fired terracotta ceramics, and hardware POS clickers. Built for sun-glare outdoor farmers markets and crowded indoor craft fairs where makers operate one-handed with zero signal.

## 2. Verified Color System (`>= 4.5:1` WCAG Contrast)
- **Light Mode (Warm Kraft Cardstock)**:
  - `background`: `#FFFDF8` · `surface`: `#FAF5EB` · `surfaceVariant`: `#F0E8D8`
  - `onBackground` / `onSurface`: `#1E1915` (Espresso Ink) · `onSurfaceVariant`: `#594E45`
  - `primary` (Kiln Terracotta): `#C84B31` (`onPrimary`: `#FFFFFF` — 4.67:1 contrast)
  - `primaryContainer`: `#FBE0D8` (`onPrimaryContainer`: `#4D160B`)
  - `secondary` (Copper Patina Teal): `#2B7A78` (`onSecondary`: `#FFFFFF` — 5.07:1 contrast)
  - `secondaryContainer`: `#D6EFEF` (`onSecondaryContainer`: `#0C3837`)
  - `tertiary` (Harvest Ochre): `#8F5B14` (`onTertiary`: `#FFFFFF`)
  - `error`: `#B3261E` (`onError`: `#FFFFFF`)
- **Dark Mode (Evening Market Canopy)**:
  - `background`: `#171412` · `surface`: `#211C19` · `surfaceVariant`: `#2E2723`
  - `onBackground` / `onSurface`: `#F7F1E7` · `onSurfaceVariant`: `#CBC0B4`
  - `primary`: `#F08A73` (`onPrimary`: `#3B0F06`)
  - `secondary`: `#5FC2BE` (`onSecondary`: `#072726`)
  - `tertiary`: `#E7B769` (`onTertiary`: `#341F00`)
- **Material You Dynamic Color**: Optional toggle in Settings (`useDynamicColor`, defaults to `false` to preserve the signature Artisan Market Tap-Board brand palette on first impression).

## 3. Typography & Numeric Discipline
- **Display & Body**: Clean geometric sans (`FontFamily.SansSerif` / Outfit-inspired weights: SemiBold headers, Medium tile titles, Regular labels) with generous line-height (`1.35x`) resilient up to `150%` system `fontScale`.
- **Tabular Numerals (`tnum`)**: `FontFamily.Monospace` with `fontFeatureSettings = "tnum"` on every dollar amount, breakeven target, SKU stock badge, sell-through velocity (`units/hr`), and tender total so counters never jitter when tapping sales.

## 4. Navigation Paradigm: One-Thumb Haptic Grid Pad
- **Pinned Live Booth-Fee Breakeven Progress Ribbon** (`statusBarsPadding()`): Always visible above the tap grid showing active market, Gross Sales, Remaining-to-Breakeven (or `+Net Profit`), and active Tender (`Cash` / `Card` / `Venmo`).
- **4-Destination Thumb Navigation Bar**:
  1. `Tap Pad` — Tactile 2-column SKU tap-tile matrix (`>= 88.dp` touch target), atomic stock badges, instant `HapticFeedbackType.LongPress` / `TextHandleMove` confirmation, and 1-tap `Undo` action.
  2. `Breakeven` — Interactive Compose `Canvas` Booth-Fee Breakeven Thermometer Gauge + full P&L breakdown, tender split, SKU velocity leaderboard, and CSV / Plain-Text / Pro Season PDF export.
  3. `Stock & Fair` — Market Event switcher & booth cost editor, SKU catalog & stock restock editor, and **Gemini 2.5 Flash Post-Market Restock & Pricing Advisor** (with zero-permission Android Photo Picker booth-table audit).
  4. `Settings` — Billing v8 Pro upgrade, clearly labeled Debug/Test Pro Preview toggle, Material You toggle, optional Google Sign-In + multi-tenant Cloud Sync, and bounded JSON/CSV backup import.

## 5. Signature Canvas & Native Android Superpowers
- **Compose Canvas Booth-Fee Breakeven Thermometer Gauge**: Custom-drawn segmented horizontal/arc thermometer with animated fill, milestone tick flags (`Fee + Travel Covered` -> `COGS Covered` -> `Net Profit Zone`), and high-contrast accessible labels.
- **Native Android Superpowers**:
  - **Jetpack Glance Home/Lock-Screen Widget (`BoothGlanceWidget`)**: Live Gross Sales, Net Profit / Breakeven remaining, and 1-tap launch to Tap Pad.
  - **Static App Shortcuts (`shortcuts.xml`)**: Long-press icon shortcuts for Tap Pad, Breakeven Gauge, and Export Day Ledger.
