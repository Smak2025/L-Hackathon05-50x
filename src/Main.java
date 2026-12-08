package ru.gr0550x.hackathon.app;

import ru.gr0550x.hackathon.application.ParticipantRepository;
import ru.gr0550x.hackathon.application.RegistrationService;
import ru.gr0550x.hackathon.input.FormValidator;
import ru.gr0550x.hackathon.presenter.RegistrationPresenter;
import ru.gr0550x.hackathon.repository.InMemoryParticipantRepository;
import ru.gr0550x.hackathon.view.RegistrationFrame;



void main(String[] args) {
    start(args);
}

private void start(String[] args) {
    ParticipantRepository repository = new InMemoryParticipantRepository();

    RegistrationService service = new RegistrationService(new FormValidator(), repository);
    RegistrationFrame frame = new RegistrationFrame();
    RegistrationPresenter presenter = new RegistrationPresenter(frame, service, repository);
    frame.setOnSubmit(presenter::register);

    presenter.start();
    frame.setVisible(true);
}
