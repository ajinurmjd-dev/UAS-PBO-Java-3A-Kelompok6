package com.ecopoint.dbs.dao;

import com.ecopoint.dbs.model.Admin;
import com.ecopoint.dbs.model.Customer;
import com.ecopoint.dbs.util.DatabaseConfig;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object untuk manajemen data Member (Customer) & sinkronisasi status berbasis waktu
 * yang terhubung langsung ke PostgreSQL melalui JDBC PreparedStatement.
 */
public class CustomerDAO {

    private static final Logger LOGGER = Logger.getLogger(CustomerDAO.class.getName());

    public List<Customer> findAll(String keyword) {
        String kw = keyword == null ? "" : keyword.trim();

        StringBuilder sql = new StringBuilder(
                "SELECT id_customer, kode_member, nama, no_hp, status_aktif, saldo_poin, "
                        + "terakhir_setor, tanggal_daftar FROM customer");
        boolean hasKw = !kw.isEmpty();
        if (hasKw) {
            sql.append(" WHERE kode_member ILIKE ? ESCAPE '!' "
                    + "OR nama ILIKE ? ESCAPE '!' "
                    + "OR no_hp ILIKE ? ESCAPE '!'");
        }
        sql.append(" ORDER BY id_customer DESC");

        List<Customer> result = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            if (hasKw) {
                String pattern = "%" + TransaksiDAO.escapeLike(kw) + "%";
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
                stmt.setString(3, pattern);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
            return result;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Gagal memuat data member dari PostgreSQL.", ex);
            throw new IllegalStateException("Gagal memuat data member dari database.", ex);
        }
    }

