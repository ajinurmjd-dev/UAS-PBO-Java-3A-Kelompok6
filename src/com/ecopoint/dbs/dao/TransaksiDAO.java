package com.ecopoint.dbs.dao;

import com.ecopoint.dbs.model.Admin;
import com.ecopoint.dbs.model.AuditLog;
import com.ecopoint.dbs.model.Customer;
import com.ecopoint.dbs.model.Sampah;
import com.ecopoint.dbs.model.Transaksi;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Data Access Object untuk ledger transaksi SETOR/TARIK (immutable) dan Audit Log admin.
 * Menggunakan data seed in-memory untuk pengujian GUI penuh sebelum integrasi JDBC PostgreSQL.
 */
public class TransaksiDAO {

    private static final List<Transaksi> TRANSACTIONS = new ArrayList<>();
    private static final List<AuditLog> AUDIT_LOGS = new ArrayList<>();
    private static int nextTransaksiId = 42;
    private static int nextLogId = 5;

    static {
        LocalDateTime now = LocalDateTime.now();
        TRANSACTIONS.add(new Transaksi(
                41, 1, "DBS-1024", "Nadia Putri", 1, "Admin Utama",
                "SETOR", "KERTAS", 5.0, null, 825, 8250,
                "Kardus dan kertas arsip (+10% bonus >=5kg)", now.minusDays(2).withHour(10).withMinute(24)));
        TRANSACTIONS.add(new Transaksi(
                40, 2, "DBS-1023", "Rizky Pratama", 1, "Admin Utama",
                "TARIK", null, 0.0, "E-WALLET", 1000, 10000,
                "DANA 0857 1192 0831", now.minusDays(2).withHour(9).withMinute(42)));
        TRANSACTIONS.add(new Transaksi(
                39, 4, "DBS-1018", "Siti Nurhaliza", 2, "Rani A.",
                "SETOR", "PLASTIK", 3.65, null, 1260, 12600,
                "Botol PET bersih terpilah", now.minusDays(3).withHour(15).withMinute(18)));
        TRANSACTIONS.add(new Transaksi(
                38, 5, "DBS-1015", "Dimas Saputra", 1, "Admin Utama",
                "SETOR", "LOGAM", 1.5, null, 900, 9000,
                "Kaleng aluminium dan besi", now.minusDays(5).withHour(11).withMinute(3)));

        AUDIT_LOGS.add(new AuditLog(
                4, 1, "Admin Utama", "SETOR_SAMPAH", "DBS-1024",
                "Transaksi #41 (+825 pts) diproses", now.minusDays(2).withHour(10).withMinute(25)));
        AUDIT_LOGS.add(new AuditLog(
                3, 1, "Admin Utama", "TARIK_POIN", "DBS-1023",
                "Penarikan 1.000 pts (Rp 10.000) via E-WALLET", now.minusDays(2).withHour(9).withMinute(43)));
        AUDIT_LOGS.add(new AuditLog(
                2, 2, "Rani A.", "UPDATE_MEMBER", "DBS-1018",
                "Nomor HP DBS-1018 diperbarui", now.minusDays(3).withHour(15).withMinute(20)));
        AUDIT_LOGS.add(new AuditLog(
                1, 1, "Admin Utama", "LOGIN_ADMIN", "SYSTEM",
                "Autentikasi PBKDF2 berhasil", now.minusDays(3).withHour(8).withMinute(5)));
    }

    public static void recordAuditLog(Admin admin, String aksi, String targetKodeMember, String detail) {
        int adminId = admin != null ? admin.getIdAdmin() : 1;
        String adminName = admin != null ? admin.getNamaAdmin() : "Admin Utama";
        AUDIT_LOGS.add(0, new AuditLog(
                nextLogId++,
                adminId,
                adminName,
                aksi,
                targetKodeMember,
                detail,
                LocalDateTime.now()));
    }

    public List<Transaksi> findAll(String filterJenis, String keyword) {
        String filter = filterJenis == null ? "" : filterJenis.trim().toUpperCase(Locale.ROOT);
        String kw = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);

