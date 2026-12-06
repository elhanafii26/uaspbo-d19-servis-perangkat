package model;

import java.time.LocalDate;

public class Pembayaran {
    private final String idPembayaran;
    private final LocalDate tanggalBayar;
    private final double totalBayar;
    private final String metode;

    public Pembayaran(String id, double totalBayar, String metode) {
        if (totalBayar < 0 || metode == null || metode.isBlank()) {
            throw new IllegalArgumentException("Total (>= 0) dan metode pembayaran wajib diisi");
        }
        this.idPembayaran = id;
        this.tanggalBayar = LocalDate.now();
        this.totalBayar = totalBayar;
        this.metode = metode;
    }

    public Pembayaran(String id, double totalBayar, String metode, LocalDate tanggalBayar) {
        if (totalBayar < 0 || metode == null || metode.isBlank() || tanggalBayar == null) {
            throw new IllegalArgumentException("Total (>= 0), metode, dan tanggal pembayaran wajib diisi");
        }
        this.idPembayaran = id;
        this.tanggalBayar = tanggalBayar;
        this.totalBayar = totalBayar;
        this.metode = metode;
    }

    public String getIdPembayaran() { return idPembayaran; }

    public LocalDate getTanggalBayar() { return tanggalBayar; }

    public double getTotalBayar() { return totalBayar; }

    public String getMetode() { return metode; }
}
