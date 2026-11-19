package com.ecopoint.dbs.ui;

import com.ecopoint.dbs.dao.AdminDAO;
import javax.swing.JFrame;

/**
 * Kerangka jendela Login Portal Admin EcoPoint (Java Swing).
 * Implementasi komponen GUI penuh akan dibangun pada tahap implementasi GUI (Minggu 15).
 */
public class LoginFrame extends JFrame {

    private final AdminDAO adminDAO;

    public LoginFrame() {
        this.adminDAO = new AdminDAO();
        setTitle("EcoPoint - Login Admin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    public void handleLogin() {
        throw new UnsupportedOperationException(
                "Implementasi handler login GUI akan dilengkapi pada tahap GUI (Minggu 15).");
    }
}
