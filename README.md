# StokObatKu

Aplikasi Android (Java + Volley + PHP + MySQL) untuk inventaris stok obat dan suplemen di apotek / klinik kecil.

| Aspek | Isi |
|---|---|
| Tema | Kesehatan / Apotek |
| Field database | `nama_obat`, `harga`, `stok_tersedia`, `foto_kemasan` |
| Kamera & Galeri | Memotret / memilih foto kemasan obat agar mudah diidentifikasi saat pengecekan stok |
| Fitur lanjutan | Peringatan stok menipis (banner + dialog + badge per item) dan validasi input (Android + PHP) |

## Isi paket
```
database/stokobatku.sql            -> jalankan di phpMyAdmin (tab SQL)
backend/stokobatku_api/            -> salin ke htdocs (XAMPP)
android/app/...                    -> salin ke proyek Android Studio
```

## Langkah 1 - Database
1. Jalankan XAMPP: aktifkan Apache dan MySQL.
2. phpMyAdmin -> tab SQL -> tempel isi `database/stokobatku.sql` -> Go.

## Langkah 2 - Backend
1. Salin folder `stokobatku_api` ke `xampp/htdocs/`.
2. Pastikan folder `uploads` ada dan dapat ditulisi (Linux/Mac: `chmod 775`).
3. Uji di browser: `http://localhost/stokobatku_api/tampil_obat.php`
   Harus muncul `{"success":true,...,"obat":[...]}` berisi 3 data contoh.

## Langkah 3 - Proyek Android
1. Android Studio -> New Project -> Empty Views Activity (Java). Name: `StokObatKu`, package: `com.example.stokobatku`.
2. Tambahkan dependency dari `android/app/build.gradle.dependencies.txt` -> Sync Now.
3. Ganti/salin ke proyek:
   - `AndroidManifest.xml` (ganti isinya)
   - `res/layout/*.xml` (3 file; hapus layout bawaan template jika bentrok)
   - `res/xml/file_paths.xml` (buat folder `xml` jika belum ada)
   - semua file `.java` ke `java/com/example/stokobatku/`
4. `Config.java`:
   - Emulator: `http://10.0.2.2/stokobatku_api/` (default)
   - HP fisik: `http://IP_LAPTOP/stokobatku_api/` (satu Wi-Fi, firewall mengizinkan Apache)
5. Run.

## Pengujian
| No | Skenario | Hasil diharapkan |
|---|---|---|
| 1 | Buka aplikasi | Daftar tampil, dialog peringatan muncul (Amoxicillin sisa 8, Vitamin C habis) |
| 2 | Tambah obat tanpa nama / harga huruf / stok negatif | Ditolak dengan pesan error |
| 3 | Tambah obat + Ambil Foto Kemasan | Kamera terbuka, preview muncul, data & foto tersimpan |
| 4 | Tambah obat + Pilih dari Galeri | Preview muncul, foto tersimpan di `uploads` |
| 5 | Edit tanpa foto baru | Foto lama tetap |
| 6 | Edit dengan foto baru | Foto berubah, file lama terhapus dari `uploads` |
| 7 | Ubah stok menjadi <= 10 | Badge oranye + banner peringatan |
| 8 | Ubah stok menjadi 0 | Badge merah "STOK HABIS" |
| 9 | Hapus + konfirmasi | Data dan file foto terhapus |
| 10 | Batalkan kamera | Aplikasi tetap normal |

## Troubleshooting singkat
| Gejala | Tindakan |
|---|---|
| Gagal terhubung | Cek BASE_URL, Apache aktif, uji URL di browser |
| `CLEARTEXT not permitted` | `usesCleartextTraffic="true"` harus ada di manifest |
| Kamera error FileProvider | Cek authority `${applicationId}.provider` dan `res/xml/file_paths.xml` |
| Foto tidak tampil | Cek folder `uploads` ada & dapat ditulisi; BASE_URL bukan `localhost` |
| Foto gagal upload | Ukuran dikompres otomatis; pastikan field `foto_kemasan` sama di Android & PHP |
| Parsing error | Ada warning/HTML dari PHP; buka endpoint di browser |

## Catatan keamanan
Hanya untuk jaringan lokal/praktikum: user DB `root` tanpa password, HTTP tanpa autentikasi.
Untuk produksi: HTTPS, autentikasi token, user DB terbatas, dan konfigurasi rahasia terpisah.
