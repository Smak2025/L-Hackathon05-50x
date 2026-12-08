package ru.gr0550x.hackathon.application;

/** Сырые строки формы: ещё не проверены и не приведены к типам. */
public record FormData(String fullName, String email, String phone,
                       String birthDate, String teamSize, String promoCode) {}
