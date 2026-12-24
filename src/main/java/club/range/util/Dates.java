package club.range.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Форматирование дат для отображения на русском языке. */
public final class Dates {

    public static final DateTimeFormatter DB = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Locale RU = Locale.forLanguageTag("ru");
    private static final String[] MONTHS_SHORT =
            {"янв", "фев", "мар", "апр", "мая", "июн", "июл", "авг", "сен", "окт", "ноя", "дек"};
    private static final String[] MONTHS =
            {"января", "февраля", "марта", "апреля", "мая", "июня",
             "июля", "августа", "сентября", "октября", "ноября", "декабря"};

    private Dates() { }

    public static LocalDateTime parse(String s) {
        if (s == null || s.isBlank()) return null;
        String v = s.trim().replace('T', ' ');
        if (v.length() == 16) v += ":00";
        return LocalDateTime.parse(v.substring(0, 19), DB);
    }

    public static String toDb(LocalDateTime t) {
        return t.format(DB);
    }

    public static String now() {
        return toDb(LocalDateTime.now());
    }

    /** Момент уже наступил. */
    public static boolean isPast(String s) {
        LocalDateTime t = parse(s);
        return t != null && !t.isAfter(LocalDateTime.now());
    }

    /** 12 декабря 2026, 19:00 */
    public static String full(String s) {
        LocalDateTime t = parse(s);
        if (t == null) return "";
        return t.getDayOfMonth() + " " + MONTHS[t.getMonthValue() - 1] + " " + t.getYear()
                + ", " + t.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    /** 12.12.2026 */
    public static String date(String s) {
        LocalDateTime t = parse(s);
        return t == null ? "" : t.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

    /** 12.12.2026 19:00 */
    public static String dateTime(String s) {
        LocalDateTime t = parse(s);
        return t == null ? "" : t.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }

    public static String day(String s) {
        LocalDateTime t = parse(s);
        return t == null ? "" : String.valueOf(t.getDayOfMonth());
    }

    public static String monthShort(String s) {
        LocalDateTime t = parse(s);
        return t == null ? "" : MONTHS_SHORT[t.getMonthValue() - 1];
    }

    public static String time(String s) {
        LocalDateTime t = parse(s);
        return t == null ? "" : t.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    public static String weekday(String s) {
        LocalDateTime t = parse(s);
        return t == null ? "" : t.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT, RU);
    }

    /** Значение для поля input type=datetime-local */
    public static String inputValue(String s) {
        LocalDateTime t = parse(s);
        return t == null ? "" : t.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
    }
}
