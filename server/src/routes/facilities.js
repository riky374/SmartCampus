const express = require('express');
const db = require('../db');

const router = express.Router();

router.get('/:qrCode', (req, res) => {
    const row = db
        .prepare(
            `SELECT f.*, b.name AS building_name, b.code AS building_code,
                    b.latitude AS building_latitude, b.longitude AS building_longitude
             FROM facilities f
             JOIN buildings b ON b.id = f.building_id
             WHERE f.qr_code = ?`
        )
        .get(req.params.qrCode);

    if (!row) {
        return res.status(404).json({ message: 'Fasilitas tidak ditemukan untuk kode QR tersebut' });
    }

    return res.json({
        item: {
            id: row.id,
            name: row.name,
            qrCode: row.qr_code,
            floor: row.floor,
            description: row.description,
            status: row.status,
            building: {
                id: row.building_id,
                name: row.building_name,
                code: row.building_code,
                latitude: row.building_latitude,
                longitude: row.building_longitude
            }
        }
    });
});

module.exports = router;
