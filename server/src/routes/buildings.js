const express = require('express');
const db = require('../db');

const router = express.Router();

function toBuilding(row) {
    return {
        id: row.id,
        name: row.name,
        code: row.code,
        description: row.description,
        category: row.category,
        latitude: row.latitude,
        longitude: row.longitude
    };
}

router.get('/', (req, res) => {
    const rows = db.prepare('SELECT * FROM buildings ORDER BY name').all();
    return res.json({ items: rows.map(toBuilding) });
});

router.get('/:id', (req, res) => {
    const row = db.prepare('SELECT * FROM buildings WHERE id = ?').get(req.params.id);

    if (!row) {
        return res.status(404).json({ message: 'Gedung tidak ditemukan' });
    }

    const facilities = db
        .prepare('SELECT id, name, qr_code, floor, description, status FROM facilities WHERE building_id = ?')
        .all(row.id)
        .map((f) => ({
            id: f.id,
            name: f.name,
            qrCode: f.qr_code,
            floor: f.floor,
            description: f.description,
            status: f.status
        }));

    return res.json({ item: toBuilding(row), facilities });
});

module.exports = router;
