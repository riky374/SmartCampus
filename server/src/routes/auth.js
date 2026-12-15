const express = require('express');
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const db = require('../db');
const auth = require('../middleware/auth');

const router = express.Router();

function toPublicUser(user) {
    return {
        id: user.id,
        name: user.name,
        email: user.email,
        nim: user.nim,
        major: user.major,
        faculty: user.faculty,
        phone: user.phone,
        avatarUrl: user.avatar_url,
        createdAt: user.created_at
    };
}

function signToken(user) {
    return jwt.sign({ sub: user.id }, process.env.JWT_SECRET, {
        expiresIn: process.env.JWT_EXPIRES_IN || '7d'
    });
}

router.post('/register', (req, res) => {
    const { name, email, password, nim, major, faculty, phone } = req.body || {};

    if (!name || !email || !password || !nim) {
        return res.status(400).json({ message: 'Nama, email, password, dan NIM wajib diisi' });
    }

    if (password.length < 6) {
        return res.status(400).json({ message: 'Password minimal 6 karakter' });
    }

    const exists = db
        .prepare('SELECT id FROM users WHERE email = ? OR nim = ?')
        .get(email, nim);

    if (exists) {
        return res.status(409).json({ message: 'Email atau NIM sudah terdaftar' });
    }

    const passwordHash = bcrypt.hashSync(password, 10);
    const result = db
        .prepare(
            `INSERT INTO users (name, email, password_hash, nim, major, faculty, phone)
             VALUES (?, ?, ?, ?, ?, ?, ?)`
        )
        .run(name, email, passwordHash, nim, major || null, faculty || null, phone || null);

    const user = db.prepare('SELECT * FROM users WHERE id = ?').get(result.lastInsertRowid);

    return res.status(201).json({ token: signToken(user), user: toPublicUser(user) });
});

router.post('/login', (req, res) => {
    const { email, password } = req.body || {};

    if (!email || !password) {
        return res.status(400).json({ message: 'Email dan password wajib diisi' });
    }

    const user = db.prepare('SELECT * FROM users WHERE email = ?').get(email);

    if (!user || !bcrypt.compareSync(password, user.password_hash)) {
        return res.status(401).json({ message: 'Email atau password salah' });
    }

    return res.json({ token: signToken(user), user: toPublicUser(user) });
});

router.get('/me', auth, (req, res) => {
    const user = db.prepare('SELECT * FROM users WHERE id = ?').get(req.userId);

    if (!user) {
        return res.status(404).json({ message: 'Pengguna tidak ditemukan' });
    }

    return res.json({ user: toPublicUser(user) });
});

module.exports = router;
