<?php
// Menyimpan foto kemasan. Jika tidak ada file baru dikirim, nama file lama dipertahankan.
function uploadFoto($field, $lama = null) {
    if (!isset($_FILES[$field]) || $_FILES[$field]['error'] === UPLOAD_ERR_NO_FILE) {
        return $lama;
    }
    $f = $_FILES[$field];
    if ($f['error'] !== UPLOAD_ERR_OK) {
        respon(false, 'Upload foto gagal (kode ' . $f['error'] . ')', [], 400);
    }
    if ($f['size'] > 2 * 1024 * 1024) {
        respon(false, 'Ukuran foto maksimal 2 MB', [], 422);
    }
    // Cek tipe asli file (bukan hanya ekstensi)
    $finfo = new finfo(FILEINFO_MIME_TYPE);
    $mime = $finfo->file($f['tmp_name']);
    $izin = ['image/jpeg' => 'jpg', 'image/png' => 'png', 'image/webp' => 'webp'];
    if (!isset($izin[$mime])) {
        respon(false, 'Format foto harus JPG, PNG, atau WEBP', [], 422);
    }
    $dir = __DIR__ . '/uploads/';
    if (!is_dir($dir)) {
        mkdir($dir, 0755, true);
    }
    $nama = 'obat_' . bin2hex(random_bytes(6)) . '.' . $izin[$mime];
    if (!move_uploaded_file($f['tmp_name'], $dir . $nama)) {
        respon(false, 'Foto gagal disimpan di server (cek izin folder uploads)', [], 500);
    }
    return $nama;
}

function hapusFoto($nama) {
    if (empty($nama)) return;
    $path = __DIR__ . '/uploads/' . basename($nama);
    if (is_file($path)) {
        unlink($path);
    }
}
