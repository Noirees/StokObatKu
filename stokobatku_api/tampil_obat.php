<?php
require 'koneksi.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    respon(false, 'Gunakan GET', [], 405);
}

$skema = (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off') ? 'https' : 'http';
$baseUrl = $skema . '://' . $_SERVER['HTTP_HOST'] . rtrim(dirname($_SERVER['PHP_SELF']), '/\\') . '/uploads/';

// Stok paling sedikit tampil lebih dulu agar obat yang perlu restock mudah terlihat
$result = $conn->query('SELECT id, nama_obat, harga, stok_tersedia, foto_kemasan FROM obat ORDER BY stok_tersedia ASC, nama_obat ASC');
$data = [];
while ($row = $result->fetch_assoc()) {
    $data[] = [
        'id'            => (int)$row['id'],
        'nama_obat'     => $row['nama_obat'],
        'harga'         => (int)$row['harga'],
        'stok_tersedia' => (int)$row['stok_tersedia'],
        'foto_url'      => !empty($row['foto_kemasan']) ? $baseUrl . $row['foto_kemasan'] : '',
    ];
}
respon(true, 'OK', ['obat' => $data]);
