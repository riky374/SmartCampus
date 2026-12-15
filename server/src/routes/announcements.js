const express = require('express');
const db = require('../db');

const router = express.Router();

function toAnnouncement(row) {
    return {
        id: row.id,
        title: row.title,
        body: row.body,
        category: row.category,
        imageUrl: row.image_url,
        publishedAt: row.published_at
    };
}

router.get('/', (req, res) => {
    const rows = db
        .prepare('SELECT * FROM announcements ORDER BY published_at DESC')
        .all();

    return res.json({ items: rows.map(toAnnouncement) });
});

router.get('/:id', (req, res) => {
    const row = db.prepare('SELECT * FROM announcements WHERE id = ?').get(req.params.id);

    if (!row) {
        return res.status(404).json({ message: 'Pengumuman tidak ditemukan' });
    }

    return res.json({ item: toAnnouncement(row) });
});

module.exports = router;
