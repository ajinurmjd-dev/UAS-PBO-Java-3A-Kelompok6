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

        if (host == null || port == null || dbName == null || user == null || password == null) {
            throw new IllegalStateException(
                    "Konfigurasi .env belum lengkap (DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD).");
        }

        String url = String.format("jdbc:postgresql://%s:%s/%s", host, port, dbName);
        return DriverManager.getConnection(url, user, password);
    }
}
