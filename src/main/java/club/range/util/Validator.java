package club.range.util;

import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Серверная проверка данных форм. Ошибки накапливаются по именам полей,
 * чтобы показать их рядом с соответствующими полями формы.
 */
public class Validator {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9\\s()-]{10,20}$");
    private static final Pattern NICK = Pattern.compile("^[A-Za-zА-Яа-яЁё0-9_.-]{3,20}$");

    private final Map<String, String> errors = new LinkedHashMap<>();

    public Validator required(String field, String value, String message) {
        if (value == null || value.isBlank()) errors.putIfAbsent(field, message);
        return this;
    }

    public Validator maxLength(String field, String value, int max) {
        if (value != null && value.length() > max) errors.putIfAbsent(field, "Не более " + max + " символов");
        return this;
    }

    public Validator email(String field, String value) {
        if (value != null && !value.isBlank() && !EMAIL.matcher(value.trim()).matches())
            errors.putIfAbsent(field, "Некорректный e-mail");
        return this;
    }

    public Validator phone(String field, String value) {
        if (value != null && !value.isBlank() && !PHONE.matcher(value.trim()).matches())
            errors.putIfAbsent(field, "Телефон в формате +7 900 000-00-00");
        return this;
    }

    public Validator nickname(String field, String value) {
        if (value != null && !value.isBlank() && !NICK.matcher(value.trim()).matches())
            errors.putIfAbsent(field, "3–20 символов: буквы, цифры, _ . -");
        return this;
    }

    public Validator password(String field, String value) {
        if (value == null || value.length() < 6) {
            errors.putIfAbsent(field, "Минимум 6 символов");
        } else if (!value.matches(".*\\d.*") || !value.matches(".*[A-Za-zА-Яа-я].*")) {
            errors.putIfAbsent(field, "Пароль должен содержать буквы и цифры");
        }
        return this;
    }

    public Validator check(boolean condition, String field, String message) {
        if (!condition) errors.putIfAbsent(field, message);
        return this;
    }

    public void error(String field, String message) {
        errors.putIfAbsent(field, message);
    }

    public boolean ok() { return errors.isEmpty(); }
    public Map<String, String> getErrors() { return errors; }

    // ---------------- проверка банковской карты (демо-оплата) ----------------

    /** Алгоритм Луна — контрольная сумма номера карты. */
    public static boolean luhn(String digits) {
        int sum = 0;
        boolean dbl = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (dbl) { d *= 2; if (d > 9) d -= 9; }
            sum += d;
            dbl = !dbl;
        }
        return sum % 10 == 0;
    }

    /** Срок действия карты в формате ММ/ГГ, не истёкший. */
    public static boolean validExpiry(String mmYY) {
        if (mmYY == null || !mmYY.matches("^(0[1-9]|1[0-2])/\\d{2}$")) return false;
        int month = Integer.parseInt(mmYY.substring(0, 2));
        int year = 2000 + Integer.parseInt(mmYY.substring(3));
        return !YearMonth.of(year, month).isBefore(YearMonth.now());
    }
}
