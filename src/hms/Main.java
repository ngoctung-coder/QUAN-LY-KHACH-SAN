package hms;

import hms.ui.LoginFrame;
import hms.ui.ThemeHMS;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ThemeHMS.setupGlobalUI();
            hms.dao.DBConnection.khoiDongTruoc();
            new LoginFrame().setVisible(true);
        });
    }
}
