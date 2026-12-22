package kz.pvz.ui;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class UiTheme {
    public static final Color PRIMARY = new Color(0x2563EB);
    public static final Color BG = new Color(0xF8FAFC);
    public static final Color SURFACE = Color.WHITE;
    public static final Color BORDER = new Color(0xE2E8F0);
    public static final Color TEXT = new Color(0x0F172A);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color STRIPE = new Color(0xF8FAFC);
    public static final Color SELECTION = new Color(0xDBEAFE);

    public static final Color SUCCESS_FG = new Color(0x166534);
    public static final Color SUCCESS_BG = new Color(0xDCFCE7);
    public static final Color INFO_FG = new Color(0x1E40AF);
    public static final Color INFO_BG = new Color(0xDBEAFE);
    public static final Color DANGER_FG = new Color(0x991B1B);
    public static final Color DANGER_BG = new Color(0xFEE2E2);
    public static final Color NEUTRAL_BG = new Color(0xF1F5F9);

    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_MEDIUM = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_KPI = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);

    private static final DecimalFormat MONEY_FMT;
    private static final DecimalFormat WEIGHT_FMT;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator(' ');
        symbols.setDecimalSeparator('.');
        MONEY_FMT = new DecimalFormat("#,##0.##", symbols);
        WEIGHT_FMT = new DecimalFormat("0.00", symbols);
    }

    private UiTheme() {
    }

    public static void setup() {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", FONT_REGULAR);
        UIManager.put("OptionPane.cancelButtonText", "Отмена");
        UIManager.put("OptionPane.yesButtonText", "Да");
        UIManager.put("OptionPane.noButtonText", "Нет");
        UIManager.put("Component.arc", 8);
        UIManager.put("Button.arc", 8);
        UIManager.put("Button.margin", new java.awt.Insets(5, 11, 5, 11));
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Panel.background", BG);
        UIManager.put("Table.rowHeight", 32);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
        UIManager.put("Table.selectionBackground", SELECTION);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Table.alternateRowColor", STRIPE);
        UIManager.put("TabbedPane.tabHeight", 36);
        UIManager.put("TabbedPane.selectedForeground", PRIMARY);
        UIManager.put("TabbedPane.underlineColor", PRIMARY);
        UIManager.put("TabbedPane.hasFullBorder", false);
    }

    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_MEDIUM);
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(SURFACE);
        button.setForeground(TEXT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static JButton dangerButton(String text) {
        JButton button = secondaryButton(text);
        button.setForeground(DANGER_FG);
        return button;
    }

    public static JPanel cardPanel(int pad) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(SURFACE);
        Border line = BorderFactory.createLineBorder(BORDER, 1, true);
        Border inner = BorderFactory.createEmptyBorder(pad, pad, pad, pad);
        panel.setBorder(BorderFactory.createCompoundBorder(line, inner));
        return panel;
    }

    public static void styleTable(JTable table) {
        table.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override public void mouseMoved(java.awt.event.MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int column = table.columnAtPoint(e.getPoint());
                Object value = row < 0 || column < 0 ? null : table.getValueAt(row, column);
                table.setToolTipText(value instanceof String text ? text : null);
            }
        });
        table.setRowHeight(32);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER);
        table.setFont(FONT_REGULAR);
        table.setBackground(SURFACE);
        table.setForeground(TEXT);
        table.setAutoCreateRowSorter(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_MEDIUM);
        header.setBackground(new Color(0xF1F5F9));
        header.setForeground(TEXT);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
    }

    public static String formatKzt(double amount) {
        return MONEY_FMT.format(amount) + " тг";
    }

    public static String formatWeight(double weightKg) {
        return WEIGHT_FMT.format(weightKg);
    }

    public static double parseDecimal(String raw) throws NumberFormatException {
        String value = raw.trim().replace(',', '.').replace(" ", "");
        if (!value.matches("[0-9]+(\\.[0-9]{1,2})?")) {
            throw new NumberFormatException("Ожидается число с точностью до сотых.");
        }
        return Double.parseDouble(value);
    }

    public static String escapeHtml(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static void showError(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String title, String message) {
        int result = JOptionPane.showConfirmDialog(
                parent, message, title, JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }
}
