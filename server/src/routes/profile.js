const express = require('express');
const db = require('../db');
const auth = require('../middleware/auth');

const router = express.Router();

function toProfile(user) {
    return {
        id: user.id,
        name: user.name,
        email: user.email,
        nim: user.nim,
        major: user.major,
        faculty: user.faculty,
        phone: user.phone,
        avatarUrl: user.avatar_url
    };
}

router.use(auth);

router.get('/', (req, res) => {
    const user = db.prepare('SELECT * FROM users WHERE id = ?').get(req.userId);

    if (!user) {
        return res.status(404).json({ message: 'Pengguna tidak ditemukan' });
    }

    return res.json({ item: toProfile(user) });
});

router.put('/', (req, res) => {
    const user = db.prepare('SELECT * FROM users WHERE id = ?').get(req.userId);

    if (!user) {
        return res.status(404).json({ message: 'Pengguna tidak ditemukan' });
    }

    const { name, major, faculty, phone, avatarUrl } = req.body || {};

    db.prepare(
        `UPDATE users SET name = ?, major = ?, faculty = ?, phone = ?, avatar_url = ?
         WHERE id = ?`
    ).run(
        name !== undefined ? name : user.name,
        major !== undefined ? major : user.major,
        faculty !== undefined ? faculty : user.faculty,
        phone !== undefined ? phone : user.phone,
        avatarUrl !== undefined ? avatarUrl : user.avatar_url,
        req.userId
    );

    const updated = db.prepare('SELECT * FROM users WHERE id = ?').get(req.userId);
    return res.json({ item: toProfile(updated) });
});

module.exports = router;
