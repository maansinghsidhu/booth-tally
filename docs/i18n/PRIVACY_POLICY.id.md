# Kebijakan Privasi — BoothTally

**Tanggal Efektif:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (Maani Singh)  
**Kontak:** maanindersinghsidhu@gmail.com  
**Alamat:** 89 Queens Head Road, Birmingham, UK

## 1. Berbasis Offline & Tanpa Akun Paksa
BoothTally bekerja 100% offline untuk mencatat penjualan pasar, inventaris SKU, biaya booth, dan ekspor CSV. Anda tidak pernah diwajibkan untuk membuat akun atau masuk untuk menggunakan aplikasi inti.

## 2. Data yang Disimpan Secara Lokal di Perangkat Anda
Acara pasar, harga SKU, biaya, jumlah stok, dan catatan penjualan ketuk disimpan secara lokal dalam database Room Android yang terenkripsi saat istirahat dan preferensi DataStore di perangkat Anda.

## 3. Sinkronisasi Cloud Opsional & Penasihat AI (Pro)
- **Masuk dengan Google Opsional & Sinkronisasi Cloud Firestore**: Hanya diaktifkan jika Anda secara eksplisit masuk dengan Google di Pengaturan. Catatan booth yang disinkronkan disimpan dalam Cloud Firestore terisolasi penyewa di bawah ID pengguna yang diautentikasi (`/users/{uid}/...`).
- **Penasihat Restock & Harga Gemini**: Hanya mengirimkan metrik performa SKU anonim dan foto booth opsional yang Anda pilih melalui Pemilih Foto Android tanpa izin saat Anda mengetuk "Analisis Performa Pasar."
- **Google Play Billing**: Langganan dan pembelian seumur hidup diproses secara aman oleh Google Play. BoothTally tidak pernah melihat atau menyimpan detail kartu pembayaran Anda.

## 4. Izin & Iklan
BoothTally berisi **nol iklan**, **nol pelacak iklan pihak ketiga**, dan meminta **nol izin runtime sensitif** (tanpa akses kamera, kontak, atau lokasi).

## 5. Penghapusan & Kontak
Anda dapat keluar, menghapus data lokal dengan menghapus penyimpanan aplikasi, atau meminta penghapusan catatan yang disinkronkan cloud kapan saja dengan mengirim email ke `maanindersinghsidhu@gmail.com`.
