# Fase 8 — Release & Optimization

## Perubahan
- Identitas aplikasi menggunakan ikon launcher FlashDeal dengan dukungan adaptive icon Android.
- Versi aplikasi dinaikkan ke 0.8.0 (versionCode 8).
- Android lint, seluruh unit test JVM, debug APK, dan release APK dijalankan pada CI.
- CI mengunggah debug APK yang siap dipasang untuk pengujian dan release APK unsigned sebagai kandidat proses signing.
- Dokumentasi instalasi, batasan feed, dan proses signing disediakan.

## Validasi
Workflow menjalankan:
`gradle clean testDebugUnitTest lintDebug assembleDebug assembleRelease`.

## Catatan distribusi
APK debug dari CI dapat dipasang untuk pengujian. APK release yang dihasilkan workflow belum ditandatangani dengan kunci distribusi. Sebelum distribusi publik atau pembaruan melalui kanal resmi, pemilik aplikasi harus menyiapkan signing key secara aman melalui konfigurasi signing lokal atau GitHub Actions Secrets. Jangan memasukkan keystore atau password ke repository.

## Batasan produk
Koneksi Promo Online masih berupa endpoint JSON HTTPS generik. Integrasi resmi marketplace memerlukan API dan otorisasi dari penyedia masing-masing; aplikasi tidak melakukan scraping halaman marketplace.
