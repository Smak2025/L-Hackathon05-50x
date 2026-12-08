package ru.gr0550x.hackathon.domain;

/**
 * Нарушение правила домена. property — имя свойства участника (fullName, email,
 * birthDate, teamSize), а не идентификатор виджета. Совпадение с именами полей
 * формы — соглашение об именах, а не знание о Swing.
 */
public class ParticipantRuleException extends IllegalArgumentException {

    private final String property;

    public ParticipantRuleException(String property, String message) {
        super(message);
        this.property = property;
    }

    public String property() {
        return property;
    }
}
