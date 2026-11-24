package com.ecopoint.dbs.ui;

import com.ecopoint.dbs.dao.CustomerDAO;
import com.ecopoint.dbs.dao.TransaksiDAO;
import com.ecopoint.dbs.model.Admin;
import com.ecopoint.dbs.model.Customer;
import com.ecopoint.dbs.ui.UiFactory.AvatarBadge;
import com.ecopoint.dbs.ui.UiFactory.GradientButton;
import com.ecopoint.dbs.ui.UiFactory.OutlineButton;
import com.ecopoint.dbs.ui.UiFactory.RoundedPanel;
import com.ecopoint.dbs.util.ThemeManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Halaman Penarikan / Penukaran Poin Member (Menu 3).
 * Nilai tukar: 1 poin = Rp 10, minimal penarikan 1.000 poin (Rp 10.000), Tunai atau E-Wallet.
 */
public class WithdrawPanel extends JPanel {

    private final MainFrame mainFrame;
    private final Admin currentAdmin;
    private final CustomerDAO customerDAO;
    private final TransaksiDAO transaksiDAO;

    private String selectedMethod = "E-WALLET";
    private String lastSelectedMemberCode;
    private boolean refreshingCombo = false;

    private JComboBox<Customer> memberCombo;
    private AvatarBadge miniAvatar;
    private JLabel miniNameLbl;
    private JLabel miniSubLbl;
    private JLabel miniPtsLbl;

    private RoundedPanel tunaiCard;
    private RoundedPanel ewalletCard;
    private JPanel ewalletFieldGroup;
    private JTextField ewalletNumberField;
    private JTextField pointsField;
    private GradientButton submitBtn;

    private JLabel bannerRupiahLbl;
    private JLabel bannerDetailLbl;
    private JLabel sumMemberVal;
    private JLabel sumInitialVal;
    private JLabel sumMethodVal;
    private JLabel sumDeductVal;
    private JLabel sumRemainingVal;

    private final List<JLabel> primaryLabels = new ArrayList<>();
    private final List<JLabel> mutedLabels = new ArrayList<>();
    private final List<JLabel> eyebrowLabels = new ArrayList<>();
    private final List<JLabel> goldLabels = new ArrayList<>();
    private final List<JLabel> dangerLabels = new ArrayList<>();
    private final List<OutlineButton> quickButtons = new ArrayList<>();
    private JTextArea shSubArea;

    public WithdrawPanel(
            MainFrame mainFrame,
            Admin currentAdmin,
            CustomerDAO customerDAO,
            TransaksiDAO transaksiDAO) {
        this.mainFrame = mainFrame;
        this.currentAdmin = currentAdmin;
        this.customerDAO = customerDAO;
        this.transaksiDAO = transaksiDAO;

        setOpaque(false);
        setLayout(new GridBagLayout());
        initComponents();
        if (mainFrame == null) {
            refreshData();
        }
        applyTheme();
    }

