-- Smart Device Repair and Maintenance System (D19)
-- Rancangan penyimpanan data: MySQL
CREATE DATABASE IF NOT EXISTS servis_perangkat;
USE servis_perangkat;

CREATE TABLE pelanggan (
  id_pelanggan   VARCHAR(10)  PRIMARY KEY,
  nama           VARCHAR(100) NOT NULL,
  no_telepon     VARCHAR(20)  NOT NULL,
  alamat         VARCHAR(200)
);

-- Satu tabel untuk Perangkat dan turunannya (Laptop, Smartphone, Televisi).
-- Kolom khusus turunan bernilai NULL jika tidak relevan.
CREATE TABLE perangkat (
  id_perangkat      VARCHAR(10) PRIMARY KEY,
  id_pelanggan      VARCHAR(10) NOT NULL,
  jenis             ENUM('LAPTOP','SMARTPHONE','TELEVISI') NOT NULL,
  merk              VARCHAR(50) NOT NULL,
  model             VARCHAR(50) NOT NULL,
  nomor_seri        VARCHAR(50),
  ukuran_layar      DECIMAL(4,1) NULL,   -- Laptop, Televisi
  tipe_prosesor     VARCHAR(50)  NULL,   -- Laptop
  sistem_operasi    VARCHAR(30)  NULL,   -- Smartphone
  kapasitas_baterai INT          NULL,   -- Smartphone (mAh)
  jenis_panel       VARCHAR(30)  NULL,   -- Televisi
  FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan)
);

CREATE TABLE teknisi (
  id_teknisi VARCHAR(10)  PRIMARY KEY,
  nama       VARCHAR(100) NOT NULL,
  keahlian   VARCHAR(50)
);

CREATE TABLE suku_cadang (
  kode_suku_cadang VARCHAR(10)  PRIMARY KEY,
  nama_suku_cadang VARCHAR(100) NOT NULL,
  harga            DECIMAL(12,2) NOT NULL,
  stok             INT NOT NULL DEFAULT 0
);

CREATE TABLE tiket_servis (
  no_tiket       VARCHAR(15) PRIMARY KEY,
  id_perangkat   VARCHAR(10) NOT NULL,
  id_teknisi     VARCHAR(10) NULL,            -- NULL jika masih antre
  tanggal_masuk  DATE NOT NULL,
  keluhan        TEXT NOT NULL,
  status         ENUM('DITERIMA','DIPERIKSA','MENUNGGU_PERSETUJUAN',
                      'MENUNGGU_SUKU_CADANG','DIPERBAIKI','SELESAI',
                      'DIAMBIL','DIBATALKAN') NOT NULL DEFAULT 'DITERIMA',
  estimasi_biaya DECIMAL(12,2) NOT NULL DEFAULT 0,
  no_tiket_asal  VARCHAR(15) NULL,            -- terisi jika tiket hasil klaim garansi
  FOREIGN KEY (id_perangkat)  REFERENCES perangkat(id_perangkat),
  FOREIGN KEY (id_teknisi)    REFERENCES teknisi(id_teknisi),
  FOREIGN KEY (no_tiket_asal) REFERENCES tiket_servis(no_tiket)
);

CREATE TABLE hasil_pemeriksaan (
  id_pemeriksaan      VARCHAR(10) PRIMARY KEY,
  no_tiket            VARCHAR(15) NOT NULL UNIQUE,
  diagnosis           TEXT NOT NULL,
  tanggal_pemeriksaan DATE NOT NULL,
  FOREIGN KEY (no_tiket) REFERENCES tiket_servis(no_tiket)
);

CREATE TABLE item_penggunaan (
  id_item          INT AUTO_INCREMENT PRIMARY KEY,
  no_tiket         VARCHAR(15) NOT NULL,
  kode_suku_cadang VARCHAR(10) NOT NULL,
  jumlah           INT NOT NULL,
  subtotal         DECIMAL(12,2) NOT NULL,
  FOREIGN KEY (no_tiket)         REFERENCES tiket_servis(no_tiket),
  FOREIGN KEY (kode_suku_cadang) REFERENCES suku_cadang(kode_suku_cadang)
);

CREATE TABLE garansi (
  id_garansi       VARCHAR(10) PRIMARY KEY,
  no_tiket         VARCHAR(15) NOT NULL UNIQUE,
  tanggal_mulai    DATE NOT NULL,
  tanggal_berakhir DATE NOT NULL,
  keterangan       VARCHAR(200),
  FOREIGN KEY (no_tiket) REFERENCES tiket_servis(no_tiket)
);

CREATE TABLE pembayaran (
  id_pembayaran VARCHAR(10) PRIMARY KEY,
  no_tiket      VARCHAR(15) NOT NULL UNIQUE,
  tanggal_bayar DATE NOT NULL,
  total_bayar   DECIMAL(12,2) NOT NULL,
  metode        VARCHAR(30) NOT NULL,
  FOREIGN KEY (no_tiket) REFERENCES tiket_servis(no_tiket)
);

-- Data awal
INSERT INTO teknisi VALUES
 ('T01','Budi Santoso','Laptop'),
 ('T02','Siti Aminah','Smartphone'),
 ('T03','Rudi Hartono','Televisi');

INSERT INTO suku_cadang VALUES
 ('SC01','LCD Laptop 14 inci',650000,5),
 ('SC02','Baterai Laptop',450000,8),
 ('SC03','LCD Smartphone',500000,6),
 ('SC04','Konektor Charger',60000,20),
 ('SC05','Panel Power TV',350000,3);
