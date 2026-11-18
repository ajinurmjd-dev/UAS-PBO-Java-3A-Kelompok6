package com.ecopoint.dbs.dao;

import com.ecopoint.dbs.model.Admin;
import com.ecopoint.dbs.model.Customer;
import java.util.List;

/**
 * Data Access Object untuk manajemen data Member (Customer) & sinkronisasi status berbasis waktu.
 */
public class CustomerDAO {

    public List<Customer> findAll(String keyword) {
        throw new UnsupportedOperationException(
                "Implementasi query Read & Search CustomerDAO akan dilengkapi pada tahap integrasi database.");
    }

    public int syncInactiveMembers(int maxIdleDays) {
        throw new UnsupportedOperationException(
                "Implementasi sinkronisasi status pasif otomatis akan dilengkapi pada tahap integrasi database.");
    }

    public String generateKodeMember() {
        throw new UnsupportedOperationException(
                "Implementasi generator kode DBS-xxxx akan dilengkapi pada tahap integrasi database.");
    }

    public void insert(Customer c, Admin a) {
        throw new UnsupportedOperationException(
                "Implementasi registrasi member akan dilengkapi pada tahap integrasi database.");
    }

    public void updateNoHpAndStatus(Customer c, Admin a) {
        throw new UnsupportedOperationException(
                "Implementasi update No HP & status member akan dilengkapi pada tahap integrasi database.");
    }

    public void deleteWithAudit(Customer c, Admin a, String alasan) {
        throw new UnsupportedOperationException(
                "Implementasi hapus member dengan pencatatan Audit Log akan dilengkapi pada tahap integrasi database.");
    }
}
