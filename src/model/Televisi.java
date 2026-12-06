package model;

/** Inheritance: Televisi mewarisi Perangkat. Layar 43 inci ke atas dikenai biaya tambahan. */
public class Televisi extends Perangkat {
    private static final double BIAYA_JASA = 200000;
    private static final double TAMBAHAN_LAYAR_BESAR = 50000;
    private static final double BATAS_LAYAR_BESAR = 43;
    private final double ukuranLayar;
    private final String jenisPanel;

    public Televisi(String id, String merk, String model, String nomorSeri,
                    double ukuranLayar, String jenisPanel) {
        super(id, merk, model, nomorSeri);
        this.ukuranLayar = ukuranLayar;
        this.jenisPanel = jenisPanel;
    }

    @Override
    public double hitungBiayaJasa() {
        return ukuranLayar >= BATAS_LAYAR_BESAR ? BIAYA_JASA + TAMBAHAN_LAYAR_BESAR : BIAYA_JASA;
    }

    @Override
    public String getJenis() {
        return "Televisi";
    }

    public double getUkuranLayar() { return ukuranLayar; }

    public String getJenisPanel() { return jenisPanel; }
}
