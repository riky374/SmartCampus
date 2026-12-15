require('dotenv').config();

const fs = require('fs');
const path = require('path');
const bcrypt = require('bcryptjs');
const db = require('./index');

db.exec(fs.readFileSync(path.join(__dirname, 'seed.sql'), 'utf8'));

const demoEmail = 'mahasiswa@smartcampus.ac.id';

const existing = db.prepare('SELECT id FROM users WHERE email = ?').get(demoEmail);

if (!existing) {
    const passwordHash = bcrypt.hashSync('password123', 10);
    db.prepare(
        `INSERT INTO users (name, email, password_hash, nim, major, faculty, phone)
         VALUES (?, ?, ?, ?, ?, ?, ?)`
    ).run(
        'Budi Santoso',
        demoEmail,
        passwordHash,
        '2026001234',
        'Teknik Informatika',
        'Fakultas Teknik',
        '081234567890'
    );
    console.log('Akun demo dibuat:', demoEmail, '/ password123');
}

console.log('Seed data selesai.');
