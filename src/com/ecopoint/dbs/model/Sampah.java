package com.ecopoint.dbs.model;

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
     * Memastikan berat sampah bernilai valid sebelum perhitungan poin.
     */
    protected void validasiBerat(double beratKg) {
        if (Double.isNaN(beratKg) || Double.isInfinite(beratKg) || beratKg <= 0) {
            throw new IllegalArgumentException("Berat sampah harus lebih dari 0 kg.");
        }
        if (beratKg > MAKS_BERAT_KG) {
            throw new IllegalArgumentException(
                    "Berat sampah maksimal " + (int) MAKS_BERAT_KG + " kg per transaksi.");
        }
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
