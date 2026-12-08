package ru.gr0550x.hackathon.repository;

import ru.gr0550x.hackathon.application.ParticipantRepository;
import ru.gr0550x.hackathon.domain.Participant;

import java.util.ArrayList;
import java.util.List;

public class InMemoryParticipantRepository implements ParticipantRepository {

    private final List<Participant> items = new ArrayList<>();

    @Override
    public List<Participant> findAll() {
        return List.copyOf(items);
    }

    @Override
    public boolean existsByEmail(String email) {
        return items.stream()
                .filter(p -> p.email().equalsIgnoreCase(email))
                .count() > 0;
    }

    @Override
    public void save(Participant participant) {
        items.add(participant);
    }
}
