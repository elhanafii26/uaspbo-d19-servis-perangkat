package database;

import exception.PenyimpananException;
import model.Garansi;
import model.HasilPemeriksaan;
import model.ItemPenggunaan;
import model.Laptop;
import model.Pelanggan;
import model.Pembayaran;
import model.Perangkat;
import model.Smartphone;
import model.StatusServis;
import model.SukuCadang;
import model.Teknisi;
import model.Televisi;
import model.TiketServis;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

/** Implementasi Penyimpanan memakai JDBC ke MySQL. Tabel mengikuti sql/schema_D19.sql. */
public class PenyimpananJDBC implements Penyimpanan {
    private final Koneksi koneksi;

    public PenyimpananJDBC(Koneksi koneksi) {
        this.koneksi = koneksi;
    }

    // ---------------------------------------------------------------- simpan

    @Override
    public void simpanPelanggan(Pelanggan p) {
        try (Connection c = koneksi.buka()) {
            c.setAutoCommit(false);
            try {
                upsertPelanggan(c, p);
                for (Perangkat d : p.getDaftarPerangkat()) {
                    upsertPerangkat(c, p.getIdPelanggan(), d);
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal menyimpan pelanggan " + p.getIdPelanggan(), e);
        }
    }

    @Override
    public void simpanSukuCadang(SukuCadang s) {
        String sql = "INSERT INTO suku_cadang (kode_suku_cadang, nama_suku_cadang, harga, stok) VALUES (?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE nama_suku_cadang=VALUES(nama_suku_cadang), harga=VALUES(harga), stok=VALUES(stok)";
        try (Connection c = koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getKodeSukuCadang());
            ps.setString(2, s.getNamaSukuCadang());
            ps.setDouble(3, s.getHarga());
            ps.setInt(4, s.getStok());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal menyimpan suku cadang " + s.getKodeSukuCadang(), e);
        }
    }

    @Override
    public void simpanTeknisi(Teknisi t) {
        String sql = "INSERT INTO teknisi (id_teknisi, nama, keahlian) VALUES (?,?,?) "
                + "ON DUPLICATE KEY UPDATE nama=VALUES(nama), keahlian=VALUES(keahlian)";
        try (Connection c = koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getIdTeknisi());
            ps.setString(2, t.getNama());
            ps.setString(3, t.getKeahlian());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal menyimpan teknisi " + t.getIdTeknisi(), e);
        }
    }

