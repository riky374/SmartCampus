require('dotenv').config();

const fs = require('fs');
const path = require('path');
const QRCode = require('qrcode');
const db = require('../src/db');

const outDir = path.join(__dirname, '..', 'public', 'qr');
fs.mkdirSync(outDir, { recursive: true });

const facilities = db.prepare(
  `SELECT f.id, f.name, f.qr_code, f.floor, f.description, f.status,
          b.name AS building_name, b.code AS building_code
   FROM facilities f
   JOIN buildings b ON b.id = f.building_id
   ORDER BY f.id`
).all();

function escapeHtml(value) {
  return String(value ?? '')
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#39;');
}

async function main() {
  for (const facility of facilities) {
    const fileName = `${facility.qr_code}.png`;
    await QRCode.toFile(path.join(outDir, fileName), facility.qr_code, {
      width: 512,
      margin: 2,
      color: { dark: '#083B3F', light: '#FFFFFF' }
    });
    console.log('QR dibuat:', fileName);
  }

  const rows = facilities.map((facility) => `
        <tr>
          <td><img src="${escapeHtml(facility.qr_code)}.png" alt="${escapeHtml(facility.qr_code)}" /></td>
          <td><strong>${escapeHtml(facility.name)}</strong><br /><small>${escapeHtml(facility.status)}</small></td>
          <td>${escapeHtml(facility.building_name)} (${escapeHtml(facility.building_code)})</td>
          <td><code>${escapeHtml(facility.qr_code)}</code></td>
          <td>${escapeHtml(facility.floor ?? '-')}</td>
        </tr>`).join('');

  const html = `<!doctype html>
<html lang="id">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>QR Fasilitas UST</title>
  <style>
    body { font-family: Arial, sans-serif; margin: 24px; color: #222; }
    h1 { color: #0C545A; margin-bottom: 4px; }
    p { color: #555; }
    button { padding: 10px 16px; background: #0C545A; color: #fff; border: 0; border-radius: 6px; cursor: pointer; }
    table { width: 100%; border-collapse: collapse; margin-top: 20px; }
    th, td { border: 1px solid #ddd; padding: 12px; text-align: left; vertical-align: top; }
    th { background: #D7ECEE; color: #083B3F; }
    img { width: 128px; height: 128px; }
    code { font-size: 13px; }
    @media print { button { display: none; } body { margin: 0; } }
  </style>
</head>
<body>
  <h1>QR Fasilitas UST</h1>
  <p>Cetak label ini lalu tempel pada fasilitas terkait.</p>
  <button onclick="window.print()">Cetak</button>
  <table>
    <thead>
      <tr><th>QR</th><th>Fasilitas</th><th>Gedung</th><th>Kode</th><th>Lantai</th></tr>
    </thead>
    <tbody>${rows}
    </tbody>
  </table>
</body>
</html>
`;

  fs.writeFileSync(path.join(outDir, 'index.html'), html, 'utf8');
  console.log('Halaman cetak dibuat:', path.join(outDir, 'index.html'));
}

main().catch((error) => {
  console.error(error);
  process.exit(1);
});
