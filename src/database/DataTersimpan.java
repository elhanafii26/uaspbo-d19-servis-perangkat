package database;

import model.Pelanggan;
import model.SukuCadang;
import model.Teknisi;
import model.TiketServis;

import java.util.ArrayList;
import java.util.List;

/** Wadah seluruh data yang dimuat dari penyimpanan saat aplikasi dibuka. */
public class DataTersimpan {
    public final List<Pelanggan> pelanggan = new ArrayList<>();
    public final List<Teknisi> teknisi = new ArrayList<>();
    public final List<SukuCadang> sukuCadang = new ArrayList<>();
    public final List<TiketServis> tiket = new ArrayList<>();
}
