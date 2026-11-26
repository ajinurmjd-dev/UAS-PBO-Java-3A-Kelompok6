package com.ecopoint.dbs.model;

import java.time.LocalDateTime;

/**
 * Model data Member (Customer) pada EcoPoint.
 * Menerapkan Encapsulation ketat: kodeMember, nama, dan saldoPoin tidak memiliki setter bebas
 * untuk mencegah manipulasi manual di luar transaksi SETOR/TARIK.
 */
public class Customer {

    public static final int BATAS_HARI_PASIF = 90;
    public static final int MINIMAL_TARIK_POIN = 1000;
    public static final int NILAI_RUPIAH_PER_POIN = 10;

    //encapsulasi private untuk mencegah manipulasi langsung di luar transaksi SETOR/TARIK.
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
        String trimmedKode = kodeMember.trim();
        String trimmedNama = nama.trim();
        if (trimmedKode.length() > 20) {
            throw new IllegalArgumentException("Kode member maksimal 20 karakter.");
        }
        if (trimmedNama.length() > 100) {
            throw new IllegalArgumentException("Nama member maksimal 100 karakter.");
        }
        this.kodeMember = trimmedKode;
        this.nama = trimmedNama;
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
        String trimmedKode = kodeMember.trim();
        String trimmedNama = nama.trim();
        if (trimmedKode.length() > 20) {
            throw new IllegalArgumentException("Kode member maksimal 20 karakter.");
        }
        if (trimmedNama.length() > 100) {
            throw new IllegalArgumentException("Nama member maksimal 100 karakter.");
        }
        this.kodeMember = trimmedKode;
        this.nama = trimmedNama;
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
        String trimmed = noHp.trim();
        String digits = trimmed.replaceAll("[^0-9]", "");
        if (digits.length() < 9 || digits.length() > 15 || trimmed.length() > 20) {
            throw new IllegalArgumentException("Nomor HP harus berisi 9-15 digit (maksimal 20 karakter).");
        }
        this.noHp = trimmed;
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
        if (terakhirSetor != null
                && terakhirSetor.isBefore(LocalDateTime.now().minusDays(BATAS_HARI_PASIF))) {
            return "NONAKTIF";
        }
        return statusAktif;
    }

    /**
     * Menambahkan poin dari hasil penimbangan sampah dan memperbarui status menjadi AKTIF.
     */
    public void tambahPoin(int poin) {
        if (poin <= 0) {
            throw new IllegalArgumentException("Jumlah poin setoran terlalu kecil atau tidak valid.");
        }
        try {
            this.saldoPoin = Math.addExact(this.saldoPoin, poin);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Saldo poin melebihi batas maksimum sistem.");
        }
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
