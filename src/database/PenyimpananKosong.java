package database;

import model.Pelanggan;
import model.SukuCadang;
import model.TiketServis;

/** Implementasi yang tidak menyimpan apa pun (data hanya di memori). Dipakai pada pengujian logika. */
public class PenyimpananKosong implements Penyimpanan {
    @Override
    public void simpanPelanggan(Pelanggan pelanggan) { }

    @Override
    public void simpanSukuCadang(SukuCadang sukuCadang) { }

    @Override
    public void simpanTiket(TiketServis tiket) { }
}
