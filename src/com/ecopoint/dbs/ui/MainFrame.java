package com.ecopoint.dbs.ui;

import com.ecopoint.dbs.dao.CustomerDAO;
import com.ecopoint.dbs.dao.TransaksiDAO;
import com.ecopoint.dbs.model.Admin;
import com.ecopoint.dbs.model.Customer;
import com.ecopoint.dbs.ui.UiFactory.AvatarBadge;
import com.ecopoint.dbs.ui.UiFactory.OutlineButton;
import com.ecopoint.dbs.ui.UiFactory.PillLabel;
import com.ecopoint.dbs.ui.UiFactory.RoundedPanel;
import com.ecopoint.dbs.ui.UiFactory.ThemeTogglePill;
import com.ecopoint.dbs.util.DatabaseConfig;
import com.ecopoint.dbs.util.ThemeManager;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Jendela utama Portal Admin EcoPoint (5 menu: Data Member, Setor Sampah,
 * Tarik Poin, Riwayat & Audit Log, Developer & Contributor).
 */
public class MainFrame extends JFrame {

    private static final String PAGE_MEMBERS = "members";
    private static final String PAGE_DEPOSIT = "deposit";
    private static final String PAGE_WITHDRAW = "withdraw";
    private static final String PAGE_HISTORY = "history";
    private static final String PAGE_ABOUT = "about";

    private final Admin currentAdmin;
    private final CustomerDAO customerDAO;
    private final TransaksiDAO transaksiDAO;

    private String activePage = PAGE_MEMBERS;
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();

    private JPanel sidebarPanel;
    private JPanel mainArea;
    private JPanel topbarPanel;
    private JPanel contentWrapper;
    private JScrollPane contentScroll;
    private CardLayout cardLayout;
    private JPanel cardHost;

    private JLabel sidebarBrandTitle;
    private JLabel sidebarBrandSub;
    private JLabel sidebarMenuCaption;
    private JLabel helpTitle;
    private JLabel helpSub;
    private JLabel adminNameLbl;
    private JLabel adminRoleLbl;
    private OutlineButton logoutBtn;

    private JLabel topbarTitle;
    private JLabel topbarSub;
    private ThemeTogglePill themeToggle;
    private PillLabel dbBadge;

    private MembersPanel membersPanel;
    private DepositPanel depositPanel;
    private WithdrawPanel withdrawPanel;
    private HistoryPanel historyPanel;
    private AboutPanel aboutPanel;

    public MainFrame(Admin currentAdmin) {
        this.currentAdmin = Objects.requireNonNull(currentAdmin, "Sesi admin tidak boleh kosong.");
        this.customerDAO = new CustomerDAO();
        this.transaksiDAO = new TransaksiDAO();

        setTitle("EcoPoint - Admin Portal");
        setSize(1280, 780);
        setMinimumSize(new Dimension(1180, 720));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        applyTheme();
        syncInactiveOnStartup();
        switchPage(PAGE_MEMBERS);
    }

    public Admin getCurrentAdmin() {
        return currentAdmin;
    }

