package model;

import exception.StokTidakCukupException;

public class SukuCadang {
    private final String kodeSukuCadang;
    private final String namaSukuCadang;
    private double harga;
    private int stok;

    public SukuCadang(String kode, String nama, double harga, int stok) {
        if (kode == null || kode.isBlank() || nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Kode dan nama suku cadang wajib diisi");
        }
        if (harga < 0 || stok < 0) {
            throw new IllegalArgumentException("Harga dan stok tidak boleh negatif");
        }
        this.kodeSukuCadang = kode;
        this.namaSukuCadang = nama;
        this.harga = harga;
        this.stok = stok;
    }

    public boolean cekStok(int jumlah) {
        return jumlah > 0 && stok >= jumlah;
    }

    public void kurangiStok(int jumlah) throws StokTidakCukupException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        if (!cekStok(jumlah)) {
            throw new StokTidakCukupException("Stok " + namaSukuCadang
                    + " tidak cukup (tersedia " + stok + ", diminta " + jumlah + ")");
        }
        stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        stok += jumlah;
    }

    public String getKodeSukuCadang() { return kodeSukuCadang; }

    public String getNamaSukuCadang() { return namaSukuCadang; }

    public double getHarga() { return harga; }

    public int getStok() { return stok; }

    @Override
    public String toString() {
        return kodeSukuCadang + " - " + namaSukuCadang;
    }
}
