package com.ecopoint.dbs;

import com.ecopoint.dbs.ui.LoginFrame;
import com.ecopoint.dbs.util.ThemeManager;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point utama aplikasi desktop EcoPoint - Sistem Bank Sampah Digital & Daur Ulang.
 */
public final class EcoPointApp {

    private EcoPointApp() {
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "lcd");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Gunakan default Swing LAF jika system LAF tidak tersedia
        }

        ThemeManager.applyByLocalTime();

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
