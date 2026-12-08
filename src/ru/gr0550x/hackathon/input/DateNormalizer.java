package ru.gr0550x.hackathon.input;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Три формата ввода -> ISO -> LocalDate и обратно в привычный вид. */
public final class DateNormalizer {

    public static final int CENTURY_DELIMITER = 50;

    private DateNormalizer() {}

    private static final Pattern RU_DATE = Pattern.compile(
            "(?<d>0[1-9]|[12]\\d|3[01])\\.(?<m>0[1-9]|1[0-2])\\.(?<y>\\d{4}|\\d{2})");
    private static final Pattern US_DATE = Pattern.compile(
            "(?<m>0[1-9]|1[0-2])/(?<d>0[1-9]|[12]\\d|3[01])/(?<y>\\d{4}|\\d{2})");

    private static final DateTimeFormatter REGIONAL = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    /** Соглашение: точки — ДД.ММ.ГГГГ, слэши — американский ММ/ДД/ГГГГ. */
    public static boolean isSupportedFormat(String raw) {
        String s = raw.strip();
        return RU_DATE.matcher(s).matches() || US_DATE.matcher(s).matches();
    }

    public static String toIso(String raw) {
        String s = raw.strip();
        Matcher ru = RU_DATE.matcher(s);
        if (ru.matches()) return iso(ru);
        Matcher us = US_DATE.matcher(s);
        if (us.matches()) return iso(us);
        throw new IllegalArgumentException("Неподдерживаемый формат даты: " + raw);
    }

    /** Бросит DateTimeParseException, если такой даты не существует (31.02). */
    public static LocalDate parse(String raw) {
        return LocalDate.parse(toIso(raw));
    }

    public static String toRegional(LocalDate date) {
        return date.format(REGIONAL);
    }

    private static String iso(Matcher m) {
        return "%04d-%02d-%02d".formatted(
                fullYear(m.group("y")),
                Integer.parseInt(m.group("m")),
                Integer.parseInt(m.group("d")));
    }

    /**
     * Порог [CENTURY_DELIMITER] — соглашение приложения, а не техническая необходимость.
     * */
    private static int fullYear(String y) {
        int value = Integer.parseInt(y);
        return y.length() == 4 ? value : (value <= CENTURY_DELIMITER ? 2000 + value : 1900 + value);
    }
}
