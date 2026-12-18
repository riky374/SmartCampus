# SmartCampus API

Backend REST API untuk aplikasi SmartCampus.

## Menjalankan

```bash
cd server
npm install
copy .env.example .env
npm run seed
npm start
```

Server berjalan di `http://localhost:3000`.

## Akun demo

- Email: `mahasiswa@smartcampus.ac.id`
- Password: `password123`

## Endpoint

| Method | Path | Auth | Keterangan |
|--------|------|------|------------|
| GET | `/api/health` | - | Cek status server |
| POST | `/api/auth/register` | - | Registrasi mahasiswa |
| POST | `/api/auth/login` | - | Login, mengembalikan JWT |
| GET | `/api/auth/me` | Bearer | Data pengguna saat ini |
| GET | `/api/announcements` | - | Daftar pengumuman |
| GET | `/api/announcements/:id` | - | Detail pengumuman |
| GET | `/api/buildings` | - | Daftar gedung untuk peta |
| GET | `/api/buildings/:id` | - | Detail gedung + fasilitas |
| GET | `/api/facilities/:qrCode` | - | Detail fasilitas dari kode QR |
| GET | `/api/profile` | Bearer | Profil mahasiswa |
| PUT | `/api/profile` | Bearer | Ubah profil mahasiswa |
| POST | `/api/reports` | Bearer | Kirim laporan darurat (multipart, foto opsional) |
| GET | `/api/reports` | Bearer | Daftar laporan darurat terbaru |

## Catatan

- Gunakan `http://10.0.2.2:3000/` sebagai base URL dari emulator Android.
- Untuk HP fisik via USB, gunakan `http://127.0.0.1:3000/` dan jalankan `adb reverse tcp:3000 tcp:3000`.
- Foto laporan darurat: JPG/PNG maksimal 5 MB, disimpan di `public/uploads/reports/` (diabaikan git).
- Kode QR uji: `UST-FAC-TEST-001` sampai `UST-FAC-TEST-005`. Jalankan `npm run seed` lalu `npm run qr`, lalu buka `/qr/` untuk cetak.
- `JWT_SECRET` wajib diisi di `.env` dan tidak boleh di-commit.
