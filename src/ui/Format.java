package ui;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Pemformat tampilan (rupiah). */
public final class Format {
    private static final DecimalFormat RUPIAH =
            new DecimalFormat("#,##0", new DecimalFormatSymbols(Locale.forLanguageTag("id-ID")));

    private Format() { }

    public static String rupiah(double nilai) {
        return "Rp " + RUPIAH.format(nilai);
    }
}
