package service;

import database.DataTersimpan;
import database.Penyimpanan;
import database.PenyimpananKosong;
import exception.GaransiKedaluwarsaException;
import exception.StokTidakCukupException;
import model.Garansi;
import model.HasilPemeriksaan;
import model.ItemPenggunaan;
import model.Pelanggan;
import model.Pembayaran;
import model.Perangkat;
import model.StatusServis;
import model.SukuCadang;
import model.Teknisi;
import model.TiketServis;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Pusat logika bisnis aplikasi servis perangkat (Collection: List dan Map). */
public class ServisManager {
    private static final int DURASI_GARANSI_HARI = 30;

    private final List<TiketServis> daftarTiket = new ArrayList<>();
    private final List<Teknisi> daftarTeknisi = new ArrayList<>();
    private final List<Pelanggan> daftarPelanggan = new ArrayList<>();
    private final Map<String, SukuCadang> stokSukuCadang = new LinkedHashMap<>();
    private final Penyimpanan penyimpanan;
    private int counterTiket = 0;

    public ServisManager() {
        this(new PenyimpananKosong());
    }

    public ServisManager(Penyimpanan penyimpanan) {
        this.penyimpanan = penyimpanan;
    }

    // ---------- data master ----------

    public void tambahPelanggan(Pelanggan p) {
        if (daftarPelanggan.contains(p)) {
            throw new IllegalArgumentException("Pelanggan sudah terdaftar");
        }
        daftarPelanggan.add(p);
        penyimpanan.simpanPelanggan(p);
    }

    public void tambahTeknisi(Teknisi t) {
        daftarTeknisi.add(t);
        penyimpanan.simpanTeknisi(t);
    }

    /** Memuat semua data dari penyimpanan (dipanggil sekali saat aplikasi dibuka). */
    public void muatData() {
        DataTersimpan d = penyimpanan.muatSemua();
        daftarPelanggan.clear();
        daftarTeknisi.clear();
        daftarTiket.clear();
        stokSukuCadang.clear();
        daftarPelanggan.addAll(d.pelanggan);
        daftarTeknisi.addAll(d.teknisi);
        for (SukuCadang sc : d.sukuCadang) {
            stokSukuCadang.put(sc.getKodeSukuCadang(), sc);
        }
        daftarTiket.addAll(d.tiket);
        counterTiket = 0;
        for (TiketServis t : daftarTiket) {
            if (t.getTeknisi() != null && t.getStatus().isAktif()) {
                t.getTeknisi().tambahTiket(t);
            }
            counterTiket = Math.max(counterTiket, angkaTiket(t.getNoTiket()));
        }
    }

