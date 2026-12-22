package kz.pvz.ui;

import kz.pvz.exception.ValidationException;
import kz.pvz.model.PickupPoint;
import kz.pvz.service.InputValidator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class PickupPointDialog extends JDialog {
    private final JTextField codeField = new JTextField(18);
    private final JTextField nameField = new JTextField(18);
    private final JTextField cityField = new JTextField(18);
    private final JTextField addressField = new JTextField(18);
    private final JTextField phoneField = new JTextField(18);
    private final JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(150, 1, 5000, 10));
    private final JCheckBox activeCheck = new JCheckBox("Пункт выдачи активен", true);

    private PickupPoint result;
    private final PickupPoint existing;

    public PickupPointDialog(Frame owner, PickupPoint existing) {
        super(owner, existing == null ? "Новый пункт выдачи" : "Редактирование ПВЗ", true);
        this.existing = existing;
        setSize(430, 390);
        setLocationRelativeTo(owner);
        setResizable(false);

        if (existing != null) {
            codeField.setText(existing.getCode());
            nameField.setText(existing.getName());
            cityField.setText(existing.getCity());
            addressField.setText(existing.getAddress());
            phoneField.setText(existing.getPhone());
            capacitySpinner.setValue(existing.getCapacity());
            activeCheck.setSelected(existing.isActive());
        } else {
            codeField.putClientProperty("JTextField.placeholderText", "ALM-03");
            phoneField.putClientProperty("JTextField.placeholderText", "+7 727 000-00-00");
        }

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UiTheme.SURFACE);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 4, 5, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        addRow(form, gc, 0, "Код ПВЗ:", codeField);
        addRow(form, gc, 1, "Название:", nameField);
        addRow(form, gc, 2, "Город:", cityField);
        addRow(form, gc, 3, "Адрес:", addressField);
        addRow(form, gc, 4, "Телефон:", phoneField);
        addRow(form, gc, 5, "Вместимость:", capacitySpinner);

        gc.gridx = 1;
        gc.gridy = 6;
        activeCheck.setOpaque(false);
        form.add(activeCheck, gc);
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

    private void addRow(JPanel form, GridBagConstraints gc, int row, String label, Component comp) {
        gc.gridx = 0;
        gc.gridy = row;
        gc.weightx = 0;
        JLabel l = new JLabel(label);
        l.setForeground(UiTheme.MUTED);
        form.add(l, gc);
        gc.gridx = 1;
        gc.weightx = 1;
        form.add(comp, gc);
    }

    private void onSave() {
        try {
            capacitySpinner.commitEdit();
        } catch (java.text.ParseException e) {
            UiTheme.showError(this, "Проверка ввода", "Вместимость должна быть от 1 до 5000.");
            return;
        }
        int id = existing != null ? existing.getId() : 0;
        PickupPoint candidate = new PickupPoint(
                id,
                codeField.getText().trim().toUpperCase(),
                nameField.getText().trim(),
                cityField.getText().trim(),
                addressField.getText().trim(),
                phoneField.getText().trim(),
                (Integer) capacitySpinner.getValue(),
                activeCheck.isSelected()
        );
        try {
            InputValidator.validatePickupPoint(candidate);
            this.result = candidate;
            dispose();
        } catch (ValidationException ex) {
            UiTheme.showError(this, "Проверка ввода", ex.getMessage());
        }
    }

    public PickupPoint getResult() { return result; }
}