        List<Transaksi> result = new ArrayList<>();
        for (Transaksi trx : TRANSACTIONS) {
            boolean matchesType = filter.isEmpty()
                    || "SEMUA TIPE".equals(filter)
                    || "SEMUA".equals(filter)
                    || trx.getJenisTransaksi().equalsIgnoreCase(filter);

            boolean matchesKeyword = kw.isEmpty()
                    || trx.getKodeMemberSnapshot().toLowerCase(Locale.ROOT).contains(kw)
                    || trx.getNamaMemberSnapshot().toLowerCase(Locale.ROOT).contains(kw)
                    || (trx.getKeterangan() != null && trx.getKeterangan().toLowerCase(Locale.ROOT).contains(kw))
                    || trx.getNamaAdmin().toLowerCase(Locale.ROOT).contains(kw);

            if (matchesType && matchesKeyword) {
                result.add(trx);
            }
        }
        return result;
    }

    public List<AuditLog> findAllLogs(String keyword) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        List<AuditLog> result = new ArrayList<>();
        for (AuditLog log : AUDIT_LOGS) {
            boolean matchesKeyword = kw.isEmpty()
                    || log.getAksi().toLowerCase(Locale.ROOT).contains(kw)
                    || log.getTargetKodeMember().toLowerCase(Locale.ROOT).contains(kw)
                    || log.getDetailAktivitas().toLowerCase(Locale.ROOT).contains(kw)
                    || log.getNamaAdmin().toLowerCase(Locale.ROOT).contains(kw);
            if (matchesKeyword) {
                result.add(log);
            }
        }
        return result;
    }

    /**
     * Mencatat transaksi setoran sampah secara polimorfik menggunakan referensi abstract class Sampah.
     */
    public void catatSetor(Customer c, Admin a, Sampah s, double berat, String ket) {
        if (c == null || s == null) {
            throw new IllegalArgumentException("Member dan jenis sampah harus dipilih.");
        }
        Customer target = CustomerDAO.findManagedByKode(c.getKodeMember());
        if (target == null) {
            target = c;
        }
        int poin = s.hitungPoin(berat);
        int rupiah;
        try {
            rupiah = Math.multiplyExact(poin, Customer.NILAI_RUPIAH_PER_POIN);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Nilai poin melebihi batas maksimum transaksi.");
        }
        target.tambahPoin(poin);

        String catatan = (ket == null || ket.isBlank())
                ? String.format(Locale.US, "%s %.2f kg", s.getNamaKategori(), berat)
                : ket.trim();

        int adminId = a != null ? a.getIdAdmin() : 1;
        String adminName = a != null ? a.getNamaAdmin() : "Admin Utama";

        Transaksi trx = new Transaksi(
                nextTransaksiId++,
                target.getIdCustomer(),
                target.getKodeMember(),
                target.getNama(),
                adminId,
                adminName,
                "SETOR",
                s.getNamaKategori(),
                berat,
                null,
                poin,
                rupiah,
                catatan,
                LocalDateTime.now());
        TRANSACTIONS.add(0, trx);

        recordAuditLog(
                a,
                "SETOR_SAMPAH",
                target.getKodeMember(),
                String.format(Locale.US, "Setor %s %.2f kg -> +%d pts (Rp %,d)",
                        s.getNamaKategori(), berat, poin, rupiah));
    }

    public void catatTarik(Customer c, Admin a, int poin, String metode, String ket) {
        if (c == null) {
            throw new IllegalArgumentException("Member harus dipilih.");
        }
        Customer target = CustomerDAO.findManagedByKode(c.getKodeMember());
        if (target == null) {
            target = c;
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
        target.tarikPoin(poin);
        String catatan = (ket == null || ket.isBlank()) ? normalizedMetode : ket.trim();

        int adminId = a != null ? a.getIdAdmin() : 1;
        String adminName = a != null ? a.getNamaAdmin() : "Admin Utama";

        Transaksi trx = new Transaksi(
                nextTransaksiId++,
                target.getIdCustomer(),
                target.getKodeMember(),
                target.getNama(),
                adminId,
                adminName,
                "TARIK",
                null,
                0.0,
                normalizedMetode,
                poin,
                rupiah,
                catatan,
                LocalDateTime.now());
        TRANSACTIONS.add(0, trx);

        recordAuditLog(
                a,
                "TARIK_POIN",
                target.getKodeMember(),
                String.format(Locale.US, "Tarik %d pts (Rp %,d) via %s (%s)",
                        poin, rupiah, normalizedMetode, catatan));
    }
}
