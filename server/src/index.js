require('dotenv').config();

const express = require('express');
const cors = require('cors');
const path = require('path');

const authRoutes = require('./routes/auth');
const announcementRoutes = require('./routes/announcements');
const buildingRoutes = require('./routes/buildings');
const facilityRoutes = require('./routes/facilities');
const profileRoutes = require('./routes/profile');
const reportRoutes = require('./routes/reports');

const app = express();
const port = Number(process.env.PORT) || 3000;

if (!process.env.JWT_SECRET) {
    console.error('JWT_SECRET belum diatur. Salin .env.example menjadi .env terlebih dahulu.');
    process.exit(1);
}

app.use(cors());
app.use(express.json());
app.use(express.static(path.join(__dirname, '..', 'public')));

app.get('/api/health', (req, res) => {
    res.json({ status: 'ok', timestamp: new Date().toISOString() });
});

app.use('/api/auth', authRoutes);
app.use('/api/announcements', announcementRoutes);
app.use('/api/buildings', buildingRoutes);
app.use('/api/facilities', facilityRoutes);
app.use('/api/profile', profileRoutes);
app.use('/api/reports', reportRoutes);

app.use((req, res) => {
    res.status(404).json({ message: 'Endpoint tidak ditemukan' });
});

app.use((err, req, res, next) => {
    console.error(err);
    res.status(500).json({ message: 'Terjadi kesalahan pada server' });
});

app.listen(port, () => {
    console.log(`SmartCampus API berjalan di http://localhost:${port}`);
});
