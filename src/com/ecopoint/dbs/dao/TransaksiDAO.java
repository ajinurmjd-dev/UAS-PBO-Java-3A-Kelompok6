package com.ecopoint.dbs.dao;

import com.ecopoint.dbs.model.Admin;
import com.ecopoint.dbs.model.AuditLog;
import com.ecopoint.dbs.model.Customer;
import com.ecopoint.dbs.model.Sampah;
import com.ecopoint.dbs.model.Transaksi;
import com.ecopoint.dbs.util.DatabaseConfig;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object untuk ledger transaksi SETOR/TARIK (immutable) dan Audit Log admin
 * yang terhubung langsung ke PostgreSQL melalui JDBC PreparedStatement.
 */
public class TransaksiDAO {

    private static final Logger LOGGER = Logger.getLogger(TransaksiDAO.class.getName());

    @FunctionalInterface
    interface SqlWork<T> {
        T run(Connection conn) throws SQLException;
    }

    static <T> T inTransaction(String failureMessage, SqlWork<T> work) {
        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                T result = work.run(conn);
                conn.commit();
                return result;
            } catch (RuntimeException ex) {
                rollbackQuietly(conn);
                throw ex;
            } catch (SQLException ex) {
                rollbackQuietly(conn);
                throw translateSqlException(failureMessage, ex);
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, failureMessage, ex);
            throw new IllegalStateException(failureMessage, ex);
        }
    }

    static RuntimeException translateSqlException(String defaultMessage, SQLException ex) {
        String state = ex.getSQLState();
        if ("23505".equals(state)) {
            return new IllegalArgumentException("Kode member atau nomor HP sudah terdaftar.", ex);
        }
        if ("23503".equals(state)) {
            return new IllegalArgumentException(
                    "Referensi sesi admin atau data terkait tidak valid di database.", ex);
        }
        LOGGER.log(Level.SEVERE, defaultMessage, ex);
        return new IllegalStateException(defaultMessage, ex);
    }

    static void requireValidAdmin(Admin admin) {
        if (admin == null || admin.getIdAdmin() <= 0) {
            throw new IllegalArgumentException("Sesi admin tidak valid. Silakan login ulang.");
        }
    }

    static void recordAuditLog(
            Connection conn,
            Admin admin,
            String aksi,
            String targetKodeMember,
            String detail) throws SQLException {
        requireValidAdmin(admin);
        String safeAksi = sanitizeAndClamp(aksi, 40, "SYSTEM");
        String safeTarget = sanitizeAndClamp(targetKodeMember, 20, "SYSTEM");
        String safeDetail = sanitizeAndClamp(detail, 1000, "-");

        String sql = "INSERT INTO audit_log (id_admin, aksi, target_kode_member, detail_aktivitas) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, admin.getIdAdmin());
            stmt.setString(2, safeAksi);
            stmt.setString(3, safeTarget);
            stmt.setString(4, safeDetail);
            stmt.executeUpdate();
        }
    }

    public static void recordAuditLog(
            Admin admin, String aksi, String targetKodeMember, String detail) {
        try (Connection conn = DatabaseConfig.getConnection()) {
            recordAuditLog(conn, admin, aksi, targetKodeMember, detail);
        } catch (SQLException ex) {
            throw translateSqlException("Gagal mencatat audit log ke database.", ex);
        }
    }

    public int countTransactions() {
        String sql = "SELECT COUNT(*) FROM transaksi";
        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw translateSqlException("Gagal menghitung riwayat transaksi dari database.", ex);
        }
    }

    public int countAuditLogs() {
        String sql = "SELECT COUNT(*) FROM audit_log";
        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw translateSqlException("Gagal menghitung audit log dari database.", ex);
        }
    }

    public List<Transaksi> findAll(String filterJenis, String keyword) {
        String filter = filterJenis == null ? "" : filterJenis.trim().toUpperCase(Locale.ROOT);
        String kw = keyword == null ? "" : keyword.trim();

        StringBuilder sql = new StringBuilder(
                "SELECT t.id_transaksi, t.id_customer, t.kode_member_snapshot, t.nama_member_snapshot, "
                        + "t.id_admin, a.nama_admin, t.jenis_transaksi, t.kategori_sampah, t.berat_kg, "
                        + "t.metode_tarik, t.poin, t.nilai_rupiah, t.keterangan, t.tanggal "
                        + "FROM transaksi t "
                        + "JOIN admin a ON a.id_admin = t.id_admin "
                        + "WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (!filter.isEmpty() && !"SEMUA TIPE".equals(filter) && !"SEMUA".equals(filter)) {
            sql.append(" AND t.jenis_transaksi = ?");
            params.add(filter);
        }
        if (!kw.isEmpty()) {
            String pattern = "%" + escapeLike(kw) + "%";
            sql.append(" AND (t.kode_member_snapshot ILIKE ? ESCAPE '!' "
                    + "OR t.nama_member_snapshot ILIKE ? ESCAPE '!' "
                    + "OR t.keterangan ILIKE ? ESCAPE '!' "
                    + "OR a.nama_admin ILIKE ? ESCAPE '!')");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        sql.append(" ORDER BY t.tanggal DESC, t.id_transaksi DESC");

        List<Transaksi> result = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Integer idCustomer = rs.getObject("id_customer", Integer.class);
                    BigDecimal bdBerat = rs.getBigDecimal("berat_kg");
                    double berat = bdBerat != null ? bdBerat.doubleValue() : 0.0;
                    Timestamp ts = rs.getTimestamp("tanggal");
                    LocalDateTime tanggal = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();

                    result.add(new Transaksi(
                            rs.getInt("id_transaksi"),
                            idCustomer,
                            rs.getString("kode_member_snapshot"),
                            rs.getString("nama_member_snapshot"),
                            rs.getInt("id_admin"),
                            rs.getString("nama_admin"),
                            rs.getString("jenis_transaksi"),
                            rs.getString("kategori_sampah"),
                            berat,
                            rs.getString("metode_tarik"),
                            rs.getInt("poin"),
                            rs.getInt("nilai_rupiah"),
                            rs.getString("keterangan"),
                            tanggal));
                }
            }
            return result;
        } catch (SQLException ex) {
            throw translateSqlException("Gagal memuat riwayat transaksi dari database.", ex);
        }
    }

    public List<AuditLog> findAllLogs(String keyword) {
        String kw = keyword == null ? "" : keyword.trim();

        StringBuilder sql = new StringBuilder(
                "SELECT l.id_log, l.id_admin, a.nama_admin, l.aksi, l.target_kode_member, "
                        + "l.detail_aktivitas, l.waktu "
                        + "FROM audit_log l "
                        + "JOIN admin a ON a.id_admin = l.id_admin "
                        + "WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (!kw.isEmpty()) {
            String pattern = "%" + escapeLike(kw) + "%";
            sql.append(" AND (l.aksi ILIKE ? ESCAPE '!' "
                    + "OR l.target_kode_member ILIKE ? ESCAPE '!' "
                    + "OR l.detail_aktivitas ILIKE ? ESCAPE '!' "
                    + "OR a.nama_admin ILIKE ? ESCAPE '!')");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        sql.append(" ORDER BY l.waktu DESC, l.id_log DESC");

        List<AuditLog> result = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("waktu");
                    LocalDateTime waktu = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
                    result.add(new AuditLog(
                            rs.getInt("id_log"),
                            rs.getInt("id_admin"),
                            rs.getString("nama_admin"),
                            rs.getString("aksi"),
                            rs.getString("target_kode_member"),
                            rs.getString("detail_aktivitas"),
                            waktu));
                }
            }
            return result;
        } catch (SQLException ex) {
            throw translateSqlException("Gagal memuat audit log dari database.", ex);
        }
    }

    /**
     * Mencatat transaksi setoran sampah secara polimorfik ke PostgreSQL dalam satu transaksi atomik.
     */
    public void catatSetor(Customer c, Admin a, Sampah s, double berat, String ket) {
        if (c == null || s == null) {
            throw new IllegalArgumentException("Member dan jenis sampah harus dipilih.");
        }
        requireValidAdmin(a);

        BigDecimal beratDb = Sampah.normalisasiBerat(berat);
        int poin = s.hitungPoin(beratDb.doubleValue());
        if (poin <= 0) {
            throw new IllegalArgumentException("Hasil perhitungan poin harus lebih besar dari 0.");
        }
        int rupiah;
        try {
            rupiah = Math.multiplyExact(poin, Customer.NILAI_RUPIAH_PER_POIN);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Nilai poin melebihi batas maksimum transaksi.");
        }

        String kategori = s.getNamaKategori().trim().toUpperCase(Locale.ROOT);
        String catatan = (ket == null || ket.isBlank())
                ? String.format(Locale.US, "%s %.2f kg", kategori, beratDb.doubleValue())
                : ket.trim();

        String lockSql = "SELECT id_customer, kode_member, nama, saldo_poin "
                + "FROM customer WHERE kode_member = ? FOR UPDATE";
        String updateCustomerSql = "UPDATE customer "
                + "SET saldo_poin = saldo_poin + ?, terakhir_setor = CURRENT_TIMESTAMP, status_aktif = 'AKTIF' "
                + "WHERE id_customer = ?";
        String insertTrxSql = "INSERT INTO transaksi "
                + "(id_customer, kode_member_snapshot, nama_member_snapshot, id_admin, "
                + "jenis_transaksi, kategori_sampah, berat_kg, metode_tarik, poin, nilai_rupiah, keterangan) "
                + "VALUES (?, ?, ?, ?, 'SETOR', ?, ?, NULL, ?, ?, ?)";

        inTransaction("Gagal menyimpan transaksi setoran sampah ke database.", conn -> {
            int idCustomer;
            String kodeMember;
            String namaMember;
            int currentSaldo;

            try (PreparedStatement lockStmt = conn.prepareStatement(lockSql)) {
                lockStmt.setString(1, c.getKodeMember());
                try (ResultSet rs = lockStmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException(
                                "Member " + c.getKodeMember() + " tidak ditemukan di database.");
                    }
                    idCustomer = rs.getInt("id_customer");
                    kodeMember = rs.getString("kode_member");
                    namaMember = rs.getString("nama");
                    currentSaldo = rs.getInt("saldo_poin");
                }
            }

            try {
                Math.addExact(currentSaldo, poin);
            } catch (ArithmeticException ex) {
                throw new IllegalArgumentException("Saldo poin member melampaui batas maksimum integer.");
            }

            try (PreparedStatement updStmt = conn.prepareStatement(updateCustomerSql)) {
                updStmt.setInt(1, poin);
                updStmt.setInt(2, idCustomer);
                if (updStmt.executeUpdate() != 1) {
                    throw new IllegalStateException("Gagal memperbarui saldo poin member.");
                }
            }

            try (PreparedStatement insStmt = conn.prepareStatement(insertTrxSql)) {
                insStmt.setInt(1, idCustomer);
                insStmt.setString(2, kodeMember);
                insStmt.setString(3, namaMember);
                insStmt.setInt(4, a.getIdAdmin());
                insStmt.setString(5, kategori);
                insStmt.setBigDecimal(6, beratDb);
                insStmt.setInt(7, poin);
                insStmt.setInt(8, rupiah);
                insStmt.setString(9, catatan);
                insStmt.executeUpdate();
            }

            recordAuditLog(
                    conn,
                    a,
                    "SETOR_SAMPAH",
                    kodeMember,
                    String.format(
                            Locale.US,
                            "Setor %s %.2f kg -> +%d pts (Rp %,d)",
                            kategori,
                            beratDb.doubleValue(),
                            poin,
                            rupiah));
            return null;
        });
    }

    public void catatTarik(Customer c, Admin a, int poin, String metode, String ket) {
        if (c == null) {
            throw new IllegalArgumentException("Member harus dipilih.");
        }
        requireValidAdmin(a);
        if (poin < Customer.MINIMAL_TARIK_POIN) {
            throw new IllegalArgumentException(
                    "Minimal penarikan adalah " + Customer.MINIMAL_TARIK_POIN + " poin.");
        }
        String normalizedMetode = (metode == null) ? "TUNAI" : metode.trim().toUpperCase(Locale.ROOT);
        if (!"TUNAI".equals(normalizedMetode) && !"E-WALLET".equals(normalizedMetode)) {
            throw new IllegalArgumentException("Metode tarik harus TUNAI atau E-WALLET.");
        }
        int rupiah;
        try {
            rupiah = Math.multiplyExact(poin, Customer.NILAI_RUPIAH_PER_POIN);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Nilai penarikan melebihi batas maksimum.");
        }

        String catatan = (ket == null || ket.isBlank()) ? normalizedMetode : ket.trim();

        String lockSql = "SELECT id_customer, kode_member, nama, saldo_poin, status_aktif, "
                + "(terakhir_setor IS NOT NULL AND terakhir_setor < (CURRENT_TIMESTAMP - (? * INTERVAL '1 day'))) "
                + "AS is_idle "
                + "FROM customer WHERE kode_member = ? FOR UPDATE";
        String updateCustomerSql = "UPDATE customer SET saldo_poin = saldo_poin - ? "
                + "WHERE id_customer = ? AND saldo_poin >= ?";
        String insertTrxSql = "INSERT INTO transaksi "
                + "(id_customer, kode_member_snapshot, nama_member_snapshot, id_admin, "
                + "jenis_transaksi, kategori_sampah, berat_kg, metode_tarik, poin, nilai_rupiah, keterangan) "
                + "VALUES (?, ?, ?, ?, 'TARIK', NULL, NULL, ?, ?, ?, ?)";

        inTransaction("Gagal memproses transaksi penarikan poin ke database.", conn -> {
            int idCustomer;
            String kodeMember;
            String namaMember;
            int currentSaldo;
            String statusAktif;
            boolean isIdle;

            try (PreparedStatement lockStmt = conn.prepareStatement(lockSql)) {
                lockStmt.setInt(1, Customer.BATAS_HARI_PASIF);
                lockStmt.setString(2, c.getKodeMember());
                try (ResultSet rs = lockStmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException(
                                "Member " + c.getKodeMember() + " tidak ditemukan di database.");
                    }
                    idCustomer = rs.getInt("id_customer");
                    kodeMember = rs.getString("kode_member");
                    namaMember = rs.getString("nama");
                    currentSaldo = rs.getInt("saldo_poin");
                    statusAktif = rs.getString("status_aktif");
                    isIdle = rs.getBoolean("is_idle");
                }
            }

            if (!"AKTIF".equalsIgnoreCase(statusAktif) || isIdle) {
                throw new IllegalArgumentException(
                        "Akun member berstatus NONAKTIF. Lakukan Setor Sampah untuk mengaktifkan kembali.");
            }
            if (currentSaldo < poin) {
                throw new IllegalArgumentException(
                        "Saldo poin tidak mencukupi (tersedia: " + currentSaldo + " pts).");
            }

            try (PreparedStatement updStmt = conn.prepareStatement(updateCustomerSql)) {
                updStmt.setInt(1, poin);
                updStmt.setInt(2, idCustomer);
                updStmt.setInt(3, poin);
                if (updStmt.executeUpdate() != 1) {
                    throw new IllegalStateException("Gagal memperbarui saldo poin member.");
                }
            }

            try (PreparedStatement insStmt = conn.prepareStatement(insertTrxSql)) {
                insStmt.setInt(1, idCustomer);
                insStmt.setString(2, kodeMember);
                insStmt.setString(3, namaMember);
                insStmt.setInt(4, a.getIdAdmin());
                insStmt.setString(5, normalizedMetode);
                insStmt.setInt(6, poin);
                insStmt.setInt(7, rupiah);
                insStmt.setString(8, catatan);
                insStmt.executeUpdate();
            }

            recordAuditLog(
                    conn,
                    a,
                    "TARIK_POIN",
                    kodeMember,
                    String.format(
                            Locale.US,
                            "Tarik %d pts (Rp %,d) via %s (%s)",
                            poin,
                            rupiah,
                            normalizedMetode,
                            catatan));
            return null;
        });
    }

    static String escapeLike(String raw) {
        return raw.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

    private static String sanitizeAndClamp(String raw, int maxLen, String fallback) {
        if (raw == null) {
            return fallback;
        }
        String cleaned = raw.replaceAll("[\\r\\n\\t]+", " ").trim();
        if (cleaned.isEmpty()) {
            return fallback;
        }
        return cleaned.length() > maxLen ? cleaned.substring(0, maxLen) : cleaned;
    }

    static void rollbackQuietly(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.rollback();
        } catch (SQLException ignored) {
            // Abaikan error saat rollback koneksi gagal
        }
    }
}
