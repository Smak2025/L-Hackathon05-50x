package ru.gr0550x.hackathon.input;

/** Ошибка конкретного поля: имя свойства + текст для пользователя. */
public record FieldError(String field, String message) {}
