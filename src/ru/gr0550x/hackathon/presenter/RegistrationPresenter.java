package ru.gr0550x.hackathon.presenter;

import ru.gr0550x.hackathon.application.ParticipantRepository;
import ru.gr0550x.hackathon.application.RegistrationService;
import ru.gr0550x.hackathon.input.DateNormalizer;
import ru.gr0550x.hackathon.input.FieldError;
import ru.gr0550x.hackathon.view.RegistrationView;

import java.util.List;

public class RegistrationPresenter {

    private final RegistrationView view;
    private final RegistrationService service;
    private final ParticipantRepository repository;

    public RegistrationPresenter(RegistrationView view,
                                 RegistrationService service,
                                 ParticipantRepository repository) {
        this.view = view;
        this.service = service;
        this.repository = repository;
    }

    public void start() {
        refreshList();
    }

    public void register() {
        List<FieldError> errors = service.register(view.formData());
        if (errors.isEmpty()) {
            view.clearForm();
            view.showSuccess("Регистрация выполнена");
            refreshList();
        } else {
            view.showErrors(errors);
        }
    }

    private void refreshList() {
        view.showParticipants(repository.findAll().stream()
                .map(p -> p.fullName() + " — " + DateNormalizer.toRegional(p.birthDate()))
                .sorted()
                .toList());
    }
}
