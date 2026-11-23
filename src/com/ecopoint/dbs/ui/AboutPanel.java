package com.ecopoint.dbs.ui;

import com.ecopoint.dbs.ui.UiFactory.AvatarBadge;
import com.ecopoint.dbs.ui.UiFactory.PillLabel;
import com.ecopoint.dbs.ui.UiFactory.RoundedPanel;
import com.ecopoint.dbs.util.ThemeManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Halaman Developer & Contributor (Menu 5) menampilkan logo, institusi UNSIKA,
 * dan daftar anggota kelompok pengembang EcoPoint.
 */
public class AboutPanel extends JPanel {

    private final List<JLabel> primaryLabels = new ArrayList<>();
    private final List<JLabel> mutedLabels = new ArrayList<>();
    private final List<JLabel> eyebrowLabels = new ArrayList<>();

    public AboutPanel() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        initComponents();
        applyTheme();
    }

    private void initComponents() {
        // 1. Hero Section
        JPanel hero = new JPanel();
        hero.setOpaque(false);
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBorder(new EmptyBorder(4, 0, 10, 0));

        JLabel logo = new JLabel(ThemeManager.loadLogo(72));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel eye = new JLabel("BANK SAMPAH DIGITAL");
        eye.setFont(ThemeManager.font(Font.BOLD, 11));
        eye.setAlignmentX(Component.CENTER_ALIGNMENT);
        eyebrowLabels.add(eye);

        JLabel title = new JLabel("EcoPoint");
        title.setFont(ThemeManager.font(Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        primaryLabels.add(title);

        JLabel desc = new JLabel(
                "<html><center>Platform pengelolaan bank sampah yang transparan, efisien, dan berkelanjutan<br>"
                        + "untuk menciptakan lingkungan yang lebih baik.</center></html>",
                SwingConstants.CENTER);
        desc.setFont(ThemeManager.font(Font.PLAIN, 12));
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);
        mutedLabels.add(desc);

        PillLabel verBadge = new PillLabel(
                "Versi 2.4.0  ·  Build 2025.05",
                ThemeManager::card,
                ThemeManager::muted,
                ThemeManager::line);
        verBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        hero.add(logo);
        hero.add(Box.createVerticalStrut(6));
        hero.add(eye);
        hero.add(Box.createVerticalStrut(2));
        hero.add(title);
        hero.add(Box.createVerticalStrut(4));
        hero.add(desc);
        hero.add(Box.createVerticalStrut(8));
        hero.add(verBadge);

        // 2. Institution Card
        RoundedPanel instCard = new RoundedPanel(14, ThemeManager::card, ThemeManager::line);
        instCard.setLayout(new BorderLayout(16, 0));
        instCard.setBorder(new EmptyBorder(12, 18, 12, 18));
        instCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));

        ImageIcon fakultasLogo = new ImageIcon("assets/logo-fasilkom.png");
        BufferedImage scaledFakultasLogo = new BufferedImage(52, 52, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = scaledFakultasLogo.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.drawImage(fakultasLogo.getImage(), 0, 0, 52, 52, null);
        graphics.dispose();
        JLabel uBadge = new JLabel(new ImageIcon(scaledFakultasLogo));

        JPanel instText = new JPanel();
        instText.setOpaque(false);
        instText.setLayout(new BoxLayout(instText, BoxLayout.Y_AXIS));
        JLabel instEye = new JLabel("DIKEMBANGKAN DI");
        instEye.setFont(ThemeManager.font(Font.BOLD, 10));
        eyebrowLabels.add(instEye);
        JLabel instTitle = new JLabel("Fakultas Ilmu Komputer");
        instTitle.setFont(ThemeManager.font(Font.BOLD, 17));
        primaryLabels.add(instTitle);
        JLabel instSub = new JLabel("Universitas Singaperbangsa Karawang");
        instSub.setFont(ThemeManager.font(Font.PLAIN, 12));
        mutedLabels.add(instSub);
        instText.add(instEye);
        instText.add(Box.createVerticalStrut(2));
        instText.add(instTitle);
        instText.add(instSub);

        JLabel rightTag = new JLabel(
                "<html><div style='text-align:right'><b>INFORMATIKA</b><br><span style='font-size:10px'>KARAWANG, JAWA BARAT</span></div></html>");
        rightTag.setFont(ThemeManager.font(Font.PLAIN, 12));
        mutedLabels.add(rightTag);

        instCard.add(uBadge, BorderLayout.WEST);
        instCard.add(instText, BorderLayout.CENTER);
        instCard.add(rightTag, BorderLayout.EAST);

        // 3. Contributors Header
        JPanel secHead = new JPanel(new BorderLayout());
        secHead.setOpaque(false);
        secHead.setBorder(new EmptyBorder(12, 0, 8, 0));
        secHead.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JPanel shLeft = new JPanel();
        shLeft.setOpaque(false);
        shLeft.setLayout(new BoxLayout(shLeft, BoxLayout.Y_AXIS));
        JLabel shEye = new JLabel("TIM DI BALIK ECOPOINT");
        shEye.setFont(ThemeManager.font(Font.BOLD, 10));
        eyebrowLabels.add(shEye);
        JLabel shTitle = new JLabel("Developer & Contributor");
        shTitle.setFont(ThemeManager.font(Font.BOLD, 17));
        primaryLabels.add(shTitle);
        shLeft.add(shEye);
        shLeft.add(Box.createVerticalStrut(2));
        shLeft.add(shTitle);

        JLabel shRight = new JLabel("Kolaborasi mahasiswa untuk digitalisasi bank sampah.");
        shRight.setFont(ThemeManager.font(Font.PLAIN, 12));
        mutedLabels.add(shRight);
        secHead.add(shLeft, BorderLayout.WEST);
        secHead.add(shRight, BorderLayout.EAST);

        // 4. Three Contributor Cards
        JPanel grid = new JPanel(new GridLayout(1, 3, 14, 0));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 182));

        grid.add(buildContributorCard(
                "MA", "Muhammad Aji Nur Majid", "2510631250037", "Lead Developer",
                new Color(0xDF5057), new Color(0xEE756E), ThemeManager::roseSoft, ThemeManager::rose));
        grid.add(buildContributorCard(
                "SH", "Savina Hayati Ramadhani", "2510631250046", "UI/UX & QA Engineer",
                new Color(0x4C9B3A), new Color(0x74C45D), ThemeManager::greenSoft, ThemeManager::green));
        grid.add(buildContributorCard(
                "LB", "Line Budiarti", "2510631250007", "Database & Documentation",
                new Color(0xD97706), new Color(0xF59E0B), ThemeManager::goldSoft, ThemeManager::gold));

        // 5. Footer
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(10, 4, 4, 4));
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JLabel fLeft = new JLabel("EcoPoint - Data Bank Sampah · Fakultas Ilmu Komputer UNSIKA");
        fLeft.setFont(ThemeManager.font(Font.PLAIN, 11));
        mutedLabels.add(fLeft);
        JLabel fRight = new JLabel("Java Swing · PostgreSQL · PBO");
        fRight.setFont(ThemeManager.font(Font.PLAIN, 11));
        mutedLabels.add(fRight);
        footer.add(fLeft, BorderLayout.WEST);
        footer.add(fRight, BorderLayout.EAST);

        add(hero);
        add(instCard);
        add(secHead);
        add(grid);
        add(footer);
        add(Box.createVerticalGlue());
    }

    private JPanel buildContributorCard(
            String initials,
            String name,
            String npm,
            String role,
            Color avStart,
            Color avEnd,
            java.util.function.Supplier<Color> badgeBg,
            java.util.function.Supplier<Color> badgeFg) {
        RoundedPanel card = new RoundedPanel(14, ThemeManager::card, ThemeManager::line);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        AvatarBadge avatar = new AvatarBadge(initials, 44, avStart, avEnd);
        PillLabel roleBadge = new PillLabel(role, badgeBg, badgeFg, null);
        topRow.add(avatar, BorderLayout.WEST);
        topRow.add(UiFactory.wrapPill(roleBadge), BorderLayout.EAST);

        JLabel nameLbl = new JLabel(name);
        nameLbl.setFont(ThemeManager.font(Font.BOLD, 14));
        primaryLabels.add(nameLbl);

        JLabel npmLbl = new JLabel("NPM " + npm);
        npmLbl.setFont(ThemeManager.font(Font.PLAIN, 12));
        mutedLabels.add(npmLbl);

        JLabel facLbl = new JLabel("Fakultas Ilmu Komputer · UNSIKA");
        facLbl.setFont(ThemeManager.font(Font.PLAIN, 11));
        mutedLabels.add(facLbl);

        topRow.setAlignmentX(LEFT_ALIGNMENT);
        nameLbl.setAlignmentX(LEFT_ALIGNMENT);
        npmLbl.setAlignmentX(LEFT_ALIGNMENT);
        facLbl.setAlignmentX(LEFT_ALIGNMENT);

        card.add(topRow);
        card.add(Box.createVerticalStrut(18));
        card.add(nameLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(npmLbl);
        card.add(Box.createVerticalGlue());
        card.add(facLbl);
        return card;
    }

    public void applyTheme() {
        for (JLabel lbl : primaryLabels) {
            lbl.setForeground(ThemeManager.text());
        }
        for (JLabel lbl : mutedLabels) {
            lbl.setForeground(ThemeManager.muted());
        }
        for (JLabel lbl : eyebrowLabels) {
            lbl.setForeground(ThemeManager.rose());
        }
        repaint();
    }
}