    private void initComponents() {
        JPanel shell = new JPanel(new BorderLayout());

        sidebarPanel = buildSidebar();
        mainArea = new JPanel(new BorderLayout());

        topbarPanel = buildTopbar();

        cardLayout = new CardLayout();
        cardHost = new JPanel(cardLayout);
        cardHost.setOpaque(false);

        membersPanel = new MembersPanel(this, currentAdmin, customerDAO);
        depositPanel = new DepositPanel(this, currentAdmin, customerDAO, transaksiDAO);
        withdrawPanel = new WithdrawPanel(this, currentAdmin, customerDAO, transaksiDAO);
        historyPanel = new HistoryPanel(this, transaksiDAO);
        aboutPanel = new AboutPanel();

        cardHost.add(membersPanel, PAGE_MEMBERS);
        cardHost.add(depositPanel, PAGE_DEPOSIT);
        cardHost.add(withdrawPanel, PAGE_WITHDRAW);
        cardHost.add(historyPanel, PAGE_HISTORY);
        cardHost.add(aboutPanel, PAGE_ABOUT);

        contentWrapper = new ScrollableContentPanel();
        contentWrapper.setBorder(new EmptyBorder(18, 24, 24, 24));
        contentWrapper.add(cardHost, BorderLayout.CENTER);

        contentScroll = new JScrollPane(contentWrapper);
        contentScroll.setBorder(BorderFactory.createEmptyBorder());
        contentScroll.getVerticalScrollBar().setUnitIncrement(16);
        contentScroll.getHorizontalScrollBar().setUnitIncrement(16);

        mainArea.add(topbarPanel, BorderLayout.NORTH);
        mainArea.add(contentScroll, BorderLayout.CENTER);

        shell.add(sidebarPanel, BorderLayout.WEST);
        shell.add(mainArea, BorderLayout.CENTER);
        setContentPane(shell);
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(ThemeManager.line());
                g.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());
            }
        };
        side.setPreferredSize(new Dimension(252, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(20, 14, 16, 14));

        // Brand
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);
        brand.setMaximumSize(new Dimension(224, 58));
        brand.setAlignmentX(LEFT_ALIGNMENT);

        JLabel logoLbl = new JLabel(ThemeManager.loadLogo(36));
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        sidebarBrandTitle = new JLabel("EcoPoint");
        sidebarBrandTitle.setFont(ThemeManager.font(Font.BOLD, 16));
        sidebarBrandSub = new JLabel("ADMIN PORTAL");
        sidebarBrandSub.setFont(ThemeManager.font(Font.BOLD, 9));
        brandText.add(sidebarBrandTitle);
        brandText.add(sidebarBrandSub);

        brand.add(logoLbl);
        brand.add(brandText);

        sidebarMenuCaption = new JLabel("MENU UTAMA");
        sidebarMenuCaption.setFont(ThemeManager.font(Font.BOLD, 9));
        sidebarMenuCaption.setBorder(new EmptyBorder(10, 10, 8, 10));
        sidebarMenuCaption.setAlignmentX(LEFT_ALIGNMENT);

        side.add(brand);
        side.add(Box.createVerticalStrut(8));
        side.add(sidebarMenuCaption);

        addNavItem(side, PAGE_MEMBERS, "Data Member");
        addNavItem(side, PAGE_DEPOSIT, "Setor Sampah");
        addNavItem(side, PAGE_WITHDRAW, "Tarik Poin");
        addNavItem(side, PAGE_HISTORY, "Riwayat & Audit Log");
        addNavItem(side, PAGE_ABOUT, "Developer & Contributor");

        side.add(Box.createVerticalGlue());

        // Help card
        RoundedPanel helpCard = new RoundedPanel(10, ThemeManager::card, ThemeManager::line);
        helpCard.setLayout(new BorderLayout(10, 0));
        helpCard.setBorder(new EmptyBorder(10, 12, 10, 12));
        helpCard.setMaximumSize(new Dimension(224, 68));
        helpCard.setAlignmentX(LEFT_ALIGNMENT);
        helpCard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JPanel helpText = new JPanel();
        helpText.setOpaque(false);
        helpText.setLayout(new BoxLayout(helpText, BoxLayout.Y_AXIS));
        helpTitle = new JLabel("Butuh bantuan?");
        helpTitle.setFont(ThemeManager.font(Font.BOLD, 11));
        helpSub = new JLabel("Panduan sistem v2.4");
        helpSub.setFont(ThemeManager.font(Font.PLAIN, 10));
        helpText.add(helpTitle);
        helpText.add(helpSub);
        helpCard.add(helpText, BorderLayout.CENTER);
        helpCard.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                JOptionPane.showMessageDialog(
                        MainFrame.this,
                        "Panduan Singkat EcoPoint Admin Portal:\n"
                                + "• Data Member: Kode & Nama terkunci saat Update (anti-abuse).\n"
                                + "• Hapus Member: Membutuhkan Alasan + 6-digit OTP simulasi.\n"
                                + "• Setor Sampah: Bonus >= 5 kg (Kertas +10%, Plastik +15%, Logam +5%).\n"
                                + "• Tarik Poin: Minimal 1.000 pts (1 poin = Rp 10).",
                        "Panduan Sistem",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });

        side.add(helpCard);
        side.add(Box.createVerticalStrut(12));

        // Admin footer
        RoundedPanel adminCard = new RoundedPanel(10, ThemeManager::card, ThemeManager::line);
        adminCard.setLayout(new BorderLayout(8, 10));
        adminCard.setBorder(new EmptyBorder(12, 12, 12, 12));
        adminCard.setMaximumSize(new Dimension(224, 116));
        adminCard.setAlignmentX(LEFT_ALIGNMENT);

        JPanel adminRow = new JPanel(new BorderLayout(8, 0));
        adminRow.setOpaque(false);
        AvatarBadge avatar = new AvatarBadge(
                UiFactory.initials(currentAdmin.getNamaAdmin()),
                32,
                new Color(0xDF5057),
                new Color(0xEE756E));
        JPanel adminInfo = new JPanel();
        adminInfo.setOpaque(false);
        adminInfo.setLayout(new BoxLayout(adminInfo, BoxLayout.Y_AXIS));
        adminNameLbl = new JLabel(currentAdmin.getNamaAdmin());
        adminNameLbl.putClientProperty("html.disable", Boolean.TRUE);
        adminNameLbl.setFont(ThemeManager.font(Font.BOLD, 11));
        adminRoleLbl = new JLabel(currentAdmin.getRole());
        adminRoleLbl.putClientProperty("html.disable", Boolean.TRUE);
        adminRoleLbl.setFont(ThemeManager.font(Font.PLAIN, 9));
        adminInfo.add(adminNameLbl);
        adminInfo.add(adminRoleLbl);
        adminRow.add(avatar, BorderLayout.WEST);
        adminRow.add(adminInfo, BorderLayout.CENTER);

        logoutBtn = new OutlineButton(
                "Keluar (Logout)", 8, ThemeManager::rose, ThemeManager::subtleBg, ThemeManager::line);
        logoutBtn.setBorder(new EmptyBorder(5, 10, 5, 10));
        logoutBtn.addActionListener(e -> logout());

        adminCard.add(adminRow, BorderLayout.NORTH);
        adminCard.add(logoutBtn, BorderLayout.SOUTH);
        side.add(adminCard);

        return side;
    }

    private void addNavItem(JPanel parent, String pageKey, String label) {
        NavButton btn = new NavButton(label);
        btn.addActionListener(e -> switchPage(pageKey));
        navButtons.put(pageKey, btn);
        parent.add(btn);
        parent.add(Box.createVerticalStrut(5));
    }

    private JPanel buildTopbar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(ThemeManager.line());
                g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            }
        };
        bar.setMinimumSize(new Dimension(0, 88));
        bar.setPreferredSize(new Dimension(0, 94));
        bar.setBorder(new EmptyBorder(10, 24, 10, 24));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        topbarTitle = new JLabel("Data Member");
        topbarTitle.setFont(ThemeManager.font(Font.BOLD, 18));
        topbarSub = new JLabel("Kelola data dan status keanggotaan nasabah");
        topbarSub.setFont(ThemeManager.font(Font.PLAIN, 11));
        left.add(Box.createVerticalGlue());
        left.add(topbarTitle);
        left.add(Box.createVerticalStrut(2));
        left.add(topbarSub);
        left.add(Box.createVerticalGlue());

        JPanel rightStack = new JPanel();
        rightStack.setOpaque(false);
        rightStack.setLayout(new BoxLayout(rightStack, BoxLayout.Y_AXIS));

        themeToggle = new ThemeTogglePill(this::applyTheme);
        themeToggle.setAlignmentX(RIGHT_ALIGNMENT);

        dbBadge = new PillLabel(
                "● PostgreSQL: Memeriksa...",
                ThemeManager::greenSoft,
                ThemeManager::green,
                () -> ThemeManager.isDarkMode() ? new Color(0x2F5E41) : new Color(0x86EFAC));
        updateDbBadge(DatabaseConfig.testConnection());
        dbBadge.setAlignmentX(RIGHT_ALIGNMENT);

        rightStack.add(themeToggle);
        rightStack.add(Box.createVerticalStrut(6));
        rightStack.add(dbBadge);

        bar.add(left, BorderLayout.WEST);
        bar.add(rightStack, BorderLayout.EAST);
        return bar;
    }

    private void switchPage(String pageKey) {
        this.activePage = pageKey;
        cardLayout.show(cardHost, pageKey);

        for (Map.Entry<String, NavButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(pageKey));
        }

        switch (pageKey) {
            case PAGE_MEMBERS -> {
                topbarTitle.setText("Data Member");
                topbarSub.setText("Kelola data dan status keanggotaan nasabah");
                membersPanel.refreshData();
            }
            case PAGE_DEPOSIT -> {
                topbarTitle.setText("Setor Sampah");
                topbarSub.setText("Catat setoran dan konversi berat menjadi poin");
                depositPanel.refreshData();
            }
            case PAGE_WITHDRAW -> {
                topbarTitle.setText("Tarik Poin");
                topbarSub.setText("Proses penukaran saldo poin member");
                withdrawPanel.refreshData();
            }
            case PAGE_HISTORY -> {
                topbarTitle.setText("Riwayat & Audit Log");
                topbarSub.setText("Pantau seluruh transaksi dan aktivitas sistem");
                historyPanel.refreshData();
            }
            case PAGE_ABOUT -> {
                topbarTitle.setText("Developer & Contributor");
                topbarSub.setText("Tentang aplikasi dan tim pengembang");
            }
            default -> {
            }
        }
        SwingUtilities.invokeLater(() -> contentScroll.getVerticalScrollBar().setValue(0));
    }

    public void updateDbBadge(boolean connected) {
        if (dbBadge == null) {
            return;
        }
        if (connected) {
            dbBadge.setText("● PostgreSQL: Connected (" + DatabaseConfig.getDatabaseName() + ")");
            dbBadge.setSuppliers(
                    ThemeManager::greenSoft,
                    ThemeManager::green,
                    () -> ThemeManager.isDarkMode() ? new Color(0x2F5E41) : new Color(0x86EFAC));
            dbBadge.setToolTipText(
                    "Terhubung live ke PostgreSQL (" + DatabaseConfig.getConnectionSummary() + ")");
        } else {
            dbBadge.setText("● PostgreSQL: Disconnected");
            dbBadge.setSuppliers(ThemeManager::roseSoft, ThemeManager::danger, ThemeManager::dangerBorder);
            dbBadge.setToolTipText(
                    "Gagal terhubung ke PostgreSQL (" + DatabaseConfig.getConnectionSummary() + ")");
        }
        dbBadge.repaint();
    }

    public void handleDatabaseError(String context, RuntimeException ex) {
        updateDbBadge(false);
        String detail = (ex != null && ex.getMessage() != null && !ex.getMessage().isBlank())
                ? ex.getMessage()
                : "Koneksi ke database PostgreSQL bermasalah.";
        JOptionPane.showMessageDialog(
                this,
                context + ":\n" + detail,
                "Kesalahan Database",
                JOptionPane.ERROR_MESSAGE);
    }

    private void syncInactiveOnStartup() {
        try {
            customerDAO.syncInactiveMembers(Customer.BATAS_HARI_PASIF);
            updateDbBadge(true);
        } catch (RuntimeException ex) {
            handleDatabaseError("Gagal menyinkronkan status keanggotaan awal", ex);
        }
    }

    public void refreshAllData() {
        switch (activePage) {
            case PAGE_MEMBERS -> membersPanel.refreshData();
            case PAGE_DEPOSIT -> depositPanel.refreshData();
            case PAGE_WITHDRAW -> withdrawPanel.refreshData();
            case PAGE_HISTORY -> historyPanel.refreshData();
            default -> {
            }
        }
    }

    public void showDeleteVerificationDialog(Customer c) {
        if (c == null) {
            return;
        }
        DeleteMemberDialog dialog = new DeleteMemberDialog(
                this, c, currentAdmin, customerDAO, this::refreshAllData);
        dialog.setVisible(true);
    }

    public void showContributorTab() {
        switchPage(PAGE_ABOUT);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Keluar dari sesi Admin (" + currentAdmin.getNamaAdmin() + ")?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            SwingUtilities.invokeLater(() -> {
                new LoginFrame().setVisible(true);
                dispose();
            });
        }
    }

    private void applyTheme() {
        sidebarPanel.setBackground(ThemeManager.sidebar());
        mainArea.setBackground(ThemeManager.bg());
        topbarPanel.setBackground(ThemeManager.bg());
        contentWrapper.setBackground(ThemeManager.bg());
        UiFactory.styleScrollPane(contentScroll, ThemeManager.bg(), false);

        sidebarBrandTitle.setForeground(ThemeManager.text());
        sidebarBrandSub.setForeground(ThemeManager.muted());
        sidebarMenuCaption.setForeground(ThemeManager.muted());
        helpTitle.setForeground(ThemeManager.text());
        helpSub.setForeground(ThemeManager.muted());
        adminNameLbl.setForeground(ThemeManager.text());
        adminRoleLbl.setForeground(ThemeManager.muted());

        topbarTitle.setForeground(ThemeManager.text());
        topbarSub.setForeground(ThemeManager.muted());
        themeToggle.refreshStyles();
        dbBadge.repaint();
        logoutBtn.repaint();

        for (NavButton btn : navButtons.values()) {
            btn.repaint();
        }
        membersPanel.applyTheme();
        depositPanel.applyTheme();
        withdrawPanel.applyTheme();
        historyPanel.applyTheme();
        aboutPanel.applyTheme();
        repaint();
    }

    private static class NavButton extends JButton {
        private boolean active = false;
        private boolean hovered = false;

        NavButton(String text) {
            super(text);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(ThemeManager.font(Font.BOLD, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorder(new EmptyBorder(10, 14, 10, 14));
            setMaximumSize(new Dimension(224, 42));
            setPreferredSize(new Dimension(224, 42));
            setAlignmentX(LEFT_ALIGNMENT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                setForeground(Color.WHITE);
                g2.setPaint(new GradientPaint(
                        0, 0, new Color(0xE5555C), getWidth(), getHeight(), new Color(0xEF7770)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(255, 255, 255, 210));
                g2.fillOval(getWidth() - 16, getHeight() / 2 - 2, 5, 5);
            } else {
                setForeground(hovered ? ThemeManager.text() : ThemeManager.muted());
                if (hovered) {
                    g2.setColor(ThemeManager.card());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class ScrollableContentPanel extends JPanel implements Scrollable {
        ScrollableContentPanel() {
            super(new BorderLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return getParent() != null && getParent().getWidth() >= 900;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
