# BoothTally — El Sanatı Fuar POS &amp; Canlı Stant Başa Baş Takipçisi

**Her satışı çevrimdışı kaydedin. Stant masraflarının başa baş noktasını canlı izleyin.**

BoothTally, fuar alanlarındaki zayıf sinyal bölgelerinde çalışan el sanatı üreticileri, seramikçiler, mumcular, kuyumcular ve üretici pazarı satıcıları için tasarlanmış bir Android uygulamasıdır.

## Temel Özellikler
- **Tek Başparmak Dokunmatik Panel**: Anında atomik stok düşümü ve 1 dokunuşla geri alma özellikli yüksek kontrastlı SKU matrisi.
- **Canlı Başa Baş Termometresi**: `Ücret &amp; Yol Masrafı` -> `COGS` -> `Net Kar Bölgesi` aşamalarını takip eden özel Compose `Canvas` göstergesi.
- **%100 Çevrimdışı Ücretsiz Sürüm**: Zorunlu giriş yok, reklam yok, anında soğuk açılış, Nakit / Kart / Venmo ayrımı, düşük stok rozetleri ve CSV aktarımı.
- **Pro Sürüm (Google Play Billing v8)**:
  - **Gemini 2.5 Flash Stok &amp; Fiyat Danışmanı** (satış hızını ve isteğe bağlı stant fotoğrafını analiz eder).
  - **İsteğe Bağlı Google Girişi &amp; Çoklu Cihaz Bulut Senkronizasyonu**.
  - **Muhasebeciye Hazır Sezon Gelir-Gider ve KDV Raporu PDF**.
- **Yerel Android Özellikleri**: Jetpack Glance Ana Ekran Widget'ı ve Uygulama Kısayolları.

## Derleme &amp; Doğrulama
Bulut CI, GitHub Actions üzerinde `./gradlew spotlessCheck detekt lintDebug testDebugUnitTest` çalıştırır.
