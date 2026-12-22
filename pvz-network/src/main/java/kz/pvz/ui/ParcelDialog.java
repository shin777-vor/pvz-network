package kz.pvz.ui;

import kz.pvz.exception.ValidationException;
import kz.pvz.factory.ParcelFactory;
import kz.pvz.model.Client;
import kz.pvz.model.Parcel;
import kz.pvz.model.ParcelStatus;
import kz.pvz.model.ParcelType;
import kz.pvz.model.PickupPoint;
import kz.pvz.service.InputValidator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

public class ParcelDialog extends JDialog {
    private final JTextField trackingField = new JTextField(20);
    private final JTextField pickupCodeField = new JTextField(20);
    private final JComboBox<ParcelType> typeCombo = new JComboBox<>(ParcelType.values());
    private final JComboBox<Client> clientCombo = new JComboBox<>();
    private final JComboBox<PickupPoint> pointCombo = new JComboBox<>();
    private final JTextField descriptionField = new JTextField(20);
    private final JTextField weightField = new JTextField("1.50", 20);
    private final JTextField valueField = new JTextField("20000", 20);
    private final JLabel previewLabel = new JLabel(" ");

    private final Parcel existing;
    private Parcel result;

    public ParcelDialog(Frame owner, Parcel existing, List<Client> clients, List<PickupPoint> points,
                        String defaultTracking, String defaultPickupCode) {
        super(owner, existing == null ? "Новая посылка" : "Редактирование посылки", true);
        this.existing = existing;
        setSize(545, 480);
        setLocationRelativeTo(owner);
        setResizable(false);

        for (Client client : clients) { clientCombo.addItem(client); }
        for (PickupPoint point : points) {
            if (point.isActive() || (existing != null && existing.getPickupPointId() == point.getId())) {
                pointCombo.addItem(point);
            }
        }

        if (existing != null) {
            trackingField.setText(existing.getTrackingNumber());
            pickupCodeField.setText(existing.getPickupCode());
            typeCombo.setSelectedItem(existing.getType());
            selectClient(existing.getClientId());
            selectPoint(existing.getPickupPointId());
            if (existing.getStatus() == ParcelStatus.READY) {
                pointCombo.setEnabled(false);
                pickupCodeField.setEditable(false);
                clientCombo.setEnabled(false);
            }
            descriptionField.setText(existing.getDescription());
            weightField.setText(UiTheme.formatWeight(existing.getWeightKg()));
            valueField.setText(Double.toString(existing.getDeclaredValueKzt()));
        } else {
            trackingField.setText(defaultTracking);
            pickupCodeField.setText(defaultPickupCode);
        }

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UiTheme.SURFACE);
        root.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        addRow(form, gc, 0, "Трек-номер:", trackingField);
        addRow(form, gc, 1, "Код выдачи:", pickupCodeField);
        addRow(form, gc, 2, "Тип посылки:", typeCombo);
        addRow(form, gc, 3, "Статус:", new JLabel(existing == null
                ? ParcelStatus.IN_TRANSIT.getDisplayName() : existing.getStatus().getDisplayName()));
        addRow(form, gc, 4, "Клиент:", clientCombo);
        addRow(form, gc, 5, "Пункт выдачи:", pointCombo);
        addRow(form, gc, 6, "Описание:", descriptionField);
        addRow(form, gc, 7, "Вес (кг):", weightField);
        addRow(form, gc, 8, "Ценность (тг):", valueField);
        root.add(form, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);

        JPanel previewCard = new JPanel(new BorderLayout());
        previewCard.setBackground(UiTheme.NEUTRAL_BG);
        previewCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        previewLabel.setFont(UiTheme.FONT_SMALL);
        previewLabel.setForeground(UiTheme.TEXT);
        previewCard.add(previewLabel, BorderLayout.CENTER);
        bottom.add(previewCard, BorderLayout.NORTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton cancelBtn = UiTheme.secondaryButton("Отмена");
        JButton saveBtn = UiTheme.primaryButton("Сохранить");
        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> onSave());
        actions.add(cancelBtn);
        actions.add(saveBtn);
        bottom.add(actions, BorderLayout.SOUTH);

        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        installLivePreview();
        updateFeePreview();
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

