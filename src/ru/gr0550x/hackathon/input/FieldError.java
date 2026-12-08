package ru.gr0550x.hackathon.application;

/** Ошибка конкретного поля: ключ поля + текст для пользователя. */
public record FieldError(String field, String message) {}
