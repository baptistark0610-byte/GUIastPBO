-- ============================================================================
-- DATABASE: db_toko_sparepart
-- Sistem Toko Sparepart & Service Mobil (Java Swing + JDBC + MySQL XAMPP)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS db_toko_sparepart
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE db_toko_sparepart;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS detail_transaksi;
DROP TABLE IF EXISTS transaksi_service;
DROP TABLE IF EXISTS kendaraan;
DROP TABLE IF EXISTS pelanggan;
DROP TABLE IF EXISTS sparepart;
DROP TABLE IF EXISTS jasa_service;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Tabel Users (Login 2 Role: ADMIN dan PETUGAS)
CREATE TABLE users (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'PETUGAS') NOT NULL
) ENGINE=InnoDB;

-- 2. Tabel Pelanggan (Didaftarkan sekali, termasuk tanggal_lahir jika ada)
CREATE TABLE pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nama_pelanggan VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20) NOT NULL,
    alamat TEXT NOT NULL,
    tanggal_lahir DATE NULL
) ENGINE=InnoDB;

-- 3. Tabel Kendaraan (Relasi Many-to-One ke Pelanggan)
CREATE TABLE kendaraan (
    id_kendaraan INT AUTO_INCREMENT PRIMARY KEY,
    id_pelanggan INT NOT NULL,
    no_polisi VARCHAR(20) NOT NULL UNIQUE,
    merk_mobil VARCHAR(50) NOT NULL,
    tipe_mobil VARCHAR(50) NOT NULL,
    tahun INT NOT NULL,
    CONSTRAINT fk_kendaraan_pelanggan
        FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- 4. Tabel Sparepart (Stok berkurang otomatis saat transaksi)
CREATE TABLE sparepart (
    id_sparepart INT AUTO_INCREMENT PRIMARY KEY,
    kode_part VARCHAR(30) NOT NULL UNIQUE,
    nama_sparepart VARCHAR(100) NOT NULL,
    merk VARCHAR(50) NOT NULL,
    harga DOUBLE NOT NULL,
    stok INT NOT NULL
) ENGINE=InnoDB;

-- 5. Tabel Jasa Service
CREATE TABLE jasa_service (
    id_jasa INT AUTO_INCREMENT PRIMARY KEY,
    kode_jasa VARCHAR(30) NOT NULL UNIQUE,
    nama_jasa VARCHAR(100) NOT NULL,
    kategori VARCHAR(50) NOT NULL,
    biaya_jasa DOUBLE NOT NULL
) ENGINE=InnoDB;

-- 6. Tabel Transaksi Service & Penjualan Sparepart
CREATE TABLE transaksi_service (
    id_transaksi INT AUTO_INCREMENT PRIMARY KEY,
    no_nota VARCHAR(30) NOT NULL UNIQUE,
    id_kendaraan INT NOT NULL,
    id_user INT NOT NULL,
    tanggal_transaksi DATE NOT NULL,
    subtotal DOUBLE NOT NULL,
    diskon_promo DOUBLE NOT NULL DEFAULT 0,
    total_bayar DOUBLE NOT NULL,
    keterangan_promo VARCHAR(255) NULL,
    CONSTRAINT fk_transaksi_kendaraan
        FOREIGN KEY (id_kendaraan) REFERENCES kendaraan(id_kendaraan)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_transaksi_user
        FOREIGN KEY (id_user) REFERENCES users(id_user)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 7. Tabel Detail Transaksi (Kombinasi Sparepart & Jasa Service)
CREATE TABLE detail_transaksi (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi INT NOT NULL,
    jenis_item ENUM('SPAREPART', 'JASA') NOT NULL,
    id_sparepart INT NULL,
    id_jasa INT NULL,
    nama_item VARCHAR(120) NOT NULL,
    qty INT NOT NULL,
    harga_satuan DOUBLE NOT NULL,
    subtotal_item DOUBLE NOT NULL,
    is_free_promo TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT fk_detail_transaksi
        FOREIGN KEY (id_transaksi) REFERENCES transaksi_service(id_transaksi)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detail_sparepart
        FOREIGN KEY (id_sparepart) REFERENCES sparepart(id_sparepart)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_detail_jasa
        FOREIGN KEY (id_jasa) REFERENCES jasa_service(id_jasa)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- ============================================================================
-- DATA AWAL (SEED DATA)
-- ============================================================================

INSERT INTO users (username, password, nama_lengkap, role) VALUES
('admin', 'admin123', 'Administrator Toko', 'ADMIN'),
('kasir', 'kasir123', 'Budi Santoso', 'PETUGAS'),
('petugas2', 'petugas123', 'Siti Aminah', 'PETUGAS');

INSERT INTO pelanggan (nama_pelanggan, no_hp, alamat, tanggal_lahir) VALUES
('Andi Wijaya', '081234567890', 'Jl. Diponegoro No. 12, Salatiga', '1998-05-14'),
('Rina Kusuma', '085678901234', 'Jl. Jenderal Sudirman No. 45, Salatiga', '1995-11-22'),
('Dimas Pratama', '082198765432', 'Jl. Kartini No. 8, Salatiga', NULL);

INSERT INTO kendaraan (id_pelanggan, no_polisi, merk_mobil, tipe_mobil, tahun) VALUES
(1, 'H 1234 AB', 'Toyota', 'Avanza Veloz', 2021),
(2, 'H 5678 CD', 'Honda', 'Brio RS', 2022),
(3, 'AD 9012 EF', 'Mitsubishi', 'Xpander Exceed', 2020);

INSERT INTO sparepart (kode_part, nama_sparepart, merk, harga, stok) VALUES
('SP-001', 'Filter Oli Toyota/Daihatsu', 'Denso', 35000, 25),
('SP-002', 'Busi Standard Nickel', 'NGK', 25000, 40),
('SP-003', 'Oli Gardan SAE 90 1L', 'Pertamina Rored', 48000, 20),
('SP-004', 'Windshield Washer Fluid 1L', 'Kit', 20000, 30),
('SP-005', 'Oli Mesin Sintetik 10W-40 4L', 'Shell Helix HX7', 340000, 15),
('SP-006', 'Kampas Rem Depan (Brake Pad)', 'Bendix', 275000, 12),
('SP-007', 'Filter Udara Mesin', 'Sakura', 85000, 18),
('SP-008', 'Aki Kering NS40ZL', 'GS Astra', 780000, 8);

INSERT INTO jasa_service (kode_jasa, nama_jasa, kategori, biaya_jasa) VALUES
('JS-001', 'Jasa Ganti Oli Mesin & Filter', 'Perawatan Berkala', 45000),
('JS-002', 'Cek & Isi Nitrogen 4 Ban', 'Ban & Kaki-kaki', 25000),
('JS-003', 'Tune Up Mesin Ringan', 'Mesin', 150000),
('JS-004', 'Servis Rem 4 Roda', 'Pengereman', 120000),
('JS-005', 'Spooring & Balancing', 'Ban & Kaki-kaki', 175000);

-- Contoh Histori Transaksi (2 hari lalu & kemarin untuk pelanggan Andi Wijaya = total 3 item)
-- Sehingga jika Andi Wijaya transaksi hari ini >= 2 item, otomatis mencapai >= 5 item dalam 3 hari berturut-turut!
INSERT INTO transaksi_service (no_nota, id_kendaraan, id_user, tanggal_transaksi, subtotal, diskon_promo, total_bayar, keterangan_promo) VALUES
('NOTA-SAMPLE-001', 1, 2, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 375000, 0, 375000, 'Akumulasi item 3 hari: 2/5 item'),
('NOTA-SAMPLE-002', 1, 2, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 25000, 0, 25000, 'Akumulasi item 3 hari: 3/5 item');

INSERT INTO detail_transaksi (id_transaksi, jenis_item, id_sparepart, id_jasa, nama_item, qty, harga_satuan, subtotal_item, is_free_promo) VALUES
(1, 'SPAREPART', 5, NULL, 'Oli Mesin Sintetik 10W-40 4L', 1, 340000, 340000, 0),
(1, 'SPAREPART', 1, NULL, 'Filter Oli Toyota/Daihatsu', 1, 35000, 35000, 0),
(2, 'JASA', NULL, 2, 'Cek & Isi Nitrogen 4 Ban', 1, 25000, 25000, 0);
