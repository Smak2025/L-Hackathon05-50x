package ru.gr0550x.hackathon.application;

import java.util.function.Predicate;

/** Правило проверки: предикат + сообщение. Strategy в минимальном виде. */
public record Rule(String message, Predicate<String> condition) {

    public boolean accepts(String value) {
        return condition.test(value);
    }
}