    private void initComponents() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.58;
        gbc.insets = new Insets(0, 0, 0, 16);
        add(buildFormCard(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.42;
        gbc.insets = new Insets(0, 0, 0, 0);
        add(buildSummaryPanel(), gbc);
    }

    private JPanel buildFormCard() {
        RoundedPanel card = new RoundedPanel(14, ThemeManager::card, ThemeManager::line);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel eye = new JLabel("PENUKARAN POIN");
        eye.setFont(ThemeManager.font(Font.BOLD, 10));
        eyebrowLabels.add(eye);
        JLabel title = new JLabel("Form Tarik Poin");
        title.setFont(ThemeManager.font(Font.BOLD, 17));
        primaryLabels.add(title);
        head.add(eye);
        head.add(Box.createVerticalStrut(3));
        head.add(title);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel pickLbl = new JLabel("Pilih Member");
        pickLbl.setFont(ThemeManager.font(Font.BOLD, 12));
        primaryLabels.add(pickLbl);

        memberCombo = new JComboBox<>();
        memberCombo.setPreferredSize(new Dimension(200, 38));
        memberCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        memberCombo.addActionListener(e -> {
            if (!refreshingCombo) {
                syncMemberCard(false);
            }
        });

        RoundedPanel miniCard = new RoundedPanel(10, ThemeManager::subtleBg, ThemeManager::line);
        miniCard.setLayout(new BorderLayout(12, 0));
        miniCard.setBorder(new EmptyBorder(10, 14, 10, 14));
        miniCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        miniAvatar = new AvatarBadge("-", 36, new Color(0xDF5057), new Color(0xEE756E));
        JPanel miniInfo = new JPanel();
        miniInfo.setOpaque(false);
        miniInfo.setLayout(new BoxLayout(miniInfo, BoxLayout.Y_AXIS));
        miniNameLbl = new JLabel("-");
        miniNameLbl.putClientProperty("html.disable", Boolean.TRUE);
        miniNameLbl.setFont(ThemeManager.font(Font.BOLD, 13));
        primaryLabels.add(miniNameLbl);
        miniSubLbl = new JLabel("-");
        miniSubLbl.putClientProperty("html.disable", Boolean.TRUE);
        miniSubLbl.setFont(ThemeManager.font(Font.PLAIN, 11));
        mutedLabels.add(miniSubLbl);
        miniInfo.add(miniNameLbl);
        miniInfo.add(miniSubLbl);

        miniPtsLbl = new JLabel("0 pts");
        miniPtsLbl.putClientProperty("html.disable", Boolean.TRUE);
        miniPtsLbl.setFont(ThemeManager.font(Font.BOLD, 13));
        goldLabels.add(miniPtsLbl);

        miniCard.add(miniAvatar, BorderLayout.WEST);
        miniCard.add(miniInfo, BorderLayout.CENTER);
        miniCard.add(miniPtsLbl, BorderLayout.EAST);

        JLabel methodLbl = new JLabel("Metode Penarikan");
        methodLbl.setFont(ThemeManager.font(Font.BOLD, 12));
        methodLbl.setBorder(new EmptyBorder(2, 0, 2, 0));
        primaryLabels.add(methodLbl);

        JPanel methodGrid = new JPanel(new GridLayout(1, 2, 12, 0));
        methodGrid.setOpaque(false);
        methodGrid.setPreferredSize(new Dimension(0, 66));
        methodGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

        tunaiCard = buildMethodCard("Tarik Tunai", "Ambil langsung di lokasi", "TUNAI");
        ewalletCard = buildMethodCard("E-Wallet", "DANA, OVO, GoPay", "E-WALLET");
        methodGrid.add(tunaiCard);
        methodGrid.add(ewalletCard);

        ewalletFieldGroup = new JPanel();
        ewalletFieldGroup.setOpaque(false);
        ewalletFieldGroup.setLayout(new BoxLayout(ewalletFieldGroup, BoxLayout.Y_AXIS));
        ewalletFieldGroup.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        JLabel ewLbl = new JLabel("Nomor E-Wallet");
        ewLbl.setFont(ThemeManager.font(Font.BOLD, 12));
        primaryLabels.add(ewLbl);
        ewalletNumberField = new JTextField();
        ewalletNumberField.setPreferredSize(new Dimension(200, 34));
        ewalletNumberField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        ewalletFieldGroup.add(alignLeft(ewLbl));
        ewalletFieldGroup.add(Box.createVerticalStrut(5));
        ewalletFieldGroup.add(alignLeft(ewalletNumberField));

        JLabel ptsLbl = new JLabel("Jumlah Poin (pts)");
        ptsLbl.setFont(ThemeManager.font(Font.BOLD, 12));
        ptsLbl.setBorder(new EmptyBorder(2, 0, 2, 0));
        primaryLabels.add(ptsLbl);

        pointsField = new JTextField("1000");
        pointsField.setPreferredSize(new Dimension(200, 36));
        pointsField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        pointsField.setFont(ThemeManager.font(Font.BOLD, 15));
        pointsField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                recalculate();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                recalculate();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                recalculate();
            }
        });

        JPanel quickRow = new JPanel(new GridLayout(1, 4, 8, 0));
        quickRow.setOpaque(false);
        quickRow.setPreferredSize(new Dimension(0, 34));
        quickRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        int[] presets = {1000, 1500, 2000};
        for (int p : presets) {
            OutlineButton btn = new OutlineButton(
                    UiFactory.formatNumber(p),
                    8,
                    ThemeManager::muted,
                    ThemeManager::card,
                    ThemeManager::line);
            btn.addActionListener(e -> pointsField.setText(String.valueOf(p)));
            quickButtons.add(btn);
            quickRow.add(btn);
        }
        OutlineButton maxBtn = new OutlineButton(
                "Maks.", 8, ThemeManager::rose, ThemeManager::card, ThemeManager::line);
        maxBtn.addActionListener(e -> {
            Customer c = (Customer) memberCombo.getSelectedItem();
            if (c != null) {
                pointsField.setText(String.valueOf(c.getSaldoPoin()));
            }
        });
        quickButtons.add(maxBtn);
        quickRow.add(maxBtn);

        JLabel minNote = new JLabel(
                "Minimal penarikan 1.000 poin (= Rp 10.000). Kurs tetap 1 poin = Rp 10.");
        minNote.setFont(ThemeManager.font(Font.PLAIN, 11));
        mutedLabels.add(minNote);

        body.add(alignLeft(pickLbl));
        body.add(Box.createVerticalStrut(5));
        body.add(alignLeft(memberCombo));
        body.add(Box.createVerticalStrut(8));
        body.add(alignLeft(miniCard));
        body.add(Box.createVerticalStrut(10));
        body.add(alignLeft(methodLbl));
        body.add(Box.createVerticalStrut(5));
        body.add(alignLeft(methodGrid));
        body.add(Box.createVerticalStrut(10));
        body.add(alignLeft(ewalletFieldGroup));
        body.add(Box.createVerticalStrut(10));
        body.add(alignLeft(ptsLbl));
        body.add(Box.createVerticalStrut(5));
        body.add(alignLeft(pointsField));
        body.add(Box.createVerticalStrut(6));
        body.add(alignLeft(quickRow));
        body.add(Box.createVerticalStrut(6));
        body.add(alignLeft(minNote));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        OutlineButton resetBtn = new OutlineButton(
                "Reset", 10, ThemeManager::text, ThemeManager::card, ThemeManager::line);
        resetBtn.addActionListener(e -> {
            pointsField.setText("1000");
            selectedMethod = "E-WALLET";
            syncMemberCard(true);
            updateMethodUI();
            recalculate();
        });

        submitBtn = new GradientButton(
                "Proses Penarikan", 10, new Color(0xE5555C), new Color(0xEF7770));
        submitBtn.addActionListener(e -> submitWithdraw());

        actions.add(resetBtn);
        actions.add(submitBtn);

        card.add(head, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private RoundedPanel buildMethodCard(String title, String sub, String methodKey) {
        RoundedPanel p = new RoundedPanel(12, ThemeManager::card, ThemeManager::line);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(12, 14, 12, 14));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(ThemeManager.font(Font.BOLD, 13));
        primaryLabels.add(titleLbl);

        JLabel subLbl = new JLabel(sub);
        subLbl.setFont(ThemeManager.font(Font.PLAIN, 11));
        mutedLabels.add(subLbl);

        p.add(titleLbl);
        p.add(Box.createVerticalStrut(2));
        p.add(subLbl);
        p.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selectedMethod = methodKey;
                updateMethodUI();
                recalculate();
            }
        });
        return p;
    }

    private JPanel buildSummaryPanel() {
        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        RoundedPanel banner = new RoundedPanel(14, new Color(0xDF5057), new Color(0xEF7770));
        banner.setLayout(new BoxLayout(banner, BoxLayout.Y_AXIS));
        banner.setBorder(new EmptyBorder(18, 20, 18, 20));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 124));

        JLabel bEye = new JLabel("NILAI PENARIKAN");
        bEye.setFont(ThemeManager.font(Font.BOLD, 10));
        bEye.setForeground(new Color(255, 255, 255, 200));

        bannerRupiahLbl = new JLabel("Rp 10.000");
        bannerRupiahLbl.setFont(ThemeManager.font(Font.BOLD, 28));
        bannerRupiahLbl.setForeground(Color.WHITE);

        bannerDetailLbl = new JLabel("1.000 pts × Rp 10/poin");
        bannerDetailLbl.setFont(ThemeManager.font(Font.PLAIN, 12));
        bannerDetailLbl.setForeground(new Color(255, 255, 255, 215));

        banner.add(alignLeft(bEye));
        banner.add(Box.createVerticalStrut(4));
        banner.add(alignLeft(bannerRupiahLbl));
        banner.add(Box.createVerticalStrut(2));
        banner.add(alignLeft(bannerDetailLbl));

        RoundedPanel sumCard = new RoundedPanel(14, ThemeManager::card, ThemeManager::line);
        sumCard.setLayout(new BoxLayout(sumCard, BoxLayout.Y_AXIS));
        sumCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        sumCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 290));

        JLabel sEye = new JLabel("RINGKASAN TRANSAKSI");
        sEye.setFont(ThemeManager.font(Font.BOLD, 10));
        eyebrowLabels.add(sEye);
        JLabel sTitle = new JLabel("Konfirmasi Penarikan");
        sTitle.setFont(ThemeManager.font(Font.BOLD, 16));
        primaryLabels.add(sTitle);

        sumMemberVal = new JLabel("-");
        sumMemberVal.putClientProperty("html.disable", Boolean.TRUE);
        sumInitialVal = new JLabel("-");
        sumMethodVal = new JLabel("-");
        sumDeductVal = new JLabel("-");
        sumRemainingVal = new JLabel("-");

        sumCard.add(alignLeft(sEye));
        sumCard.add(Box.createVerticalStrut(2));
        sumCard.add(alignLeft(sTitle));
        sumCard.add(Box.createVerticalStrut(14));
        sumCard.add(alignLeft(row("Member", sumMemberVal, false, false)));
        sumCard.add(alignLeft(row("Saldo awal", sumInitialVal, false, false)));
        sumCard.add(alignLeft(row("Metode", sumMethodVal, false, false)));
        sumCard.add(alignLeft(row("Poin ditarik", sumDeductVal, true, false)));
        sumCard.add(Box.createVerticalStrut(10));
        sumCard.add(alignLeft(row("Sisa saldo", sumRemainingVal, false, true)));

        RoundedPanel shieldCard = new RoundedPanel(12, ThemeManager::subtleBg, ThemeManager::line);
        shieldCard.setLayout(new BoxLayout(shieldCard, BoxLayout.Y_AXIS));
        shieldCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        shieldCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        JLabel shTitle = new JLabel("Transaksi terlindungi");
        shTitle.setFont(ThemeManager.font(Font.BOLD, 12));
        primaryLabels.add(shTitle);
        shSubArea = UiFactory.createWrappingText(
                "Setiap penarikan tercatat permanen di Riwayat & Audit Log.",
                ThemeManager.font(Font.PLAIN, 11));
        shieldCard.add(alignLeft(shTitle));
        shieldCard.add(Box.createVerticalStrut(4));
        shieldCard.add(alignLeft(shSubArea));

        stack.add(alignLeft(banner));
        stack.add(Box.createVerticalStrut(12));
        stack.add(alignLeft(sumCard));
        stack.add(Box.createVerticalStrut(12));
        stack.add(alignLeft(shieldCard));
        stack.add(Box.createVerticalGlue());
        return stack;
    }

    private JPanel row(String label, JLabel valueLbl, boolean redValue, boolean totalRow) {
        JPanel r = new JPanel(new BorderLayout());
        r.setOpaque(false);
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, totalRow ? 34 : 28));
        JLabel l = new JLabel(label);
        l.setFont(ThemeManager.font(totalRow ? Font.BOLD : Font.PLAIN, totalRow ? 13 : 12));
        if (totalRow) {
            primaryLabels.add(l);
            valueLbl.setFont(ThemeManager.font(Font.BOLD, 20));
            goldLabels.add(valueLbl);
        } else {
            mutedLabels.add(l);
            valueLbl.setFont(ThemeManager.font(Font.BOLD, 12));
            if (redValue) {
                dangerLabels.add(valueLbl);
            } else {
                primaryLabels.add(valueLbl);
            }
        }
        r.add(l, BorderLayout.WEST);
        r.add(valueLbl, BorderLayout.EAST);
        return r;
    }

    private <T extends java.awt.Component> T alignLeft(T comp) {
        if (comp instanceof javax.swing.JComponent jc) {
            jc.setAlignmentX(LEFT_ALIGNMENT);
        }
        return comp;
    }

    public void refreshData() {
        List<Customer> list;
        try {
            list = customerDAO.findAll("");
        } catch (RuntimeException ex) {
            if (mainFrame != null) {
                mainFrame.handleDatabaseError("Gagal memuat daftar member", ex);
            } else {
                JOptionPane.showMessageDialog(
                        this, ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }
        if (mainFrame != null) {
            mainFrame.updateDbBadge(true);
        }

        Customer prev = (Customer) memberCombo.getSelectedItem();
        String prevCode = prev != null ? prev.getKodeMember() : null;

        refreshingCombo = true;
        try {
            memberCombo.removeAllItems();
            int restoreIdx = 0;
            for (int i = 0; i < list.size(); i++) {
                Customer c = list.get(i);
                memberCombo.addItem(c);
                if (prevCode != null && prevCode.equals(c.getKodeMember())) {
                    restoreIdx = i;
                }
            }
            if (memberCombo.getItemCount() > 0) {
                memberCombo.setSelectedIndex(restoreIdx);
            }
        } finally {
            refreshingCombo = false;
        }
        syncMemberCard(false);
        updateMethodUI();
    }

    private void syncMemberCard(boolean forcePhoneReset) {
        Customer c = (Customer) memberCombo.getSelectedItem();
        if (c == null) {
            lastSelectedMemberCode = null;
            miniAvatar.setText("-");
            miniNameLbl.setText("Belum ada member");
            miniSubLbl.setText("-");
            miniPtsLbl.setText("0 pts");
            ewalletNumberField.setText("");
        } else {
            boolean memberChanged = !c.getKodeMember().equals(lastSelectedMemberCode);
            lastSelectedMemberCode = c.getKodeMember();
            miniAvatar.setText(UiFactory.initials(c.getNama()));
            miniNameLbl.setText(c.getNama());
            String statusText = "AKTIF".equals(c.getStatusOtomatis()) ? "Member Aktif" : "Member Pasif";
            miniSubLbl.setText(c.getKodeMember() + " · " + statusText);
            miniPtsLbl.setText(UiFactory.formatNumber(c.getSaldoPoin()) + " pts");
            if (forcePhoneReset || memberChanged) {
                ewalletNumberField.setText(c.getNoHp());
            }
        }
        recalculate();
    }

    private void updateMethodUI() {
        boolean isEwallet = "E-WALLET".equals(selectedMethod);
        ewalletFieldGroup.setVisible(isEwallet);
        if (isEwallet) {
            ewalletCard.setColors(ThemeManager::roseSoft, ThemeManager::rose);
            tunaiCard.setColors(ThemeManager::card, ThemeManager::line);
        } else {
            tunaiCard.setColors(ThemeManager::roseSoft, ThemeManager::rose);
            ewalletCard.setColors(ThemeManager::card, ThemeManager::line);
        }
        revalidate();
        repaint();
    }

    private void recalculate() {
        Customer c = (Customer) memberCombo.getSelectedItem();
        int saldo = c != null ? c.getSaldoPoin() : 0;
        int pts = parsePoints();
        long rupiah = (long) Math.max(0, pts) * Customer.NILAI_RUPIAH_PER_POIN;

        boolean isActive = c != null && "AKTIF".equalsIgnoreCase(c.getStatusOtomatis());
        bannerRupiahLbl.setText("Rp " + UiFactory.formatNumber(rupiah));
        bannerDetailLbl.setText(
                (c != null && !isActive)
                        ? "Member NONAKTIF - setor sampah terlebih dahulu"
                        : UiFactory.formatNumber(Math.max(0, pts)) + " pts × Rp 10/poin");

        sumMemberVal.setText(c != null ? c.getNama() : "-");
        sumInitialVal.setText(UiFactory.formatNumber(saldo) + " pts");
        sumMethodVal.setText("E-WALLET".equals(selectedMethod) ? "E-Wallet" : "Tunai");
        sumDeductVal.setText("-" + UiFactory.formatNumber(Math.max(0, pts)) + " pts");
        sumRemainingVal.setText(UiFactory.formatNumber(Math.max(0, saldo - Math.max(0, pts))) + " pts");

        boolean valid = isActive && pts >= Customer.MINIMAL_TARIK_POIN && pts <= saldo;
        submitBtn.setEnabled(valid);
    }

    private int parsePoints() {
        try {
            String raw = pointsField.getText().trim();
            if (raw.isEmpty()) {
                return 0;
            }
            long parsed = Long.parseLong(raw);
            if (parsed < 0 || parsed > Integer.MAX_VALUE) {
                return 0;
            }
            return (int) parsed;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void submitWithdraw() {
        Customer c = (Customer) memberCombo.getSelectedItem();
        int pts = parsePoints();
        if (c == null) {
            return;
        }
        if ("E-WALLET".equals(selectedMethod) && ewalletNumberField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Nomor E-Wallet wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String ket = "E-WALLET".equals(selectedMethod)
                ? "E-Wallet " + ewalletNumberField.getText().trim()
                : "Tunai di loket";
        try {
            transaksiDAO.catatTarik(c, currentAdmin, pts, selectedMethod, ket);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Validasi Penarikan", JOptionPane.WARNING_MESSAGE);
            return;
        } catch (RuntimeException ex) {
            if (mainFrame != null) {
                mainFrame.handleDatabaseError("Gagal memproses penarikan poin", ex);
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
                    String.format(
                            "Penarikan %s pts (Rp %s) berhasil diproses, tetapi gagal memuat ulang tampilan:\n%s",
                            UiFactory.formatNumber(pts),
                            UiFactory.formatNumber((long) pts * Customer.NILAI_RUPIAH_PER_POIN),
                            refreshEx.getMessage()),
                    "Peringatan Refresh",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(
                this,
                String.format(
                        "Penarikan %s pts (Rp %s) via %s untuk %s berhasil diproses!",
                        UiFactory.formatNumber(pts),
                        UiFactory.formatNumber((long) pts * Customer.NILAI_RUPIAH_PER_POIN),
                        selectedMethod,
                        c.getNama()),
                "Penarikan Berhasil",
                JOptionPane.INFORMATION_MESSAGE);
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
        for (JLabel lbl : goldLabels) {
            lbl.setForeground(ThemeManager.gold());
        }
        for (JLabel lbl : dangerLabels) {
            lbl.setForeground(ThemeManager.danger());
        }
        for (OutlineButton btn : quickButtons) {
            btn.repaint();
        }
        shSubArea.setForeground(ThemeManager.muted());
        UiFactory.styleComboBox(memberCombo);
        UiFactory.styleTextField(ewalletNumberField, false);
        UiFactory.styleTextField(pointsField, false);
        updateMethodUI();
    }
}
