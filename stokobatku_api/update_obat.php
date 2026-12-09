<?php
require 'koneksi.php';
require 'upload_helper.php';
wajibPost();

$id = filter_var($_POST['id'] ?? null, FILTER_VALIDATE_INT);
if ($id === false || $id <= 0) {
    respon(false, 'ID obat tidak valid', [], 422);
}
list($nama, $harga, $stok) = ambilDataObat();

// Ambil foto lama
$stmt = $conn->prepare('SELECT foto_kemasan FROM obat WHERE id = ?');
$stmt->bind_param('i', $id);
$stmt->execute();
$lamaRow = $stmt->get_result()->fetch_assoc();
$stmt->close();
if (!$lamaRow) {
    respon(false, 'Obat tidak ditemukan', [], 404);
}
$lama = $lamaRow['foto_kemasan'];

// Jika tidak ada foto baru, $baru == $lama (foto lama dipertahankan)
$baru = uploadFoto('foto_kemasan', $lama);

$stmt = $conn->prepare('UPDATE obat SET nama_obat = ?, harga = ?, stok_tersedia = ?, foto_kemasan = ? WHERE id = ?');
$stmt->bind_param('siisi', $nama, $harga, $stok, $baru, $id);
if (!$stmt->execute()) {
    if ($baru !== $lama) hapusFoto($baru);
    respon(false, 'Obat gagal diperbarui', [], 500);
}
if ($baru !== $lama) hapusFoto($lama);
respon(true, 'Obat berhasil diperbarui');
