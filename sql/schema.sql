CREATE DATABASE IF NOT EXISTS inventaris_db;
USE inventaris_db;

CREATE TABLE IF NOT EXISTS barang (
    kode     VARCHAR(20)   NOT NULL,
    nama     VARCHAR(100)  NOT NULL,
    kategori VARCHAR(30)   NOT NULL,
    jumlah   INT           NOT NULL,
    harga    DECIMAL(15,2) NOT NULL,
    CONSTRAINT pk_barang PRIMARY KEY (kode),
    CONSTRAINT chk_kode_tidak_kosong CHECK (kode <> ''),
    CONSTRAINT chk_jumlah CHECK (jumlah >= 0),
    CONSTRAINT chk_harga CHECK (harga >= 0)
);

INSERT INTO barang (kode, nama, kategori, jumlah, harga) VALUES
('BRG001', 'Laptop Lenovo IdeaPad 3', 'Elektronik', 5, 7500000),
('BRG002', 'Mouse Wireless Logitech', 'Elektronik', 25, 175000),
('BRG003', 'Monitor LED 24 inci', 'Elektronik', 8, 1850000),
('BRG004', 'Flashdisk 64 GB', 'Elektronik', 40, 85000),
('BRG005', 'Pulpen Gel Hitam', 'Alat Tulis', 200, 3500),
('BRG006', 'Kertas HVS A4 (rim)', 'Alat Tulis', 30, 52000),
('BRG007', 'Spidol Whiteboard', 'Alat Tulis', 60, 9000),
('BRG008', 'Map Plastik', 'Alat Tulis', 0, 2500),
('BRG009', 'Kursi Kantor', 'Perabot', 12, 650000),
('BRG010', 'Meja Lipat', 'Perabot', 6, 425000),
('BRG011', 'Sapu Ijuk', 'Kebersihan', 15, 27500),
('BRG012', 'Cairan Pembersih Lantai 1 L', 'Kebersihan', 24, 18750.50);