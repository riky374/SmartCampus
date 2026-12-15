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

## Catatan

- Gunakan `http://10.0.2.2:3000/` sebagai base URL dari emulator Android.
- `JWT_SECRET` wajib diisi di `.env` dan tidak boleh di-commit.
