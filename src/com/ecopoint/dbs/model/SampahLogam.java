package com.ecopoint.dbs.model;

/**
 * Implementasi kategori sampah Logam.
 * Tarif dasar 600 poin/kg dengan bonus +5% jika berat >= 5 kg.
 */
public class SampahLogam extends Sampah {

    private static final int POIN_PER_KG = 600;
    private static final double PERSENTASE_BONUS = 0.05;

    public SampahLogam() {
        super("LOGAM", POIN_PER_KG);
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
