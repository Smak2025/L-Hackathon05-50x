package ru.gr0550x.hackathon.domain;

import java.time.LocalDate;
import java.time.Period;
import java.util.Locale;

/**
 * Участник и его инварианты. Ни о Swing, ни о файлах, ни о Jackson ничего не знает.
 * Инварианты бросают исключение: их нарушение — ошибка программиста, а не пользователя.
 */
public record Participant(String fullName,
                          String email,
                          String phone,
                          LocalDate birthDate,
                          int teamSize,
                          String promoCode) {

    public static final int MIN_TEAM = 1;
    public static final int MAX_TEAM = 5;
    public static final int MIN_AGE = 16;

    public Participant {
        fullName = requireText(fullName, "fullName", "Укажите фамилию и имя");
        email = requireText(email, "email", "Укажите e-mail").toLowerCase(Locale.ROOT);
        phone = requireText(phone, "phone", "Укажите телефон");
        if (birthDate == null) {
            throw new ParticipantRuleException("birthDate", "Укажите дату рождения");
        }
        if (teamSize < MIN_TEAM || teamSize > MAX_TEAM) {
            throw new ParticipantRuleException("teamSize",
                    "Команда: от " + MIN_TEAM + " до " + MAX_TEAM + " человек");
        }
        promoCode = promoCode == null ? "" : promoCode.strip();
    }

    /**
     * Регистрация нового участника: политика возраста требует «сегодня».
     * Дата передаётся параметром, чтобы домен не зависел от системных часов
     * и чтобы правило можно было проверить на любую дату (тема 11).
     */
    public static Participant register(String fullName, String email, String phone,
                                       LocalDate birthDate, int teamSize, String promoCode,
                                       LocalDate today) {
        if (birthDate != null && birthDate.isAfter(today)) {
            throw new ParticipantRuleException("birthDate", "Дата рождения в будущем");
        }
        if (birthDate != null && Period.between(birthDate, today).getYears() < MIN_AGE) {
            throw new ParticipantRuleException("birthDate",
                    "Участник должен быть не моложе " + MIN_AGE + " лет");
        }
        return new Participant(fullName, email, phone, birthDate, teamSize, promoCode);
    }

    private static String requireText(String value, String property, String message) {
        if (value == null || value.isBlank()) {
            throw new ParticipantRuleException(property, message);
        }
        return value.strip();
    }
}
