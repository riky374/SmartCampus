INSERT OR IGNORE INTO buildings (id, name, code, description, category, latitude, longitude) VALUES
    (1, 'Gedung Rektorat', 'REK', 'Pusat administrasi dan pimpinan universitas.', 'Gedung', -6.9721, 107.6288),
    (2, 'Perpustakaan Pusat', 'PUS', 'Perpustakaan dengan ruang baca dan koleksi digital.', 'Fasilitas', -6.9735, 107.6297),
    (3, 'Fakultas Teknik', 'FT', 'Gedung perkuliahan program studi teknik.', 'Gedung', -6.9742, 107.6310),
    (4, 'Fakultas Ekonomi', 'FE', 'Gedung perkuliahan program studi ekonomi dan bisnis.', 'Gedung', -6.9715, 107.6305),
    (5, 'Lab Komputer Terpadu', 'LAB', 'Laboratorium komputer bersama untuk seluruh program studi.', 'Fasilitas', -6.9739, 107.6302),
    (6, 'Kantin Kampus', 'KAN', 'Pusat kuliner mahasiswa dengan berbagai tenant.', 'Fasilitas', -6.9728, 107.6295),
    (7, 'Gedung Serbaguna', 'SER', 'Aula untuk seminar, wisuda, dan kegiatan kemahasiswaan.', 'Gedung', -6.9719, 107.6299),
    (8, 'Masjid Kampus', 'MSJ', 'Masjid kampus dengan kapasitas 500 jamaah.', 'Fasilitas', -6.9746, 107.6290);

INSERT OR IGNORE INTO facilities (id, building_id, name, qr_code, floor, description, status) VALUES
    (1, 2, 'Ruang Baca Lantai 2', 'SC-FAC-001', 'Lantai 2', 'Ruang baca hening dengan kapasitas 120 orang dan akses Wi-Fi.', 'Tersedia'),
    (2, 2, 'Ruang Diskusi Kelompok', 'SC-FAC-002', 'Lantai 3', 'Enam ruang diskusi yang dapat dipesan melalui sistem perpustakaan.', 'Tersedia'),
    (3, 5, 'Lab Pemrograman', 'SC-FAC-003', 'Lantai 1', '40 unit komputer dengan spesifikasi untuk pengembangan perangkat lunak.', 'Tersedia'),
    (4, 5, 'Lab Jaringan', 'SC-FAC-004', 'Lantai 2', 'Peralatan router, switch, dan server untuk praktikum jaringan.', 'Perawatan'),
    (5, 6, 'Kantin Utama', 'SC-FAC-005', 'Lantai 1', 'Area makan utama dengan 20 tenant makanan dan minuman.', 'Tersedia'),
    (6, 7, 'Aula Utama', 'SC-FAC-006', 'Lantai 1', 'Aula berkapasitas 800 orang dengan sistem audio visual.', 'Tersedia'),
    (7, 1, 'Layanan Akademik', 'SC-FAC-007', 'Lantai 1', 'Loket layanan administrasi akademik dan legalisir.', 'Tersedia'),
    (8, 8, 'Ruang Wudhu', 'SC-FAC-008', 'Lantai 1', 'Fasilitas wudhu pria dan wanita dengan air bersih.', 'Tersedia');

INSERT OR IGNORE INTO announcements (id, title, body, category, image_url, published_at) VALUES
    (1, 'Pembukaan Pendaftaran KKN Semester Ganjil', 'Pendaftaran KKN semester ganjil dibuka mulai 1 hingga 15 Desember 2026. Mahasiswa wajib melengkapi dokumen persyaratan melalui portal akademik masing-masing.', 'Akademik', NULL, '2026-12-01 08:00:00'),
    (2, 'Pemeliharaan Lab Jaringan', 'Lab Jaringan di Lab Komputer Terpadu akan menjalani pemeliharaan pada 10 Desember 2026. Praktikum dijadwalkan ulang oleh masing-masing dosen pengampu.', 'Fasilitas', NULL, '2026-12-05 09:30:00'),
    (3, 'Seminar Nasional Teknologi Terapan', 'Gedung Serbaguna akan menjadi tuan rumah Seminar Nasional Teknologi Terapan pada 18 Desember 2026. Pendaftaran gratis untuk seluruh mahasiswa aktif.', 'Kegiatan', NULL, '2026-12-08 13:00:00'),
    (4, 'Perubahan Jam Layanan Perpustakaan', 'Selama masa ujian akhir, Perpustakaan Pusat beroperasi hingga pukul 22.00 WIB setiap hari kerja.', 'Umum', NULL, '2026-12-10 07:45:00');
