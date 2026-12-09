CREATE DATABASE IF NOT EXISTS db_stokobatku CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_stokobatku;

CREATE TABLE IF NOT EXISTS obat (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama_obat VARCHAR(100) NOT NULL,
  harga INT NOT NULL,
  stok_tersedia INT NOT NULL,
  foto_kemasan VARCHAR(255) DEFAULT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO obat (nama_obat, harga, stok_tersedia) VALUES
('Paracetamol 500 mg', 3500, 50),
('Amoxicillin 500 mg', 8000, 8),
('Vitamin C 1000 mg', 2500, 0);
