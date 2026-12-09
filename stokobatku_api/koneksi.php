<?php
// Konfigurasi LOKAL XAMPP/WAMP untuk praktikum. Jangan dipakai di produksi.
mysqli_report(MYSQLI_REPORT_OFF);
header('Content-Type: application/json; charset=utf-8');

define('MAKS_HARGA', 10000000);
define('MAKS_STOK', 1000000);

$conn = @new mysqli('localhost', 'root', '', 'db_stokobatku');
if ($conn->connect_error) {
    http_response_code(500);
    echo json_encode(['success' => false, 'message' => 'Koneksi database gagal']);
    exit;
}
$conn->set_charset('utf8mb4');

function respon($ok, $pesan, $extra = [], $kode = 200) {
    http_response_code($kode);
    echo json_encode(array_merge(['success' => $ok, 'message' => $pesan], $extra));
    exit;
}

function wajibPost() {
    if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
        respon(false, 'Gunakan POST', [], 405);
    }
}

// Validasi input: nama_obat, harga, stok_tersedia
function ambilDataObat() {
    $nama  = trim($_POST['nama_obat'] ?? '');
    $harga = filter_var($_POST['harga'] ?? null, FILTER_VALIDATE_INT);
    $stok  = filter_var($_POST['stok_tersedia'] ?? null, FILTER_VALIDATE_INT);

    if ($nama === '' || mb_strlen($nama) > 100) {
        respon(false, 'Nama obat wajib diisi (maksimal 100 karakter)', [], 422);
    }
    if ($harga === false || $harga <= 0 || $harga > MAKS_HARGA) {
        respon(false, 'Harga harus angka 1 - ' . number_format(MAKS_HARGA, 0, ',', '.'), [], 422);
    }
    if ($stok === false || $stok < 0 || $stok > MAKS_STOK) {
        respon(false, 'Stok harus angka 0 - ' . number_format(MAKS_STOK, 0, ',', '.'), [], 422);
    }
    return [$nama, $harga, $stok];
}
