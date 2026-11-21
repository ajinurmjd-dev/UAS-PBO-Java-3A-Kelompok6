package com.ecopoint.dbs.dao;

import com.ecopoint.dbs.model.Admin;
import com.ecopoint.dbs.model.Customer;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Data Access Object untuk manajemen data Member (Customer) & sinkronisasi status berbasis waktu.
 * Menggunakan data seed in-memory untuk pengujian GUI penuh sebelum integrasi JDBC PostgreSQL.
 */
public class CustomerDAO {

    private static final List<Customer> CUSTOMERS = new ArrayList<>();
    private static int nextCustomerId = 6;
    private static int nextKodeNumber = 1025;

    static {
        LocalDateTime now = LocalDateTime.now();
        CUSTOMERS.add(new Customer(
                1, "DBS-1024", "Nadia Putri", "0812 8840 1294", "AKTIF", 2430,
                now.minusDays(6), now.minusMonths(10)));
        CUSTOMERS.add(new Customer(
                2, "DBS-1023", "Rizky Pratama", "0857 1192 0831", "AKTIF", 1850,
                now.minusDays(10), now.minusMonths(9)));
        CUSTOMERS.add(new Customer(
                3, "DBS-1021", "Fajar Ramadhan", "0813 9931 4022", "NONAKTIF", 437,
                now.minusDays(121), now.minusMonths(14)));
        CUSTOMERS.add(new Customer(
                4, "DBS-1018", "Siti Nurhaliza", "0896 2201 8845", "AKTIF", 3210,
                now.minusDays(19), now.minusMonths(11)));
        CUSTOMERS.add(new Customer(
                5, "DBS-1015", "Dimas Saputra", "0821 6204 3381", "AKTIF", 980,
                now.minusDays(27), now.minusMonths(8)));
    }

    public List<Customer> findAll(String keyword) {
        syncInactiveMembers(Customer.BATAS_HARI_PASIF);
        String kw = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        List<Customer> result = new ArrayList<>();
        for (Customer c : CUSTOMERS) {
            if (kw.isEmpty()
                    || c.getKodeMember().toLowerCase(Locale.ROOT).contains(kw)
                    || c.getNama().toLowerCase(Locale.ROOT).contains(kw)
                    || c.getNoHp().toLowerCase(Locale.ROOT).contains(kw)) {
                result.add(copyOf(c));
            }
        }
        return result;
    }

    static Customer findManagedByKode(String kodeMember) {
        if (kodeMember == null) {
            return null;
        }
        for (Customer c : CUSTOMERS) {
            if (c.getKodeMember().equals(kodeMember)) {
                return c;
            }
        }
        return null;
    }

    private static Customer copyOf(Customer c) {
        return new Customer(
                c.getIdCustomer(),
                c.getKodeMember(),
                c.getNama(),
                c.getNoHp(),
                c.getStatusAktif(),
                c.getSaldoPoin(),
                c.getTerakhirSetor(),
                c.getTanggalDaftar());
    }

    private static String normalizePhoneDigits(String phone) {
        return phone == null ? "" : phone.replaceAll("[^0-9]", "");
    }

    public int syncInactiveMembers(int maxIdleDays) {
        int updated = 0;
        LocalDateTime now = LocalDateTime.now();
        for (Customer c : CUSTOMERS) {
            if (c.getTerakhirSetor() != null) {
                long idleDays = ChronoUnit.DAYS.between(c.getTerakhirSetor(), now);
                if (idleDays > maxIdleDays && !"NONAKTIF".equals(c.getStatusAktif())) {
                    c.setStatusAktif("NONAKTIF");
                    updated++;
                }
            }
        }
        return updated;
    }

    public String generateKodeMember() {
        return "DBS-" + nextKodeNumber;
    }

    public void insert(Customer c, Admin a) {
        if (c == null) {
            throw new IllegalArgumentException("Data member tidak boleh kosong.");
        }
        String candidateDigits = normalizePhoneDigits(c.getNoHp());
        for (Customer existing : CUSTOMERS) {
            if (normalizePhoneDigits(existing.getNoHp()).equals(candidateDigits)) {
                throw new IllegalArgumentException("Nomor HP sudah terdaftar pada member lain.");
            }
        }
        Customer saved = new Customer(
                nextCustomerId++,
                c.getKodeMember(),
                c.getNama(),
                c.getNoHp(),
                c.getStatusAktif(),
                c.getSaldoPoin(),
                c.getTerakhirSetor(),
                c.getTanggalDaftar());
        nextKodeNumber++;
        CUSTOMERS.add(0, saved);
        TransaksiDAO.recordAuditLog(
                a,
                "REGISTER",
                saved.getKodeMember(),
                "Registrasi member baru: " + saved.getNama() + " (" + saved.getNoHp() + ")");
    }

    public void updateNoHpAndStatus(Customer c, Admin a) {
        if (c == null) {
            throw new IllegalArgumentException("Member tidak ditemukan.");
        }
        String candidateDigits = normalizePhoneDigits(c.getNoHp());
        for (Customer existing : CUSTOMERS) {
            if (!existing.getKodeMember().equals(c.getKodeMember())
                    && normalizePhoneDigits(existing.getNoHp()).equals(candidateDigits)) {
                throw new IllegalArgumentException("Nomor HP sudah digunakan member lain.");
            }
        }
        Customer existing = findManagedByKode(c.getKodeMember());
        if (existing == null) {
            throw new IllegalArgumentException("Member " + c.getKodeMember() + " tidak ditemukan.");
        }
        if ("AKTIF".equalsIgnoreCase(c.getStatusAktif())
                && existing.getTerakhirSetor() != null
                && ChronoUnit.DAYS.between(existing.getTerakhirSetor(), LocalDateTime.now())
                        > Customer.BATAS_HARI_PASIF) {
            throw new IllegalArgumentException(
                    "Member pasif > "
                            + Customer.BATAS_HARI_PASIF
                            + " hari tidak menyetor. Lakukan Setor Sampah untuk mengaktifkan kembali.");
        }
        String oldHp = existing.getNoHp();
        existing.setNoHp(c.getNoHp());
        existing.setStatusAktif(c.getStatusAktif());
        TransaksiDAO.recordAuditLog(
                a,
                "UPDATE_MEMBER",
                existing.getKodeMember(),
                "Update No HP (" + oldHp + " -> " + existing.getNoHp() + ") & status "
                        + existing.getStatusAktif());
    }

    public void deleteWithAudit(Customer c, Admin a, String alasan) {
        if (c == null) {
            throw new IllegalArgumentException("Member tidak ditemukan.");
        }
        if (alasan == null || alasan.isBlank()) {
            throw new IllegalArgumentException("Alasan penghapusan wajib diisi.");
        }
        Iterator<Customer> it = CUSTOMERS.iterator();
        while (it.hasNext()) {
            Customer existing = it.next();
            if (existing.getKodeMember().equals(c.getKodeMember())) {
                it.remove();
                TransaksiDAO.recordAuditLog(
                        a,
                        "DELETE_MEMBER",
                        existing.getKodeMember(),
                        String.format(
                                "Hapus permanen member %s | Sisa poin hangus: %d pts | Alasan: %s",
                                existing.getNama(), existing.getSaldoPoin(), alasan.trim()));
                return;
            }
        }
        throw new IllegalArgumentException("Member " + c.getKodeMember() + " tidak ditemukan.");
    }
}
