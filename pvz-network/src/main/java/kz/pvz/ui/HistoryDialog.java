package kz.pvz.ui;

import kz.pvz.model.Parcel;
import kz.pvz.model.ParcelEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HistoryDialog extends JDialog {
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public HistoryDialog(Frame owner, Parcel parcel, List<ParcelEvent> events) {
        super(owner, "История посылки — " + parcel.getTrackingNumber(), true);
        setSize(840, 430);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UiTheme.BG);
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel infoCard = UiTheme.cardPanel(12);
        JPanel grid = new JPanel(new GridLayout(2, 2, 12, 6));
        grid.setOpaque(false);

        String clientName = parcel.getClient() != null ? parcel.getClient().getFullName() : "—";
        String pointName = parcel.getPickupPoint() != null ? parcel.getPickupPoint().toString() : "—";

        grid.add(makeMeta("Клиент:", clientName));
        grid.add(makeMeta("Пункт выдачи:", pointName));
        grid.add(makeMeta("Статус / Код:", parcel.getStatus().getDisplayName() + "  •  " + parcel.getPickupCode()));
        grid.add(makeMeta("Расчёт (" + parcel.getType().getDisplayName() + "):",
                "Доставка " + UiTheme.formatKzt(parcel.calculateDeliveryFee())
                        + " + хранение " + UiTheme.formatKzt(parcel.calculateStorageFee())
                        + " = " + UiTheme.formatKzt(parcel.calculateTotalFee())));
        infoCard.add(grid, BorderLayout.CENTER);
        root.add(infoCard, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(new String[]{"Время", "Статус", "Комментарий"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (ParcelEvent event : events) {
            String timeText = event.getEventTime() != null ? event.getEventTime().format(DT_FMT) : "—";
            model.addRow(new Object[]{timeText, event.getEventStatus(), event.getNote()});
        }

        JTable table = new JTable(model);
        UiTheme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(135);
        table.getColumnModel().getColumn(1).setPreferredWidth(130);
        table.getColumnModel().getColumn(2).setPreferredWidth(370);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        root.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        JButton closeBtn = UiTheme.secondaryButton("Закрыть");
        closeBtn.addActionListener(e -> dispose());
        footer.add(closeBtn);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JLabel makeMeta(String label, String value) {
        JLabel l = new JLabel("<html><font color='#64748B'>" + UiTheme.escapeHtml(label)
                + "</font> <b>" + UiTheme.escapeHtml(value) + "</b></html>");
        l.setFont(UiTheme.FONT_SMALL);
        return l;
    }
}
