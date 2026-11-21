package com.ecopoint.dbs.model;

/**
 * Implementasi kategori sampah Plastik.
 * Tarif dasar 300 poin/kg dengan bonus +15% jika berat >= 5 kg.
 */
public class SampahPlastik extends Sampah {

    private static final int POIN_PER_KG = 300;
    private static final double PERSENTASE_BONUS = 0.15;

    public SampahPlastik() {
        super("PLASTIK", POIN_PER_KG);
    }

    @Override
    public int hitungPoin(double beratKg) {
        return hitungPoinDenganBonus(beratKg, PERSENTASE_BONUS);
    }

    @Override
    public double getPersentaseBonus() {
        return PERSENTASE_BONUS;
    }
}
