package com.ecopoint.dbs.ui;

import com.ecopoint.dbs.dao.CustomerDAO;
import com.ecopoint.dbs.model.Admin;
import com.ecopoint.dbs.model.Customer;
import com.ecopoint.dbs.ui.UiFactory.AvatarBadge;
import com.ecopoint.dbs.ui.UiFactory.GradientButton;
import com.ecopoint.dbs.ui.UiFactory.OutlineButton;
import com.ecopoint.dbs.ui.UiFactory.PillLabel;
import com.ecopoint.dbs.ui.UiFactory.RoundedPanel;
import com.ecopoint.dbs.util.ThemeManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

/**
 * Halaman Manajemen Data Member & Dashboard KPI (Menu 1).
 */
public class MembersPanel extends JPanel {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));

    private final Admin currentAdmin;
    private final CustomerDAO customerDAO;
    private final MainFrame mainFrame;

    private List<Customer> allMembers = new ArrayList<>();
    private List<Customer> filteredMembers = new ArrayList<>();
    private Customer selectedCustomer;
    private boolean isNewMode = false;
    private boolean syncingSelection = false;

    // Welcome & KPI
    private RoundedPanel welcomeStrip;
    private JLabel greetingLabel;
    private JLabel totalMemberVal;
    private JLabel activeMemberVal;
    private JLabel activeMemberSub;
    private JLabel totalPointsVal;
    private final List<JLabel> cardTitles = new ArrayList<>();
    private final List<JLabel> cardEyebrows = new ArrayList<>();
    private final List<JLabel> mutedLabels = new ArrayList<>();
    private final List<Runnable> kpiThemeRefreshers = new ArrayList<>();

    // Left Form
    private AvatarBadge formAvatar;
    private JLabel formMemberName;
    private JLabel formMemberSub;
    private PillLabel formStatusPill;
    private JTextField codeField;
    private JTextField nameField;
    private JTextField phoneField;
    private JTextField lastDepositField;
    private JTextField pointsField;
    private JComboBox<String> statusCombo;
    private GradientButton primaryFormBtn;
    private OutlineButton resetBtn;
    private RoundedPanel autoStatusBox;
    private JTextArea autoInfoArea;

    // Right Table
    private JTextField searchField;
    private JComboBox<String> filterStatusCombo;
    private DefaultTableModel tableModel;
    private JTable memberTable;
    private JScrollPane tableScroll;
    private JLabel footerCountLabel;
    private RoundedPanel dangerZone;
    private JLabel dzTitle;
    private OutlineButton deleteBtn;

    public MembersPanel(MainFrame mainFrame, Admin currentAdmin, CustomerDAO customerDAO) {
        this.mainFrame = mainFrame;
        this.currentAdmin = currentAdmin;
        this.customerDAO = customerDAO;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        initComponents();
        if (mainFrame == null) {
            refreshData();
        }
        applyTheme();
    }

    private void initComponents() {
        JPanel topStack = new JPanel();
        topStack.setOpaque(false);
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));

        // 1. Welcome Strip
        welcomeStrip = new RoundedPanel(14, new Color(0xDC2626), new Color(0x9A3412));
        welcomeStrip.setLayout(new BorderLayout(16, 0));
        welcomeStrip.setBorder(new EmptyBorder(16, 22, 16, 22));
        welcomeStrip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        JPanel welcomeText = new JPanel();
        welcomeText.setOpaque(false);
        welcomeText.setLayout(new BoxLayout(welcomeText, BoxLayout.Y_AXIS));
        JLabel ringkasanLbl = new JLabel("RINGKASAN HARI INI");
        ringkasanLbl.setFont(ThemeManager.font(Font.BOLD, 10));
        ringkasanLbl.setForeground(Color.WHITE);
        greetingLabel = new JLabel(resolveGreeting());
        greetingLabel.setFont(ThemeManager.font(Font.BOLD, 21));
        greetingLabel.setForeground(Color.WHITE);
        JLabel welcomeSub = new JLabel("Operasional bank sampah berjalan normal.");
        welcomeSub.setFont(ThemeManager.font(Font.PLAIN, 12));
        welcomeSub.setForeground(Color.WHITE);
        welcomeText.add(ringkasanLbl);
        welcomeText.add(Box.createVerticalStrut(4));
        welcomeText.add(greetingLabel);
        welcomeText.add(Box.createVerticalStrut(2));
        welcomeText.add(welcomeSub);

        LocalDate today = LocalDate.now();
        RoundedPanel dateBox = new RoundedPanel(
                10, () -> new Color(15, 23, 42, 72), () -> new Color(255, 255, 255, 85));
        dateBox.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 6));
        dateBox.setBorder(new EmptyBorder(2, 6, 2, 6));
        JLabel dayLbl = new JLabel(String.format("%02d", today.getDayOfMonth()));
        dayLbl.setFont(ThemeManager.font(Font.BOLD, 24));
        dayLbl.setForeground(Color.WHITE);
        String monthYear = today.format(
                DateTimeFormatter.ofPattern("MMM yyyy", Locale.forLanguageTag("id-ID")))
                .toUpperCase(Locale.ROOT);
        JLabel myLbl = new JLabel("<html>" + monthYear.replace(" ", "<br>") + "</html>");
        myLbl.setFont(ThemeManager.font(Font.BOLD, 10));
        myLbl.setForeground(Color.WHITE);
        dateBox.add(dayLbl);
        dateBox.add(myLbl);

        welcomeStrip.add(welcomeText, BorderLayout.CENTER);
        welcomeStrip.add(dateBox, BorderLayout.EAST);

        // 2. KPI Strip
        JPanel kpiGrid = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        totalMemberVal = new JLabel("0");
        activeMemberVal = new JLabel("0");
        activeMemberSub = new JLabel("0% dari total member");
        totalPointsVal = new JLabel("0");

        kpiGrid.add(buildKpiCard(
                "Total Member", totalMemberVal, new JLabel("Terdaftar di sistem"),
                "MB", ThemeManager::roseSoft, ThemeManager::rose,
                () -> ThemeManager.isDarkMode() ? ThemeManager.rose() : new Color(0xC81E3A)));
        kpiGrid.add(buildKpiCard(
                "Member Aktif", activeMemberVal, activeMemberSub,
                "AK", ThemeManager::greenSoft, ThemeManager::green, ThemeManager::green));
        kpiGrid.add(buildKpiCard(
                "Total Saldo Poin", totalPointsVal, new JLabel("1 poin = Rp 10"),
                "PT", ThemeManager::goldSoft, ThemeManager::gold, ThemeManager::gold));

        topStack.add(welcomeStrip);
        topStack.add(Box.createVerticalStrut(12));
        topStack.add(kpiGrid);
        add(topStack, BorderLayout.NORTH);

        // 3. Split Body (Left Form 37%, Right Table 63%)
        JPanel splitPanel = new JPanel(new GridBagLayout());
        splitPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.37;
        gbc.insets = new Insets(0, 0, 0, 14);
        splitPanel.add(buildFormCard(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.63;
        gbc.insets = new Insets(0, 0, 0, 0);
        splitPanel.add(buildTableCard(), gbc);

        add(splitPanel, BorderLayout.CENTER);
    }

    private JPanel buildKpiCard(
            String label,
            JLabel valueLbl,
            JLabel subLbl,
            String iconCode,
            java.util.function.Supplier<Color> iconBg,
            java.util.function.Supplier<Color> accentFg,
            java.util.function.Supplier<Color> badgeTextFg) {
        java.util.function.Supplier<Color> tintedBorder = () -> {
            Color c = accentFg.get();
            return new Color(
                    c.getRed(), c.getGreen(), c.getBlue(), ThemeManager.isDarkMode() ? 115 : 95);
        };
        RoundedPanel card = new RoundedPanel(12, ThemeManager::card, tintedBorder) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accentFg.get());
                g2.fillRoundRect(4, 10, 4, Math.max(8, getHeight() - 20), 4, 4);
                g2.dispose();
            }
        };
        card.setLayout(new BorderLayout(14, 0));
        card.setBorder(new EmptyBorder(14, 18, 14, 16));

        RoundedPanel iconBox = new RoundedPanel(10, iconBg, tintedBorder);
        iconBox.setPreferredSize(new Dimension(42, 42));
        iconBox.setLayout(new BorderLayout());
        JLabel iconLbl = new JLabel(iconCode, SwingConstants.CENTER);
        iconLbl.setFont(ThemeManager.font(Font.BOLD, 13));
        iconLbl.setForeground(badgeTextFg.get());
        kpiThemeRefreshers.add(() -> iconLbl.setForeground(badgeTextFg.get()));
        iconBox.add(iconLbl, BorderLayout.CENTER);

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

        JLabel titleLbl = new JLabel(label);
        titleLbl.setFont(ThemeManager.font(Font.PLAIN, 11));
        mutedLabels.add(titleLbl);

        valueLbl.setFont(ThemeManager.font(Font.BOLD, 22));
        cardTitles.add(valueLbl);

        subLbl.setFont(ThemeManager.font(Font.PLAIN, 11));
        mutedLabels.add(subLbl);

        textCol.add(titleLbl);
        textCol.add(Box.createVerticalStrut(2));
        textCol.add(valueLbl);
        textCol.add(Box.createVerticalStrut(2));
        textCol.add(subLbl);

        JPanel iconWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        iconWrap.setOpaque(false);
        iconWrap.add(iconBox);

        card.add(iconWrap, BorderLayout.WEST);
        card.add(textCol, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFormCard() {
        RoundedPanel card = new RoundedPanel(14, ThemeManager::card, ThemeManager::line);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("FORM MEMBER");
        eyebrow.setFont(ThemeManager.font(Font.BOLD, 10));
        cardEyebrows.add(eyebrow);
        JLabel title = new JLabel("Detail Data Member");
        title.setFont(ThemeManager.font(Font.BOLD, 16));
        cardTitles.add(title);
        header.add(eyebrow);
        header.add(Box.createVerticalStrut(2));
        header.add(title);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        // Selected member summary
        RoundedPanel selectedBox = new RoundedPanel(10, ThemeManager::subtleBg, ThemeManager::line);
        selectedBox.setLayout(new BorderLayout(10, 0));
        selectedBox.setBorder(new EmptyBorder(10, 12, 10, 12));
        selectedBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

        formAvatar = new AvatarBadge("-", 38, new Color(0xDF5057), new Color(0xEE756E));
        JPanel selText = new JPanel();
        selText.setOpaque(false);
        selText.setLayout(new BoxLayout(selText, BoxLayout.Y_AXIS));
        formMemberName = new JLabel("Belum ada member");
        formMemberName.putClientProperty("html.disable", Boolean.TRUE);
        formMemberName.setFont(ThemeManager.font(Font.BOLD, 13));
        cardTitles.add(formMemberName);
        formMemberSub = new JLabel("-");
        formMemberSub.putClientProperty("html.disable", Boolean.TRUE);
        formMemberSub.setFont(ThemeManager.font(Font.PLAIN, 11));
        mutedLabels.add(formMemberSub);
        selText.add(formMemberName);
        selText.add(formMemberSub);

        formStatusPill = new PillLabel(
                "AKTIF", ThemeManager::greenSoft, ThemeManager::green, null);

        selectedBox.add(formAvatar, BorderLayout.WEST);
        selectedBox.add(selText, BorderLayout.CENTER);
        selectedBox.add(UiFactory.wrapPill(formStatusPill), BorderLayout.EAST);

        codeField = new JTextField();
        nameField = new JTextField();
        phoneField = new JTextField();
        lastDepositField = new JTextField();
        pointsField = new JTextField();
        statusCombo = new JComboBox<>(new String[] {"AKTIF", "NONAKTIF"});

        JPanel rowTwoCol = new JPanel(new GridLayout(1, 2, 10, 0));
        rowTwoCol.setOpaque(false);
        rowTwoCol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        rowTwoCol.add(labeledField("Terakhir Setor", lastDepositField));
        rowTwoCol.add(labeledField("Saldo Poin (pts)", pointsField));

        autoStatusBox = new RoundedPanel(10, ThemeManager::subtleBg, ThemeManager::line);
        autoStatusBox.setLayout(new BorderLayout());
        autoStatusBox.setBorder(new EmptyBorder(10, 12, 10, 12));
        autoStatusBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        autoInfoArea = UiFactory.createWrappingText(
                "Status dihitung otomatis dari transaksi terakhir. Lebih dari 90 hari tidak setor akan berstatus NONAKTIF.",
                ThemeManager.font(Font.PLAIN, 11));
        autoStatusBox.add(autoInfoArea, BorderLayout.CENTER);

        body.add(selectedBox);
        body.add(Box.createVerticalStrut(10));
        body.add(labeledField("Kode Member (Terkunci)", codeField));
        body.add(Box.createVerticalStrut(8));
        body.add(labeledField("Nama Lengkap", nameField));
        body.add(Box.createVerticalStrut(8));
        body.add(labeledField("No. Handphone", phoneField));
        body.add(Box.createVerticalStrut(8));
        body.add(labeledComponent("Status Keanggotaan", statusCombo));
        body.add(Box.createVerticalStrut(8));
        body.add(rowTwoCol);
        body.add(Box.createVerticalStrut(10));
        body.add(autoStatusBox);

        JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
        actions.setOpaque(false);
        resetBtn = new OutlineButton(
                "Reset", 10, ThemeManager::text, ThemeManager::card, ThemeManager::line);
        resetBtn.addActionListener(e -> resetForm());

        primaryFormBtn = new GradientButton(
                "Update", 10, new Color(0xE5555C), new Color(0xEF7770));
        primaryFormBtn.addActionListener(e -> saveOrUpdateMember());

        actions.add(resetBtn);
        actions.add(primaryFormBtn);

        card.add(header, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private JPanel labeledField(String label, JTextField field) {
        field.setPreferredSize(new Dimension(120, 34));
        return labeledComponent(label, field);
    }

    private JPanel labeledComponent(String label, Component comp) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        JLabel lbl = new JLabel(label);
        lbl.setFont(ThemeManager.font(Font.BOLD, 11));
        cardTitles.add(lbl);
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildTableCard() {
        RoundedPanel card = new RoundedPanel(14, ThemeManager::card, ThemeManager::line);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 18, 18, 18));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("DATABASE MEMBER");
        eyebrow.setFont(ThemeManager.font(Font.BOLD, 10));
        cardEyebrows.add(eyebrow);
        JLabel title = new JLabel("Daftar Member");
        title.setFont(ThemeManager.font(Font.BOLD, 16));
        cardTitles.add(title);
        titleStack.add(eyebrow);
        titleStack.add(Box.createVerticalStrut(2));
        titleStack.add(title);

        GradientButton newMemberBtn = new GradientButton(
                "+ Member Baru", 10, new Color(0xE5555C), new Color(0xEF7770));
        newMemberBtn.addActionListener(e -> startNewMemberMode());
        header.add(titleStack, BorderLayout.WEST);
        header.add(newMemberBtn, BorderLayout.EAST);

        // Tools row
        JPanel tools = new JPanel(new BorderLayout(10, 0));
        tools.setOpaque(false);
        searchField = new UiFactory.SearchTextField("Cari data member (kode ECO, nama, HP)...");
        searchField.setPreferredSize(new Dimension(260, 36));
        searchField.setToolTipText("Cari kode ECO, nama, atau no. HP...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });
        filterStatusCombo = new JComboBox<>(new String[] {"Semua Status", "AKTIF", "NONAKTIF"});
        filterStatusCombo.setPreferredSize(new Dimension(148, 36));
        filterStatusCombo.addActionListener(e -> applyFilter());

        tools.add(searchField, BorderLayout.CENTER);
        tools.add(filterStatusCombo, BorderLayout.EAST);

        JPanel topArea = new JPanel(new BorderLayout(0, 12));
        topArea.setOpaque(false);
        topArea.add(header, BorderLayout.NORTH);
        topArea.add(tools, BorderLayout.SOUTH);

        // Table
        String[] cols = {"KODE", "NAMA MEMBER", "NO. HP", "TERAKHIR SETOR", "STATUS", "SALDO POIN"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        memberTable = new JTable(tableModel) {
            @Override
            public boolean getScrollableTracksViewportWidth() {
                return getParent() != null && getPreferredSize().width < getParent().getWidth();
            }

            @Override
            protected javax.swing.table.JTableHeader createDefaultTableHeader() {
                return new javax.swing.table.JTableHeader(columnModel) {
                    @Override
                    public Dimension getPreferredSize() {
                        Dimension d = super.getPreferredSize();
                        return new Dimension(d.width, 34);
                    }
                };
            }
        };
        memberTable.setRowHeight(42);
        memberTable.setShowHorizontalLines(true);
        memberTable.setShowVerticalLines(false);
        memberTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        memberTable.getTableHeader().setReorderingAllowed(false);
        memberTable.setDefaultRenderer(Object.class, new MemberTableRenderer());
        configureTableColumns();
        memberTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !syncingSelection) {
                int row = memberTable.getSelectedRow();
                if (row >= 0 && row < filteredMembers.size()) {
                    loadMemberToForm(filteredMembers.get(row));
                }
            }
        });

        tableScroll = new JScrollPane(memberTable);
        tableScroll.setBorder(BorderFactory.createEmptyBorder());

        // Bottom: footer count + danger zone
        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);
        footerCountLabel = new JLabel("Menampilkan 0 member");
        footerCountLabel.setFont(ThemeManager.font(Font.PLAIN, 11));
        mutedLabels.add(footerCountLabel);

        dangerZone = new RoundedPanel(
                10, ThemeManager::roseSoft, ThemeManager::dangerBorder);
        dangerZone.setLayout(new BorderLayout(12, 0));
        dangerZone.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel dzText = new JPanel();
        dzText.setOpaque(false);
        dzText.setLayout(new BoxLayout(dzText, BoxLayout.Y_AXIS));
        dzTitle = new JLabel("Hapus data member");
        dzTitle.setFont(ThemeManager.font(Font.BOLD, 12));
        dzTitle.setForeground(ThemeManager.danger());
        JLabel dzSub = new JLabel("Tindakan ini memerlukan verifikasi OTP 2 langkah.");
        dzSub.setFont(ThemeManager.font(Font.PLAIN, 11));
        mutedLabels.add(dzSub);
        dzText.add(dzTitle);
        dzText.add(dzSub);

        deleteBtn = new OutlineButton(
                "Hapus Member",
                8,
                ThemeManager::danger,
                ThemeManager::card,
                ThemeManager::dangerBorder);
        deleteBtn.addActionListener(e -> {
            if (selectedCustomer == null || isNewMode) {
                JOptionPane.showMessageDialog(
                        this,
                        "Pilih member dari tabel terlebih dahulu.",
                        "Pilih Member",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            mainFrame.showDeleteVerificationDialog(selectedCustomer);
        });

        dangerZone.add(dzText, BorderLayout.CENTER);
        dangerZone.add(deleteBtn, BorderLayout.EAST);

        bottom.add(footerCountLabel, BorderLayout.NORTH);
        bottom.add(dangerZone, BorderLayout.SOUTH);

        card.add(topArea, BorderLayout.NORTH);
        card.add(tableScroll, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    public void refreshData() {
        List<Customer> loaded;
        try {
            loaded = customerDAO.findAll("");
        } catch (RuntimeException ex) {
            if (mainFrame != null) {
                mainFrame.handleDatabaseError("Gagal memuat data member", ex);
            } else {
                JOptionPane.showMessageDialog(
                        this, ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }
        if (mainFrame != null) {
            mainFrame.updateDbBadge(true);
        }
        allMembers = loaded;
        updateKpis();
        if (allMembers.isEmpty() && !isNewMode) {
            applyFilter();
            startNewMemberMode();
        } else {
            applyFilter();
        }
    }

    private void updateKpis() {
        int total = allMembers.size();
        int active = 0;
        long totalPoints = 0;
        for (Customer c : allMembers) {
            if ("AKTIF".equals(c.getStatusOtomatis())) {
                active++;
            }
            totalPoints += c.getSaldoPoin();
        }
        int pct = total == 0 ? 0 : (int) Math.round((active * 100.0) / total);
        totalMemberVal.setText(UiFactory.formatNumber(total));
        activeMemberVal.setText(UiFactory.formatNumber(active));
        activeMemberSub.setText(pct + "% dari total member");
        totalPointsVal.setText(UiFactory.formatNumber(totalPoints));
    }

    private void applyFilter() {
        String kw = searchField == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        String statusFilter = filterStatusCombo == null
                ? "Semua Status"
                : String.valueOf(filterStatusCombo.getSelectedItem());

        filteredMembers = new ArrayList<>();
        syncingSelection = true;
        try {
            tableModel.setRowCount(0);

            for (Customer c : allMembers) {
                String displayStatus = displayStatusLabel(c);
                boolean matchesStatus = "Semua Status".equals(statusFilter)
                        || statusFilter.equalsIgnoreCase(displayStatus);
                boolean matchesKw = kw.isEmpty()
                        || c.getKodeMember().toLowerCase(Locale.ROOT).contains(kw)
                        || c.getNama().toLowerCase(Locale.ROOT).contains(kw)
                        || c.getNoHp().toLowerCase(Locale.ROOT).contains(kw);

                if (matchesStatus && matchesKw) {
                    filteredMembers.add(c);
                    tableModel.addRow(new Object[] {
                        c.getKodeMember(),
                        c.getNama(),
                        c.getNoHp(),
                        formatLastDeposit(c.getTerakhirSetor()),
                        displayStatus,
                        UiFactory.formatNumber(c.getSaldoPoin()) + " pts"
                    });
                }
            }
            footerCountLabel.setText(
                    "Menampilkan " + filteredMembers.size() + " dari " + allMembers.size() + " member");

            if (!isNewMode) {
                if (filteredMembers.isEmpty()) {
                    clearSelectionForEmptyFilter();
                } else {
                    int idxToSelect = 0;
                    if (selectedCustomer != null) {
                        for (int i = 0; i < filteredMembers.size(); i++) {
                            if (filteredMembers.get(i).getKodeMember().equals(selectedCustomer.getKodeMember())) {
                                idxToSelect = i;
                                break;
                            }
                        }
                    }
                    memberTable.setRowSelectionInterval(idxToSelect, idxToSelect);
                    loadMemberToForm(filteredMembers.get(idxToSelect));
                }
            }
        } finally {
            syncingSelection = false;
        }
    }

    private void clearSelectionForEmptyFilter() {
        this.selectedCustomer = null;
        formAvatar.setText("-");
        formMemberName.setText("Tidak ada member cocok");
        formMemberSub.setText("Ubah kata kunci pencarian atau filter");
        updateStatusPill("-");
        codeField.setText("");
        nameField.setText("");
        phoneField.setText("");
        statusCombo.setSelectedItem("AKTIF");
        statusCombo.setEnabled(false);
        lastDepositField.setText("-");
        pointsField.setText("0 pts");
        primaryFormBtn.setText("Update");
        primaryFormBtn.setEnabled(false);
        deleteBtn.setEnabled(false);
        UiFactory.styleTextField(nameField, true);
        UiFactory.styleComboBox(statusCombo);
    }

    private void loadMemberToForm(Customer c) {
        this.selectedCustomer = c;
        this.isNewMode = false;

        String statusText = displayStatusLabel(c);
        formAvatar.setText(UiFactory.initials(c.getNama()));
        formMemberName.setText(c.getNama());
        formMemberSub.setText(
                "Terdaftar " + (c.getTanggalDaftar() != null ? c.getTanggalDaftar().format(DATE_FMT) : "-"));
        updateStatusPill(statusText);

        codeField.setText(c.getKodeMember());
        nameField.setText(c.getNama());
        phoneField.setText(c.getNoHp());
        statusCombo.setSelectedItem(c.getStatusAktif());
        statusCombo.setEnabled(true);
        lastDepositField.setText(formatLastDeposit(c.getTerakhirSetor()));
        pointsField.setText(UiFactory.formatNumber(c.getSaldoPoin()) + " pts");

        primaryFormBtn.setText("Update");
        primaryFormBtn.setEnabled(true);
        deleteBtn.setEnabled(true);
        UiFactory.styleTextField(nameField, true);
        UiFactory.styleComboBox(statusCombo);
    }

    private void startNewMemberMode() {
        String nextCode;
        try {
            nextCode = customerDAO.generateKodeMember();
        } catch (RuntimeException ex) {
            if (mainFrame != null) {
                mainFrame.handleDatabaseError("Gagal membuat kode member baru", ex);
            } else {
                JOptionPane.showMessageDialog(
                        this, ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }
        this.isNewMode = true;
        this.selectedCustomer = null;
        syncingSelection = true;
        try {
            memberTable.clearSelection();
        } finally {
            syncingSelection = false;
        }

        formAvatar.setText("MB");
        formMemberName.setText("Member Baru");
        formMemberSub.setText("Lengkapi data untuk mendaftarkan");
        updateStatusPill("AKTIF");

        codeField.setText(nextCode);
        nameField.setText("");
        phoneField.setText("");
        statusCombo.setSelectedItem("AKTIF");
        statusCombo.setEnabled(false);
        lastDepositField.setText("Hari ini");
        pointsField.setText("0 pts");

        primaryFormBtn.setText("Simpan");
        primaryFormBtn.setEnabled(true);
        deleteBtn.setEnabled(false);
        UiFactory.styleTextField(nameField, false);
        UiFactory.styleComboBox(statusCombo);
        nameField.requestFocusInWindow();
    }

    private void resetForm() {
        if (isNewMode) {
            startNewMemberMode();
        } else if (selectedCustomer != null) {
            loadMemberToForm(selectedCustomer);
        }
    }

    private void saveOrUpdateMember() {
        if (isNewMode) {
            Customer baru;
            try {
                baru = new Customer(
                        codeField.getText().trim(),
                        nameField.getText().trim(),
                        phoneField.getText().trim());
                customerDAO.insert(baru, currentAdmin);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        this, ex.getMessage(), "Validasi Data", JOptionPane.WARNING_MESSAGE);
                return;
            } catch (RuntimeException ex) {
                if (mainFrame != null) {
                    mainFrame.handleDatabaseError("Gagal mendaftarkan member baru", ex);
                } else {
                    JOptionPane.showMessageDialog(
                            this, ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
                }
                return;
            }

            this.isNewMode = false;
            this.selectedCustomer = baru;
            try {
                if (mainFrame != null) {
                    mainFrame.refreshAllData();
                }
            } catch (RuntimeException refreshEx) {
                JOptionPane.showMessageDialog(
                        this,
                        "Member "
                                + baru.getKodeMember()
                                + " berhasil didaftarkan, tetapi gagal memuat ulang tabel:\n"
                                + refreshEx.getMessage(),
                        "Peringatan Refresh",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(
                    this,
                    "Member baru " + baru.getKodeMember() + " berhasil didaftarkan!",
                    "Registrasi Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
        } else if (selectedCustomer != null) {
            Customer candidate;
            try {
                candidate = new Customer(
                        selectedCustomer.getIdCustomer(),
                        selectedCustomer.getKodeMember(),
                        selectedCustomer.getNama(),
                        phoneField.getText().trim(),
                        String.valueOf(statusCombo.getSelectedItem()),
                        selectedCustomer.getSaldoPoin(),
                        selectedCustomer.getTerakhirSetor(),
                        selectedCustomer.getTanggalDaftar());
                customerDAO.updateNoHpAndStatus(candidate, currentAdmin);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        this, ex.getMessage(), "Validasi Data", JOptionPane.WARNING_MESSAGE);
                return;
            } catch (RuntimeException ex) {
                if (mainFrame != null) {
                    mainFrame.handleDatabaseError("Gagal memperbarui data member", ex);
                } else {
                    JOptionPane.showMessageDialog(
                            this, ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
                }
                return;
            }

            try {
                if (mainFrame != null) {
                    mainFrame.refreshAllData();
                }
            } catch (RuntimeException refreshEx) {
                JOptionPane.showMessageDialog(
                        this,
                        "Data member "
                                + candidate.getKodeMember()
                                + " berhasil diperbarui, tetapi gagal memuat ulang tabel:\n"
                                + refreshEx.getMessage(),
                        "Peringatan Refresh",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(
                    this,
                    "Data member " + candidate.getKodeMember() + " berhasil diperbarui.",
                    "Update Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void updateStatusPill(String statusText) {
        formStatusPill.setText(statusText);
        if ("AKTIF".equals(statusText)) {
            formStatusPill.setSuppliers(ThemeManager::greenSoft, ThemeManager::green, null);
        } else {
            formStatusPill.setSuppliers(ThemeManager::goldSoft, ThemeManager::gold, null);
        }
    }

    private String displayStatusLabel(Customer c) {
        return c.getStatusOtomatis();
    }

    private void configureTableColumns() {
        TableColumnModel cm = memberTable.getColumnModel();
        if (cm.getColumnCount() == 6) {
            int[] minWidths = {92, 135, 116, 140, 82, 92};
            int[] prefWidths = {96, 155, 126, 152, 88, 100};
            for (int i = 0; i < 6; i++) {
                cm.getColumn(i).setMinWidth(minWidths[i]);
                cm.getColumn(i).setPreferredWidth(prefWidths[i]);
            }
        }
    }

    private String formatLastDeposit(LocalDateTime dt) {
        if (dt == null) {
            return "Belum pernah";
        }
        long days = ChronoUnit.DAYS.between(dt, LocalDateTime.now());
        if (days <= 0) {
            return dt.format(DATE_FMT) + " (Hari ini)";
        }
        return dt.format(DATE_FMT) + " (" + days + " hr)";
    }

    private String resolveGreeting() {
        int h = LocalTime.now().getHour();
        if (h < 11) {
            return "Selamat pagi, Admin";
        } else if (h < 15) {
            return "Selamat siang, Admin";
        } else if (h < 18) {
            return "Selamat sore, Admin";
        }
        return "Selamat malam, Admin";
    }

    public void applyTheme() {
        for (JLabel lbl : cardTitles) {
            lbl.setForeground(ThemeManager.text());
        }
        for (JLabel lbl : cardEyebrows) {
            lbl.setForeground(ThemeManager.rose());
        }
        for (JLabel lbl : mutedLabels) {
            lbl.setForeground(ThemeManager.muted());
        }
        for (Runnable refresher : kpiThemeRefreshers) {
            refresher.run();
        }
        autoInfoArea.setForeground(ThemeManager.muted());
        dzTitle.setForeground(ThemeManager.danger());
        deleteBtn.repaint();
        UiFactory.styleTextField(codeField, true);
        UiFactory.styleTextField(nameField, !isNewMode);
        UiFactory.styleTextField(phoneField, false);
        UiFactory.styleTextField(lastDepositField, true);
        UiFactory.styleTextField(pointsField, true);
        UiFactory.styleTextField(searchField, false);
        UiFactory.styleComboBox(statusCombo);
        UiFactory.styleComboBox(filterStatusCombo);
        UiFactory.styleTable(memberTable, tableScroll);
        formStatusPill.repaint();
        memberTable.repaint();
        repaint();
    }

    private static class MemberTableRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            JLabel c = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, col);
            c.putClientProperty("html.disable", Boolean.TRUE);
            c.setBorder(new EmptyBorder(0, 10, 0, 10));
            c.setBackground(isSelected ? ThemeManager.selectedRowBg() : ThemeManager.card());
            String text = value == null ? "" : value.toString();

            if (col == 0) {
                c.setForeground(ThemeManager.rose());
                c.setFont(ThemeManager.font(Font.BOLD, 12));
            } else if (col == 1) {
                c.setForeground(ThemeManager.text());
                c.setFont(ThemeManager.font(Font.BOLD, 12));
            } else if (col == 4) {
                c.setFont(ThemeManager.font(Font.BOLD, 11));
                c.setForeground("AKTIF".equals(text) ? ThemeManager.green() : ThemeManager.gold());
            } else if (col == 5) {
                c.setForeground(ThemeManager.gold());
                c.setFont(ThemeManager.font(Font.BOLD, 12));
            } else {
                c.setForeground(ThemeManager.muted());
                c.setFont(ThemeManager.font(Font.PLAIN, 12));
            }
            return c;
        }
    }
}
