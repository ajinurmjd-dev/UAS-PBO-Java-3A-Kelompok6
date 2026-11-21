package com.ecopoint.dbs.dao;

import com.ecopoint.dbs.model.Admin;
import com.ecopoint.dbs.util.DatabaseConfig;
import com.ecopoint.dbs.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object untuk autentikasi Admin menggunakan PostgreSQL JDBC dan
 * verifikasi hash PBKDF2WithHmacSHA256 + Salt.
 */
public class AdminDAO {

    private static final Logger LOGGER = Logger.getLogger(AdminDAO.class.getName());
    private static final String DUMMY_HASH =
            "HKHnR1fACUeH8+hHfsbwiA==:H3hhJ1W9Er+V7HZ2yLsc6cbdpcQXxxLf13zwjPzDMK0=";

    private static final class SeedAdmin {
        final String username;
        final String passwordHash;
        final String namaAdmin;
        final String role;

        SeedAdmin(String username, String passwordHash, String namaAdmin, String role) {
            this.username = username;
            this.passwordHash = passwordHash;
            this.namaAdmin = namaAdmin;
            this.role = role;
        }
    }

    private static final List<SeedAdmin> DEFAULT_SEED_ADMINS = List.of(
            new SeedAdmin(
                    "admin.ecopoint",
                    "HKHnR1fACUeH8+hHfsbwiA==:H3hhJ1W9Er+V7HZ2yLsc6cbdpcQXxxLf13zwjPzDMK0=",
                    "Admin Utama",
                    "SUPER ADMINISTRATOR"),
            new SeedAdmin(
                    "admin1",
                    "TAPaNlCliRiz34ysbWQo+g==:3y0jxfXqlkAqcu+BYFIfxULBnsVwEx/jUfR8EaCTQHI=",
                    "Muhammad Aji Nur Majid",
                    "OPERATOR"),
            new SeedAdmin(
                    "admin2",
                    "bThUSqlIaVnDYSCShUvR5w==:jnt6g1FCGL3jsntjC6WpqmBrSIK8t0vuqULu4O7my+w=",
                    "Savina Hayati Ramadhani",
                    "OPERATOR"),
            new SeedAdmin(
                    "admin3",
                    "6hPK6zHRkDEoa1WsM3rCNA==:2UO/aucmbxT9EX/yzvGn9UW85bIreqk0hY3QTOj3cV8=",
                    "Line Budiarti",
                    "OPERATOR"));

    private static final AtomicBoolean ADMINS_SEEDED = new AtomicBoolean(false);

    /**
     * Memastikan akun admin awal tersedia saat tabel admin di PostgreSQL masih kosong.
     */
    public void ensureSeedAdmins() {
        if (ADMINS_SEEDED.get()) {
            return;
        }
        synchronized (AdminDAO.class) {
            if (ADMINS_SEEDED.get()) {
                return;
            }
            try (Connection conn = DatabaseConfig.getConnection()) {
                boolean empty = false;
                try (PreparedStatement checkStmt = conn.prepareStatement("SELECT 1 FROM admin LIMIT 1");
                        ResultSet rs = checkStmt.executeQuery()) {
                    empty = !rs.next();
                }
                if (empty) {
                    conn.setAutoCommit(false);
                    String insertSql = "INSERT INTO admin (username, password_hash, nama_admin, role) "
                            + "VALUES (?, ?, ?, ?) ON CONFLICT (username) DO NOTHING";
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        for (SeedAdmin seed : DEFAULT_SEED_ADMINS) {
                            insertStmt.setString(1, seed.username);
                            insertStmt.setString(2, seed.passwordHash);
                            insertStmt.setString(3, seed.namaAdmin);
                            insertStmt.setString(4, seed.role);
                            insertStmt.addBatch();
                        }
                        insertStmt.executeBatch();
                        conn.commit();
                    } catch (RuntimeException | SQLException ex) {
                        TransaksiDAO.rollbackQuietly(conn);
                        throw ex;
                    }
                }
                ADMINS_SEEDED.set(true);
            } catch (SQLException ex) {
                LOGGER.log(Level.SEVERE, "Gagal menyiapkan data admin di PostgreSQL.", ex);
                throw new IllegalStateException(
                        "Gagal terhubung ke database untuk menyiapkan data admin.", ex);
            }
        }
    }

    /**
     * Memverifikasi username dan password admin terhadap tabel admin di PostgreSQL.
     */
    public Admin login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        char[] chars = password.toCharArray();
        try {
            return login(username, chars);
        } finally {
            Arrays.fill(chars, '\0');
        }
    }

    public Admin login(String username, char[] password) {
        if (username == null || username.isBlank() || password == null || password.length == 0) {
            return null;
        }
        ensureSeedAdmins();

        String sql = "SELECT id_admin, username, password_hash, nama_admin, role "
                + "FROM admin WHERE LOWER(username) = LOWER(?) LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection()) {
            Admin candidate = null;
            String storedHash = null;

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username.trim());
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        storedHash = rs.getString("password_hash");
                        candidate = new Admin(
                                rs.getInt("id_admin"),
                                rs.getString("username"),
                                rs.getString("nama_admin"),
                                rs.getString("role"));
                    }
                }
            }

            if (candidate == null || storedHash == null) {
                // Jalankan PBKDF2 dummy untuk menyamakan waktu eksekusi saat username tidak ditemukan
                PasswordUtil.verifyPassword(password, DUMMY_HASH);
                return null;
            }
            if (!PasswordUtil.verifyPassword(password, storedHash)) {
                return null;
            }

            TransaksiDAO.recordAuditLog(
                    conn,
                    candidate,
                    "LOGIN_ADMIN",
                    "SYSTEM",
                    "Autentikasi PBKDF2 berhasil");
            return candidate;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Gagal memverifikasi login admin di PostgreSQL.", ex);
            throw new IllegalStateException(
                    "Gagal terhubung ke database PostgreSQL. Periksa layanan PostgreSQL dan konfigurasi .env.",
                    ex);
        }
    }
}
