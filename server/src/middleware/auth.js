const jwt = require('jsonwebtoken');

module.exports = function auth(req, res, next) {
    const header = req.headers.authorization || '';
    const token = header.startsWith('Bearer ') ? header.slice(7) : null;

    if (!token) {
        return res.status(401).json({ message: 'Token autentikasi tidak ditemukan' });
    }

    try {
        const payload = jwt.verify(token, process.env.JWT_SECRET);
        req.userId = payload.sub;
        return next();
    } catch (err) {
        return res.status(401).json({ message: 'Token tidak valid atau sudah kedaluwarsa' });
    }
};
