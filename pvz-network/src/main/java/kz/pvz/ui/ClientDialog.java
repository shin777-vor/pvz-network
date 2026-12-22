package kz.pvz.ui;

import kz.pvz.exception.ValidationException;
import kz.pvz.model.Client;
import kz.pvz.service.InputValidator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;

public class ClientDialog extends JDialog {
    private final JTextField nameField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);

    private Client result;
    private final Client existing;

    public ClientDialog(Frame owner, Client existing) {
        super(owner, existing == null ? "Новый клиент" : "Редактирование клиента", true);
        this.existing = existing;
        setSize(410, 260);
        setLocationRelativeTo(owner);
        setResizable(false);

        if (existing != null) {
            nameField.setText(existing.getFullName());
            phoneField.setText(existing.getPhone());
            emailField.setText(existing.getEmail() != null ? existing.getEmail() : "");
        } else {
            phoneField.putClientProperty("JTextField.placeholderText", "+7 701 000-00-00");
            emailField.putClientProperty("JTextField.placeholderText", "name@mail.kz (необязательно)");
        }

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UiTheme.SURFACE);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 4, 6, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        addRow(form, gc, 0, "ФИО:", nameField);
        addRow(form, gc, 1, "Телефон:", phoneField);
        addRow(form, gc, 2, "Email:", emailField);
        root.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton cancelBtn = UiTheme.secondaryButton("Отмена");
        JButton saveBtn = UiTheme.primaryButton("Сохранить");
        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> onSave());
        actions.add(cancelBtn);
        actions.add(saveBtn);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void addRow(JPanel form, GridBagConstraints gc, int row, String label, JTextField field) {
        gc.gridx = 0;
        gc.gridy = row;
        gc.weightx = 0;
        JLabel l = new JLabel(label);
        l.setForeground(UiTheme.MUTED);
        form.add(l, gc);
        gc.gridx = 1;
        gc.weightx = 1;
        form.add(field, gc);
    }

    private void onSave() {
        int id = existing != null ? existing.getId() : 0;
        LocalDateTime created = existing != null ? existing.getCreatedAt() : LocalDateTime.now();
        String emailRaw = emailField.getText().trim();
        Client candidate = new Client(
                id,
                nameField.getText().trim(),
                phoneField.getText().trim(),
                emailRaw.isEmpty() ? null : emailRaw,
                created
        );
        try {
            InputValidator.validateClient(candidate);
            this.result = candidate;
            dispose();
        } catch (ValidationException ex) {
            UiTheme.showError(this, "Проверка ввода", ex.getMessage());
        }
    }

    public Client getResult() { return result; }
}
