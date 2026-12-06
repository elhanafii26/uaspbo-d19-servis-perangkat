package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Composition: TiketServis memiliki HasilPemeriksaan, ItemPenggunaan, Garansi, dan Pembayaran. */
public class TiketServis {
    private final String noTiket;
    private final LocalDate tanggalMasuk;
    private final String keluhan;
    private final Perangkat perangkat;
    private StatusServis status = StatusServis.DITERIMA;
    private double estimasiBiaya;
    private final List<ItemPenggunaan> daftarItem = new ArrayList<>();
    private Teknisi teknisi;
    private HasilPemeriksaan hasil;
    private Garansi garansi;
    private Pembayaran pembayaran;
    private TiketServis tiketAsal; // terisi bila tiket ini hasil klaim garansi

    public TiketServis(String noTiket, Perangkat perangkat, String keluhan) {
        if (noTiket == null || noTiket.isBlank() || perangkat == null
                || keluhan == null || keluhan.isBlank()) {
            throw new IllegalArgumentException("No tiket, perangkat, dan keluhan wajib diisi");
        }
        this.noTiket = noTiket;
        this.perangkat = perangkat;
        this.keluhan = keluhan;
        this.tanggalMasuk = LocalDate.now();
    }

    /** Konstruktor untuk memulihkan tiket dari penyimpanan (tanggal masuk diambil dari database). */
    public TiketServis(String noTiket, Perangkat perangkat, String keluhan, LocalDate tanggalMasuk) {
        if (noTiket == null || noTiket.isBlank() || perangkat == null
                || keluhan == null || keluhan.isBlank() || tanggalMasuk == null) {
            throw new IllegalArgumentException("No tiket, perangkat, keluhan, dan tanggal masuk wajib diisi");
        }
        this.noTiket = noTiket;
        this.perangkat = perangkat;
        this.keluhan = keluhan;
        this.tanggalMasuk = tanggalMasuk;
    }

    /** Memulihkan status dan estimasi dari penyimpanan tanpa melewati aturan transisi status. */
    public void pulihkan(StatusServis status, double estimasiBiaya) {
        this.status = status;
        this.estimasiBiaya = estimasiBiaya;
    }

    public void tambahItem(ItemPenggunaan item) {
        if (item == null) {
            throw new IllegalArgumentException("Item tidak boleh kosong");
        }
        daftarItem.add(item);
    }

    /** Biaya jasa untuk tiket klaim garansi adalah Rp0. */
    public double hitungBiayaJasa() {
        return isKlaimGaransi() ? 0 : perangkat.hitungBiayaJasa();
    }

    public double hitungTotalSukuCadang() {
        double total = 0;
        for (ItemPenggunaan item : daftarItem) {
            total += item.hitungSubtotal();
        }
        return total;
    }

    public double hitungEstimasiBiaya() {
        estimasiBiaya = hitungBiayaJasa() + hitungTotalSukuCadang();
        return estimasiBiaya;
    }

    public void ubahStatus(StatusServis statusBaru) {
        if (!status.bolehKe(statusBaru)) {
            throw new IllegalStateException("Status tidak boleh berubah dari " + status
                    + " ke " + statusBaru);
        }
        status = statusBaru;
    }

    public void tandaiKlaimGaransi(TiketServis asal) {
        this.tiketAsal = asal;
    }

    public boolean isKlaimGaransi() { return tiketAsal != null; }

    public StatusServis getStatus() { return status; }

    public String getNoTiket() { return noTiket; }

    public LocalDate getTanggalMasuk() { return tanggalMasuk; }

    public String getKeluhan() { return keluhan; }

    public Perangkat getPerangkat() { return perangkat; }

    public double getEstimasiBiaya() { return estimasiBiaya; }

    public List<ItemPenggunaan> getDaftarItem() { return Collections.unmodifiableList(daftarItem); }

    public Teknisi getTeknisi() { return teknisi; }

    public void setTeknisi(Teknisi teknisi) { this.teknisi = teknisi; }

    public HasilPemeriksaan getHasil() { return hasil; }

    public void setHasil(HasilPemeriksaan hasil) { this.hasil = hasil; }

    public Garansi getGaransi() { return garansi; }

    public void setGaransi(Garansi garansi) { this.garansi = garansi; }

    public Pembayaran getPembayaran() { return pembayaran; }

    public void setPembayaran(Pembayaran pembayaran) { this.pembayaran = pembayaran; }

    public TiketServis getTiketAsal() { return tiketAsal; }

    @Override
    public String toString() {
        return noTiket + " (" + status + ")";
    }
}
