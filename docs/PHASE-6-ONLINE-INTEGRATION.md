# Fase 6 — Integrasi Promo Online

## Yang ditambahkan
- Tab **Promo Online** untuk mengambil daftar promo dari feed JSON melalui HTTPS.
- Adapter jaringan berbasis OkHttp dengan timeout, pemeriksaan status HTTP, dan parsing JSON.
- Mendukung respons berupa array JSON langsung atau objek yang memiliki array `deals`, `items`, atau `data`.
- Mendukung field `title`, `store`/ `marketplace`, `price`, `url`/`productUrl`, dan waktu `startAtMillis` atau `startAt`/`startsAt` ISO-8601.
- URL feed disimpan secara lokal. Promo yang dipilih masuk ke database lokal dan menggunakan countdown serta pengingat Fase 4–5.
- Feed harus HTTPS; item tanpa judul, tautan HTTPS, atau waktu mulai yang valid akan diabaikan.

## Format feed contoh
```json
{
  "deals": [
    {
      "id": "promo-001",
      "title": "Nama produk",
      "store": "Nama toko",
      "price": "Rp99.000",
      "url": "https://merchant.example/product/001",
      "startAt": "2027-01-15T13:00:00Z"
    }
  ]
}
```

## Batas integrasi
Fase ini menyediakan konektor untuk feed JSON publik yang diizinkan penyedianya. Ini bukan konektor Shopee/Tokopedia bawaan dan tidak mengklaim memiliki akses ke API privat. API marketplace yang memerlukan partner ID, secret, tanda tangan permintaan, atau persetujuan afiliasi perlu integrasi khusus setelah kredensial resmi tersedia. Jangan memasukkan secret pribadi ke URL feed publik.

## Pengujian
Unit test memeriksa format array, wrapper JSON, timestamp, validasi HTTPS item, dan bentuk respons yang tidak didukung.
