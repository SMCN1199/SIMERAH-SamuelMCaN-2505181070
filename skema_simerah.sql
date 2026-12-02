CREATE DATABASE IF NOT EXISTS simerah_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE simerah_db;

CREATE TABLE IF NOT EXISTS kopdes (
    id_kopdes VARCHAR(20) PRIMARY KEY,
    nama_kopdes VARCHAR(100) NOT NULL,
    alamat VARCHAR(200) NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    jam_operasional VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS produk (
    kode_produk VARCHAR(20) PRIMARY KEY,
    nama_produk VARCHAR(100) NOT NULL,
    jenis_produk ENUM('SUBSIDI', 'REGULER') NOT NULL,
    harga_dasar DOUBLE NOT NULL,
    satuan VARCHAR(30) NOT NULL,
    kuota_maksimal INT DEFAULT 0,
    potongan_subsidi DOUBLE DEFAULT 0,
    persen_keringanan_desil DOUBLE DEFAULT 0
);

CREATE TABLE IF NOT EXISTS stok_kopdes (
    id_stok VARCHAR(20) PRIMARY KEY,
    id_kopdes VARCHAR(20) NOT NULL,
    kode_produk VARCHAR(20) NOT NULL,
    jumlah_stok INT NOT NULL DEFAULT 0,
    FOREIGN KEY (id_kopdes) REFERENCES kopdes(id_kopdes) ON DELETE CASCADE,
    FOREIGN KEY (kode_produk) REFERENCES produk(kode_produk) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS transaksi (
    kode_transaksi VARCHAR(20) PRIMARY KEY,
    waktu_transaksi DATETIME NOT NULL,
    id_kopdes VARCHAR(20) NOT NULL,
    nama_pembeli VARCHAR(100) NOT NULL,
    kategori_desil VARCHAR(60) NOT NULL,
    total_bayar DOUBLE NOT NULL,
    FOREIGN KEY (id_kopdes) REFERENCES kopdes(id_kopdes)
);

CREATE TABLE IF NOT EXISTS detail_transaksi (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    kode_transaksi VARCHAR(20) NOT NULL,
    kode_produk VARCHAR(20) NOT NULL,
    jumlah INT NOT NULL,
    subtotal DOUBLE NOT NULL,
    FOREIGN KEY (kode_transaksi) REFERENCES transaksi(kode_transaksi) ON DELETE CASCADE,
    FOREIGN KEY (kode_produk) REFERENCES produk(kode_produk)
);

INSERT IGNORE INTO kopdes VALUES
('KPD-01', 'Kopdes Merah Putih Merdeka', 'Jl. Balai Kota No. 1, Medan Barat', 3.5912, 98.6775, '08.00 - 17.00'),
('KPD-02', 'Kopdes Merah Putih Padang Bulan', 'Jl. Jamin Ginting Km 4, Medan Baru', 3.5585, 98.6532, '08.00 - 18.00'),
('KPD-03', 'Kopdes Merah Putih Tembung', 'Jl. Letda Sujono No. 45, Medan Tembung', 3.5945, 98.7180, '07.30 - 16.30'),
('KPD-04', 'Kopdes Merah Putih Amplas', 'Jl. Sisingamangaraja Km 6.5, Medan Amplas', 3.5418, 98.7114, '08.00 - 17.00'),
('KPD-05', 'Kopdes Merah Putih Helvetia', 'Jl. Kapten Sumarsono No. 12, Medan Helvetia', 3.6068, 98.6455, '08.00 - 17.00');

INSERT IGNORE INTO produk VALUES
('PRD-01', 'Beras SPHP 5kg', 'SUBSIDI', 65000, 'karung', 2, 10000, 0),
('PRD-02', 'Minyakita 2L', 'SUBSIDI', 31400, 'pouch', 2, 4000, 0),
('PRD-03', 'Gula Pasir Lokal 1kg', 'REGULER', 17500, 'bungkus', 0, 0, 10.0),
('PRD-04', 'Telur Ayam Ras 1 Papan', 'REGULER', 54000, 'papan', 0, 0, 8.0);

INSERT IGNORE INTO stok_kopdes VALUES
('STK-01', 'KPD-01', 'PRD-01', 40),
('STK-02', 'KPD-01', 'PRD-02', 35),
('STK-03', 'KPD-02', 'PRD-01', 50),
('STK-04', 'KPD-02', 'PRD-02', 30),
('STK-05', 'KPD-02', 'PRD-03', 45),
('STK-06', 'KPD-03', 'PRD-01', 25),
('STK-07', 'KPD-04', 'PRD-04', 20),
('STK-08', 'KPD-05', 'PRD-01', 30);
