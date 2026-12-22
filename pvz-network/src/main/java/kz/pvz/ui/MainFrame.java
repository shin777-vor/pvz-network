package kz.pvz.ui;

import kz.pvz.config.DatabaseConnection;
import kz.pvz.repository.ClientRepository;
import kz.pvz.repository.ParcelRepository;
import kz.pvz.repository.PickupPointRepository;
import kz.pvz.repository.jdbc.JdbcClientRepository;
import kz.pvz.repository.jdbc.JdbcParcelRepository;
import kz.pvz.repository.jdbc.JdbcPickupPointRepository;
import kz.pvz.service.ClientService;
import kz.pvz.service.ParcelService;
import kz.pvz.service.PickupPointService;
import kz.pvz.service.ReportService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTabbedPane;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class MainFrame extends JFrame {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final ParcelService parcelService;
    private final ParcelPanel parcelPanel;
    private final DirectoryPanel directoryPanel;
    private final SummaryPanel summaryPanel;

    private final JButton refreshBtn = UiTheme.secondaryButton("Обновить");
    private final JLabel statusLabel = new JLabel("Инициализация...");
    private final JProgressBar progressBar = new JProgressBar();

    public MainFrame() {
        super("ПВЗ Сеть — Управление пунктами выдачи заказов");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 620));
        setSize(1200, 740);
        setLocationRelativeTo(null);

        DatabaseConnection db = DatabaseConnection.getInstance();
        PickupPointRepository pointRepo = new JdbcPickupPointRepository(db);
        ClientRepository clientRepo = new JdbcClientRepository(db);
        ParcelRepository parcelRepo = new JdbcParcelRepository(db);

        PickupPointService pointService = new PickupPointService(pointRepo);
        ClientService clientService = new ClientService(clientRepo);
        this.parcelService = new ParcelService(parcelRepo, pointRepo, clientRepo);
        ReportService reportService = new ReportService();

        this.parcelPanel = new ParcelPanel(this, parcelService);
        this.directoryPanel = new DirectoryPanel(this, pointService, clientService, parcelService);
        this.summaryPanel = new SummaryPanel(this, reportService);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG);
        root.add(buildHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UiTheme.FONT_MEDIUM);
        tabs.setBackground(UiTheme.BG);
        tabs.addTab("Посылки", parcelPanel);
        tabs.addTab("ПВЗ и клиенты", directoryPanel);
        tabs.addTab("Сводка", summaryPanel);
        root.add(tabs, BorderLayout.CENTER);

        root.add(buildStatusBar(), BorderLayout.SOUTH);
        setContentPane(root);

        reloadAllData();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));

        JLabel title = new JLabel("ПВЗ Сеть");
        title.setFont(UiTheme.FONT_TITLE);
        title.setForeground(UiTheme.TEXT);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        refreshBtn.addActionListener(e -> reloadAllData());
        right.add(refreshBtn);

        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setBackground(UiTheme.SURFACE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER),
                BorderFactory.createEmptyBorder(6, 18, 6, 18)
        ));

        statusLabel.setFont(UiTheme.FONT_SMALL);
        statusLabel.setForeground(UiTheme.MUTED);

        progressBar.setPreferredSize(new Dimension(130, 10));
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);

        bar.add(statusLabel, BorderLayout.WEST);
        bar.add(progressBar, BorderLayout.EAST);
        return bar;
    }

    private void reloadAllData() {
        runInBackground("Загрузка данных из MySQL...", parcelService::loadNetworkData, this::applyNetworkData);
    }

    public void applyNetworkData(ParcelService.NetworkData data) {
        parcelPanel.setData(data.pickupPoints(), data.clients(), data.parcels());
        directoryPanel.setData(data.pickupPoints(), data.clients());
        summaryPanel.setData(data.pickupPoints(), data.parcels());

        String time = LocalTime.now().format(TIME_FMT);
        statusLabel.setText(String.format(
                "Готово  •  Посылок: %d  •  ПВЗ: %d  •  Клиентов: %d  •  Обновлено в %s",
                data.parcels().size(),
                data.pickupPoints().size(),
                data.clients().size(),
                time
        ));
    }

    public <T> void runInBackground(String statusText, Callable<T> task, Consumer<T> onSuccess) {
        if (progressBar.isVisible()) {
            UiTheme.showInfo(this, "Операция выполняется", "Дождитесь завершения текущей операции.");
            return;
        }
        setBusy(true, statusText);
        SwingWorker<T, Void> worker = new SwingWorker<>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                setBusy(false, null);
                try {
                    T value = get();
                    statusLabel.setText("Готово");
                    onSuccess.accept(value);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    statusLabel.setText("Ошибка: " + cause.getMessage());
                    UiTheme.showError(MainFrame.this, "Ошибка операции", cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void setBusy(boolean busy, String message) {
        refreshBtn.setEnabled(!busy);
        progressBar.setVisible(busy);
        if (busy && message != null) {
            statusLabel.setText(message);
        }
    }
}
