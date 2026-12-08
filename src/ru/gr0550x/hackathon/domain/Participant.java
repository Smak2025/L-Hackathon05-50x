package ru.gr0550x.hakaton.domain;

import java.time.LocalDate;

/** Проверенный участник. Ни о Swing, ни о файлах, ни о Jackson ничего не знает. */
public record Participant(String fullName,
                          String email,
                          String phone,
                          LocalDate birthDate,
                          int teamSize,
                          String promoCode) {}
