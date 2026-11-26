package com.ecopoint.dbs.model;

/**
 * Implementasi kategori sampah Plastik.
 * Tarif dasar 300 poin/kg dengan bonus +15% jika berat >= 5 kg.
 */

//inheritance dari abstract class Sampah untuk kategori sampah Plastik.
public class SampahPlastik extends Sampah {

    //enkapsulasi private untuk mencegah subclass mengubah tarif dasar dan persentase bonus.
    private static final int POIN_PER_KG = 300;
    private static final double PERSENTASE_BONUS = 0.15;

    public SampahPlastik() {
        super("PLASTIK", POIN_PER_KG);
    }

    //polymorphic method untuk memanggil fungsi menghitung poin sesuai kategori sampah Plastik.
    @Override
    public int hitungPoin(double beratKg) {
        return hitungPoinDenganBonus(beratKg, PERSENTASE_BONUS);
    }

    //polymorphic method untuk mengembalikan persentase bonus sesuai kategori sampah.
    @Override
    public double getPersentaseBonus() {
        return PERSENTASE_BONUS;
    }
}
