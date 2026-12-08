package ru.gr0550x.hackathon.input;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Проверка ФОРМЫ ЗАПИСИ. О Swing не знает ничего, о домене — тоже.
 * Диапазоны и возраст здесь НЕ проверяются: это инварианты Participant.
 */
public final class FormValidator {

    private final Map<String, List<Rule>> rules = new LinkedHashMap<>();

    public FormValidator() {
        rules.put("fullName", List.of(
                Rules.required("Укажите фамилию и имя"),
                Rules.maxLength(60, "Не более 60 символов"),
                Rules.matches(Rules.FULL_NAME, "Формат: Фамилия Имя [Отчество], с заглавной буквы")));

        rules.put("email", List.of(
                Rules.required("Укажите e-mail"),
                Rules.maxLength(64, "Не более 64 символов"),
                Rules.matches(Rules.EMAIL, "Пример: ivanov@example.com")));

        rules.put("phone", List.of(
                Rules.required("Укажите телефон"),
                new Rule("Телефон: 11 цифр, например +7 (912) 345-67-89",
                        value -> Rules.PHONE_DIGITS.asMatchPredicate().test(Rules.normalizePhone(value)))));

        rules.put("birthDate", List.of(
                Rules.required("Укажите дату рождения"),
                new Rule("Формат: 15.03.2007, 03/15/2007 или 15.03.07",
                        DateNormalizer::isSupportedFormat)));

        rules.put("teamSize", List.of(
                Rules.required("Укажите размер команды"),
                Rules.matches(Rules.TEAM_SIZE, "Только цифры, не более двух")));

        rules.put("promoCode", List.of(
                Rules.optional(Rules.PROMO, "Формат промокода: STUD-1234")));
    }

    public List<FieldError> validate(FormData form) {
        Map<String, String> values = new LinkedHashMap<>();
        values.put("fullName", form.fullName());
        values.put("email", form.email());
        values.put("phone", form.phone());
        values.put("birthDate", form.birthDate());
        values.put("teamSize", form.teamSize());
        values.put("promoCode", form.promoCode());

        List<FieldError> errors = new ArrayList<>();
        for (Map.Entry<String, List<Rule>> entry : rules.entrySet()) {
            String value = values.get(entry.getKey());
            for (Rule rule : entry.getValue()) {
                if (!rule.accepts(value)) {
                    errors.add(new FieldError(entry.getKey(), rule.message()));
                    break;
                }
            }
        }
        return errors;
    }
}
