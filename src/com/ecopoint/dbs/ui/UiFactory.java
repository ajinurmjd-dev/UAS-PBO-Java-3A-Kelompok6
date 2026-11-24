package com.ecopoint.dbs.ui;

import com.ecopoint.dbs.util.ThemeManager;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Kumpulan komponen Swing kustom dengan rendering halus (rounded card, gradient, pill badge)
 * agar tampilan desktop mendekati mockup Figma dan responsif terhadap mode Light/Dark.
 */
public final class UiFactory {

    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");

    private UiFactory() {
    }

    public static String formatNumber(long value) {
        return NumberFormat.getIntegerInstance(ID_LOCALE).format(value);
    }

    public static String initials(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "MB";
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.ROOT);
        }
        return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase(Locale.ROOT);
    }

    /**
     * Panel dengan sudut membulat dan warna background/border dinamis mengikuti ThemeManager.
     */
    public static class RoundedPanel extends JPanel {
        private final int arc;
        private Supplier<Color> bgSupplier;
        private Supplier<Color> borderSupplier;
        private Color gradStart;
        private Color gradEnd;

        public RoundedPanel(int arc, Supplier<Color> bgSupplier, Supplier<Color> borderSupplier) {
            this.arc = arc;
            this.bgSupplier = bgSupplier;
            this.borderSupplier = borderSupplier;
            setOpaque(false);
        }

        public RoundedPanel(int arc, Color gradStart, Color gradEnd) {
            this.arc = arc;
            this.gradStart = gradStart;
            this.gradEnd = gradEnd;
            setOpaque(false);
        }

        public void setGradient(Color gradStart, Color gradEnd) {
            this.gradStart = gradStart;
            this.gradEnd = gradEnd;
            repaint();
        }

        public void setColors(Supplier<Color> bgSupplier, Supplier<Color> borderSupplier) {
            this.bgSupplier = bgSupplier;
            this.borderSupplier = borderSupplier;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            int w = Math.max(4, getWidth() - 3);
            int h = Math.max(4, getHeight() - 3);

            if (gradStart != null && gradEnd != null) {
                g2.setPaint(new GradientPaint(1, 1, gradStart, w, h, gradEnd));
                g2.fillRoundRect(1, 1, w, h, arc, arc);
            } else if (bgSupplier != null) {
                g2.setColor(bgSupplier.get());
                g2.fillRoundRect(1, 1, w, h, arc, arc);
            }

            if (borderSupplier != null) {
                g2.setColor(borderSupplier.get());
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(1, 1, w, h, arc, arc);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Tombol utama dengan latar gradasi coral-maroon membulat.
     */
    public static class GradientButton extends JButton {
        private final int arc;
        private Color startColor;
        private Color endColor;
        private boolean hovered = false;

        public GradientButton(String text, int arc, Color startColor, Color endColor) {
            super(text);
            this.arc = arc;
            this.startColor = startColor;
            this.endColor = endColor;
            setForeground(Color.WHITE);
            setFont(ThemeManager.font(Font.BOLD, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 16, 9, 16));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setGradientColors(Color startColor, Color endColor) {
            this.startColor = startColor;
            this.endColor = endColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (!isEnabled()) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.48f));
            } else if (hovered) {
                g2.setPaint(new GradientPaint(0, 0, startColor.darker(), getWidth(), getHeight(), endColor));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
                g2.dispose();
                super.paintComponent(g);
                return;
            }
            g2.setPaint(new GradientPaint(0, 0, startColor, getWidth(), getHeight(), endColor));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Tombol sekunder berbingkai halus yang mengikuti tema Light/Dark.
     */
    public static class OutlineButton extends JButton {
        private final int arc;
        private Supplier<Color> fgSupplier;
        private Supplier<Color> bgSupplier;
        private Supplier<Color> borderSupplier;
        private boolean hovered = false;

        public OutlineButton(
                String text,
                int arc,
                Supplier<Color> fgSupplier,
                Supplier<Color> bgSupplier,
                Supplier<Color> borderSupplier) {
            super(text);
            this.arc = arc;
            this.fgSupplier = fgSupplier;
            this.bgSupplier = bgSupplier;
            this.borderSupplier = borderSupplier;
            setFont(ThemeManager.font(Font.BOLD, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 14, 8, 14));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setSuppliers(
                Supplier<Color> fgSupplier,
                Supplier<Color> bgSupplier,
                Supplier<Color> borderSupplier) {
            this.fgSupplier = fgSupplier;
            this.bgSupplier = bgSupplier;
            this.borderSupplier = borderSupplier;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            setForeground(fgSupplier.get());
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            Color baseBg = bgSupplier.get();
            if (hovered && isEnabled()) {
                baseBg = ThemeManager.isDarkMode() ? baseBg.brighter() : new Color(0xF1F5F9);
            }
            if (!isEnabled()) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
            }
            int w = Math.max(4, getWidth() - 3);
            int h = Math.max(4, getHeight() - 3);
            g2.setColor(baseBg);
            g2.fillRoundRect(1, 1, w, h, arc, arc);
            g2.setColor(borderSupplier.get());
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(1, 1, w, h, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Badge bulat inisial nama (Avatar).
     */
    public static class AvatarBadge extends JLabel {
        private Color gradStart;
        private Color gradEnd;
        private Color textColor = Color.WHITE;

        public AvatarBadge(String initials, int size, Color gradStart, Color gradEnd) {
            super(initials, SwingConstants.CENTER);
            this.gradStart = gradStart;
            this.gradEnd = gradEnd;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
            setFont(ThemeManager.font(Font.BOLD, Math.max(10, size / 3)));
            setForeground(Color.WHITE);
        }

        public void setGradient(Color gradStart, Color gradEnd, Color textColor) {
            this.gradStart = gradStart;
            this.gradEnd = gradEnd;
            this.textColor = textColor;
            setForeground(textColor);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int d = Math.max(1, Math.min(getWidth(), getHeight()) - 1);
            int ox = (getWidth() - d) / 2;
            int oy = (getHeight() - d) / 2;
            g2.setPaint(new GradientPaint(ox, oy, gradStart, ox + d, oy + d, gradEnd));
            g2.fillOval(ox, oy, d, d);
            g2.setColor(textColor);
            FontMetrics fm = g2.getFontMetrics(getFont());
            int x = ox + (d - fm.stringWidth(getText())) / 2;
            int y = oy + (d - fm.getHeight()) / 2 + fm.getAscent();
            g2.setFont(getFont());
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }

    /**
     * Pill status membulat (AKTIF, PASIF, PostgreSQL: Connected, dll.).
     */
    public static class PillLabel extends JLabel {
        private Supplier<Color> bgSupplier;
        private Supplier<Color> fgSupplier;
        private Supplier<Color> borderSupplier;

        public PillLabel(
                String text,
                Supplier<Color> bgSupplier,
                Supplier<Color> fgSupplier,
                Supplier<Color> borderSupplier) {
            super(text, SwingConstants.CENTER);
            this.bgSupplier = bgSupplier;
            this.fgSupplier = fgSupplier;
            this.borderSupplier = borderSupplier;
            setFont(ThemeManager.font(Font.BOLD, 10));
            setBorder(new EmptyBorder(4, 10, 4, 10));
        }

        public void setSuppliers(
                Supplier<Color> bgSupplier,
                Supplier<Color> fgSupplier,
                Supplier<Color> borderSupplier) {
            this.bgSupplier = bgSupplier;
            this.fgSupplier = fgSupplier;
            this.borderSupplier = borderSupplier;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            setForeground(fgSupplier.get());
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgSupplier.get());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            if (borderSupplier != null) {
                g2.setColor(borderSupplier.get());
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Segmented toggle Auto | Light | Dark yang terhubung ke ThemeManager.
     */
    public static class ThemeTogglePill extends RoundedPanel {
        private final JButton autoBtn;
        private final JButton lightBtn;
        private final JButton darkBtn;

        public ThemeTogglePill(Runnable onThemeChanged) {
            super(18, ThemeManager::sidebar, ThemeManager::line);
            setLayout(new FlowLayout(FlowLayout.CENTER, 2, 1));
            setBorder(new EmptyBorder(1, 2, 1, 2));

            autoBtn = createToggleButton("Auto", () -> {
                ThemeManager.setMode("auto");
                refreshStyles();
                onThemeChanged.run();
            });
            lightBtn = createToggleButton("Light", () -> {
                ThemeManager.setMode("light");
                refreshStyles();
                onThemeChanged.run();
            });
            darkBtn = createToggleButton("Dark", () -> {
                ThemeManager.setMode("dark");
                refreshStyles();
                onThemeChanged.run();
            });

            add(autoBtn);
            add(lightBtn);
            add(darkBtn);
            refreshStyles();
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        private JButton createToggleButton(String label, Runnable action) {
            JButton btn = new JButton(label) {
                @Override
                protected void paintComponent(Graphics g) {
                    if (Boolean.TRUE.equals(getClientProperty("selected"))) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(
                                RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(ThemeManager.card());
                        g2.fillRoundRect(
                                1, 1, Math.max(4, getWidth() - 3), Math.max(4, getHeight() - 3), 12, 12);
                        g2.dispose();
                    }
                    super.paintComponent(g);
                }
            };
            btn.setFont(ThemeManager.font(Font.BOLD, 10));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(false);
            btn.setOpaque(false);
            btn.setBorder(new EmptyBorder(3, 8, 3, 8));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> action.run());
            return btn;
        }

        public void refreshStyles() {
            String mode = ThemeManager.getMode();
            styleButton(autoBtn, "auto".equals(mode));
            styleButton(lightBtn, "light".equals(mode));
            styleButton(darkBtn, "dark".equals(mode));
            repaint();
        }

        private void styleButton(JButton btn, boolean selected) {
            btn.putClientProperty("selected", selected);
            btn.setForeground(selected ? ThemeManager.text() : ThemeManager.muted());
            btn.repaint();
        }
    }

    /**
     * JTextField dengan ikon pencarian vektor dan teks placeholder yang mengikuti tema Light/Dark.
     */
    public static class SearchTextField extends JTextField {
        private final String placeholder;

        public SearchTextField(String placeholder) {
            this.placeholder = placeholder != null ? placeholder : "";
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(ThemeManager.muted());
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int h = getHeight();
            int cy = h / 2;
            int cx = 16;
            int r = 4;
            g2.drawOval(cx - r, cy - r - 1, r * 2, r * 2);
            g2.drawLine(cx + 3, cy + 2, cx + 6, cy + 5);

            if (getText().isEmpty()) {
                Insets ins = getInsets();
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int drawX = ins.left + 2;
                int availW = Math.max(0, getWidth() - drawX - ins.right);
                if (availW > fm.stringWidth("...")) {
                    Shape oldClip = g2.getClip();
                    g2.clipRect(
                            drawX,
                            ins.top,
                            availW,
                            Math.max(0, h - ins.top - ins.bottom));
                    String fitted = truncateText(placeholder, fm, availW);
                    int y = (h - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(fitted, drawX, y);
                    g2.setClip(oldClip);
                }
            }
            g2.dispose();
        }
    }

    public static void styleTextField(JTextField field, boolean readOnly) {
        field.setOpaque(true);
        field.setEditable(!readOnly);
        field.setFont(ThemeManager.font(Font.PLAIN, 12));
        field.setForeground(readOnly ? ThemeManager.muted() : ThemeManager.text());
        field.setDisabledTextColor(ThemeManager.muted());
        field.setBackground(readOnly ? ThemeManager.subtleBg() : ThemeManager.inputBg());
        field.setCaretColor(ThemeManager.text());
        int leftPad = (field instanceof SearchTextField) ? 32 : 10;
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.line(), 1, false),
                new EmptyBorder(7, leftPad, 7, 10)));
    }

    public static void stylePasswordField(JPasswordField field) {
        field.setOpaque(true);
        field.setFont(ThemeManager.font(Font.PLAIN, 12));
        field.setForeground(ThemeManager.text());
        field.setBackground(ThemeManager.inputBg());
        field.setCaretColor(ThemeManager.text());
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.line(), 1, true),
                new EmptyBorder(7, 10, 7, 10)));
    }

    public static void styleTextArea(JTextArea area) {
        area.setOpaque(true);
        area.setFont(ThemeManager.font(Font.PLAIN, 12));
        area.setForeground(ThemeManager.text());
        area.setBackground(ThemeManager.inputBg());
        area.setCaretColor(ThemeManager.text());
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(8, 10, 8, 10));
    }

    public static void styleTextAreaInScroll(JTextArea area, JScrollPane scrollPane) {
        styleTextArea(area);
        styleScrollPane(scrollPane, ThemeManager.inputBg(), true);
    }

    /**
     * Membuat teks multi-baris yang membungkus rapi tanpa melebarkan GridBagLayout/BoxLayout.
     */
    public static JTextArea createWrappingText(String text, Font font) {
        JTextArea ta = new JTextArea(text);
        ta.setEditable(false);
        ta.setFocusable(false);
        ta.setOpaque(false);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setFont(font);
        ta.setForeground(ThemeManager.muted());
        ta.setBorder(new EmptyBorder(0, 0, 0, 0));
        return ta;
    }

    /**
     * Membungkus PillLabel agar tidak meregang vertikal di dalam BorderLayout.EAST.
     */
    public static JPanel wrapPill(PillLabel pill) {
        JPanel wrap = new JPanel(new java.awt.GridBagLayout());
        wrap.setOpaque(false);
        wrap.add(pill);
        return wrap;
    }

    /**
     * Memasang UI kustom pada JComboBox agar background, arrow, dan popup
     * mengikuti tema Light/Dark (mengatasi Windows L&F yang memaksa kotak putih).
     */
    public static <T> void styleComboBox(JComboBox<T> combo) {
        combo.setFont(ThemeManager.font(Font.PLAIN, 12));
        combo.setForeground(combo.isEnabled() ? ThemeManager.text() : ThemeManager.muted());
        combo.setBackground(combo.isEnabled() ? ThemeManager.inputBg() : ThemeManager.subtleBg());
        combo.setOpaque(true);
        combo.setBorder(BorderFactory.createLineBorder(ThemeManager.line(), 1, false));
        combo.setCursor(Cursor.getPredefinedCursor(
                combo.isEnabled() ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));

        if (!Boolean.TRUE.equals(combo.getClientProperty("ecopoint.comboUiInstalled"))) {
            combo.setUI(new BasicComboBoxUI() {
                @Override
                protected JButton createArrowButton() {
                    JButton arrow = new JButton("") {
                        @Override
                        public Cursor getCursor() {
                            return Cursor.getPredefinedCursor(
                                    combo.isEnabled() ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR);
                        }

                        @Override
                        protected void paintComponent(Graphics g) {
                            Graphics2D g2 = (Graphics2D) g.create();
                            g2.setRenderingHint(
                                    RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            g2.setRenderingHint(
                                    RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                            g2.setColor(
                                    combo.isEnabled() ? ThemeManager.inputBg() : ThemeManager.subtleBg());
                            g2.fillRect(0, 0, getWidth(), getHeight());
                            g2.setColor(combo.isEnabled() ? ThemeManager.text() : ThemeManager.muted());
                            g2.setStroke(new BasicStroke(
                                    1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                            int cx = getWidth() / 2;
                            int cy = getHeight() / 2;
                            Path2D chevron = new Path2D.Double();
                            chevron.moveTo(cx - 4.0, cy - 1.5);
                            chevron.lineTo(cx, cy + 2.5);
                            chevron.lineTo(cx + 4.0, cy - 1.5);
                            g2.draw(chevron);
                            g2.dispose();
                        }
                    };
                    arrow.setUI(new BasicButtonUI());
                    arrow.setPreferredSize(new Dimension(28, 28));
                    arrow.setBorder(new EmptyBorder(0, 6, 0, 6));
                    arrow.setFocusPainted(false);
                    arrow.setContentAreaFilled(false);
                    arrow.setOpaque(false);
                    return arrow;
                }

                @Override
                protected ComboPopup createPopup() {
                    return new BasicComboPopup(comboBox) {
                        @Override
                        protected JScrollPane createScroller() {
                            JScrollPane scroller = super.createScroller();
                            styleScrollPane(scroller, ThemeManager.inputBg(), false);
                            return scroller;
                        }

                        @Override
                        public void show() {
                            setBorder(BorderFactory.createLineBorder(ThemeManager.line(), 1));
                            list.setBackground(ThemeManager.inputBg());
                            list.setForeground(ThemeManager.text());
                            if (scroller != null) {
                                styleScrollPane(scroller, ThemeManager.inputBg(), false);
                            }
                            super.show();
                        }
                    };
                }

                @Override
                public void paintCurrentValueBackground(
                        Graphics g, Rectangle bounds, boolean hasFocus) {
                    g.setColor(combo.isEnabled() ? ThemeManager.inputBg() : ThemeManager.subtleBg());
                    g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
                }

                @Override
                public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
                    Object val = combo.getSelectedItem();
                    String text = val == null ? "" : val.toString();
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(
                            RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    int padX = 10;
                    int maxW = Math.max(8, bounds.width - padX - 6);
                    g2.clipRect(bounds.x, bounds.y, Math.max(1, bounds.width - 2), bounds.height);
                    g2.setColor(combo.isEnabled() ? ThemeManager.text() : ThemeManager.muted());
                    g2.setFont(ThemeManager.font(Font.PLAIN, 12));
                    FontMetrics fm = g2.getFontMetrics();
                    String fitted = truncateText(text, fm, maxW);
                    int y = bounds.y + (bounds.height - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(fitted, bounds.x + padX, y);
                    g2.dispose();
                }
            });

            combo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(
                        JList<?> list,
                        Object value,
                        int index,
                        boolean isSelected,
                        boolean cellHasFocus) {
                    JLabel lbl = (JLabel) super.getListCellRendererComponent(
                            list, value, index, isSelected, cellHasFocus);
                    lbl.putClientProperty("html.disable", Boolean.TRUE);
                    lbl.setOpaque(true);
                    lbl.setFont(ThemeManager.font(Font.PLAIN, 12));
                    lbl.setBackground(isSelected ? ThemeManager.selectedRowBg() : ThemeManager.inputBg());
                    lbl.setForeground(ThemeManager.text());
                    lbl.setBorder(new EmptyBorder(6, 10, 6, 10));
                    return lbl;
                }
            });
            combo.putClientProperty("ecopoint.comboUiInstalled", Boolean.TRUE);
        }
        combo.repaint();
    }

    private static String truncateText(String text, FontMetrics fm, int maxWidth) {
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "...";
        int targetWidth = Math.max(0, maxWidth - fm.stringWidth(ellipsis));
        int end = text.length();
        while (end > 0 && fm.stringWidth(text.substring(0, end)) > targetWidth) {
            end--;
        }
        return end == 0 ? ellipsis : text.substring(0, end) + ellipsis;
    }

    public static void styleScrollPane(JScrollPane scrollPane, Color viewportBg, boolean withBorder) {
        scrollPane.setOpaque(true);
        scrollPane.setBackground(viewportBg);
        scrollPane.getViewport().setOpaque(true);
        scrollPane.getViewport().setBackground(viewportBg);
        scrollPane.setBorder(
                withBorder
                        ? BorderFactory.createLineBorder(ThemeManager.line(), 1)
                        : BorderFactory.createEmptyBorder());
        styleScrollBar(scrollPane.getVerticalScrollBar(), viewportBg);
        styleScrollBar(scrollPane.getHorizontalScrollBar(), viewportBg);

        JPanel lowerRightCorner = new JPanel();
        lowerRightCorner.setBackground(viewportBg);
        scrollPane.setCorner(ScrollPaneConstants.LOWER_RIGHT_CORNER, lowerRightCorner);
    }

    private static void styleScrollBar(JScrollBar bar, Color trackBg) {
        if (bar == null) {
            return;
        }
        bar.setOpaque(true);
        bar.setBackground(trackBg);
        bar.setPreferredSize(new Dimension(9, 9));
        bar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = ThemeManager.line();
                this.trackColor = trackBg;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createEmptyScrollButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createEmptyScrollButton();
            }

            @Override
            protected void paintThumb(Graphics g, javax.swing.JComponent c, Rectangle thumbBounds) {
                if (thumbBounds.isEmpty() || !bar.isEnabled()) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeManager.muted());
                g2.fillRoundRect(
                        thumbBounds.x + 1,
                        thumbBounds.y + 1,
                        Math.max(4, thumbBounds.width - 2),
                        Math.max(4, thumbBounds.height - 2),
                        6,
                        6);
                g2.dispose();
            }

            @Override
            protected void paintTrack(Graphics g, javax.swing.JComponent c, Rectangle trackBounds) {
                g.setColor(trackBg);
                g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
            }
        });
    }

    private static JButton createEmptyScrollButton() {
        JButton btn = new JButton();
        btn.setPreferredSize(new Dimension(0, 0));
        btn.setMinimumSize(new Dimension(0, 0));
        btn.setMaximumSize(new Dimension(0, 0));
        return btn;
    }

    /**
     * Menyelaraskan JTable, JTableHeader, dan JScrollPane ke tema Light/Dark saat ini.
     */
    public static void styleTable(JTable table, JScrollPane scrollPane) {
        table.setOpaque(true);
        table.setFillsViewportHeight(true);
        table.setBackground(ThemeManager.card());
        table.setForeground(ThemeManager.text());
        table.setGridColor(ThemeManager.line());
        table.setSelectionBackground(ThemeManager.selectedRowBg());
        table.setSelectionForeground(ThemeManager.text());

        JTableHeader header = table.getTableHeader();
        header.setOpaque(true);
        header.setBackground(ThemeManager.subtleBg());
        header.setForeground(ThemeManager.muted());
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        tbl, value, isSelected, hasFocus, row, col);
                lbl.setOpaque(true);
                lbl.setBackground(ThemeManager.subtleBg());
                lbl.setForeground(ThemeManager.muted());
                lbl.setFont(ThemeManager.font(Font.BOLD, 10));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeManager.line()),
                        new EmptyBorder(6, 10, 6, 10)));
                return lbl;
            }
        });
        header.repaint();

        styleScrollPane(scrollPane, ThemeManager.card(), true);
        JPanel upperRightCorner = new JPanel();
        upperRightCorner.setBackground(ThemeManager.subtleBg());
        upperRightCorner.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeManager.line()));
        scrollPane.setCorner(ScrollPaneConstants.UPPER_RIGHT_CORNER, upperRightCorner);
    }
}
