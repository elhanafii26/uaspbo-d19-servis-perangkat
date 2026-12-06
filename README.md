# Smart Device Repair and Maintenance System (Tema D19)

**Kelompok 3** | UAS Pemrograman Berorientasi Objek

Aplikasi desktop berorientasi objek untuk mengelola jasa servis perangkat elektronik, dari penerimaan perangkat sampai selesai: pemeriksaan, estimasi biaya, suku cadang, penugasan teknisi, status perbaikan, dan garansi.

Proyek UAS Pemrograman Berorientasi Objek (OOA, OOD, OOP) dengan bahasa Java, tampilan Java Swing, dan penyimpanan MySQL (JDBC).

## Identitas dan Kontribusi Kelompok

| No | Nama | NIM | Kontribusi |
|----|------|-----|------------|
| 1 | Anisa Rahmawati | 257006111199 | Analisis dan desain (OOA/OOD), pengembangan aplikasi (OOP), pengujian aplikasi, penulisan laporan, dan pembuatan video demo |
| 2 | Oktya Salsabella | 257006111209 | Analisis dan desain (OOA/OOD), pengembangan aplikasi (OOP), pengujian aplikasi, penulisan laporan, dan pembuatan video demo |
| 3 | Muhamad Hanafi El Banjari | 257006111208 | Membantu penulisan laporan, memindahkan source code ke repository GitHub, dan pembuatan video demo |

## Fitur Utama

- Pencatatan pelanggan, perangkat, keluhan, dan tiket servis
- Pemeriksaan perangkat dan estimasi biaya otomatis (biaya jasa sesuai jenis perangkat + suku cadang)
- Persetujuan atau penolakan estimasi oleh pelanggan
- Pengelolaan stok suku cadang dan peringatan stok tidak cukup
- Penugasan teknisi otomatis (beban terkecil, maksimal 3 servis aktif)
- Alur status servis: Diterima, Diperiksa, Menunggu Persetujuan, Diperbaiki, Selesai, Diambil (atau Dibatalkan)
- Penerbitan dan klaim garansi 30 hari untuk kerusakan yang sama

## Penerapan Konsep PBO

- **Encapsulation**: atribut private dengan getter
- **Inheritance**: `Laptop`, `Smartphone`, `Televisi` mewarisi `Perangkat`; semua panel UI mewarisi `PanelDasar`
- **Polymorphism**: `hitungBiayaJasa()` berbeda untuk tiap perangkat; interface `Penyimpanan` punya dua implementasi
- **Abstraction**: class abstract `Perangkat` dan interface `Penyimpanan`
- Association, Aggregation, Composition, Exception Handling (3 exception khusus), dan Collection (`List`, `Map`)

## Struktur Proyek

```
src/
├── model/       entitas (Perangkat, Laptop, Smartphone, Televisi, Pelanggan, Teknisi,
│                SukuCadang, TiketServis, HasilPemeriksaan, ItemPenggunaan, Garansi,
│                Pembayaran, StatusServis)
├── exception/   StokTidakCukupException, GaransiKedaluwarsaException, PenyimpananException
├── service/     ServisManager (logika bisnis)
├── database/    Penyimpanan, PenyimpananJDBC, PenyimpananKosong, Koneksi, DataTersimpan
├── ui/          AplikasiServis (main) dan 5 panel Swing
└── pengujian/   PengujianServis (13 skenario uji)
sql/09_schema_D19.sql   skema database MySQL (9 tabel)
```

## Cara Menjalankan

Kebutuhan: JDK 11 atau lebih baru, NetBeans, Laragon (MySQL), dan driver MySQL.

1. Nyalakan MySQL (Laragon > Start All).
2. Buat database `servis_perangkat`, lalu import `sql/09_schema_D19.sql`.
3. Di NetBeans buat project **Java Project with Existing Sources** dan tambahkan folder `src`.
4. Unduh driver `mysql-connector-j` (Platform Independent) dari https://dev.mysql.com/downloads/connector/j/ lalu tambahkan ke **Libraries**.
5. Jalankan `ui/AplikasiServis.java` (klik kanan > Run File).

Panduan lengkap dan pemecahan masalah ada di [PANDUAN.md](PANDUAN.md).

## Pengujian

Logika bisnis diuji dengan 13 skenario otomatis (tanpa database) di `src/pengujian/PengujianServis.java`. Hasilnya ada di [hasil_pengujian.txt](hasil_pengujian.txt): 13 skenario, 13 lolos.
