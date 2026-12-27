# BoothTally — Kasir Pasar Seni & Pelacak Impas Booth Langsung

**Ketuk setiap penjualan secara offline. Saksikan biaya booth impas secara langsung.**

BoothTally adalah aplikasi Android yang dirancang khusus untuk pembuat kerajinan, pembuat keramik, pembuat lilin, perhiasan, dan vendor pasar petani yang bekerja di area tanpa sinyal seluler di pameran.

## Fitur Utama
- **Papan Grid Haptic Satu Jempol**: Matriks ketuk SKU taktil kontras tinggi dengan penurunan stok atom instan dan Urungkan 1-ketuk.
- **Termometer Impas Biaya Booth Langsung**: Pengukur `Canvas` Compose kustom yang melacak pencapaian dari `Biaya + Perjalanan Tertutup` -> `HPP Tertutup` -> `Zona Laba Bersih`.
- **Tingkat Gratis 100% Offline**: Tanpa login paksa, tanpa iklan, peluncuran dingin instan, pembagian tender Tunai / Kartu / Venmo, lencana stok rendah, dan ekspor penyelesaian CSV / Teks Biasa.
- **Tingkat Pro (Google Play Billing v8)**:
  - **Penasihat Restock & Harga Gemini 2.5 Flash** (menganalisis kecepatan penjualan SKU dan foto meja booth opsional, dengan cadangan offline deterministik).
  - **Masuk dengan Google Opsional & Sinkronisasi Cloud Multi-Tenant** di seluruh perangkat pembantu.
  - **PDF Laba Rugi Musim & Laporan Pajak Penjualan Siap Akuntan**.
- **Superpower Android Asli**: Widget Layar Beranda/Kunci Jetpack Glance + Pintasan Aplikasi.

## Membangun & Verifikasi
CI Cloud menjalankan `./gradlew spotlessCheck detekt lintDebug testDebugUnitTest` dan KVM Maestro E2E di GitHub Actions.
