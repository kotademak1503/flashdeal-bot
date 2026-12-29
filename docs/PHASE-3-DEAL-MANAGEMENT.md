# Fase 3 — Deal Management

Versi aplikasi: **0.3.0** (versionCode 3)

## Fitur
- Tambah promo dengan nama produk, toko, harga, tautan produk, jadwal mulai, dan catatan.
- Edit dan hapus promo yang tersimpan.
- Penyimpanan lokal persisten menggunakan Room Database.
- Daftar promo, ringkasan dashboard, dan jadwal membaca data dari database.
- Validasi nama, harga, format jadwal, dan URL HTTP/HTTPS.
- Tautan produk dapat dibuka melalui browser perangkat.

## Format jadwal
Gunakan format 24 jam: `YYYY-MM-DD HH:MM`, contoh `2027-01-15 20:30`.

## Catatan
- Data tersimpan lokal di perangkat; belum disinkronkan ke cloud.
- Tautan produk hanya disimpan dan dibuka. Aplikasi belum mengambil harga atau stok otomatis dari marketplace.
- Countdown dan notifikasi belum termasuk fase ini.
- Data yang sudah ada pada versi sebelumnya belum otomatis dimigrasikan karena versi sebelumnya hanya memakai data contoh, bukan database promo.

## Pengujian
Unit test memeriksa validasi URL, format jadwal, dan kelengkapan input. Build APK dan tes dijalankan melalui GitHub Actions.
