package model;

/** Inheritance: Laptop mewarisi Perangkat. */
public class Laptop extends Perangkat {
    private static final double BIAYA_JASA = 150000;
    private final double ukuranLayar;
    private final String tipeProsesor;

    public Laptop(String id, String merk, String model, String nomorSeri,
                  double ukuranLayar, String tipeProsesor) {
        super(id, merk, model, nomorSeri);
        this.ukuranLayar = ukuranLayar;
        this.tipeProsesor = tipeProsesor;
    }

    @Override
    public double hitungBiayaJasa() {
        return BIAYA_JASA;
    }

    @Override
    public String getJenis() {
        return "Laptop";
    }

    public double getUkuranLayar() { return ukuranLayar; }

    public String getTipeProsesor() { return tipeProsesor; }
}
