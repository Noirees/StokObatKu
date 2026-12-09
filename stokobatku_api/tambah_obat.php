<?php
require 'koneksi.php';
require 'upload_helper.php';
wajibPost();

list($nama, $harga, $stok) = ambilDataObat();
$foto = uploadFoto('foto_kemasan');

$stmt = $conn->prepare('INSERT INTO obat (nama_obat, harga, stok_tersedia, foto_kemasan) VALUES (?, ?, ?, ?)');
$stmt->bind_param('siis', $nama, $harga, $stok, $foto);
if (!$stmt->execute()) {
    hapusFoto($foto);
    respon(false, 'Obat gagal ditambahkan', [], 500);
}
respon(true, 'Obat berhasil ditambahkan');
