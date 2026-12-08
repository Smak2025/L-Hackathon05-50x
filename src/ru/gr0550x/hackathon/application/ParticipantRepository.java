package ru.gr0550x.hackathon.application;

import ru.gr0550x.hackathon.domain.Participant;

import java.util.List;

/** Контракт хранилища. Реализации живут в пакете repository. */
public interface ParticipantRepository {

    List<Participant> findAll();

    boolean existsByEmail(String email);

    void save(Participant participant);
}
