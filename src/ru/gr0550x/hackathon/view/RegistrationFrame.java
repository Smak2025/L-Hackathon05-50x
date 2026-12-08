package ru.gr0550x.hackathon.view;

import ru.gr0550x.hackathon.input.FieldError;
import ru.gr0550x.hackathon.input.FormData;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Зона ответственности представления: КОГДА проверять (по кнопке),
 * ГДЕ показывать (метка под полем) и очистка ошибки при вводе.
 * Никаких правил и расчётов здесь нет.
 */
public class RegistrationFrame extends JFrame implements RegistrationView {

    private final JTextField fullNameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);
    private final JTextField birthDateField = new JTextField(20);
    private final JTextField teamSizeField = new JTextField(20);
    private final JTextField promoCodeField = new JTextField(20);

    private final Map<String, JLabel> errorLabels = new LinkedHashMap<>();
    private final JLabel statusLabel = new JLabel(" ");
    private final JList<String> participantsList = new JList<>();
    private final JButton registerButton = new JButton("Зарегистрировать");

    private Runnable onSubmit = () -> {};

    public RegistrationFrame() {
        super("Регистрация на студенческий хакатон");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(field("Фамилия Имя [Отчество]", "fullName", fullNameField));
        form.add(field("E-mail", "email", emailField));
        form.add(field("Телефон", "phone", phoneField));
        form.add(field("Дата рождения (15.03.2007, 03/15/2007, 15.03.07)", "birthDate", birthDateField));
        form.add(field("Размер команды (1-5)", "teamSize", teamSizeField));
        form.add(field("Промокод (необязательно)", "promoCode", promoCodeField));

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        center.add(form, BorderLayout.CENTER);
        center.add(registerButton, BorderLayout.SOUTH);

        JScrollPane listScroll = new JScrollPane(participantsList);
        listScroll.setBorder(BorderFactory.createTitledBorder("Зарегистрированы"));
        listScroll.setPreferredSize(new Dimension(280, 0));

        add(center, BorderLayout.CENTER);
        add(listScroll, BorderLayout.EAST);
        add(statusLabel, BorderLayout.SOUTH);

        registerButton.addActionListener(e -> onSubmit.run());

        pack();
        setLocationRelativeTo(null);
    }

    public void setOnSubmit(Runnable onSubmit) {
        this.onSubmit = onSubmit;
    }

    private JPanel field(String title, String key, JTextField input) {
        JLabel error = new JLabel(" ");
        error.setForeground(Color.RED);
        error.setFont(error.getFont().deriveFont(Font.PLAIN, 11f));
        errorLabels.put(key, error);
        clearErrorOnType(input, error);

        JPanel panel = new JPanel(new BorderLayout(4, 2));
        panel.add(new JLabel(title), BorderLayout.NORTH);
        panel.add(input, BorderLayout.CENTER);
        panel.add(error, BorderLayout.SOUTH);
        return panel;
    }

    private void clearErrorOnType(JTextField field, JLabel error) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { error.setText(" "); }
            @Override public void removeUpdate(DocumentEvent e)  { error.setText(" "); }
            @Override public void changedUpdate(DocumentEvent e) { error.setText(" "); }
        });
    }

    @Override
    public FormData formData() {
        return new FormData(
                fullNameField.getText().strip(),
                emailField.getText().strip(),
                phoneField.getText().strip(),
                birthDateField.getText().strip(),
                teamSizeField.getText().strip(),
                promoCodeField.getText().strip());
    }

    @Override
    public void showErrors(List<FieldError> errors) {
        errorLabels.values().forEach(label -> label.setText(" "));
        errors.forEach(error -> errorLabels.get(error.field()).setText(error.message()));
        statusLabel.setForeground(Color.RED);
        statusLabel.setText("Ошибок: " + errors.size());
    }

    @Override
    public void showSuccess(String message) {
        errorLabels.values().forEach(label -> label.setText(" "));
        statusLabel.setForeground(new Color(0, 128, 0));
        statusLabel.setText(message);
    }

    @Override
    public void showParticipants(List<String> lines) {
        participantsList.setListData(lines.toArray(String[]::new));
    }

    @Override
    public void clearForm() {
        fullNameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        birthDateField.setText("");
        teamSizeField.setText("");
        promoCodeField.setText("");
    }
}
