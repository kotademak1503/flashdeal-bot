# Fase 5 — Sistem Notifikasi Otomatis

## Fitur
- WorkManager menjadwalkan pengingat satu kali untuk setiap promo.
- Pengingat dijadwalkan 15 menit sebelum waktu mulai promo.
- Jika promo dibuat kurang dari 15 menit sebelum mulai, pengingat dijadwalkan sesegera mungkin.
- Jika jadwal promo diubah, pekerjaan pengingat lama diganti dengan jadwal terbaru.
- Jika promo dihapus, pekerjaan pengingatnya dibatalkan.
- Android 13+ meminta izin `POST_NOTIFICATIONS`; pengguna harus mengizinkannya agar notifikasi terlihat.
- WorkManager menyimpan pekerjaan terjadwal sehingga dapat bertahan melewati proses aplikasi ditutup atau perangkat dimulai ulang.

## Catatan perilaku
- WorkManager memberikan penjadwalan yang hemat baterai dan tidak menjamin waktu detik yang presisi. Pengiriman dapat sedikit terlambat karena Doze atau pembatasan sistem.
- Jika izin notifikasi tidak diberikan, worker selesai tanpa menampilkan notifikasi.
- Pengingat menggunakan waktu mulai promo yang tersimpan pada perangkat.
- Pengingat ini merupakan notifikasi lokal, bukan sinkronisasi server.

## Pengujian
Unit test memeriksa waktu pengingat 15 menit sebelumnya, jadwal yang sudah dekat, dan promo yang sudah dimulai.
