package model;

/** Association class antara TiketServis dan SukuCadang. */
public class ItemPenggunaan {
    private final SukuCadang sukuCadang;
    private final int jumlah;

    public ItemPenggunaan(SukuCadang sukuCadang, int jumlah) {
        if (sukuCadang == null || jumlah <= 0) {
            throw new IllegalArgumentException("Suku cadang dan jumlah (> 0) wajib diisi");
        }
        this.sukuCadang = sukuCadang;
        this.jumlah = jumlah;
    }

    public double hitungSubtotal() {
        return sukuCadang.getHarga() * jumlah;
    }

    public SukuCadang getSukuCadang() { return sukuCadang; }

    public int getJumlah() { return jumlah; }
}
