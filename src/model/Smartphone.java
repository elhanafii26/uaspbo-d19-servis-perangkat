package model;

/** Inheritance: Smartphone mewarisi Perangkat. */
public class Smartphone extends Perangkat {
    private static final double BIAYA_JASA = 100000;
    private final String sistemOperasi;
    private final int kapasitasBaterai;

    public Smartphone(String id, String merk, String model, String nomorSeri,
                      String sistemOperasi, int kapasitasBaterai) {
        super(id, merk, model, nomorSeri);
        this.sistemOperasi = sistemOperasi;
        this.kapasitasBaterai = kapasitasBaterai;
    }

    @Override
    public double hitungBiayaJasa() {
        return BIAYA_JASA;
    }

    @Override
    public String getJenis() {
        return "Smartphone";
    }

    public String getSistemOperasi() { return sistemOperasi; }

    public int getKapasitasBaterai() { return kapasitasBaterai; }
}
