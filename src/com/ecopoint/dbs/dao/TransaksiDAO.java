package com.ecopoint.dbs.dao;

import com.ecopoint.dbs.model.Admin;
import com.ecopoint.dbs.model.AuditLog;
import com.ecopoint.dbs.model.Customer;
import com.ecopoint.dbs.model.Sampah;
import com.ecopoint.dbs.model.Transaksi;
import java.util.List;

/**
 * Data Access Object untuk ledger transaksi SETOR/TARIK (immutable) dan Audit Log admin.
 */
public class TransaksiDAO {

    public List<Transaksi> findAll(String filterJenis, String keyword) {
        throw new UnsupportedOperationException(
                "Implementasi Read & Filter Riwayat Transaksi akan dilengkapi pada tahap integrasi database.");
    }

    public List<AuditLog> findAllLogs(String keyword) {
        throw new UnsupportedOperationException(
                "Implementasi Read Audit Log akan dilengkapi pada tahap integrasi database.");
    }

    /**
     * Mencatat transaksi setoran sampah secara polimorfik menggunakan referensi abstract class Sampah.
     */
    public void catatSetor(Customer c, Admin a, Sampah s, double berat, String ket) {
        throw new UnsupportedOperationException(
                "Implementasi transaksi atomik Setor Sampah akan dilengkapi pada tahap integrasi database.");
    }

    public void catatTarik(Customer c, Admin a, int poin, String metode, String ket) {
        throw new UnsupportedOperationException(
                "Implementasi transaksi atomik Tarik Poin akan dilengkapi pada tahap integrasi database.");
    }
}
