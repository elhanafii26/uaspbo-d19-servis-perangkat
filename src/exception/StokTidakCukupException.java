package exception;

/** Dilempar saat stok suku cadang tidak mencukupi permintaan. */
public class StokTidakCukupException extends Exception {
    public StokTidakCukupException(String pesan) {
        super(pesan);
    }
}
