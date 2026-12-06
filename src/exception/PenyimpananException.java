package exception;

/** Dilempar ketika operasi penyimpanan (database) gagal. Membungkus SQLException. */
public class PenyimpananException extends RuntimeException {
    public PenyimpananException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
