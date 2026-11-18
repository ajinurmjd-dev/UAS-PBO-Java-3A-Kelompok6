package com.ecopoint.dbs.ui;

import com.ecopoint.dbs.dao.CustomerDAO;
import com.ecopoint.dbs.dao.TransaksiDAO;
import com.ecopoint.dbs.model.Admin;
import com.ecopoint.dbs.model.Customer;
import javax.swing.JFrame;

/**
 * Kerangka jendela utama Portal Admin EcoPoint DBS (5 menu: Data Member, Setor Sampah,
 * Tarik Poin, Riwayat & Audit Log, Developer & Contributor).
 * Implementasi komponen GUI penuh akan dibangun pada tahap implementasi GUI (Minggu 15).
 */
public class MainFrame extends JFrame {

    private final Admin currentAdmin;
    private final CustomerDAO customerDAO;
    private final TransaksiDAO transaksiDAO;

    public MainFrame(Admin currentAdmin) {
        this.currentAdmin = currentAdmin;
        this.customerDAO = new CustomerDAO();
        this.transaksiDAO = new TransaksiDAO();
        setTitle("EcoPoint DBS - Admin Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    public Admin getCurrentAdmin() {
        return currentAdmin;
    }

    public void showDeleteVerificationDialog(Customer c) {
        throw new UnsupportedOperationException(
                "Implementasi dialog Verifikasi 2 Langkah OTP akan dilengkapi pada tahap GUI (Minggu 15).");
    }

    public void showContributorTab() {
        throw new UnsupportedOperationException(
                "Implementasi panel Developer & Contributor akan dilengkapi pada tahap GUI (Minggu 15).");
    }
}
