package kz.pvz.ui;

import kz.pvz.model.ParcelStatus;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;

public class StatusCellRenderer extends DefaultTableCellRenderer {
    public StatusCellRenderer() {
        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(UiTheme.FONT_SMALL.deriveFont(java.awt.Font.BOLD));
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

        if (isSelected) {
            setBackground(table.getSelectionBackground());
            setForeground(table.getSelectionForeground());
            return this;
        }

        if (value instanceof ParcelStatus status) {
            setText(status.getDisplayName());
            switch (status) {
                case READY -> {
                    setBackground(UiTheme.SUCCESS_BG);
                    setForeground(UiTheme.SUCCESS_FG);
                }
                case IN_TRANSIT -> {
                    setBackground(UiTheme.INFO_BG);
                    setForeground(UiTheme.INFO_FG);
                }
                case RETURNED -> {
                    setBackground(UiTheme.DANGER_BG);
                    setForeground(UiTheme.DANGER_FG);
                }
                case ISSUED -> {
                    setBackground(UiTheme.NEUTRAL_BG);
                    setForeground(UiTheme.MUTED);
                }
            }
        } else {
            setBackground(Color.WHITE);
            setForeground(UiTheme.TEXT);
        }
        return this;
    }
}
