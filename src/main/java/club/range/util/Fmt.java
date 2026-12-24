package club.range.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Форматирование чисел: 12 500, 1 990 ₽. */
public final class Fmt {

    private static final DecimalFormat NUM;
    static {
        DecimalFormatSymbols s = new DecimalFormatSymbols(Locale.forLanguageTag("ru"));
        s.setGroupingSeparator(' ');
        NUM = new DecimalFormat("#,##0", s);
    }

    private Fmt() { }

    public static synchronized String num(long n) {
        return NUM.format(n);
    }

    public static String rub(long n) {
        return num(n) + " ₽";
    }

    /** Цена билета: 990 ₽ или «Бесплатно». */
    public static String price(long n) {
        return n == 0 ? "Бесплатно" : rub(n);
    }
}
