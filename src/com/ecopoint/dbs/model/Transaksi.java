package com.ecopoint.dbs.model;

import java.time.LocalDateTime;

/**
 * Model ledger transaksi (immutable) untuk mencatat aktivitas SETOR sampah dan TARIK poin.
 * Menyimpan snapshot kode & nama member agar pembukuan tetap utuh meski member dihapus.
 */
public class Transaksi {

    private final int idTransaksi;
    private final Integer idCustomer;
    private final String kodeMemberSnapshot;
    private final String namaMemberSnapshot;
    private final int idAdmin;
    private final String namaAdmin;
    private final String jenisTransaksi;
    private final String kategoriSampah;
    private final double beratKg;
    private final String metodeTarik;
    private final int poin;
    private final int nilaiRupiah;
    private final String keterangan;
    private final LocalDateTime tanggal;

    public Transaksi(
            int idTransaksi,
            Integer idCustomer,
            String kodeMemberSnapshot,
            String namaMemberSnapshot,
            int idAdmin,
            String namaAdmin,
            String jenisTransaksi,
            String kategoriSampah,
            double beratKg,
            String metodeTarik,
            int poin,
            int nilaiRupiah,
            String keterangan,
            LocalDateTime tanggal) {
        this.idTransaksi = idTransaksi;
        this.idCustomer = idCustomer;
        this.kodeMemberSnapshot = kodeMemberSnapshot;
        this.namaMemberSnapshot = namaMemberSnapshot;
        this.idAdmin = idAdmin;
        this.namaAdmin = namaAdmin;
        this.jenisTransaksi = jenisTransaksi;
        this.kategoriSampah = kategoriSampah;
        this.beratKg = beratKg;
        this.metodeTarik = metodeTarik;
        this.poin = poin;
        this.nilaiRupiah = nilaiRupiah;
        this.keterangan = keterangan;
        this.tanggal = tanggal;
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public Integer getIdCustomer() {
        return idCustomer;
    }

    public String getKodeMemberSnapshot() {
        return kodeMemberSnapshot;
    }

    public String getNamaMemberSnapshot() {
        return namaMemberSnapshot;
    }

    public int getIdAdmin() {
        return idAdmin;
    }

    public String getNamaAdmin() {
        return namaAdmin;
    }

    public String getJenisTransaksi() {
        return jenisTransaksi;
    }

    public String getKategoriSampah() {
        return kategoriSampah;
    }

    public double getBeratKg() {
        return beratKg;
    }

    public String getMetodeTarik() {
        return metodeTarik;
    }

    public int getPoin() {
        return poin;
    }

    public int getNilaiRupiah() {
        return nilaiRupiah;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }
}
