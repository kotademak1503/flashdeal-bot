# Fase 7 — Smart Deal Assistant

## Fitur
- Tab Smart Assistant dengan ringkasan jumlah promo dipantau, promo mendatang, dan promo yang perlu ditinjau.
- Rekomendasi prioritas berdasarkan promo terdekat.
- Peringatan promo yang mulai dalam 24 jam.
- Deteksi kemungkinan catatan duplikat dari tautan produk yang sama.
- Ringkasan toko yang paling sering dipantau.
- Pengingat untuk meninjau promo yang sudah melewati waktu mulai. Karena model data belum memiliki waktu berakhir, aplikasi tidak otomatis menyebut promo tersebut telah berakhir.
- Tombol tindakan membuka tautan produk terkait.

## Privasi dan cara kerja
Analisis memakai aturan deterministik di perangkat. Tidak ada API AI eksternal, biaya token, atau pengiriman daftar promo ke server. Rekomendasi adalah pengingat untuk memeriksa detail pada toko, bukan jaminan harga, stok, atau validitas promo.

## Pengujian
Unit test mencakup kondisi data kosong, prioritas jadwal terdekat, promo kurang dari 24 jam, deteksi URL duplikat, dan promo yang perlu ditinjau.

## Catatan perbaikan CI
Pengujian parser feed berjalan sebagai local JVM test. Dependensi `org.json:json` ditambahkan khusus pada konfigurasi test agar implementasi JSON nyata digunakan, bukan stub `org.json` dari mockable Android SDK.