    @Override
    public void simpanTiket(TiketServis t) {
        try (Connection c = koneksi.buka()) {
            c.setAutoCommit(false);
            try {
                upsertTiket(c, t);
                simpanHasil(c, t);
                simpanItem(c, t);
                simpanGaransi(c, t);
                simpanPembayaran(c, t);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal menyimpan tiket " + t.getNoTiket(), e);
        }
    }

    private void upsertPelanggan(Connection c, Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (id_pelanggan, nama, no_telepon, alamat) VALUES (?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE nama=VALUES(nama), no_telepon=VALUES(no_telepon), alamat=VALUES(alamat)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getIdPelanggan());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getNoTelepon());
            ps.setString(4, p.getAlamat());
            ps.executeUpdate();
        }
    }

    private void upsertPerangkat(Connection c, String idPelanggan, Perangkat d) throws SQLException {
        String sql = "INSERT INTO perangkat (id_perangkat, id_pelanggan, jenis, merk, model, nomor_seri, "
                + "ukuran_layar, tipe_prosesor, sistem_operasi, kapasitas_baterai, jenis_panel) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE merk=VALUES(merk), model=VALUES(model), nomor_seri=VALUES(nomor_seri)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getIdPerangkat());
            ps.setString(2, idPelanggan);
            ps.setString(3, d.getJenis().toUpperCase());
            ps.setString(4, d.getMerk());
            ps.setString(5, d.getModel());
            ps.setString(6, d.getNomorSeri());
            ps.setNull(7, Types.DOUBLE);
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.INTEGER);
            ps.setNull(11, Types.VARCHAR);
            if (d instanceof Laptop) {
                Laptop l = (Laptop) d;
                ps.setDouble(7, l.getUkuranLayar());
                ps.setString(8, l.getTipeProsesor());
            } else if (d instanceof Smartphone) {
                Smartphone s = (Smartphone) d;
                ps.setString(9, s.getSistemOperasi());
                ps.setInt(10, s.getKapasitasBaterai());
            } else if (d instanceof Televisi) {
                Televisi tv = (Televisi) d;
                ps.setDouble(7, tv.getUkuranLayar());
                ps.setString(11, tv.getJenisPanel());
            }
            ps.executeUpdate();
        }
    }

    private void upsertTiket(Connection c, TiketServis t) throws SQLException {
        String sql = "INSERT INTO tiket_servis (no_tiket, id_perangkat, id_teknisi, tanggal_masuk, keluhan, "
                + "status, estimasi_biaya, no_tiket_asal) VALUES (?,?,?,?,?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE id_teknisi=VALUES(id_teknisi), status=VALUES(status), "
                + "estimasi_biaya=VALUES(estimasi_biaya)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getNoTiket());
            ps.setString(2, t.getPerangkat().getIdPerangkat());
            ps.setString(3, t.getTeknisi() == null ? null : t.getTeknisi().getIdTeknisi());
            ps.setDate(4, Date.valueOf(t.getTanggalMasuk()));
            ps.setString(5, t.getKeluhan());
            ps.setString(6, t.getStatus().name());
            ps.setDouble(7, t.getEstimasiBiaya());
            ps.setString(8, t.getTiketAsal() == null ? null : t.getTiketAsal().getNoTiket());
            ps.executeUpdate();
        }
    }

    private void simpanHasil(Connection c, TiketServis t) throws SQLException {
        HasilPemeriksaan h = t.getHasil();
        if (h == null) {
            return;
        }
        String sql = "INSERT INTO hasil_pemeriksaan (id_pemeriksaan, no_tiket, diagnosis, tanggal_pemeriksaan) VALUES (?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE diagnosis=VALUES(diagnosis), tanggal_pemeriksaan=VALUES(tanggal_pemeriksaan)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, h.getIdPemeriksaan());
            ps.setString(2, t.getNoTiket());
            ps.setString(3, h.getDiagnosis());
            ps.setDate(4, Date.valueOf(h.getTanggalPemeriksaan()));
            ps.executeUpdate();
        }
    }

    /** Item diganti seluruhnya (hapus lalu isi ulang) agar selalu sama dengan daftar di memori. */
    private void simpanItem(Connection c, TiketServis t) throws SQLException {
        try (PreparedStatement del = c.prepareStatement("DELETE FROM item_penggunaan WHERE no_tiket=?")) {
            del.setString(1, t.getNoTiket());
            del.executeUpdate();
        }
        try (PreparedStatement ins = c.prepareStatement(
                "INSERT INTO item_penggunaan (no_tiket, kode_suku_cadang, jumlah, subtotal) VALUES (?,?,?,?)")) {
            for (ItemPenggunaan item : t.getDaftarItem()) {
                ins.setString(1, t.getNoTiket());
                ins.setString(2, item.getSukuCadang().getKodeSukuCadang());
                ins.setInt(3, item.getJumlah());
                ins.setDouble(4, item.hitungSubtotal());
                ins.addBatch();
            }
            ins.executeBatch();
        }
    }

    private void simpanGaransi(Connection c, TiketServis t) throws SQLException {
        Garansi g = t.getGaransi();
        if (g == null) {
            return;
        }
        String sql = "INSERT INTO garansi (id_garansi, no_tiket, tanggal_mulai, tanggal_berakhir, keterangan) "
                + "VALUES (?,?,?,?,?) ON DUPLICATE KEY UPDATE keterangan=VALUES(keterangan)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, g.getIdGaransi());
            ps.setString(2, t.getNoTiket());
            ps.setDate(3, Date.valueOf(g.getTanggalMulai()));
            ps.setDate(4, Date.valueOf(g.getTanggalBerakhir()));
            ps.setString(5, potong(g.getKeterangan(), 200));
            ps.executeUpdate();
        }
    }

    /** Memotong teks agar muat di kolom VARCHAR. */
    private static String potong(String teks, int maks) {
        return teks != null && teks.length() > maks ? teks.substring(0, maks) : teks;
    }

    private void simpanPembayaran(Connection c, TiketServis t) throws SQLException {
        Pembayaran pb = t.getPembayaran();
        if (pb == null) {
            return;
        }
        String sql = "INSERT INTO pembayaran (id_pembayaran, no_tiket, tanggal_bayar, total_bayar, metode) "
                + "VALUES (?,?,?,?,?) ON DUPLICATE KEY UPDATE metode=VALUES(metode)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pb.getIdPembayaran());
            ps.setString(2, t.getNoTiket());
            ps.setDate(3, Date.valueOf(pb.getTanggalBayar()));
            ps.setDouble(4, pb.getTotalBayar());
            ps.setString(5, pb.getMetode());
            ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------------ muat

    @Override
    public DataTersimpan muatSemua() {
        DataTersimpan data = new DataTersimpan();
        try (Connection c = koneksi.buka(); Statement st = c.createStatement()) {
            Map<String, SukuCadang> mapSuku = new HashMap<>();
            Map<String, Teknisi> mapTeknisi = new HashMap<>();
            Map<String, Perangkat> mapPerangkat = new HashMap<>();
            Map<String, TiketServis> mapTiket = new HashMap<>();

            try (ResultSet rs = st.executeQuery("SELECT kode_suku_cadang, nama_suku_cadang, harga, stok FROM suku_cadang ORDER BY kode_suku_cadang")) {
                while (rs.next()) {
                    SukuCadang s = new SukuCadang(rs.getString(1), rs.getString(2), rs.getDouble(3), rs.getInt(4));
                    mapSuku.put(s.getKodeSukuCadang(), s);
                    data.sukuCadang.add(s);
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT id_teknisi, nama, keahlian FROM teknisi ORDER BY id_teknisi")) {
                while (rs.next()) {
                    Teknisi t = new Teknisi(rs.getString(1), rs.getString(2), rs.getString(3));
                    mapTeknisi.put(t.getIdTeknisi(), t);
                    data.teknisi.add(t);
                }
            }
            Map<String, Pelanggan> mapPelanggan = new HashMap<>();
            try (ResultSet rs = st.executeQuery(
                    "SELECT id_pelanggan, nama, no_telepon, alamat FROM pelanggan ORDER BY id_pelanggan")) {
                while (rs.next()) {
                    Pelanggan p = new Pelanggan(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4));
                    mapPelanggan.put(p.getIdPelanggan(), p);
                    data.pelanggan.add(p);
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT * FROM perangkat ORDER BY id_perangkat")) {
                while (rs.next()) {
                    Perangkat d = bacaPerangkat(rs);
                    mapPerangkat.put(d.getIdPerangkat(), d);
                    Pelanggan pemilik = mapPelanggan.get(rs.getString("id_pelanggan"));
                    if (pemilik != null) {
                        pemilik.tambahPerangkat(d);
                    }
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT * FROM tiket_servis ORDER BY no_tiket")) {
                while (rs.next()) {
                    Perangkat d = mapPerangkat.get(rs.getString("id_perangkat"));
                    TiketServis t = new TiketServis(rs.getString("no_tiket"), d, rs.getString("keluhan"),
                            rs.getDate("tanggal_masuk").toLocalDate());
                    t.pulihkan(StatusServis.valueOf(rs.getString("status")), rs.getDouble("estimasi_biaya"));
                    String idTeknisi = rs.getString("id_teknisi");
                    if (idTeknisi != null) {
                        t.setTeknisi(mapTeknisi.get(idTeknisi));
                    }
                    mapTiket.put(t.getNoTiket(), t);
                    data.tiket.add(t);
                }
            }
            // tiket asal (klaim garansi) dihubungkan setelah semua tiket termuat
            try (ResultSet rs = st.executeQuery(
                    "SELECT no_tiket, no_tiket_asal FROM tiket_servis WHERE no_tiket_asal IS NOT NULL")) {
                while (rs.next()) {
                    TiketServis asal = mapTiket.get(rs.getString(2));
                    if (asal != null) {
                        mapTiket.get(rs.getString(1)).tandaiKlaimGaransi(asal);
                    }
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT * FROM hasil_pemeriksaan")) {
                while (rs.next()) {
                    mapTiket.get(rs.getString("no_tiket")).setHasil(new HasilPemeriksaan(
                            rs.getString("id_pemeriksaan"), rs.getString("diagnosis"),
                            rs.getDate("tanggal_pemeriksaan").toLocalDate()));
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT no_tiket, kode_suku_cadang, jumlah FROM item_penggunaan ORDER BY id_item")) {
                while (rs.next()) {
                    mapTiket.get(rs.getString(1)).tambahItem(
                            new ItemPenggunaan(mapSuku.get(rs.getString(2)), rs.getInt(3)));
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT * FROM garansi")) {
                while (rs.next()) {
                    LocalDate mulai = rs.getDate("tanggal_mulai").toLocalDate();
                    LocalDate akhir = rs.getDate("tanggal_berakhir").toLocalDate();
                    Garansi g = new Garansi(rs.getString("id_garansi"), mulai,
                            (int) ChronoUnit.DAYS.between(mulai, akhir));
                    g.setKeterangan(rs.getString("keterangan"));
                    mapTiket.get(rs.getString("no_tiket")).setGaransi(g);
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT * FROM pembayaran")) {
                while (rs.next()) {
                    mapTiket.get(rs.getString("no_tiket")).setPembayaran(new Pembayaran(
                            rs.getString("id_pembayaran"), rs.getDouble("total_bayar"), rs.getString("metode"),
                            rs.getDate("tanggal_bayar").toLocalDate()));
                }
            }
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal memuat data dari database", e);
        }
        return data;
    }

    private Perangkat bacaPerangkat(ResultSet rs) throws SQLException {
        String id = rs.getString("id_perangkat");
        String merk = rs.getString("merk");
        String model = rs.getString("model");
        String seri = rs.getString("nomor_seri");
        switch (rs.getString("jenis").toUpperCase()) {
            case "LAPTOP":
                return new Laptop(id, merk, model, seri, rs.getDouble("ukuran_layar"), rs.getString("tipe_prosesor"));
            case "SMARTPHONE":
                return new Smartphone(id, merk, model, seri, rs.getString("sistem_operasi"),
                        rs.getInt("kapasitas_baterai"));
            case "TELEVISI":
                return new Televisi(id, merk, model, seri, rs.getDouble("ukuran_layar"), rs.getString("jenis_panel"));
            default:
                throw new SQLException("Jenis perangkat tidak dikenal: " + rs.getString("jenis"));
        }
    }
}
