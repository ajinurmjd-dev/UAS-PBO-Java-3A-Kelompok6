package com.ecopoint.dbs.util;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * Pengelola tema Light/Dark otomatis berdasarkan waktu lokal sistem (06:00-17:59 Light,
 * 18:00-05:59 Dark) serta mode toggle manual (Auto / Light / Dark) dan palet warna UI.
 */
public final class ThemeManager {

    private static boolean currentDarkMode = false;
    private static String currentMode = "auto";
    private static BufferedImage cachedLogo;
    private static final Map<Integer, ImageIcon> LOGO_CACHE = new HashMap<>();

    private ThemeManager() {
    }

    /**
     * Menentukan dan menerapkan tema berdasarkan jam lokal saat ini.
     *
     * @return true jika mode gelap aktif, false jika mode terang aktif.
     */
    public static boolean applyByLocalTime() {
        currentMode = "auto";
        int hour = LocalTime.now().getHour();
        boolean isNight = (hour >= 18 || hour < 6);
        currentDarkMode = isNight;
        return isNight;
    }

    /**
     * Mengubah mode tema aplikasi ("auto", "light", atau "dark").
     */
    public static void setMode(String mode) {
        if (mode == null) {
            applyByLocalTime();
            return;
        }
        String normalized = mode.trim().toLowerCase();
        if ("dark".equals(normalized)) {
            currentMode = "dark";
            currentDarkMode = true;
        } else if ("light".equals(normalized)) {
            currentMode = "light";
            currentDarkMode = false;
        } else {
            applyByLocalTime();
        }
    }

    public static String getMode() {
        return currentMode;
    }

    /**
     * Mengubah tema aplikasi secara manual (Light atau Dark).
     */
    public static void setTheme(boolean isDark) {
        currentMode = isDark ? "dark" : "light";
        currentDarkMode = isDark;
    }

    public static boolean isDarkMode() {
        return currentDarkMode;
    }

    public static Color bg() {
        return currentDarkMode ? new Color(0x18191B) : new Color(0xF8FAFC);
    }

    public static Color sidebar() {
        return currentDarkMode ? new Color(0x131416) : new Color(0xF1F5F9);
    }

    public static Color card() {
        return currentDarkMode ? new Color(0x212226) : new Color(0xFFFFFF);
    }

    public static Color line() {
        return currentDarkMode ? new Color(0x32343A) : new Color(0xE2E8F0);
    }

    public static Color muted() {
        return currentDarkMode ? new Color(0x9EA2AC) : new Color(0x64748B);
    }

    public static Color text() {
        return currentDarkMode ? new Color(0xF3F4F6) : new Color(0x172033);
    }

    public static Color inputBg() {
        return currentDarkMode ? new Color(0x212226) : new Color(0xFFFFFF);
    }

    public static Color subtleBg() {
        return currentDarkMode ? new Color(0x1C1D20) : new Color(0xF8FAFC);
    }

    public static Color rose() {
        return currentDarkMode ? new Color(0xFB7B83) : new Color(0xE34F58);
    }

    public static Color roseSoft() {
        return currentDarkMode ? new Color(0x33202E) : new Color(0xFFF2F0);
    }

    public static Color green() {
        return currentDarkMode ? new Color(0x7BC765) : new Color(0x15803D);
    }

    public static Color greenSoft() {
        return currentDarkMode ? new Color(0x1C322A) : new Color(0xF1F9ED);
    }

    public static Color gold() {
        return currentDarkMode ? new Color(0xF8C84A) : new Color(0xB45309);
    }

    public static Color goldSoft() {
        return currentDarkMode ? new Color(0x2D2B22) : new Color(0xFFF9E8);
    }

    public static Color danger() {
        return currentDarkMode ? new Color(0xF87171) : new Color(0xDC2626);
    }

    public static Color dangerBorder() {
        return currentDarkMode ? new Color(0x5C2830) : new Color(0xFECACA);
    }

    public static Color selectedRowBg() {
        return currentDarkMode ? new Color(0x2A2C32) : new Color(0xFFF5F4);
    }

    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    /**
     * Memuat logo resmi EcoPoint dengan scaling halus dan fallback grafis jika file tidak ditemukan.
     */
    public static synchronized ImageIcon loadLogo(int size) {
        if (LOGO_CACHE.containsKey(size)) {
            return LOGO_CACHE.get(size);
        }
        BufferedImage source = getLogoSource();
        BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = scaled.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (source != null) {
            g2.drawImage(source.getScaledInstance(size, size, Image.SCALE_SMOOTH), 0, 0, size, size, null);
        } else {
            g2.setColor(rose());
            g2.fillOval(2, 2, size - 4, size - 4);
            g2.setColor(Color.WHITE);
            g2.setFont(font(Font.BOLD, Math.max(11, size / 3)));
            g2.drawString("EP", size / 4, (int) (size * 0.62));
        }
        g2.dispose();
        ImageIcon icon = new ImageIcon(scaled);
        LOGO_CACHE.put(size, icon);
        return icon;
    }

    private static BufferedImage getLogoSource() {
        if (cachedLogo != null) {
            return cachedLogo;
        }
        String[] candidates = {
            "assets/ecopoint-logo.png",
            "assets/logo.jpg",
            "d:/EcoPoint-DBS/assets/ecopoint-logo.png",
            "d:/EcoPoint-DBS/assets/logo.jpg"
        };
        for (String path : candidates) {
            File file = new File(path);
            if (file.exists()) {
                try {
                    cachedLogo = ImageIO.read(file);
                    if (cachedLogo != null) {
                        return cachedLogo;
                    }
                } catch (Exception ignored) {
                    // Coba kandidat path berikutnya
                }
            }
        }
        return null;
    }
}
