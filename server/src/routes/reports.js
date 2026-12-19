const express = require('express');
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');
const multer = require('multer');
const db = require('../db');
const auth = require('../middleware/auth');

const router = express.Router();
const uploadDir = path.join(__dirname, '..', '..', 'public', 'uploads', 'reports');
fs.mkdirSync(uploadDir, { recursive: true });

const storage = multer.diskStorage({
    destination: (req, file, cb) => cb(null, uploadDir),
    filename: (req, file, cb) => {
        const ext = path.extname(file.originalname).toLowerCase();
        const safeExt = ['.jpg', '.jpeg', '.png'].includes(ext) ? ext : '.jpg';
        cb(null, `${Date.now()}-${crypto.randomBytes(6).toString('hex')}${safeExt}`);
    }
});

const upload = multer({
    storage,
    limits: { fileSize: 5 * 1024 * 1024 },
    fileFilter: (req, file, cb) => {
        if (['image/jpeg', 'image/png'].includes(file.mimetype)) {
            return cb(null, true);
        }
        const error = new Error('Format foto harus JPG atau PNG');
        error.statusCode = 400;
        return cb(error);
    }
});

const categories = ['Medis', 'Kebakaran', 'Keamanan', 'Kecelakaan', 'Lainnya'];
const severities = ['Rendah', 'Sedang', 'Darurat'];

function toReport(row) {
    return {
        id: row.id,
        userId: row.user_id,
        category: row.category,
        severity: row.severity,
        note: row.note,
        latitude: row.latitude,
        longitude: row.longitude,
        buildingId: row.building_id,
        photoUrl: row.photo_url ? `/uploads/reports/${row.photo_url}` : null,
        status: row.status,
        createdAt: row.created_at
    };
}

function toNullableNumber(value) {
    if (value === undefined || value === null || String(value).trim() === '') {
        return null;
    }
    const parsed = Number(value);
    return Number.isFinite(parsed) ? parsed : null;
}

router.use(auth);

router.get('/', (req, res) => {
    const rows = db.prepare(
        'SELECT * FROM reports ORDER BY created_at DESC, id DESC LIMIT 100'
    ).all();
    return res.json({ items: rows.map(toReport) });
});

router.post('/', upload.single('photo'), (req, res, next) => {
    try {
        const { category, severity, note, latitude, longitude, buildingId } = req.body || {};

        if (!categories.includes(category)) {
            return res.status(400).json({ message: 'Kategori laporan tidak valid' });
        }

        let resolvedBuildingId = null;
        if (buildingId !== undefined && String(buildingId).trim() !== '') {
            const parsed = Number(buildingId);
            const building = db.prepare('SELECT id FROM buildings WHERE id = ?').get(parsed);
            if (!building) {
                return res.status(400).json({ message: 'Gedung tidak ditemukan' });
            }
            resolvedBuildingId = parsed;
        }

        const result = db.prepare(
            `INSERT INTO reports
             (user_id, category, severity, note, latitude, longitude, building_id, photo_url)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?)`
        ).run(
            req.userId,
            category,
            severities.includes(severity) ? severity : 'Sedang',
            note === undefined || note === null ? null : String(note).trim(),
            toNullableNumber(latitude),
            toNullableNumber(longitude),
            resolvedBuildingId,
            req.file ? req.file.filename : null
        );

        const row = db.prepare('SELECT * FROM reports WHERE id = ?').get(result.lastInsertRowid);
        return res.status(201).json({
            message: 'Laporan terkirim',
            item: toReport(row)
        });
    } catch (err) {
        return next(err);
    }
});

router.use((err, req, res, next) => {
    if (err instanceof multer.MulterError) {
        return res.status(400).json({ message: 'Foto terlalu besar. Maksimal 5 MB.' });
    }
    if (err.statusCode === 400) {
        return res.status(400).json({ message: err.message });
    }
    return next(err);
});

module.exports = router;
