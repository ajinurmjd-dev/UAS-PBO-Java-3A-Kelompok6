package com.ecopoint.dbs.dao;

import com.ecopoint.dbs.model.Admin;

/**
 * Data Access Object untuk autentikasi Admin menggunakan PreparedStatement & PasswordUtil.
 */
public class AdminDAO {

    /**
     * Memverifikasi username dan password admin dari tabel admin PostgreSQL.
     */
    public Admin login(String username, String password) {
        throw new UnsupportedOperationException(
                "Implementasi query login AdminDAO akan dilengkapi pada tahap integrasi database.");
    }
}
