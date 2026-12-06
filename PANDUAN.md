# Panduan Menjalankan - D19 Smart Device Repair and Maintenance System

## 1. Siapkan database (XAMPP)
1. Buka XAMPP Control Panel, klik **Start** pada **MySQL**.
2. Buka http://localhost/phpmyadmin, pilih tab **Import**, pilih file `sql/09_schema_D19.sql`, klik **Go**.
   Database `servis_perangkat` berisi 9 tabel, 3 teknisi, dan 5 suku cadang akan terbentuk.
   Catatan: file ini tidak memakai `IF NOT EXISTS`. Kalau perlu import ulang dari nol, hapus dulu database
   `servis_perangkat` di phpMyAdmin (tab Operations > Drop the database), lalu import lagi.

## 2. Buka project di NetBeans
1. File > New Project > Java with Ant > **Java Project with Existing Sources**, pilih folder ini.
   Source Package Folder: `src`.
2. Download **mysql-connector-j** (jar) dari situs MySQL, lalu klik kanan **Libraries** > Add JAR/Folder.
3. Klik kanan project > Properties > Run > Main Class: `ui.AplikasiServis`.
4. Tekan **F6** (Run).

Bila tidak memakai password MySQL (bawaan XAMPP), tidak ada yang perlu diubah.
Kalau perlu mengganti user/password: Properties > Run > VM Options, mis.
`-Ddb.user=root -Ddb.password=rahasia`.

Bila MySQL belum menyala, aplikasi menawarkan **Lanjut tanpa database** (data sementara di memori).

## 3. Menjalankan pengujian logika (13 skenario, tanpa database)
Jalankan `pengujian.PengujianServis` (Shift+F6 pada file tersebut).

## Alur demo yang disarankan (video <= 5 menit)
1. Servis Baru: isi pelanggan, perangkat, keluhan > tiket TK-001 terbuat, teknisi otomatis.
2. Pemeriksaan & Estimasi: isi diagnosis > tambah suku cadang > lihat estimasi.
   Coba suku cadang yang stoknya kurang untuk menunjukkan exception.
3. Daftar Tiket: Setujui Estimasi > Selesaikan Perbaikan > Bayar > Terbitkan Garansi > Perangkat Diambil.
4. Klaim Garansi: masukkan nomor tiket > Cek Garansi > ajukan klaim keluhan yang sama.
5. Suku Cadang: tunjukkan stok berkurang dan tambah stok.
6. Tutup lalu buka lagi aplikasinya untuk menunjukkan data tetap tersimpan di MySQL.
