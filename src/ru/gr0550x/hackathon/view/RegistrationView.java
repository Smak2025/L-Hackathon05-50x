package ru.gr0550x.hackathon.view;

import ru.gr0550x.hackathon.input.FieldError;
import ru.gr0550x.hackathon.input.FormData;

import java.util.List;

public interface RegistrationView {

    FormData formData();

    void showErrors(List<FieldError> errors);

    void showSuccess(String message);

    void showParticipants(List<String> lines);

    void clearForm();
}
