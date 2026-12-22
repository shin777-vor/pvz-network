package kz.pvz.ui;

import kz.pvz.model.Client;
import kz.pvz.model.PickupPoint;
import kz.pvz.service.ClientService;
import kz.pvz.service.ParcelService;
import kz.pvz.service.PickupPointService;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class DirectoryPanel extends JPanel {
    private final MainFrame mainFrame;
    private final PickupPointService pointService;
    private final ClientService clientService;
    private final ParcelService parcelService;

    private final JComboBox<String> cityFilter = new JComboBox<>();
    private final PointTableModel pointModel = new PointTableModel();
    private final JTable pointTable = new JTable(pointModel);

    private final JTextField clientSearch = new JTextField(15);
    private final ClientTableModel clientModel = new ClientTableModel();
    private final JTable clientTable = new JTable(clientModel);

    private List<PickupPoint> allPoints = List.of();
    private List<Client> allClients = List.of();
    private boolean updatingCity = false;

    public DirectoryPanel(MainFrame mainFrame, PickupPointService pointService,
                          ClientService clientService, ParcelService parcelService) {
        this.mainFrame = mainFrame;
        this.pointService = pointService;
        this.clientService = clientService;
        this.parcelService = parcelService;

        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, buildPointsCard(), buildClientsCard());
        split.setResizeWeight(0.5);
        split.setDividerSize(10);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setBackground(UiTheme.BG);
        add(split, BorderLayout.CENTER);
    }

    private JPanel buildPointsCard() {
        JPanel card = UiTheme.cardPanel(12);

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        JLabel title = new JLabel("Пункты выдачи (ПВЗ)");
        title.setFont(UiTheme.FONT_SECTION);
        title.setForeground(UiTheme.TEXT);
        titleRow.add(title, BorderLayout.WEST);

        cityFilter.addItem("Все города");
        cityFilter.addActionListener(e -> applyPointFilter());
        titleRow.add(cityFilter, BorderLayout.EAST);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnRow.setOpaque(false);
        JButton addBtn = UiTheme.primaryButton("Добавить");
        JButton editBtn = UiTheme.secondaryButton("Изменить");
        JButton delBtn = UiTheme.dangerButton("Удалить");
        btnRow.add(addBtn);
        btnRow.add(editBtn);
        btnRow.add(delBtn);

        addBtn.addActionListener(e -> onAddPoint());
        editBtn.addActionListener(e -> onEditPoint());
        delBtn.addActionListener(e -> onDeletePoint());

        top.add(titleRow, BorderLayout.CENTER);
        top.add(btnRow, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        UiTheme.styleTable(pointTable);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        pointTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        pointTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        pointTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        pointTable.getColumnModel().getColumn(3).setPreferredWidth(140);
        pointTable.getColumnModel().getColumn(4).setPreferredWidth(115);
        pointTable.getColumnModel().getColumn(5).setPreferredWidth(60);
        pointTable.getColumnModel().getColumn(5).setCellRenderer(center);
        pointTable.getColumnModel().getColumn(6).setPreferredWidth(65);
        pointTable.getColumnModel().getColumn(6).setCellRenderer(center);
        pointTable.getColumnModel().getColumn(7).setCellRenderer(center);

        JScrollPane scroll = new JScrollPane(pointTable);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildClientsCard() {
        JPanel card = UiTheme.cardPanel(12);

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);

        JPanel titleRow = new JPanel(new BorderLayout(8, 0));
        titleRow.setOpaque(false);
        JLabel title = new JLabel("Клиенты");
        title.setFont(UiTheme.FONT_SECTION);
        title.setForeground(UiTheme.TEXT);
        titleRow.add(title, BorderLayout.WEST);

        clientSearch.putClientProperty("JTextField.placeholderText", "Поиск по ФИО/телефону...");
        clientSearch.putClientProperty("JTextField.showClearButton", true);
        clientSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyClientFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyClientFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyClientFilter(); }
        });
        titleRow.add(clientSearch, BorderLayout.EAST);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnRow.setOpaque(false);
        JButton addBtn = UiTheme.primaryButton("Добавить");
        JButton editBtn = UiTheme.secondaryButton("Изменить");
        JButton delBtn = UiTheme.dangerButton("Удалить");
        btnRow.add(addBtn);
        btnRow.add(editBtn);
        btnRow.add(delBtn);

        addBtn.addActionListener(e -> onAddClient());
        editBtn.addActionListener(e -> onEditClient());
        delBtn.addActionListener(e -> onDeleteClient());

        top.add(titleRow, BorderLayout.CENTER);
        top.add(btnRow, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        UiTheme.styleTable(clientTable);
        clientTable.getColumnModel().getColumn(0).setPreferredWidth(155);
        clientTable.getColumnModel().getColumn(1).setPreferredWidth(125);
        clientTable.getColumnModel().getColumn(2).setPreferredWidth(150);

        JScrollPane scroll = new JScrollPane(clientTable);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    public void setData(List<PickupPoint> points, List<Client> clients) {
        this.allPoints = points;
        this.allClients = clients;

        String prevCity = (String) cityFilter.getSelectedItem();
        Set<String> cities = pointService.extractCities(points);

        updatingCity = true;
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement("Все города");
        for (String city : cities) { model.addElement(city); }
        cityFilter.setModel(model);
        if (prevCity != null && cities.contains(prevCity)) {
            cityFilter.setSelectedItem(prevCity);
        }
        updatingCity = false;

        applyPointFilter();
        applyClientFilter();
    }

    private void applyPointFilter() {
        if (updatingCity) { return; }
        String city = (String) cityFilter.getSelectedItem();
        if (city == null || "Все города".equals(city)) {
            pointModel.setRows(allPoints);
            return;
        }
        List<PickupPoint> filtered = new ArrayList<>();
        for (PickupPoint p : allPoints) {
            if (city.equalsIgnoreCase(p.getCity())) { filtered.add(p); }
        }
        pointModel.setRows(filtered);
    }

    private void applyClientFilter() {
        String q = clientSearch.getText() == null ? "" : clientSearch.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            clientModel.setRows(allClients);
            return;
        }
        List<Client> filtered = new ArrayList<>();
        for (Client c : allClients) {
            boolean matchName = c.getFullName() != null && c.getFullName().toLowerCase().contains(q);
            boolean matchPhone = c.getPhone() != null && c.getPhone().toLowerCase().contains(q);
            boolean matchEmail = c.getEmail() != null && c.getEmail().toLowerCase().contains(q);
            if (matchName || matchPhone || matchEmail) { filtered.add(c); }
        }
        clientModel.setRows(filtered);
    }

    private PickupPoint getSelectedPoint() {
        int viewRow = pointTable.getSelectedRow();
        return viewRow < 0 ? null : pointModel.getRow(pointTable.convertRowIndexToModel(viewRow));
    }

    private Client getSelectedClient() {
        int viewRow = clientTable.getSelectedRow();
        return viewRow < 0 ? null : clientModel.getRow(clientTable.convertRowIndexToModel(viewRow));
    }

    private void onAddPoint() {
        PickupPointDialog dialog = new PickupPointDialog(mainFrame, null);
        dialog.setVisible(true);
        PickupPoint point = dialog.getResult();
        if (point == null) { return; }
        mainFrame.runInBackground("Добавление ПВЗ...", () -> {
            pointService.create(point);
            return parcelService.loadNetworkData();
        }, mainFrame::applyNetworkData);
    }

    private void onEditPoint() {
        PickupPoint selected = getSelectedPoint();
        if (selected == null) {
            UiTheme.showInfo(this, "Выбор записи", "Выберите ПВЗ в таблице.");
            return;
        }
        PickupPointDialog dialog = new PickupPointDialog(mainFrame, selected);
        dialog.setVisible(true);
        PickupPoint updated = dialog.getResult();
        if (updated == null) { return; }
        mainFrame.runInBackground("Обновление ПВЗ...", () -> {
            pointService.update(updated);
            return parcelService.loadNetworkData();
        }, mainFrame::applyNetworkData);
    }

    private void onDeletePoint() {
        PickupPoint selected = getSelectedPoint();
        if (selected == null) {
            UiTheme.showInfo(this, "Выбор записи", "Выберите ПВЗ для удаления.");
            return;
        }
        if (!UiTheme.confirm(mainFrame, "Удаление ПВЗ", "Удалить пункт выдачи " + selected.getCode() + "?")) {
            return;
        }
        mainFrame.runInBackground("Удаление ПВЗ...", () -> {
            pointService.delete(selected.getId());
            return parcelService.loadNetworkData();
        }, mainFrame::applyNetworkData);
    }

    private void onAddClient() {
        ClientDialog dialog = new ClientDialog(mainFrame, null);
        dialog.setVisible(true);
        Client client = dialog.getResult();
        if (client == null) { return; }
        mainFrame.runInBackground("Добавление клиента...", () -> {
            clientService.create(client);
            return parcelService.loadNetworkData();
        }, mainFrame::applyNetworkData);
    }

    private void onEditClient() {
        Client selected = getSelectedClient();
        if (selected == null) {
            UiTheme.showInfo(this, "Выбор записи", "Выберите клиента в таблице.");
            return;
        }
        ClientDialog dialog = new ClientDialog(mainFrame, selected);
        dialog.setVisible(true);
        Client updated = dialog.getResult();
        if (updated == null) { return; }
        mainFrame.runInBackground("Обновление клиента...", () -> {
            clientService.update(updated);
            return parcelService.loadNetworkData();
        }, mainFrame::applyNetworkData);
    }

    private void onDeleteClient() {
        Client selected = getSelectedClient();
        if (selected == null) {
            UiTheme.showInfo(this, "Выбор записи", "Выберите клиента для удаления.");
            return;
        }
        if (!UiTheme.confirm(mainFrame, "Удаление клиента", "Удалить клиента " + selected.getFullName() + "?")) {
            return;
        }
        mainFrame.runInBackground("Удаление клиента...", () -> {
            clientService.delete(selected.getId());
            return parcelService.loadNetworkData();
        }, mainFrame::applyNetworkData);
    }

    private static class PointTableModel extends AbstractTableModel {
        private final String[] columns = {"Код", "Название", "Город", "Адрес", "Телефон", "Мест", "Занято", "Активен"};
        private List<PickupPoint> rows = new ArrayList<>();

        public void setRows(List<PickupPoint> rows) {
            this.rows = rows;
            fireTableDataChanged();
        }

        public PickupPoint getRow(int rowIndex) { return rows.get(rowIndex); }
        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int column) { return columns[column]; }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return (columnIndex == 5 || columnIndex == 6) ? Integer.class : String.class;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            PickupPoint p = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> p.getCode();
                case 1 -> p.getName();
                case 2 -> p.getCity();
                case 3 -> p.getAddress();
                case 4 -> p.getPhone();
                case 5 -> p.getCapacity();
                case 6 -> p.getStoredCount();
                case 7 -> p.isActive() ? "Да" : "Нет";
                default -> "";
            };
        }
    }

    private static class ClientTableModel extends AbstractTableModel {
        private final String[] columns = {"ФИО", "Телефон", "Email"};
        private List<Client> rows = new ArrayList<>();

        public void setRows(List<Client> rows) {
            this.rows = rows;
            fireTableDataChanged();
        }

        public Client getRow(int rowIndex) { return rows.get(rowIndex); }
        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int column) { return columns[column]; }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Client c = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> c.getFullName();
                case 1 -> c.getPhone();
                case 2 -> c.getEmail() != null ? c.getEmail() : "—";
                default -> "";
            };
        }
    }
}
