# Fase 9 — Bug Fix & Quality Assurance

## Perbaikan
- Feed JSON membatasi ukuran respons hingga 1 MiB, menolak endpoint/produk non-HTTPS, menolak redirect agar skema HTTPS tidak dapat diturunkan, dan memvalidasi URL sebelum parsing.
- Parser memilih fallback productUrl ketika url kosong dan memastikan setiap item memiliki ID unik agar LazyColumn tidak menerima duplicate keys.
- Penyimpanan Room dipisahkan dari penjadwalan WorkManager. Kegagalan pengingat tidak lagi dilaporkan sebagai kegagalan penyimpanan; operasi hapus menghapus record sebelum membatalkan pengingat.
- Update promo mengambil data lama langsung dari DAO sehingga createdAtMillis tidak bergantung pada status koleksi UI.
- Worker memvalidasi input, memeriksa izin dan status notifikasi, menggunakan ID notifikasi yang stabil, serta menangani SecurityException.
- Penjadwalan ulang menggunakan ExistingWorkPolicy.REPLACE tanpa operasi cancel/enqueue terpisah.
- Validasi jadwal menggunakan parser strict untuk menolak tanggal kalender yang tidak mungkin.
- Countdown membulatkan sisa waktu ke atas agar tidak menunjukkan 00 detik sebelum waktu mulai.
- Deteksi duplikat mempertahankan query parameter yang dapat membedakan produk.
- Pengaturan menyediakan pintasan ke pengaturan notifikasi Android.
- Label ringkasan dashboard diperbaiki: promo yang sudah mulai tidak disebut selesai karena model belum menyimpan waktu akhir promo.

## Pengujian tambahan
- Batas countdown di bawah satu detik dan carry ke menit.
- Validasi URL dengan skema berbahaya, kredensial URL, serta tanggal kalender tidak valid.
- Feed dengan productUrl fallback, ID ganda, item tidak valid, dan JSON rusak.
- Smart Assistant tidak menggabungkan produk berbeda hanya karena path URL sama.

## Validasi CI
Workflow menjalankan unit tests, Android lint, assembleDebug, dan assembleRelease. Hasil akhir harus dinilai dari GitHub Actions pada commit terakhir branch ini.

## Batasan pengujian
Unit tests dan CI build tidak menggantikan pengujian fisik pada berbagai perangkat, versi Android, OEM battery management, dan kondisi jaringan. WorkManager tetap dapat tertunda oleh Doze dan kebijakan baterai. APK release masih unsigned sampai pemilik menyiapkan signing key secara aman.
