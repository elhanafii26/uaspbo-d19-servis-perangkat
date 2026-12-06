package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Aggregation: Pelanggan memiliki banyak Perangkat. */
public class Pelanggan {
    private final String idPelanggan;
    private String nama;
    private String noTelepon;
    private String alamat;
    private final List<Perangkat> daftarPerangkat = new ArrayList<>();

    public Pelanggan(String id, String nama, String noTelepon, String alamat) {
        if (id == null || id.isBlank() || nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("ID dan nama pelanggan wajib diisi");
        }
        this.idPelanggan = id;
        this.nama = nama;
        this.noTelepon = noTelepon == null ? "" : noTelepon;
        this.alamat = alamat == null ? "" : alamat;
    }

    public void tambahPerangkat(Perangkat p) {
        if (p == null) {
            throw new IllegalArgumentException("Perangkat tidak boleh kosong");
        }
        if (!daftarPerangkat.contains(p)) {
            daftarPerangkat.add(p);
        }
    }

    public List<Perangkat> getDaftarPerangkat() {
        return Collections.unmodifiableList(daftarPerangkat);
    }

    public String getIdPelanggan() { return idPelanggan; }

    public String getNama() { return nama; }

    public String getNoTelepon() { return noTelepon; }

    public String getAlamat() { return alamat; }

    @Override
    public String toString() {
        return nama;
    }
}
