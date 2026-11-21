package com.ecopoint.dbs.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Abstract base class untuk kategori sampah pada sistem EcoPoint.
 * Menerapkan pilar Abstraction dan menjadi kontrak Polymorphism untuk konversi poin.
 */
public abstract class Sampah {

    public static final double BATAS_BERAT_BONUS_KG = 5.0;
    public static final double MAKS_BERAT_KG = 100_000.0;

    private final String namaKategori;
    private final int poinPerKg;

    protected Sampah(String namaKategori, int poinPerKg) {
        if (namaKategori == null || namaKategori.isBlank()) {
            throw new IllegalArgumentException("Nama kategori sampah tidak boleh kosong.");
        }
        if (poinPerKg <= 0) {
            throw new IllegalArgumentException("Poin per kg harus lebih dari 0.");
        }
        this.namaKategori = namaKategori;
        this.poinPerKg = poinPerKg;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public int getPoinPerKg() {
        return poinPerKg;
    }

    /**
     * Memvalidasi dan menormalisasi berat sampah ke skala NUMERIC(10, 2) sebelum perhitungan poin.
     */
    public static BigDecimal normalisasiBerat(double beratKg) {
        if (Double.isNaN(beratKg) || Double.isInfinite(beratKg) || beratKg <= 0) {
            throw new IllegalArgumentException("Berat sampah harus lebih dari 0 kg.");
        }
        if (beratKg > MAKS_BERAT_KG) {
            throw new IllegalArgumentException(
                    "Berat sampah maksimal " + (int) MAKS_BERAT_KG + " kg per transaksi.");
        }
        BigDecimal rounded = BigDecimal.valueOf(beratKg).setScale(2, RoundingMode.HALF_UP);
        if (rounded.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Berat minimal adalah 0.01 kg.");
        }
        return rounded;
    }

    /**
     * Memastikan berat sampah bernilai valid sebelum perhitungan poin.
     */
    protected void validasiBerat(double beratKg) {
        normalisasiBerat(beratKg);
    }

    protected int hitungPoinDenganBonus(double beratKg, double persentaseBonus) {
        BigDecimal beratDb = normalisasiBerat(beratKg);
        BigDecimal poinDasar = beratDb.multiply(BigDecimal.valueOf(poinPerKg));
        if (beratDb.compareTo(BigDecimal.valueOf(BATAS_BERAT_BONUS_KG)) >= 0) {
            BigDecimal pengali = BigDecimal.ONE.add(BigDecimal.valueOf(persentaseBonus));
            return poinDasar.multiply(pengali).setScale(0, RoundingMode.HALF_UP).intValueExact();
        }
        return poinDasar.setScale(0, RoundingMode.HALF_UP).intValueExact();
    }

    /**
     * Menghitung total poin berdasarkan berat sampah (kg) dan aturan bonus tiap kategori.
     */
    public abstract int hitungPoin(double beratKg);

    /**
     * Mengembalikan persentase bonus untuk setoran >= BATAS_BERAT_BONUS_KG (misal 0.10 untuk 10%).
     */
    public abstract double getPersentaseBonus();
}
