package com.ecopoint.dbs.model;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Model data Member (Customer) pada EcoPoint DBS.
 * Menerapkan Encapsulation ketat: kodeMember, nama, dan saldoPoin tidak memiliki setter bebas
 * untuk mencegah manipulasi manual di luar transaksi SETOR/TARIK.
 */
public class Customer {

    public static final int BATAS_HARI_PASIF = 90;
    public static final int MINIMAL_TARIK_POIN = 1000;
    public static final int NILAI_RUPIAH_PER_POIN = 10;

    private int idCustomer;
    private final String kodeMember;
    private final String nama;
    private String noHp;
    private String statusAktif;
    private int saldoPoin;
    private LocalDateTime terakhirSetor;
    private final LocalDateTime tanggalDaftar;

    /**
     * Constructor untuk registrasi member baru.
     */
    public Customer(String kodeMember, String nama, String noHp) {
        if (kodeMember == null || kodeMember.isBlank()) {
            throw new IllegalArgumentException("Kode member tidak boleh kosong.");
        }
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama member tidak boleh kosong.");
        }
        this.kodeMember = kodeMember.trim();
        this.nama = nama.trim();
        setNoHp(noHp);
        this.statusAktif = "AKTIF";
        this.saldoPoin = 0;
        this.terakhirSetor = LocalDateTime.now();
        this.tanggalDaftar = LocalDateTime.now();
    }

    /**
     * Constructor untuk hidrasi data member dari database.
     */
    public Customer(
            int idCustomer,
            String kodeMember,
            String nama,
            String noHp,
            String statusAktif,
            int saldoPoin,
            LocalDateTime terakhirSetor,
            LocalDateTime tanggalDaftar) {
        if (kodeMember == null || kodeMember.isBlank()) {
            throw new IllegalArgumentException("Kode member tidak boleh kosong.");
        }
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama member tidak boleh kosong.");
        }
        if (saldoPoin < 0) {
            throw new IllegalArgumentException("Saldo poin tidak boleh negatif.");
        }
        this.idCustomer = idCustomer;
        this.kodeMember = kodeMember.trim();
        this.nama = nama.trim();
        setNoHp(noHp);
        setStatusAktif(statusAktif);
        this.saldoPoin = saldoPoin;
        this.terakhirSetor = terakhirSetor;
        this.tanggalDaftar = tanggalDaftar;
    }

    public int getIdCustomer() {
        return idCustomer;
    }

    public String getKodeMember() {
        return kodeMember;
    }

    public String getNama() {
        return nama;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || noHp.isBlank()) {
            throw new IllegalArgumentException("Nomor HP tidak boleh kosong.");
        }
        this.noHp = noHp.trim();
    }

    public String getStatusAktif() {
        return statusAktif;
    }

    public void setStatusAktif(String statusAktif) {
        if (statusAktif == null) {
            throw new IllegalArgumentException("Status member tidak boleh null.");
        }
        String normalized = statusAktif.trim().toUpperCase();
        if ("PASIF".equals(normalized)) {
            normalized = "NONAKTIF";
        }
        if (!"AKTIF".equals(normalized) && !"NONAKTIF".equals(normalized)) {
            throw new IllegalArgumentException("Status member harus AKTIF atau NONAKTIF.");
        }
        this.statusAktif = normalized;
    }

    public int getSaldoPoin() {
        return saldoPoin;
    }

    public LocalDateTime getTerakhirSetor() {
        return terakhirSetor;
    }

    public LocalDateTime getTanggalDaftar() {
        return tanggalDaftar;
    }

    /**
     * Menghitung status keaktifan otomatis berdasarkan selisih hari sejak setoran terakhir.
     */
    public String getStatusOtomatis() {
        if (terakhirSetor != null) {
            long idleDays = ChronoUnit.DAYS.between(terakhirSetor, LocalDateTime.now());
            if (idleDays > BATAS_HARI_PASIF) {
                return "NONAKTIF";
            }
        }
        return statusAktif;
    }

    /**
     * Menambahkan poin dari hasil penimbangan sampah dan memperbarui status menjadi AKTIF.
     */
    public void tambahPoin(int poin) {
        if (poin <= 0) {
            throw new IllegalArgumentException("Jumlah poin setoran harus lebih dari 0.");
        }
        this.saldoPoin += poin;
        this.terakhirSetor = LocalDateTime.now();
        this.statusAktif = "AKTIF";
    }

    /**
     * Menarik poin member dengan validasi minimal penarikan dan kecukupan saldo.
     */
    public void tarikPoin(int poin) {
        if (poin < MINIMAL_TARIK_POIN) {
            throw new IllegalArgumentException(
                    "Penarikan minimal " + MINIMAL_TARIK_POIN + " poin.");
        }
        if (poin > saldoPoin) {
            throw new IllegalArgumentException("Saldo poin member tidak mencukupi.");
        }
        this.saldoPoin -= poin;
    }

    @Override
    public String toString() {
        return kodeMember + " - " + nama;
    }
}
