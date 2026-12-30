# FlashDeal Bot

Aplikasi Android untuk menyimpan jadwal promo, menghitung mundur waktu mulai, mengatur pengingat lokal, membaca feed promo JSON HTTPS, dan memberi insight sederhana atas daftar promo.

## Fitur
- Dashboard ringkasan promo.
- Riwayat aktivitas lokal: mencatat promo yang ditambahkan, diperbarui, atau dihapus (maksimal 50 catatan; teks divalidasi dan dipangkas agar penyimpanan tetap terbatas; dapat dihapus dari Pengaturan).
- Mendukung banyak promo sekaligus melalui daftar promo dan jadwal.
- CRUD promo lokal dengan Room.
- Countdown otomatis menuju waktu mulai dengan koreksi offset waktu server yang masih berlaku (fallback ke jam perangkat saat offline atau sinkronisasi kedaluwarsa).
- Smart Promo Notifications: pengingat bertahap 24 jam, 1 jam, dan 15 menit sebelum promo; tahap yang sudah terlewati tidak dikirim, dan promo yang sudah dimulai tidak menerima notifikasi terlambat. WorkManager tetap mengikuti kebijakan baterai Android.
- Koneksi ke feed promo JSON HTTPS generik.
- Pemantauan perubahan harga antar-pemeriksaan untuk promo online, dengan riwayat lokal maksimal 200 produk; memerlukan nominal numerik dari penyedia feed.
- Smart Deal Assistant berbasis aturan lokal: prioritas promo terdekat, peringatan 24 jam, deteksi tautan duplikat, ringkasan toko, dan pengingat untuk meninjau promo.
- Tema gelap dan ikon aplikasi FlashDeal.

## Persyaratan teknis
- Android 8.0 (API 26) atau lebih baru.
- Compile/target SDK 36.
- Kotlin, Jetpack Compose, Material 3, Room, WorkManager.
- JDK 17 dan Gradle 8.13 untuk build CI.

## Build dari GitHub Actions
Workflow Android CI menjalankan unit test, Android lint, debug APK, dan release APK:
1. Buka tab **Actions**.
2. Pilih workflow **Android CI**.
3. Jalankan atau buka run terbaru pada branch pengembangan.
4. Unduh artifact **FlashDealBot-debug** untuk APK pengujian yang dapat dipasang.
5. Unduh **FlashDealBot-release-unsigned** untuk kandidat release yang masih membutuhkan signing.

## Konfigurasi feed online
Pada tab Online, masukkan URL endpoint JSON melalui HTTPS. Feed mendukung array JSON atau object dengan key `deals`, `items`, atau `data`. Untuk pemantauan harga, setiap item dapat menyediakan `priceAmount` (atau `currentPriceAmount`) sebagai bilangan bulat positif dalam satuan mata uang feed. Aplikasi membandingkan nominal itu dengan pemeriksaan sebelumnya di perangkat; pemeriksaan dilakukan saat pengguna memuat ulang feed, bukan pemantauan latar belakang. Ini adalah konektor generik, bukan integrasi resmi bawaan Shopee/Tokopedia. Integrasi marketplace membutuhkan API resmi dan izin/credential dari penyedia terkait. Aplikasi tidak melakukan scraping halaman marketplace.

## Privasi dan batasan
- Daftar promo dan analisis Smart Assistant disimpan/diproses lokal.
- URL feed yang dimasukkan digunakan untuk mengambil feed; gunakan hanya endpoint yang dipercaya.
- Pengingat menggunakan WorkManager sehingga Android dapat menunda eksekusi saat mode hemat baterai/Doze.
- Smart Assistant memberi saran untuk memeriksa promo, bukan jaminan harga, stok, atau validitas penawaran.
- Backup Android dinonaktifkan pada manifest untuk menghindari pencadangan otomatis data aplikasi.

## Signing release
Artifact release CI belum ditandatangani. Untuk distribusi, siapkan keystore sendiri dan simpan file serta password secara privat (misalnya GitHub Actions Secrets). Jangan commit keystore, password, atau private key ke repository.

## Versi
- Fase 8: 0.8.0 (versionCode 8)
- Fase 9: 0.9.0 (versionCode 9)
- Fase 11: 1.0.0 (versionCode 10)
- Fase 12: 1.0.1 (versionCode 11)
- Fase 13: 1.1.0 (versionCode 12)
- Fase 14: 1.2.0 (versionCode 13)
- Fase 15: 1.3.0 (versionCode 14)
