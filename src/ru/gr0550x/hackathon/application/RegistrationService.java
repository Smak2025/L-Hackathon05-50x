package ru.gr0550x.hackathon.application;

import ru.gr0550x.hackathon.domain.Participant;
import ru.gr0550x.hackathon.domain.ParticipantRuleException;
import ru.gr0550x.hackathon.input.DateNormalizer;
import ru.gr0550x.hackathon.input.FieldError;
import ru.gr0550x.hackathon.input.FormData;
import ru.gr0550x.hackathon.input.FormValidator;
import ru.gr0550x.hackathon.input.Rules;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Оркестрация: форма записи -> существование даты -> уникальность -> инварианты домена.
 * Собственных правил у сервиса ровно одно: уникальность e-mail (нужен репозиторий).
 * Остальное — вызов чужих проверок и перевод исключений в сообщения полей.
 */
public class RegistrationService {

    private final FormValidator validator;
    private final ParticipantRepository repository;

    public RegistrationService(FormValidator validator, ParticipantRepository repository) {
        this.validator = validator;
        this.repository = repository;
    }

    /** Пустой список = регистрация прошла. */
    public List<FieldError> register(FormData form) {
        List<FieldError> errors = validator.validate(form);
        if (!errors.isEmpty()) {
            return errors;
        }

        LocalDate birth;
        try {
            birth = DateNormalizer.parse(form.birthDate());
        } catch (DateTimeParseException | IllegalArgumentException e) {
            return List.of(new FieldError("birthDate", "Такой даты не существует"));
        }

        if (repository.existsByEmail(form.email())) {
            return List.of(new FieldError("email", "Этот e-mail уже зарегистрирован"));
        }

        try {
            Participant participant = Participant.register(
                    form.fullName(),
                    form.email(),
                    Rules.canonicalPhone(form.phone()),
                    birth,
                    Integer.parseInt(form.teamSize()),   // безопасно: форму проверил валидатор
                    form.promoCode(),
                    LocalDate.now());
            repository.save(participant);
            return List.of();
        } catch (ParticipantRuleException e) {
            return List.of(new FieldError(e.property(), e.getMessage()));
        }
    }
}
