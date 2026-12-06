package exception;

/** Dilempar saat klaim garansi diajukan setelah masa garansi berakhir. */
public class GaransiKedaluwarsaException extends Exception {
    public GaransiKedaluwarsaException(String pesan) {
        super(pesan);
    }
}
