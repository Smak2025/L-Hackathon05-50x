package ru.gr0550x.hackathon.input;

import java.util.function.Predicate;
import java.util.regex.Pattern;

public final class Rules {

    private Rules() {}

    private static final String WORD = "[A-ZА-ЯЁ][a-zа-яё]+(?:-[A-ZА-ЯЁ][a-zа-яё]+)?";
    public static final Pattern FULL_NAME =
            Pattern.compile(WORD + " " + WORD + "(?: " + WORD + ")?");

    public static final Pattern EMAIL = Pattern.compile("""
            [A-Za-z0-9._%+-]+    # локальная часть
            @
            [A-Za-z0-9.-]+       # домен
            \\.[A-Za-z]{2,}      # доменная зона
            """, Pattern.COMMENTS);

    public static final Pattern PHONE_DIGITS = Pattern.compile("[78]\\d{10}");
    public static final Pattern TEAM_SIZE = Pattern.compile("\\d{1,2}");
    public static final Pattern PROMO = Pattern.compile("STUD-\\d{4}");

    public static Rule required(String message) {
        return new Rule(message, value -> !value.isBlank());
    }

    public static Rule maxLength(int max, String message) {
        return new Rule(message, value -> value.length() <= max);
    }

    public static Rule matches(Pattern pattern, String message) {
        return new Rule(message, pattern.asMatchPredicate());
    }

    public static Rule optional(Pattern pattern, String message) {
        Predicate<String> matches = pattern.asMatchPredicate();
        return new Rule(message, value -> value.isBlank() || matches.test(value));
    }

    public static String normalizePhone(String raw) {
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() == 11 && digits.startsWith("8")) {
            return "7" + digits.substring(1);
        }
        return digits;
    }

    public static String canonicalPhone(String raw) {
        String digits = normalizePhone(raw);
        return digits.isEmpty() ? "" : "+" + digits;
    }
}
