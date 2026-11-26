package com.ecopoint.dbs.model;

/**
 * Implementasi kategori sampah Kertas.
 * Tarif dasar 150 poin/kg dengan bonus +10% jika berat >= 5 kg.
 */
// inheritance dari abstract class Sampah untuk kategori sampah Kertas.
public class SampahKertas extends Sampah {

    private static final int POIN_PER_KG = 150;
    private static final double PERSENTASE_BONUS = 0.10;

    public SampahKertas() {
        super("KERTAS", POIN_PER_KG);
    }
// polymorphic method untuk memanggil fungsi menghitung poin sesuai kategori sampah Kertas.
    @Override
    public int hitungPoin(double beratKg) {
        return hitungPoinDenganBonus(beratKg, PERSENTASE_BONUS);
    }

    @Override
    public double getPersentaseBonus() {
        return PERSENTASE_BONUS;
    }
}