    private int angkaTiket(String noTiket) {
        try {
            return Integer.parseInt(noTiket.replaceAll("\\D", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public void tambahSukuCadang(SukuCadang s) {
        if (stokSukuCadang.containsKey(s.getKodeSukuCadang())) {
            throw new IllegalArgumentException("Kode suku cadang sudah ada: " + s.getKodeSukuCadang());
        }
        stokSukuCadang.put(s.getKodeSukuCadang(), s);
        penyimpanan.simpanSukuCadang(s);
    }

    public void tambahStok(String kode, int jumlah) {
        SukuCadang s = cariSukuCadang(kode);
        if (s == null) {
            throw new IllegalArgumentException("Suku cadang tidak ditemukan: " + kode);
        }
        s.tambahStok(jumlah);
        penyimpanan.simpanSukuCadang(s);
    }

    // ---------- alur servis ----------

    /** UC-01: membuat tiket baru, lalu otomatis menugaskan teknisi (bila ada yang tersedia). */
    public TiketServis buatTiket(Pelanggan p, Perangkat perangkat, String keluhan) {
        if (p == null || perangkat == null) {
            throw new IllegalArgumentException("Pelanggan dan perangkat wajib diisi");
        }
        if (keluhan == null || keluhan.isBlank()) {
            throw new IllegalArgumentException("Keluhan wajib diisi");
        }
        p.tambahPerangkat(perangkat);
        if (!daftarPelanggan.contains(p)) {
            daftarPelanggan.add(p);
        }
        TiketServis t = new TiketServis(nomorTiketBaru(), perangkat, keluhan.trim());
        daftarTiket.add(t);
        tugaskanTeknisi(t);
        penyimpanan.simpanPelanggan(p);
        penyimpanan.simpanTiket(t);
        return t;
    }

    /** Memilih teknisi dengan beban terkecil; bila sama, utamakan yang keahliannya cocok. */
    public boolean tugaskanTeknisi(TiketServis t) {
        if (t.getTeknisi() != null) {
            return true;
        }
        Teknisi terpilih = null;
        for (Teknisi k : daftarTeknisi) {
            if (!k.bisaMenerimaTiket()) {
                continue;
            }
            if (terpilih == null
                    || k.getJumlahServisAktif() < terpilih.getJumlahServisAktif()
                    || (k.getJumlahServisAktif() == terpilih.getJumlahServisAktif()
                        && cocok(k, t) && !cocok(terpilih, t))) {
                terpilih = k;
            }
        }
        if (terpilih == null) {
            return false; // semua teknisi penuh: tiket tetap antre
        }
        terpilih.tambahTiket(t);
        t.setTeknisi(terpilih);
        return true;
    }

    /** Menugaskan tiket yang masih antre ketika ada teknisi yang kosong. */
    public void prosesAntrean() {
        for (TiketServis t : daftarTiket) {
            if (t.getTeknisi() == null && t.getStatus().isAktif() && tugaskanTeknisi(t)) {
                penyimpanan.simpanTiket(t);
            }
        }
    }

    /** UC-02 (bagian 1): teknisi mencatat hasil pemeriksaan. */
    public void periksaPerangkat(TiketServis t, String diagnosis) {
        if (t.getTeknisi() == null) {
            throw new IllegalStateException("Tiket belum memiliki teknisi (masih antre)");
        }
        if (t.getStatus() != StatusServis.DITERIMA) {
            throw new IllegalStateException("Pemeriksaan hanya untuk tiket berstatus DITERIMA");
        }
        t.setHasil(new HasilPemeriksaan("HP-" + t.getNoTiket(), diagnosis));
        t.ubahStatus(StatusServis.DIPERIKSA);
        penyimpanan.simpanTiket(t);
    }

    /** UC-02 (bagian 2): memakai suku cadang, lalu menghitung ulang estimasi biaya. */
    public void pakaiSukuCadang(TiketServis t, String kode, int jumlah) throws StokTidakCukupException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        StatusServis s = t.getStatus();
        if (s != StatusServis.DIPERIKSA && s != StatusServis.MENUNGGU_SUKU_CADANG
                && s != StatusServis.MENUNGGU_PERSETUJUAN) {
            throw new IllegalStateException("Suku cadang hanya bisa dipakai setelah tiket diperiksa");
        }
        SukuCadang sc = cariSukuCadang(kode);
        if (sc == null) {
            throw new IllegalArgumentException("Suku cadang tidak ditemukan: " + kode);
        }
        if (!sc.cekStok(jumlah)) {
            if (s == StatusServis.DIPERIKSA) {
                t.ubahStatus(StatusServis.MENUNGGU_SUKU_CADANG);
                penyimpanan.simpanTiket(t);
            }
            throw new StokTidakCukupException("Stok " + sc.getNamaSukuCadang()
                    + " tidak cukup (tersedia " + sc.getStok() + ", diminta " + jumlah + ")");
        }
        sc.kurangiStok(jumlah);
        t.tambahItem(new ItemPenggunaan(sc, jumlah));
        t.hitungEstimasiBiaya();
        t.ubahStatus(StatusServis.MENUNGGU_PERSETUJUAN);
        penyimpanan.simpanSukuCadang(sc);
        penyimpanan.simpanTiket(t);
    }

    /** Untuk servis tanpa suku cadang: langsung hitung estimasi dan minta persetujuan pelanggan. */
    public void ajukanEstimasi(TiketServis t) {
        if (t.getStatus() != StatusServis.DIPERIKSA) {
            throw new IllegalStateException("Estimasi hanya bisa diajukan untuk tiket berstatus DIPERIKSA");
        }
        t.hitungEstimasiBiaya();
        t.ubahStatus(StatusServis.MENUNGGU_PERSETUJUAN);
        penyimpanan.simpanTiket(t);
    }

    public void setujuiEstimasi(TiketServis t, boolean setuju) {
        if (t.getStatus() != StatusServis.MENUNGGU_PERSETUJUAN) {
            throw new IllegalStateException("Estimasi hanya bisa disetujui/ditolak saat status MENUNGGU_PERSETUJUAN");
        }
        if (setuju) {
            t.ubahStatus(StatusServis.DIPERBAIKI);
            penyimpanan.simpanTiket(t);
        } else {
            batalkanTiket(t);
        }
    }

    /** Membatalkan tiket: stok dikembalikan dan teknisi dibebaskan. */
    public void batalkanTiket(TiketServis t) {
        if (!t.getStatus().bolehKe(StatusServis.DIBATALKAN)) {
            throw new IllegalStateException("Tiket berstatus " + t.getStatus() + " tidak bisa dibatalkan");
        }
        for (ItemPenggunaan item : t.getDaftarItem()) {
            item.getSukuCadang().tambahStok(item.getJumlah());
            penyimpanan.simpanSukuCadang(item.getSukuCadang());
        }
        t.ubahStatus(StatusServis.DIBATALKAN);
        if (t.getTeknisi() != null) {
            t.getTeknisi().selesaikanTiket(t);
        }
        penyimpanan.simpanTiket(t);
        prosesAntrean();
    }

    public void selesaikanPerbaikan(TiketServis t) {
        if (t.getStatus() != StatusServis.DIPERBAIKI) {
            throw new IllegalStateException("Perbaikan hanya bisa diselesaikan saat status DIPERBAIKI");
        }
        t.ubahStatus(StatusServis.SELESAI);
        if (t.getTeknisi() != null) {
            t.getTeknisi().selesaikanTiket(t);
        }
        penyimpanan.simpanTiket(t);
        prosesAntrean();
    }

    public Pembayaran bayar(TiketServis t, String metode) {
        if (t.getStatus() != StatusServis.SELESAI) {
            throw new IllegalStateException("Pembayaran hanya untuk tiket berstatus SELESAI");
        }
        if (t.getPembayaran() != null) {
            throw new IllegalStateException("Tiket sudah dibayar");
        }
        Pembayaran pb = new Pembayaran("PB-" + t.getNoTiket(), t.getEstimasiBiaya(), metode);
        t.setPembayaran(pb);
        penyimpanan.simpanTiket(t);
        return pb;
    }

    /** Garansi 30 hari, diterbitkan setelah pembayaran; tidak untuk tiket hasil klaim garansi. */
    public Garansi terbitkanGaransi(TiketServis t) {
        if (t.getStatus() != StatusServis.SELESAI || t.getPembayaran() == null) {
            throw new IllegalStateException("Garansi diterbitkan setelah servis selesai dan dibayar");
        }
        if (t.getGaransi() != null || t.isKlaimGaransi()) {
            throw new IllegalStateException("Tiket ini tidak berhak menerima garansi baru");
        }
        Garansi g = new Garansi("GR-" + t.getNoTiket(), LocalDate.now(), DURASI_GARANSI_HARI);
        String diagnosis = t.getHasil() == null ? "" : t.getHasil().getDiagnosis();
        g.setKeterangan(t.getKeluhan() + " " + diagnosis);
        t.setGaransi(g);
        penyimpanan.simpanTiket(t);
        return g;
    }

    public void ambilPerangkat(TiketServis t) {
        if (t.getStatus() != StatusServis.SELESAI || t.getPembayaran() == null) {
            throw new IllegalStateException("Perangkat hanya bisa diambil setelah servis selesai dan dibayar");
        }
        t.ubahStatus(StatusServis.DIAMBIL);
        penyimpanan.simpanTiket(t);
    }

    /** UC-03: klaim garansi. Bila valid, dibuat tiket baru dengan biaya jasa Rp0. */
    public TiketServis klaimGaransi(String noTiket, String keluhanBaru) throws GaransiKedaluwarsaException {
        TiketServis asal = cariTiket(noTiket);
        if (asal == null) {
            throw new IllegalArgumentException("Tiket " + noTiket + " tidak ditemukan");
        }
        if (keluhanBaru == null || keluhanBaru.isBlank()) {
            throw new IllegalArgumentException("Keluhan baru wajib diisi");
        }
        Garansi g = asal.getGaransi();
        boolean selesai = asal.getStatus() == StatusServis.SELESAI || asal.getStatus() == StatusServis.DIAMBIL;
        if (g == null || !selesai) {
            throw new IllegalStateException("Tiket " + noTiket + " tidak memiliki garansi");
        }
        if (!g.isMasihBerlaku()) {
            throw new GaransiKedaluwarsaException("Garansi tiket " + noTiket
                    + " berakhir pada " + g.getTanggalBerakhir());
        }
        if (!g.cocokDenganKerusakan(keluhanBaru)) {
            throw new IllegalArgumentException("Klaim ditolak: kerusakan berbeda dari servis sebelumnya");
        }
        TiketServis baru = new TiketServis(nomorTiketBaru(), asal.getPerangkat(), keluhanBaru.trim());
        baru.tandaiKlaimGaransi(asal);
        daftarTiket.add(baru);
        tugaskanTeknisi(baru);
        penyimpanan.simpanTiket(baru);
        return baru;
    }

    // ---------- pencarian dan akses data ----------

    public TiketServis cariTiket(String noTiket) {
        for (TiketServis t : daftarTiket) {
            if (t.getNoTiket().equalsIgnoreCase(noTiket)) {
                return t;
            }
        }
        return null;
    }

    public SukuCadang cariSukuCadang(String kode) {
        return stokSukuCadang.get(kode);
    }

    public List<TiketServis> getDaftarTiket() { return Collections.unmodifiableList(daftarTiket); }

    public List<Teknisi> getDaftarTeknisi() { return Collections.unmodifiableList(daftarTeknisi); }

    public List<Pelanggan> getDaftarPelanggan() { return Collections.unmodifiableList(daftarPelanggan); }

    public Collection<SukuCadang> getDaftarSukuCadang() {
        return Collections.unmodifiableCollection(stokSukuCadang.values());
    }

    /** Mencari pelanggan pemilik sebuah perangkat (null bila tidak ada). */
    public Pelanggan cariPemilik(Perangkat perangkat) {
        for (Pelanggan p : daftarPelanggan) {
            if (p.getDaftarPerangkat().contains(perangkat)) {
                return p;
            }
        }
        return null;
    }

    public String idPelangganBaru() {
        int maks = 0;
        for (Pelanggan p : daftarPelanggan) {
            maks = Math.max(maks, angkaTiket(p.getIdPelanggan()));
        }
        return String.format("P%02d", maks + 1);
    }

    public String idPerangkatBaru() {
        int maks = 0;
        for (Pelanggan p : daftarPelanggan) {
            for (Perangkat d : p.getDaftarPerangkat()) {
                maks = Math.max(maks, angkaTiket(d.getIdPerangkat()));
            }
        }
        return String.format("D%03d", maks + 1);
    }

    private boolean cocok(Teknisi k, TiketServis t) {
        return k.getKeahlian().equalsIgnoreCase(t.getPerangkat().getJenis());
    }

    private String nomorTiketBaru() {
        counterTiket++;
        return String.format("TK-%03d", counterTiket);
    }
}
