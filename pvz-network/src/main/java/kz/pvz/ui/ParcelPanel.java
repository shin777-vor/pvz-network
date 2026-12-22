package kz.pvz.ui;

import kz.pvz.model.Client;
import kz.pvz.model.Parcel;
import kz.pvz.model.ParcelStatus;
import kz.pvz.model.ParcelType;
import kz.pvz.model.PickupPoint;
import kz.pvz.service.ParcelService;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class ParcelPanel extends JPanel {
    private final MainFrame mainFrame;
    private final ParcelService parcelService;

    private final JTextField searchField = new JTextField(22);
    private final JComboBox<Object> statusFilter = new JComboBox<>();
    private final JComboBox<Object> typeFilter = new JComboBox<>();
    private final JComboBox<Object> pointFilter = new JComboBox<>();

    private final ParcelTableModel tableModel = new ParcelTableModel();
    private final JTable table = new JTable(tableModel);

    private List<Parcel> allParcels = List.of();
    private List<PickupPoint> allPoints = List.of();
    private List<Client> allClients = List.of();
    private boolean updatingFilters = false;

    public ParcelPanel(MainFrame mainFrame, ParcelService parcelService) {
        this.mainFrame = mainFrame;
        this.parcelService = parcelService;

        setLayout(new BorderLayout(0, 10));
        setBackground(UiTheme.BG);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        add(buildToolbar(), BorderLayout.NORTH);
        add(buildTableCard(), BorderLayout.CENTER);
        initFilterListeners();
    }

    private JPanel buildToolbar() {
        JPanel card = UiTheme.cardPanel(10);
        JPanel rows = new JPanel(new BorderLayout(0, 8));
        rows.setOpaque(false);

        JPanel filters = new JPanel(new GridLayout(1, 4, 8, 0));
        filters.setOpaque(false);

        searchField.putClientProperty("JTextField.placeholderText", "Трек, код, клиент, товар");
        searchField.putClientProperty("JTextField.showClearButton", true);

        statusFilter.addItem("Все статусы");
        for (ParcelStatus s : ParcelStatus.values()) { statusFilter.addItem(s); }

        typeFilter.addItem("Все типы");
        for (ParcelType t : ParcelType.values()) { typeFilter.addItem(t); }

        pointFilter.addItem("Все ПВЗ");

        JButton resetBtn = UiTheme.secondaryButton("Сбросить");
        resetBtn.addActionListener(e -> {
            updatingFilters = true;
            searchField.setText("");
            statusFilter.setSelectedIndex(0);
            typeFilter.setSelectedIndex(0);
            pointFilter.setSelectedIndex(0);
            updatingFilters = false;
            applyFilters();
        });

        filters.add(searchField);
        filters.add(statusFilter);
        filters.add(typeFilter);
        filters.add(pointFilter);
        JPanel filterRow = new JPanel(new BorderLayout(8, 0));
        filterRow.setOpaque(false);
        filterRow.add(filters);
        filterRow.add(resetBtn, BorderLayout.EAST);

        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);

        JPanel leftBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftBtns.setOpaque(false);
        JButton addBtn = UiTheme.secondaryButton("Добавить");
        JButton editBtn = UiTheme.secondaryButton("Изменить");
        JButton readyBtn = UiTheme.secondaryButton("Принять в ПВЗ");
        JButton returnBtn = UiTheme.secondaryButton("Возврат");
        JButton historyBtn = UiTheme.secondaryButton("История");
        JButton deleteBtn = UiTheme.dangerButton("Удалить");

        leftBtns.add(addBtn);
        leftBtns.add(editBtn);
        leftBtns.add(readyBtn);
        leftBtns.add(returnBtn);
        leftBtns.add(historyBtn);
        leftBtns.add(deleteBtn);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightBtns.setOpaque(false);
        JButton issueBtn = UiTheme.primaryButton("Выдать по коду");
        rightBtns.add(issueBtn);

        actions.add(leftBtns, BorderLayout.WEST);
        actions.add(rightBtns, BorderLayout.EAST);

        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        readyBtn.addActionListener(e -> onMarkReady());
        issueBtn.addActionListener(e -> onIssue());
        returnBtn.addActionListener(e -> onReturn());
        table.getSelectionModel().addListSelectionListener(e -> {
            Parcel p = getSelectedParcel();
            boolean inTransit = p != null && p.getStatus() == ParcelStatus.IN_TRANSIT;
            boolean ready = p != null && p.getStatus() == ParcelStatus.READY;
            editBtn.setEnabled(inTransit || ready);
            readyBtn.setEnabled(inTransit);
            issueBtn.setEnabled(ready);
            returnBtn.setEnabled(ready);
            historyBtn.setEnabled(p != null);
            deleteBtn.setEnabled(p != null);
        });
        for (JButton button : List.of(editBtn, readyBtn, issueBtn, returnBtn, historyBtn, deleteBtn)) {
            button.setEnabled(false);
        }
        historyBtn.addActionListener(e -> onHistory());
        deleteBtn.addActionListener(e -> onDelete());

        rows.add(filterRow, BorderLayout.NORTH);
        rows.add(actions, BorderLayout.SOUTH);
        card.add(rows, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTableCard() {
        JPanel card = UiTheme.cardPanel(0);
        UiTheme.styleTable(table);

        DefaultTableCellRenderer weightRenderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value instanceof Number n ? UiTheme.formatWeight(n.doubleValue()) : "");
            }
        };
        weightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        weightRenderer.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        DefaultTableCellRenderer moneyRenderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value instanceof Number n ? UiTheme.formatKzt(n.doubleValue()) : "");
            }
        };
        moneyRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        moneyRenderer.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        table.getColumnModel().getColumn(0).setPreferredWidth(106);
        table.getColumnModel().getColumn(1).setPreferredWidth(76);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setPreferredWidth(144);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(145);
        table.getColumnModel().getColumn(5).setPreferredWidth(143);
        table.getColumnModel().getColumn(6).setPreferredWidth(70);
        table.getColumnModel().getColumn(6).setCellRenderer(weightRenderer);
        table.getColumnModel().getColumn(7).setPreferredWidth(55);
        table.getColumnModel().getColumn(7).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(8).setPreferredWidth(100);
        table.getColumnModel().getColumn(8).setCellRenderer(moneyRenderer);
        table.getColumnModel().getColumn(9).setPreferredWidth(130);
        table.getColumnModel().getColumn(9).setMinWidth(123);
        table.getColumnModel().getColumn(0).setMinWidth(92);
        table.getColumnModel().getColumn(9).setCellRenderer(new StatusCellRenderer());

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && getSelectedParcel() != null) {
                    onEdit();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void initFilterListeners() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilters(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilters(); }
        });
        statusFilter.addActionListener(e -> applyFilters());
        typeFilter.addActionListener(e -> applyFilters());
        pointFilter.addActionListener(e -> applyFilters());
    }

    public void setData(List<PickupPoint> points, List<Client> clients, List<Parcel> parcels) {
        this.allPoints = points;
        this.allClients = clients;
        this.allParcels = parcels;

        Integer previousPointId = null;
        if (pointFilter.getSelectedItem() instanceof PickupPoint prev) {
            previousPointId = prev.getId();
        }

        updatingFilters = true;
        DefaultComboBoxModel<Object> model = new DefaultComboBoxModel<>();
        model.addElement("Все ПВЗ");
        for (PickupPoint point : points) { model.addElement(point); }
        pointFilter.setModel(model);
        if (previousPointId != null) {
            for (int i = 1; i < model.getSize(); i++) {
                PickupPoint p = (PickupPoint) model.getElementAt(i);
                if (p.getId() == previousPointId) {
                    pointFilter.setSelectedIndex(i);
                    break;
                }
            }
        }
        updatingFilters = false;
        applyFilters();
    }

    private void applyFilters() {
        if (updatingFilters) { return; }
        ParcelStatus status = statusFilter.getSelectedItem() instanceof ParcelStatus s ? s : null;
        ParcelType type = typeFilter.getSelectedItem() instanceof ParcelType t ? t : null;
        Integer pointId = pointFilter.getSelectedItem() instanceof PickupPoint p ? p.getId() : null;
        Parcel previous = getSelectedParcel();
        List<Parcel> rows = parcelService.filterParcels(
                allParcels, searchField.getText(), status, type, pointId);
        tableModel.setRows(rows);
        if (previous == null) return;
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).getId() == previous.getId()) {
                int view = table.convertRowIndexToView(i);
                table.setRowSelectionInterval(view, view);
                break;
            }
        }
    }

    private Parcel getSelectedParcel() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0 || viewRow >= table.getRowCount()) { return null; }
        return tableModel.getRow(table.convertRowIndexToModel(viewRow));
    }

    private void onAdd() {
        if (allClients.isEmpty() || allPoints.stream().noneMatch(PickupPoint::isActive)) {
            UiTheme.showError(this, "Недостаточно данных",
                    "Сначала добавьте хотя бы одного клиента и один активный ПВЗ на вкладке «ПВЗ и клиенты».");
            return;
        }
        openForm(null);
    }

    private void onEdit() {
        Parcel selected = getSelectedParcel();
        if (selected == null) return;
        if (selected.getStatus() == ParcelStatus.ISSUED || selected.getStatus() == ParcelStatus.RETURNED) {
            onHistory();
            return;
        }
        openForm(selected);
    }

    private void openForm(Parcel existing) {
        ParcelDialog dialog = new ParcelDialog(mainFrame, existing, allClients, allPoints,
                parcelService.suggestTrackingNumber(allParcels), parcelService.suggestPickupCode());
        dialog.setVisible(true);
        Parcel parcel = dialog.getResult();
        if (parcel == null) return;
        mainFrame.runInBackground("Сохранение посылки...", () -> {
            parcelService.save(parcel);
            return parcelService.loadNetworkData();
        }, mainFrame::applyNetworkData);
    }

    private void onReturn() {
        Parcel selected = getSelectedParcel();
        if (selected == null || !UiTheme.confirm(this, "Возврат",
                "Вернуть отправителю " + selected.getTrackingNumber() + "?")) return;
        mainFrame.runInBackground("Оформление возврата...", () -> {
            parcelService.returnParcel(selected);
            return parcelService.loadNetworkData();
        }, mainFrame::applyNetworkData);
    }

    private void onMarkReady() {
        Parcel selected = getSelectedParcel();
        if (selected == null) {
            UiTheme.showInfo(this, "Выбор записи", "Выберите посылку, поступившую в ПВЗ.");
            return;
        }
        mainFrame.runInBackground("Обновление статуса...", () -> {
            parcelService.markReady(selected);
            return parcelService.loadNetworkData();
        }, mainFrame::applyNetworkData);
    }

    private void onIssue() {
        Parcel selected = getSelectedParcel();
        if (selected == null) {
            UiTheme.showInfo(this, "Выбор записи", "Выберите посылку для выдачи.");
            return;
        }
        String code = JOptionPane.showInputDialog(
                mainFrame,
                "Введите код выдачи для посылки " + selected.getTrackingNumber() + ":",
                "Выдача посылки клиенту",
                JOptionPane.QUESTION_MESSAGE
        );
        if (code == null) { return; }
        mainFrame.runInBackground("Проверка кода и выдача...", () -> {
            parcelService.issueParcel(selected, code);
            return parcelService.loadNetworkData();
        }, data -> {
            mainFrame.applyNetworkData(data);
            UiTheme.showInfo(mainFrame, "Готово", "Посылка " + selected.getTrackingNumber() + " выдана клиенту.");
        });
    }

    private void onHistory() {
        Parcel selected = getSelectedParcel();
        if (selected == null) {
            UiTheme.showInfo(this, "Выбор записи", "Выберите посылку для просмотра истории.");
            return;
        }
        mainFrame.runInBackground("Загрузка истории...", () ->
                parcelService.getHistory(selected.getId()), events -> {
            selected.setHistory(events);
            HistoryDialog dialog = new HistoryDialog(mainFrame, selected, selected.getHistory());
            dialog.setVisible(true);
        });
    }

    private void onDelete() {
        Parcel selected = getSelectedParcel();
        if (selected == null) {
            UiTheme.showInfo(this, "Выбор записи", "Выберите посылку для удаления.");
            return;
        }
        if (!UiTheme.confirm(mainFrame, "Удаление посылки",
                "Удалить посылку " + selected.getTrackingNumber() + " и всю её историю?")) {
            return;
        }
        mainFrame.runInBackground("Удаление посылки...", () -> {
            parcelService.deleteParcel(selected.getId());
            return parcelService.loadNetworkData();
        }, mainFrame::applyNetworkData);
    }

    private static class ParcelTableModel extends AbstractTableModel {
        private final String[] columns = {
                "Трек-номер", "Код", "Тип", "Описание", "Клиент",
                "ПВЗ", "Вес (кг)", "Дней", "Итого (тг)", "Статус"
        };
        private List<Parcel> rows = new ArrayList<>();

        public void setRows(List<Parcel> rows) {
            this.rows = rows;
            fireTableDataChanged();
        }

        public Parcel getRow(int rowIndex) { return rows.get(rowIndex); }
        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int column) { return columns[column]; }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return switch (columnIndex) {
                case 6, 8 -> Double.class;
                case 7 -> Integer.class;
                case 9 -> ParcelStatus.class;
                default -> String.class;
            };
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Parcel p = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> p.getTrackingNumber();
                case 1 -> p.getPickupCode();
                case 2 -> p.getType().getDisplayName();
                case 3 -> p.getDescription();
                case 4 -> p.getClient() != null ? p.getClient().getFullName() : "—";
                case 5 -> p.getPickupPoint() != null
                        ? p.getPickupPoint().getCode() + " (" + p.getPickupPoint().getCity() + ")"
                        : "—";
                case 6 -> p.getWeightKg();
                case 7 -> p.getStorageDays();
                case 8 -> Math.round(p.calculateTotalFee() * 100.0) / 100.0;
                case 9 -> p.getStatus();
                default -> "";
            };
        }
    }
}
