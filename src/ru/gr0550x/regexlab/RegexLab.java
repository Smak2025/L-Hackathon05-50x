package ru.gr0550x.regexlab;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.FormatStyle;
import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class RegexLab {

    public static void main(String[] args) {
        lookaround();
        fourOperations();
        dates();
    }

    // ---------- Блоки 2-3: lookaround ----------
    private static void lookaround() {
        System.out.println("=== lookaround ===");

        System.out.println("1234567".replaceAll("(?<=\\d)(?=(\\d{3})+$)", " "));  // 1 234 567
        System.out.println("1000".replaceAll("(?<=\\d)(?=(\\d{3})+$)", " "));     // 1 000
        System.out.println("100".replaceAll("(?<=\\d)(?=(\\d{3})+$)", " "));      // 100

        Pattern password = Pattern.compile("(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])[A-Za-z\\d]{8,}");
        for (String s : new String[]{"Qwerty12", "qwerty12", "QWERTY12", "Qw1", "Qwerty12!"}) {
            System.out.println("пароль " + s + ": " + password.matcher(s).matches());
        }
        // true, false, false, false, false

        Matcher domains = Pattern.compile("(?<=@)[A-Za-z0-9.-]+")
                .matcher("Пишите: ivanov@example.com или petrov@mail.ru");
        while (domains.find()) {
            System.out.println("домен: " + domains.group());
        }
        // example.com, mail.ru

        Matcher rub = Pattern.compile("(?<!\\d)руб").matcher("5руб 100 руб просто руб");
        while (rub.find()) {
            System.out.println("руб без цифры перед ним, позиция " + rub.start());
        }
        // позиции 10 и 21

        try {
            Pattern.compile("(?<=a+)b");
        } catch (PatternSyntaxException e) {
            System.out.println("ожидаемая ошибка: " + e.getDescription());
        }
        Pattern.compile("(?<=a{1,5})b");   // ограниченный lookbehind допустим
        System.out.println("ограниченный lookbehind скомпилировался");
    }

    // ---------- Блок 4: четыре операции ----------
    private static void fourOperations() {
        System.out.println("=== четыре операции ===");

        Pattern p = Pattern.compile("\\d{3}");
        System.out.println("matches 123:      " + p.matcher("123").matches());        // true
        System.out.println("matches 12345:    " + p.matcher("12345").matches());      // false
        System.out.println("find abc123def:   " + p.matcher("abc123def").find());     // true
        System.out.println("lookingAt 123abc: " + p.matcher("123abc").lookingAt());   // true

        Matcher m = Pattern.compile("\\d+").matcher("дом 15, кв. 7");
        while (m.find()) {
            System.out.println("find: " + m.group() + " @ " + m.start());
        }

        System.out.println(Arrays.toString("a1b22c333d".split("\\d+")));            // [a, b, c, d]
        System.out.println(Arrays.toString("Иванов, Петров,  Сидоров".split(",\\s*")));
        System.out.println(Arrays.toString("a,b,,".split(",")));                    // [a, b]
        System.out.println(Arrays.toString("a,b,,".split(",", -1)));                // [a, b, , ]

        System.out.println("a1b2".replaceAll("\\d", "N"));    // aNbN
        System.out.println("a1b2".replaceFirst("\\d", "N"));  // aNb2

        System.out.println(Arrays.toString("a.b.c".split("\\.")));                  // [a, b, c]
        System.out.println(Arrays.toString("a.b.c".split(Pattern.quote("."))));     // [a, b, c]
        System.out.println("a.b".replace(".", "-"));        // a-b   (литерал)
        System.out.println("a.b".replaceAll(".", "-"));     // ---   (любой символ)
    }

    // ---------- Блок 5: нормализация даты ----------
    private static final Pattern RU_DATE = Pattern.compile(
            "(?<d>0[1-9]|[12]\\d|3[01])\\.(?<m>0[1-9]|1[0-2])\\.(?<y>\\d{4}|\\d{2})");
    private static final Pattern US_DATE = Pattern.compile(
            "(?<m>0[1-9]|1[0-2])/(?<d>0[1-9]|[12]\\d|3[01])/(?<y>\\d{4}|\\d{2})");

    private static void dates() {
        System.out.println("=== даты ===");
        String[] inputs = {"15.03.2007", "03/15/2007", "15.03.07", "31.02.2007",
                "03/05/2007", "15/03/2007", "2007-03-15"};
        for (String input : inputs) {
            try {
                String iso = toIso(input);
                System.out.print(input + " -> " + iso);
                LocalDate date = LocalDate.parse(iso);
                System.out.println(" -> существует, обратно: " + toRegional(date));
            } catch (IllegalArgumentException e) {
                System.out.println(input + " -> " + e.getMessage());
            } catch (DateTimeParseException e) {
                System.out.println(" -> такой даты не существует");
            }
        }

        LocalDate date = LocalDate.parse("2007-03-15");
        System.out.println(date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));   // 15.03.2007
        System.out.println(date.format(DateTimeFormatter
                .ofLocalizedDate(FormatStyle.SHORT).withLocale(Locale.of("ru", "RU"))));
        System.out.println(date.format(DateTimeFormatter
                .ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.of("ru", "RU"))));
    }

    public static String toIso(String raw) {
        String s = raw.strip();
        Matcher ru = RU_DATE.matcher(s);
        if (ru.matches()) return iso(ru);
        Matcher us = US_DATE.matcher(s);
        if (us.matches()) return iso(us);
        throw new IllegalArgumentException("неподдерживаемый формат (точки = ДД.ММ.ГГГГ, слэши = ММ/ДД/ГГГГ)");
    }

    private static String iso(Matcher m) {
        return "%04d-%02d-%02d".formatted(
                fullYear(m.group("y")),
                Integer.parseInt(m.group("m")),
                Integer.parseInt(m.group("d")));
    }

    private static int fullYear(String y) {
        int value = Integer.parseInt(y);
        return y.length() == 4 ? value : (value <= 30 ? 2000 + value : 1900 + value);
    }

    public static String toRegional(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }
}
