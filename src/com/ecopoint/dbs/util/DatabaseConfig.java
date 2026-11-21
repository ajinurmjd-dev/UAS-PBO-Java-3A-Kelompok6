package com.ecopoint.dbs.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Penyedia koneksi JDBC ke PostgreSQL dengan parameter dari .env (tanpa hardcoded credentials).
 */
public final class DatabaseConfig {

    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        String host = EnvLoader.load("DB_HOST");
        String port = EnvLoader.load("DB_PORT");
        String dbName = EnvLoader.load("DB_NAME");
        String user = EnvLoader.load("DB_USER");
        String password = EnvLoader.load("DB_PASSWORD");

        if (isBlank(host) || isBlank(port) || isBlank(dbName) || isBlank(user) || isBlank(password)) {
            throw new IllegalStateException(
                    "Konfigurasi .env belum lengkap (DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD).");
        }
        int portNum;
        try {
            portNum = Integer.parseInt(port.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalStateException("DB_PORT pada .env harus berupa angka valid.");
        }
        if (portNum < 1 || portNum > 65535) {
            throw new IllegalStateException("DB_PORT pada .env harus berada di rentang 1-65535.");
        }

        String url = String.format("jdbc:postgresql://%s:%d/%s", host.trim(), portNum, dbName.trim());
        return DriverManager.getConnection(url, user.trim(), password);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