    private void selectClient(int clientId) {
        for (int i = 0; i < clientCombo.getItemCount(); i++) {
            if (clientCombo.getItemAt(i).getId() == clientId) {
                clientCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectPoint(int pointId) {
        for (int i = 0; i < pointCombo.getItemCount(); i++) {
            if (pointCombo.getItemAt(i).getId() == pointId) {
                pointCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void installLivePreview() {
        typeCombo.addActionListener(e -> updateFeePreview());
        weightField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateFeePreview(); }
            @Override public void removeUpdate(DocumentEvent e) { updateFeePreview(); }
            @Override public void changedUpdate(DocumentEvent e) { updateFeePreview(); }
        });
    }

    private void updateFeePreview() {
        ParcelType type = (ParcelType) typeCombo.getSelectedItem();
        if (type == null) { return; }
        double weight;
        try {
            weight = UiTheme.parseDecimal(weightField.getText());
            if (weight <= 0 || weight > 500) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            previewLabel.setText("Введите корректный вес для расчёта тарифа.");
            return;
        }
        int storageDays = existing == null ? 0 : existing.getStorageDays();
        Parcel sample = ParcelFactory.createNew(type, "TMP", "000-000", "TMP",
                weight, 0, ParcelStatus.IN_TRANSIT, 1, 1, null, storageDays);

        previewLabel.setText(String.format(
                "<html>Доставка %s  •  хранение %s (бесплатно %d дн.)  •  <b>Итого %s</b></html>",
                UiTheme.formatKzt(sample.calculateDeliveryFee()),
                UiTheme.formatKzt(sample.calculateStorageFee()),
                sample.getFreeStorageDays(),
                UiTheme.formatKzt(sample.calculateTotalFee())
        ));
    }

    private void onSave() {
        Client client = (Client) clientCombo.getSelectedItem();
        PickupPoint point = (PickupPoint) pointCombo.getSelectedItem();
        ParcelType type = (ParcelType) typeCombo.getSelectedItem();
        ParcelStatus status = existing == null ? ParcelStatus.IN_TRANSIT : existing.getStatus();

        if (client == null || point == null || type == null || status == null) {
            UiTheme.showError(this, "Проверка ввода", "Сначала добавьте клиента и пункт выдачи.");
            return;
        }

        double weight;
        double declaredValue;
        try {
            weight = UiTheme.parseDecimal(weightField.getText());
        } catch (NumberFormatException ex) {
            UiTheme.showError(this, "Проверка ввода", "Укажите корректный вес в кг (например, 1.5).");
            return;
        }

        try {
            declaredValue = valueField.getText().isBlank() ? 0.0 : UiTheme.parseDecimal(valueField.getText());
        } catch (NumberFormatException ex) {
            UiTheme.showError(this, "Проверка ввода", "Укажите корректную объявленную ценность в тг.");
            return;
        }

        Parcel candidate = ParcelFactory.create(type, existing == null ? 0 : existing.getId(),
                trackingField.getText().trim().toUpperCase(), pickupCodeField.getText().trim(),
                descriptionField.getText().trim(), weight, declaredValue, status, client.getId(), point.getId(),
                existing == null ? null : existing.getArrivedAt(),
                existing == null ? 0 : existing.getStorageDays(),
                existing == null ? java.time.LocalDateTime.now() : existing.getCreatedAt());
        try {
            InputValidator.validateParcel(candidate);
            result = candidate;
            dispose();
        } catch (ValidationException ex) {
            UiTheme.showError(this, "Проверка ввода", ex.getMessage());
        }
    }

    public Parcel getResult() { return result; }
}
