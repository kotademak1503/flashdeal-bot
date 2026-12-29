# FlashDeal Bot — Fase 2

Fase 2 menambahkan kerangka antarmuka dashboard menggunakan Kotlin dan Jetpack Compose.

## Layar yang tersedia
- **Beranda:** ringkasan promo, promo berikutnya, dan pintasan ke daftar promo/jadwal.
- **Promo:** daftar kartu promo contoh.
- **Jadwal:** kerangka agenda promo.
- **Pengaturan:** kerangka pengaturan notifikasi dan sumber promo.

> Data yang tampil pada fase ini adalah data contoh untuk demonstrasi UI. Belum ada penyimpanan promo, sinkronisasi marketplace, countdown aktif, atau notifikasi otomatis.

## Build
GitHub Actions menjalankan `gradle assembleDebug` dan mengunggah APK sebagai artifact `FlashDealBot-debug`.