    public int syncInactiveMembers(int maxIdleDays) {
        if (maxIdleDays < 0) {
            throw new IllegalArgumentException("Batas hari pasif tidak boleh negatif.");
        }
        String sql = "UPDATE customer "
                + "SET status_aktif = 'NONAKTIF' "
                + "WHERE id_customer IN ("
                + "    SELECT id_customer FROM customer "
                + "    WHERE status_aktif = 'AKTIF' "
                + "      AND terakhir_setor < (CURRENT_TIMESTAMP - (? * INTERVAL '1 day')) "
                + "    ORDER BY id_customer "
                + "    FOR UPDATE SKIP LOCKED"
                + ")";
        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, maxIdleDays);
            return stmt.executeUpdate();
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Gagal menyinkronkan status pasif member.", ex);
            throw new IllegalStateException("Gagal menyinkronkan status pasif member di database.", ex);
        }
    }

    public String generateKodeMember() {
        String sql = "SELECT 'DBS-' || nextval('seq_kode_member') AS next_code";
        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            if (!rs.next()) {
                throw new IllegalStateException("Sequence kode member tidak mengembalikan nilai.");
            }
            return rs.getString("next_code");
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Gagal menghasilkan kode member baru.", ex);
            throw new IllegalStateException("Gagal membuat kode member baru dari database.", ex);
        }
    }

    public void insert(Customer c, Admin a) {
        if (c == null) {
            throw new IllegalArgumentException("Data member tidak boleh kosong.");
        }
        TransaksiDAO.requireValidAdmin(a);
        String candidateDigits = normalizePhoneDigits(c.getNoHp());

        String checkHpSql = "SELECT 1 FROM customer "
                + "WHERE regexp_replace(no_hp, '[^0-9]', '', 'g') = ? LIMIT 1";
        String insertSql = "INSERT INTO customer "
                + "(kode_member, nama, no_hp, status_aktif, saldo_poin, terakhir_setor, tanggal_daftar) "
                + "VALUES (?, ?, ?, 'AKTIF', 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";

        TransaksiDAO.inTransaction("Gagal menyimpan member baru ke database.", conn -> {
            try (PreparedStatement checkStmt = conn.prepareStatement(checkHpSql)) {
                checkStmt.setString(1, candidateDigits);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalArgumentException("Nomor HP sudah terdaftar pada member lain.");
                    }
                }
            }

            try (PreparedStatement insStmt = conn.prepareStatement(insertSql)) {
                insStmt.setString(1, c.getKodeMember());
                insStmt.setString(2, c.getNama());
                insStmt.setString(3, c.getNoHp());
                insStmt.executeUpdate();
            }

            TransaksiDAO.recordAuditLog(
                    conn,
                    a,
                    "REGISTER",
                    c.getKodeMember(),
                    "Registrasi member baru: " + c.getNama() + " (" + c.getNoHp() + ")");
            return null;
        });
    }

    public void updateNoHpAndStatus(Customer c, Admin a) {
        if (c == null) {
            throw new IllegalArgumentException("Member tidak ditemukan.");
        }
        TransaksiDAO.requireValidAdmin(a);
        String candidateDigits = normalizePhoneDigits(c.getNoHp());

        String lockSql = "SELECT id_customer, no_hp, status_aktif, "
                + "(terakhir_setor IS NOT NULL AND terakhir_setor < (CURRENT_TIMESTAMP - (? * INTERVAL '1 day'))) "
                + "AS is_idle "
                + "FROM customer WHERE kode_member = ? FOR UPDATE";
        String dupHpSql = "SELECT 1 FROM customer "
                + "WHERE kode_member <> ? AND regexp_replace(no_hp, '[^0-9]', '', 'g') = ? LIMIT 1";
        String updateSql = "UPDATE customer SET no_hp = ?, status_aktif = ? WHERE id_customer = ?";

        TransaksiDAO.inTransaction("Gagal memperbarui data member di database.", conn -> {
            int idCustomer;
            String oldHp;
            boolean isIdle;

            try (PreparedStatement lockStmt = conn.prepareStatement(lockSql)) {
                lockStmt.setInt(1, Customer.BATAS_HARI_PASIF);
                lockStmt.setString(2, c.getKodeMember());
                try (ResultSet rs = lockStmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException(
                                "Member " + c.getKodeMember() + " tidak ditemukan.");
                    }
                    idCustomer = rs.getInt("id_customer");
                    oldHp = rs.getString("no_hp");
                    isIdle = rs.getBoolean("is_idle");
                }
            }

            try (PreparedStatement dupStmt = conn.prepareStatement(dupHpSql)) {
                dupStmt.setString(1, c.getKodeMember());
                dupStmt.setString(2, candidateDigits);
                try (ResultSet rs = dupStmt.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalArgumentException("Nomor HP sudah digunakan member lain.");
                    }
                }
            }

            if ("AKTIF".equalsIgnoreCase(c.getStatusAktif()) && isIdle) {
                throw new IllegalArgumentException(
                        "Member pasif > "
                                + Customer.BATAS_HARI_PASIF
                                + " hari tidak menyetor. Lakukan Setor Sampah untuk mengaktifkan kembali.");
            }

            try (PreparedStatement updStmt = conn.prepareStatement(updateSql)) {
                updStmt.setString(1, c.getNoHp());
                updStmt.setString(2, c.getStatusAktif());
                updStmt.setInt(3, idCustomer);
                if (updStmt.executeUpdate() != 1) {
                    throw new IllegalStateException("Gagal memperbarui data member.");
                }
            }

            TransaksiDAO.recordAuditLog(
                    conn,
                    a,
                    "UPDATE_MEMBER",
                    c.getKodeMember(),
                    "Update No HP (" + oldHp + " -> " + c.getNoHp() + ") & status " + c.getStatusAktif());
            return null;
        });
    }

    public void deleteWithAudit(Customer c, Admin a, String alasan) {
        if (c == null) {
            throw new IllegalArgumentException("Member tidak ditemukan.");
        }
        TransaksiDAO.requireValidAdmin(a);
        if (alasan == null || alasan.isBlank()) {
            throw new IllegalArgumentException("Alasan penghapusan wajib diisi.");
        }

        String lockSql = "SELECT id_customer, kode_member, nama, saldo_poin "
                + "FROM customer WHERE kode_member = ? FOR UPDATE";
        String deleteSql = "DELETE FROM customer WHERE id_customer = ?";

        TransaksiDAO.inTransaction("Gagal menghapus member dari database.", conn -> {
            int idCustomer;
            String kode;
            String nama;
            int saldoHangus;

            try (PreparedStatement lockStmt = conn.prepareStatement(lockSql)) {
                lockStmt.setString(1, c.getKodeMember());
                try (ResultSet rs = lockStmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException(
                                "Member " + c.getKodeMember() + " tidak ditemukan.");
                    }
                    idCustomer = rs.getInt("id_customer");
                    kode = rs.getString("kode_member");
                    nama = rs.getString("nama");
                    saldoHangus = rs.getInt("saldo_poin");
                }
            }

            try (PreparedStatement delStmt = conn.prepareStatement(deleteSql)) {
                delStmt.setInt(1, idCustomer);
                delStmt.executeUpdate();
            }

            TransaksiDAO.recordAuditLog(
                    conn,
                    a,
                    "DELETE_MEMBER",
                    kode,
                    String.format(
                            "Hapus permanen member %s | Sisa poin hangus: %d pts | Alasan: %s",
                            nama,
                            saldoHangus,
                            alasan.trim()));
            return null;
        });
    }

    private static Customer mapRow(ResultSet rs) throws SQLException {
        Timestamp terakhirTs = rs.getTimestamp("terakhir_setor");
        Timestamp daftarTs = rs.getTimestamp("tanggal_daftar");
        return new Customer(
                rs.getInt("id_customer"),
                rs.getString("kode_member"),
                rs.getString("nama"),
                rs.getString("no_hp"),
                rs.getString("status_aktif"),
                rs.getInt("saldo_poin"),
                terakhirTs != null ? terakhirTs.toLocalDateTime() : null,
                daftarTs != null ? daftarTs.toLocalDateTime() : null);
    }

    private static String normalizePhoneDigits(String phone) {
        return phone == null ? "" : phone.replaceAll("[^0-9]", "");
    }
}
