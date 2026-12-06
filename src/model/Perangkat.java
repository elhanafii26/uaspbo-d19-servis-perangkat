package model;

/** Abstraction: kelas induk semua perangkat. Biaya jasa ditentukan oleh turunannya (Polymorphism). */
public abstract class Perangkat {
    private final String idPerangkat;
    private final String merk;
    private final String model;
    private final String nomorSeri;

    public Perangkat(String id, String merk, String model, String nomorSeri) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID perangkat wajib diisi");
        }
        if (merk == null || merk.isBlank() || model == null || model.isBlank()) {
            throw new IllegalArgumentException("Merk dan model perangkat wajib diisi");
        }
        this.idPerangkat = id;
        this.merk = merk;
        this.model = model;
        this.nomorSeri = nomorSeri == null ? "" : nomorSeri;
    }

    public abstract double hitungBiayaJasa();

    public abstract String getJenis();

    public String getIdPerangkat() { return idPerangkat; }

    public String getMerk() { return merk; }

    public String getModel() { return model; }

    public String getNomorSeri() { return nomorSeri; }

    @Override
    public String toString() {
        return getJenis() + " " + merk + " " + model;
    }
}
