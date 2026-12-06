package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Teknisi maksimal menangani 3 servis aktif sekaligus (aturan bisnis AB-04). */
public class Teknisi {
    private static final int MAKS_SERVIS_AKTIF = 3;
    private final String idTeknisi;
    private final String nama;
    private final String keahlian;
    private final List<TiketServis> servisAktif = new ArrayList<>();

    public Teknisi(String id, String nama, String keahlian) {
        if (id == null || id.isBlank() || nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("ID dan nama teknisi wajib diisi");
        }
        this.idTeknisi = id;
        this.nama = nama;
        this.keahlian = keahlian == null ? "" : keahlian;
    }

    public boolean bisaMenerimaTiket() {
        return servisAktif.size() < MAKS_SERVIS_AKTIF;
    }

    public void tambahTiket(TiketServis t) {
        if (!bisaMenerimaTiket()) {
            throw new IllegalStateException("Teknisi " + nama + " sudah menangani "
                    + MAKS_SERVIS_AKTIF + " servis aktif");
        }
        servisAktif.add(t);
    }

    public void selesaikanTiket(TiketServis t) {
        servisAktif.remove(t);
    }

    public int getJumlahServisAktif() {
        return servisAktif.size();
    }

    public List<TiketServis> getServisAktif() {
        return Collections.unmodifiableList(servisAktif);
    }

    public String getIdTeknisi() { return idTeknisi; }

    public String getNama() { return nama; }

    public String getKeahlian() { return keahlian; }

    @Override
    public String toString() {
        return nama;
    }
}
