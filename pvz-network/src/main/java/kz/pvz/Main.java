package kz.pvz;

import kz.pvz.ui.MainFrame;
import kz.pvz.ui.UiTheme;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        UiTheme.setup();
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
