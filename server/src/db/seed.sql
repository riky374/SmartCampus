DELETE FROM facilities WHERE id > 5;
DELETE FROM buildings WHERE id > 5;
DELETE FROM announcements WHERE id > 2;

INSERT INTO buildings (id, name, code, description, category, latitude, longitude) VALUES
    (1, 'Kampus 1 Timoho', 'K1', 'Kampus utama UST di Jl. Timoho, Muja Muju, Umbulharjo, Yogyakarta 55165.', 'Kampus', -7.8015464, 110.3924073),
    (2, 'Kampus 3', 'K3', 'Kampus UST di Gang Sidomukti, Tahunan, Umbulharjo, Yogyakarta 55167.', 'Kampus', -7.8082024, 110.3806353),
    (3, 'Fakultas Ekonomi dan Bisnis', 'FEB', 'Gedung Fakultas Ekonomi dan Bisnis UST di Gang Muji, Muja Muju, Umbulharjo.', 'Fakultas', -7.8015538, 110.3885679),
    (4, 'Fakultas Pertanian', 'FAPERTA', 'Gedung Fakultas Pertanian UST di Gang Joyonegaran, Tahunan, Umbulharjo.', 'Fakultas', -7.8065451, 110.3810189),
    (5, 'Fakultas Teknik', 'FT', 'Gedung Fakultas Teknik UST di Jl. Miliran, Muja Muju, Umbulharjo.', 'Fakultas', -7.8009806, 110.3878711)
ON CONFLICT(id) DO UPDATE SET
    name = excluded.name,
    code = excluded.code,
    description = excluded.description,
    category = excluded.category,
    latitude = excluded.latitude,
    longitude = excluded.longitude;

INSERT INTO facilities (id, building_id, name, qr_code, floor, description, status) VALUES
    (1, 1, 'Layanan Kampus 1', 'UST-FAC-TEST-001', 'Lantai 1', 'Data uji: loket layanan Kampus 1. Kode QR resmi belum tersedia.', 'Data Uji'),
    (2, 2, 'Layanan Kampus 3', 'UST-FAC-TEST-002', 'Lantai 1', 'Data uji: loket layanan Kampus 3. Kode QR resmi belum tersedia.', 'Data Uji'),
    (3, 3, 'Ruang Kelas FEB', 'UST-FAC-TEST-003', 'Lantai 1', 'Data uji: ruang kelas Fakultas Ekonomi dan Bisnis.', 'Data Uji'),
    (4, 4, 'Area Praktik Pertanian', 'UST-FAC-TEST-004', 'Lapangan', 'Data uji: area praktik Fakultas Pertanian.', 'Data Uji'),
    (5, 5, 'Lab Teknik', 'UST-FAC-TEST-005', 'Lantai 1', 'Data uji: laboratorium Fakultas Teknik.', 'Data Uji')
ON CONFLICT(id) DO UPDATE SET
    building_id = excluded.building_id,
    name = excluded.name,
    qr_code = excluded.qr_code,
    floor = excluded.floor,
    description = excluded.description,
    status = excluded.status;

INSERT INTO announcements (id, title, body, category, image_url, published_at) VALUES
    (1, 'Literasi Matematika dan Keterampilan Abad 21', 'Artikel arsip UST tentang literasi matematika dan keterampilan abad ke-21. Isi lengkap perlu diverifikasi dari situs resmi.', 'Berita', NULL, '2024-05-19 08:00:00'),
    (2, 'Materi Sosialisasi Sistem Informasi Tugas Akhir', 'Artikel arsip UST berisi materi sosialisasi sistem informasi tugas akhir. Isi lengkap perlu diverifikasi dari situs resmi.', 'Info', NULL, '2024-05-19 09:00:00')
ON CONFLICT(id) DO UPDATE SET
    title = excluded.title,
    body = excluded.body,
    category = excluded.category,
    image_url = excluded.image_url,
    published_at = excluded.published_at;
