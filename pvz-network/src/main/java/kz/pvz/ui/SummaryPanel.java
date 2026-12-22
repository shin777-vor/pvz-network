package kz.pvz.ui;

import kz.pvz.model.Parcel;
import kz.pvz.model.ParcelStatus;
import kz.pvz.model.PickupPoint;
import kz.pvz.model.PickupPointSummary;
import kz.pvz.model.TypeSummary;
import kz.pvz.service.ReportService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.util.List;

public class SummaryPanel extends JPanel {
    private final MainFrame mainFrame;
    private final ReportService reportService;

    private final JLabel totalValueLabel = new JLabel("0");
    private final JLabel readyValueLabel = new JLabel("0");
    private final JLabel issuedValueLabel = new JLabel("0");
    private final JLabel revenueValueLabel = new JLabel("0 тг");

    private final DefaultTableModel pointModel = new DefaultTableModel(
            new String[]{"Код", "ПВЗ", "Город", "Всего", "Готово", "Выдано", "Сумма (тг)", "Загрузка %"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    private final DefaultTableModel typeModel = new DefaultTableModel(
            new String[]{"Тип посылки", "Кол-во", "Средний вес (кг)", "Сумма (тг)"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    private List<PickupPointSummary> latestPointSummaries = List.of();
    private List<TypeSummary> latestTypeSummaries = List.of();

    public SummaryPanel(MainFrame mainFrame, ReportService reportService) {
        this.mainFrame = mainFrame;
        this.reportService = reportService;

        setLayout(new BorderLayout(0, 14));
        setBackground(UiTheme.BG);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(buildKpiCard("Всего посылок", totalValueLabel, UiTheme.PRIMARY));
        kpiRow.add(buildKpiCard("Готовы к выдаче", readyValueLabel, UiTheme.SUCCESS_FG));
        kpiRow.add(buildKpiCard("Выдано клиентам", issuedValueLabel, UiTheme.MUTED));
        kpiRow.add(buildKpiCard("Общая сумма", revenueValueLabel, UiTheme.INFO_FG));
        add(kpiRow, BorderLayout.NORTH);

        JPanel tablesRow = new JPanel(new GridLayout(2, 1, 0, 10));
        tablesRow.setOpaque(false);
        tablesRow.add(buildTableCard("Сводка по пунктам выдачи", pointModel, true));
        tablesRow.add(buildTableCard("Сводка по типам посылок", typeModel, false));
        add(tablesRow, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel hint = new JLabel("Тарифы: Обычная 600 тг + 120 тг/кг (5 дн. беспл.)  •  "
                + "Экспресс 1 200 тг + 220 тг/кг (3 дн. беспл.)  •  "
                + "Крупногабаритная 1 800 тг + 300 тг/кг (4 дн. беспл.)");
        hint.setFont(UiTheme.FONT_SMALL);
        hint.setForeground(UiTheme.MUTED);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnPanel.setOpaque(false);
        JButton exportBtn = UiTheme.primaryButton("Экспорт в CSV");
        exportBtn.addActionListener(e -> onExportCsv());
        btnPanel.add(exportBtn);

        footer.add(hint, BorderLayout.CENTER);
        footer.add(btnPanel, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel buildKpiCard(String caption, JLabel valueLabel, Color accent) {
        JPanel card = UiTheme.cardPanel(14);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UiTheme.BORDER, 1, true),
                        BorderFactory.createMatteBorder(3, 0, 0, 0, accent)
                ),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        JLabel title = new JLabel(caption);
        title.setFont(UiTheme.FONT_SMALL);
        title.setForeground(UiTheme.MUTED);
        valueLabel.setFont(UiTheme.FONT_KPI);
        valueLabel.setForeground(UiTheme.TEXT);
        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTableCard(String title, DefaultTableModel model, boolean pointTable) {
        JPanel card = UiTheme.cardPanel(12);
        JLabel heading = new JLabel(title);
        heading.setFont(UiTheme.FONT_SECTION);
        heading.setForeground(UiTheme.TEXT);
        card.add(heading, BorderLayout.NORTH);

        JTable table = new JTable(model);
        UiTheme.styleTable(table);

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        right.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        if (pointTable) {
            table.getColumnModel().getColumn(0).setPreferredWidth(65);
            table.getColumnModel().getColumn(1).setPreferredWidth(115);
            table.getColumnModel().getColumn(2).setPreferredWidth(85);
            for (int c = 3; c <= 7; c++) { table.getColumnModel().getColumn(c).setCellRenderer(right); }
        } else {
            table.getColumnModel().getColumn(0).setPreferredWidth(145);
            for (int c = 1; c <= 3; c++) { table.getColumnModel().getColumn(c).setCellRenderer(right); }
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    public void setData(List<PickupPoint> points, List<Parcel> parcels) {
        int ready = 0;
        int issued = 0;
        double revenue = 0.0;
        for (Parcel parcel : parcels) {
            if (parcel.getStatus() == ParcelStatus.READY) { ready++; }
            else if (parcel.getStatus() == ParcelStatus.ISSUED) { issued++; }
            revenue += parcel.calculateTotalFee();
        }

        totalValueLabel.setText(String.valueOf(parcels.size()));
        readyValueLabel.setText(String.valueOf(ready));
        issuedValueLabel.setText(String.valueOf(issued));
        revenueValueLabel.setText(UiTheme.formatKzt(revenue));

        latestPointSummaries = reportService.buildPickupPointSummaries(points);
        pointModel.setRowCount(0);
        for (PickupPointSummary row : latestPointSummaries) {
            pointModel.addRow(new Object[]{
                    row.getCode(), row.getName(), row.getCity(),
                    row.getTotalCount(), row.getReadyCount(), row.getIssuedCount(),
                    UiTheme.formatKzt(row.getTotalFeeKzt()),
                    String.format("%.1f%%", row.getLoadPercent())
            });
        }

        latestTypeSummaries = reportService.buildTypeSummaries(parcels);
        typeModel.setRowCount(0);
        for (TypeSummary row : latestTypeSummaries) {
            typeModel.addRow(new Object[]{
                    row.getType().getDisplayName(), row.getCount(),
                    UiTheme.formatWeight(row.getAverageWeightKg()),
                    UiTheme.formatKzt(row.getTotalFeeKzt())
            });
        }
    }

    private void onExportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Сохранить сводку CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV файлы (*.csv)", "csv"));
        chooser.setSelectedFile(new File("pvz_summary_report.csv"));

        if (chooser.showSaveDialog(mainFrame) != JFileChooser.APPROVE_OPTION) { return; }
        File target = chooser.getSelectedFile();
        if (!target.getName().toLowerCase().endsWith(".csv")) {
            target = new File(target.getParentFile(), target.getName() + ".csv");
        }
        if (target.exists() && !UiTheme.confirm(this, "Замена файла", "Заменить существующий файл?")) {
            return;
        }
        File finalTarget = target;
        List<PickupPointSummary> pointsCopy = List.copyOf(latestPointSummaries);
        List<TypeSummary> typesCopy = List.copyOf(latestTypeSummaries);

        mainFrame.runInBackground("Экспорт отчёта в CSV...", () -> {
            reportService.exportSummaryCsv(finalTarget, pointsCopy, typesCopy);
            return finalTarget;
        }, saved -> UiTheme.showInfo(mainFrame, "Экспорт завершён",
                "Файл сохранён:\n" + saved.getAbsolutePath()));
    }
}
