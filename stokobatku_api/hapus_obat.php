<?php
require 'koneksi.php';
require 'upload_helper.php';
wajibPost();

$id = filter_var($_POST['id'] ?? null, FILTER_VALIDATE_INT);
if ($id === false || $id <= 0) {
    respon(false, 'ID obat tidak valid', [], 422);
}

$stmt = $conn->prepare('SELECT foto_kemasan FROM obat WHERE id = ?');
$stmt->bind_param('i', $id);
$stmt->execute();
$row = $stmt->get_result()->fetch_assoc();
$stmt->close();
if (!$row) {
    respon(false, 'Obat tidak ditemukan', [], 404);
}

$stmt = $conn->prepare('DELETE FROM obat WHERE id = ?');
$stmt->bind_param('i', $id);
if (!$stmt->execute()) {
    respon(false, 'Obat gagal dihapus', [], 500);
}
hapusFoto($row['foto_kemasan']);
respon(true, 'Obat berhasil dihapus');
