package com.ecopoint.dbs.dao;

import com.ecopoint.dbs.model.Admin;
import com.ecopoint.dbs.util.PasswordUtil;
import java.util.HashMap;
import java.util.Map;

/**
 * Data Access Object untuk autentikasi Admin menggunakan PasswordUtil (PBKDF2WithHmacSHA256 + Salt).
 * Saat ini menggunakan akun seed in-memory untuk pengujian GUI penuh sebelum integrasi JDBC PostgreSQL.
 */
public class AdminDAO {

    private static final class SeedAdmin {
        final Admin admin;
        final String passwordHash;

        SeedAdmin(Admin admin, String passwordHash) {
            this.admin = admin;
            this.passwordHash = passwordHash;
        }
    }

    private static final Map<String, SeedAdmin> SEEDED_ADMINS = new HashMap<>();

    static {
        SEEDED_ADMINS.put(
                "admin.ecopoint",
                new SeedAdmin(
                        new Admin(1, "admin.ecopoint", "Admin Utama", "SUPER ADMINISTRATOR"),
                        "HKHnR1fACUeH8+hHfsbwiA==:H3hhJ1W9Er+V7HZ2yLsc6cbdpcQXxxLf13zwjPzDMK0="));
        SEEDED_ADMINS.put(
                "admin1",
                new SeedAdmin(
                        new Admin(2, "admin1", "Muhammad Aji Nur Majid", "OPERATOR"),
                        "TAPaNlCliRiz34ysbWQo+g==:3y0jxfXqlkAqcu+BYFIfxULBnsVwEx/jUfR8EaCTQHI="));
        SEEDED_ADMINS.put(
                "admin2",
                new SeedAdmin(
                        new Admin(3, "admin2", "Savina Hayati Ramadhani", "OPERATOR"),
                        "bThUSqlIaVnDYSCShUvR5w==:jnt6g1FCGL3jsntjC6WpqmBrSIK8t0vuqULu4O7my+w="));
        SEEDED_ADMINS.put(
                "admin3",
                new SeedAdmin(
                        new Admin(4, "admin3", "Line Budiarti", "OPERATOR"),
                        "6hPK6zHRkDEoa1WsM3rCNA==:2UO/aucmbxT9EX/yzvGn9UW85bIreqk0hY3QTOj3cV8="));
    }

    /**
     * Memverifikasi username dan password admin terhadap hash PBKDF2.
     */
    public Admin login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        return login(username, password.toCharArray());
    }

    public Admin login(String username, char[] password) {
        if (username == null || password == null || password.length == 0) {
            return null;
        }
        SeedAdmin record = SEEDED_ADMINS.get(username.trim().toLowerCase());
        if (record == null) {
            return null;
        }
        if (PasswordUtil.verifyPassword(password, record.passwordHash)) {
            return record.admin;
        }
        return null;
    }
}
