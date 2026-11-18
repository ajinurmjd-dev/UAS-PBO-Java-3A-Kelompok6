package com.ecopoint.dbs.util;

import java.time.LocalTime;

/**
 * Pengelola tema Light/Dark otomatis berdasarkan waktu lokal sistem (06:00-17:59 Light,
 * 18:00-05:59 Dark) serta mode toggle manual untuk FlatLaf pada tahap GUI.
 */
public final class ThemeManager {

    private static boolean currentDarkMode = false;

    private ThemeManager() {
    }

    /**
     * Menentukan dan menerapkan tema berdasarkan jam lokal saat ini.
     *
     * @return true jika mode gelap aktif, false jika mode terang aktif.
     */
    public static boolean applyByLocalTime() {
        int hour = LocalTime.now().getHour();
        boolean isNight = (hour >= 18 || hour < 6);
        setTheme(isNight);
        return isNight;
    }

    /**
     * Mengubah tema aplikasi secara manual atau otomatis.
     * Integrasi FlatLightLaf / FlatDarkLaf akan dipasang setelah library FlatLaf ditambahkan ke lib/.
     */
    public static void setTheme(boolean isDark) {
        currentDarkMode = isDark;
    }

    public static boolean isDarkMode() {
        return currentDarkMode;
    }
}
