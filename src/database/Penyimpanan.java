package database;

import model.Pelanggan;
import model.SukuCadang;
import model.Teknisi;
import model.TiketServis;

/** Abstraction: kontrak penyimpanan data. Implementasinya bisa JDBC/MySQL, atau kosong untuk pengujian. */
public interface Penyimpanan {
    void simpanPelanggan(Pelanggan pelanggan);

    void simpanSukuCadang(SukuCadang sukuCadang);

    void simpanTiket(TiketServis tiket);

    /** Opsional: menyimpan teknisi baru. Bawaan: tidak melakukan apa pun. */
    default void simpanTeknisi(Teknisi teknisi) { }

    /** Memuat seluruh data tersimpan. Bawaan: kosong (penyimpanan tanpa data awal). */
    default DataTersimpan muatSemua() {
        return new DataTersimpan();
    }
}
