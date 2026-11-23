package com.ecopoint.dbs.ui;

import com.ecopoint.dbs.dao.CustomerDAO;
import com.ecopoint.dbs.dao.TransaksiDAO;
import com.ecopoint.dbs.model.Admin;
import com.ecopoint.dbs.model.Customer;
import com.ecopoint.dbs.model.Sampah;
import com.ecopoint.dbs.model.SampahKertas;
import com.ecopoint.dbs.model.SampahLogam;
import com.ecopoint.dbs.model.SampahPlastik;
import com.ecopoint.dbs.ui.UiFactory.AvatarBadge;
import com.ecopoint.dbs.ui.UiFactory.GradientButton;
import com.ecopoint.dbs.ui.UiFactory.OutlineButton;
import com.ecopoint.dbs.ui.UiFactory.RoundedPanel;
import com.ecopoint.dbs.util.ThemeManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Halaman Pencatatan Penimbangan & Setor Sampah (Menu 2).
 * Menggunakan hierarchy class Sampah (Kertas, Plastik, Logam) secara polimorfik.
 */
public class DepositPanel extends JPanel {

    private final MainFrame mainFrame;
    private final Admin currentAdmin;
    private final CustomerDAO customerDAO;
    private final TransaksiDAO transaksiDAO;

    private final Sampah[] wasteTypes = {
        new SampahKertas(), new SampahPlastik(), new SampahLogam()
    };
    private Sampah selectedSampah = wasteTypes[0];
    private boolean refreshingCombo = false;

    private JComboBox<Customer> memberCombo;
    private AvatarBadge miniAvatar;
    private JLabel miniNameLbl;
    private JLabel miniSubLbl;
    private JLabel miniPtsLbl;

    private final List<RoundedPanel> wasteCards = new ArrayList<>();
    private JTextField weightField;
    private JTextArea notesArea;
    private JScrollPane noteScroll;
    private GradientButton submitBtn;

    // Right calculation summary labels
    private JLabel bannerPointsLbl;
    private JLabel bannerRupiahLbl;
    private JLabel calcTypeVal;
    private JLabel calcWeightVal;
    private JLabel calcRateVal;
    private JLabel calcBaseVal;
    private JLabel calcBonusLabel;
    private JLabel calcBonusVal;
    private JLabel calcTotalVal;

    private final List<JLabel> primaryLabels = new ArrayList<>();
    private final List<JLabel> mutedLabels = new ArrayList<>();
    private final List<JLabel> eyebrowLabels = new ArrayList<>();
    private final List<JLabel> greenLabels = new ArrayList<>();
    private final List<JLabel> goldLabels = new ArrayList<>();
    private JTextArea infoCopyArea;

    public DepositPanel(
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
        add(buildCalculationPanel(), gbc);
    }

    private JPanel buildFormCard() {
        RoundedPanel card = new RoundedPanel(14, ThemeManager::card, ThemeManager::line);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel eye = new JLabel("TRANSAKSI BARU");
        eye.setFont(ThemeManager.font(Font.BOLD, 10));
        eyebrowLabels.add(eye);
        JLabel title = new JLabel("Form Setor Sampah");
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
                updateMemberCard();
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

        JLabel typeLbl = new JLabel("Jenis Sampah");
        typeLbl.setFont(ThemeManager.font(Font.BOLD, 12));
        typeLbl.setBorder(new EmptyBorder(2, 0, 2, 0));
        primaryLabels.add(typeLbl);

        JPanel wasteGrid = new JPanel(new GridLayout(1, 3, 12, 0));
        wasteGrid.setOpaque(false);
        wasteGrid.setPreferredSize(new Dimension(440, 96));
        wasteGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));

        for (Sampah s : wasteTypes) {
            wasteGrid.add(buildWasteCard(s));
        }

        JLabel weightLbl = new JLabel("Berat Sampah (kilogram)");
        weightLbl.setFont(ThemeManager.font(Font.BOLD, 12));
        weightLbl.setBorder(new EmptyBorder(2, 0, 2, 0));
        primaryLabels.add(weightLbl);

        weightField = new JTextField("5");
        weightField.setPreferredSize(new Dimension(200, 34));
        weightField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        weightField.getDocument().addDocumentListener(new DocumentListener() {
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

        JLabel noteLbl = new JLabel("Catatan (Opsional)");
        noteLbl.setFont(ThemeManager.font(Font.BOLD, 12));
        noteLbl.setBorder(new EmptyBorder(2, 0, 2, 0));
        primaryLabels.add(noteLbl);

        notesArea = new JTextArea(2, 20);
        noteScroll = new JScrollPane(notesArea);
        UiFactory.styleTextAreaInScroll(notesArea, noteScroll);
        noteScroll.setPreferredSize(new Dimension(200, 58));
        noteScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        body.add(alignLeft(pickLbl));
        body.add(Box.createVerticalStrut(5));
        body.add(alignLeft(memberCombo));
        body.add(Box.createVerticalStrut(8));
        body.add(alignLeft(miniCard));
        body.add(Box.createVerticalStrut(10));
        body.add(alignLeft(typeLbl));
        body.add(Box.createVerticalStrut(5));
        body.add(alignLeft(wasteGrid));
        body.add(Box.createVerticalStrut(10));
        body.add(alignLeft(weightLbl));
        body.add(Box.createVerticalStrut(5));
        body.add(alignLeft(weightField));
        body.add(Box.createVerticalStrut(10));
        body.add(alignLeft(noteLbl));
        body.add(Box.createVerticalStrut(5));
        body.add(alignLeft(noteScroll));

        JPanel actions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        OutlineButton resetBtn = new OutlineButton(
                "Reset", 10, ThemeManager::text, ThemeManager::card, ThemeManager::line);
        resetBtn.addActionListener(e -> resetForm());

        submitBtn = new GradientButton(
                "Simpan Setoran", 10, new Color(0xE5555C), new Color(0xEF7770));
        submitBtn.addActionListener(e -> submitDeposit());

        actions.add(resetBtn);
        actions.add(submitBtn);

        card.add(head, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private RoundedPanel buildWasteCard(Sampah sampah) {
        RoundedPanel p = new RoundedPanel(12, ThemeManager::card, ThemeManager::line);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(10, 12, 10, 12));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        String displayTitle = sampah.getNamaKategori().substring(0, 1)
                + sampah.getNamaKategori().substring(1).toLowerCase(Locale.ROOT);
        JLabel nameLbl = new JLabel(displayTitle);
        nameLbl.setFont(ThemeManager.font(Font.BOLD, 14));
        primaryLabels.add(nameLbl);

        JLabel rateLbl = new JLabel(sampah.getPoinPerKg() + " pts/kg");
        rateLbl.setFont(ThemeManager.font(Font.PLAIN, 12));
        mutedLabels.add(rateLbl);

        JLabel bonusLbl = new JLabel(
                "Bonus >=5 kg: +" + Math.round(sampah.getPersentaseBonus() * 100) + "%");
        bonusLbl.setFont(ThemeManager.font(Font.BOLD, 10));
        greenLabels.add(bonusLbl);

        p.add(nameLbl);
        p.add(Box.createVerticalStrut(4));
        p.add(rateLbl);
        p.add(Box.createVerticalStrut(6));
        p.add(bonusLbl);

        p.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selectedSampah = sampah;
                updateWasteCardStyles();
                recalculate();
            }
        });
        wasteCards.add(p);
        return p;
    }

    private JPanel buildCalculationPanel() {
        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        // Green gradient banner
        RoundedPanel banner = new RoundedPanel(14, new Color(0x4C9B3A), new Color(0x74C45D));
        banner.setLayout(new BorderLayout());
        banner.setBorder(new EmptyBorder(14, 18, 14, 18));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 106));

        JPanel bText = new JPanel();
        bText.setOpaque(false);
        bText.setLayout(new BoxLayout(bText, BoxLayout.Y_AXIS));
        JLabel bEye = new JLabel("ESTIMASI POIN DIDAPAT");
        bEye.setFont(ThemeManager.font(Font.BOLD, 10));
        bEye.setForeground(new Color(255, 255, 255, 200));

        bannerPointsLbl = new JLabel("825 pts");
        bannerPointsLbl.setFont(ThemeManager.font(Font.BOLD, 28));
        bannerPointsLbl.setForeground(Color.WHITE);

        bannerRupiahLbl = new JLabel("Setara Rp 8.250");
        bannerRupiahLbl.setFont(ThemeManager.font(Font.PLAIN, 12));
        bannerRupiahLbl.setForeground(new Color(255, 255, 255, 215));

        bText.add(bEye);
        bText.add(Box.createVerticalStrut(4));
        bText.add(bannerPointsLbl);
        bText.add(Box.createVerticalStrut(2));
        bText.add(bannerRupiahLbl);
        banner.add(bText, BorderLayout.CENTER);

        // Calculation breakdown card
        RoundedPanel calcCard = new RoundedPanel(14, ThemeManager::card, ThemeManager::line);
        calcCard.setLayout(new BoxLayout(calcCard, BoxLayout.Y_AXIS));
        calcCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        calcCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));

        JLabel cEye = new JLabel("KALKULASI REAL-TIME");
        cEye.setFont(ThemeManager.font(Font.BOLD, 10));
        eyebrowLabels.add(cEye);
        JLabel cTitle = new JLabel("Rincian Perhitungan");
        cTitle.setFont(ThemeManager.font(Font.BOLD, 16));
        primaryLabels.add(cTitle);

        calcTypeVal = new JLabel("-");
        calcWeightVal = new JLabel("-");
        calcRateVal = new JLabel("-");
        calcBaseVal = new JLabel("-");
        calcBonusLabel = new JLabel("Bonus setoran >= 5 kg");
        calcBonusVal = new JLabel("+0 pts");
        calcTotalVal = new JLabel("0 pts");

        calcCard.add(alignLeft(cEye));
        calcCard.add(Box.createVerticalStrut(2));
        calcCard.add(alignLeft(cTitle));
        calcCard.add(Box.createVerticalStrut(14));
        calcCard.add(alignLeft(calcRow("Jenis sampah", calcTypeVal, false)));
        calcCard.add(alignLeft(calcRow("Berat", calcWeightVal, false)));
        calcCard.add(alignLeft(calcRow("Harga per kg", calcRateVal, false)));
        calcCard.add(alignLeft(calcRow("Poin dasar", calcBaseVal, false)));
        calcCard.add(alignLeft(calcBonusRow()));
        calcCard.add(Box.createVerticalStrut(10));
        calcCard.add(alignLeft(calcTotalRow()));

        // Info note card
        RoundedPanel infoCard = new RoundedPanel(12, ThemeManager::subtleBg, ThemeManager::line);
        infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));
        infoCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        infoCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        JLabel infoTitle = new JLabel("Skema bonus otomatis (Polymorphism)");
        infoTitle.setFont(ThemeManager.font(Font.BOLD, 12));
        primaryLabels.add(infoTitle);
        infoCopyArea = UiFactory.createWrappingText(
                "Bonus aktif untuk setoran >= 5 kg: Kertas +10%, Plastik +15%, Logam +5%.",
                ThemeManager.font(Font.PLAIN, 11));
        infoCard.add(alignLeft(infoTitle));
        infoCard.add(Box.createVerticalStrut(4));
        infoCard.add(alignLeft(infoCopyArea));

        stack.add(alignLeft(banner));
        stack.add(Box.createVerticalStrut(12));
        stack.add(alignLeft(calcCard));
        stack.add(Box.createVerticalStrut(12));
        stack.add(alignLeft(infoCard));
        stack.add(Box.createVerticalGlue());
        return stack;
    }

    private JPanel calcRow(String left, JLabel rightVal, boolean highlight) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel l = new JLabel(left);
        l.setFont(ThemeManager.font(Font.PLAIN, 12));
        mutedLabels.add(l);
        rightVal.setFont(ThemeManager.font(Font.BOLD, 12));
        if (!highlight) {
            primaryLabels.add(rightVal);
        }
        row.add(l, BorderLayout.WEST);
        row.add(rightVal, BorderLayout.EAST);
        return row;
    }

    private JPanel calcBonusRow() {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        calcBonusLabel.setFont(ThemeManager.font(Font.PLAIN, 12));
        mutedLabels.add(calcBonusLabel);
        calcBonusVal.setFont(ThemeManager.font(Font.BOLD, 12));
        greenLabels.add(calcBonusVal);
        row.add(calcBonusLabel, BorderLayout.WEST);
        row.add(calcBonusVal, BorderLayout.EAST);
        return row;
    }

    private JPanel calcTotalRow() {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        JLabel l = new JLabel("Total poin");
        l.setFont(ThemeManager.font(Font.BOLD, 13));
        primaryLabels.add(l);
        calcTotalVal.setFont(ThemeManager.font(Font.BOLD, 20));
        goldLabels.add(calcTotalVal);
        row.add(l, BorderLayout.WEST);
        row.add(calcTotalVal, BorderLayout.EAST);
        return row;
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
        updateMemberCard();
        updateWasteCardStyles();
        recalculate();
    }

    private void updateMemberCard() {
        Customer selected = (Customer) memberCombo.getSelectedItem();
        if (selected == null) {
            miniAvatar.setText("-");
            miniNameLbl.setText("Belum ada member");
            miniSubLbl.setText("-");
            miniPtsLbl.setText("0 pts");
            return;
        }
        miniAvatar.setText(UiFactory.initials(selected.getNama()));
        miniNameLbl.setText(selected.getNama());
        String statusText = "AKTIF".equals(selected.getStatusOtomatis()) ? "Member Aktif" : "Member Pasif";
        miniSubLbl.setText(selected.getKodeMember() + " · " + statusText);
        miniPtsLbl.setText(UiFactory.formatNumber(selected.getSaldoPoin()) + " pts");
    }

    private void updateWasteCardStyles() {
        for (int i = 0; i < wasteTypes.length; i++) {
            RoundedPanel card = wasteCards.get(i);
            boolean active = wasteTypes[i] == selectedSampah;
            if (active) {
                card.setColors(ThemeManager::roseSoft, ThemeManager::rose);
            } else {
                card.setColors(ThemeManager::card, ThemeManager::line);
            }
        }
    }

    private void recalculate() {
        double weight = parseWeight();
        String name = selectedSampah.getNamaKategori().substring(0, 1)
                + selectedSampah.getNamaKategori().substring(1).toLowerCase(Locale.ROOT);
        int bonusPct = (int) Math.round(selectedSampah.getPersentaseBonus() * 100);

        calcTypeVal.setText(name);
        calcRateVal.setText(selectedSampah.getPoinPerKg() + " pts");
        calcBonusLabel.setText("Bonus setoran >= 5 kg (+" + bonusPct + "%)");

        if (weight <= 0 || weight > Sampah.MAKS_BERAT_KG) {
            calcWeightVal.setText(weight > Sampah.MAKS_BERAT_KG ? "> batas" : "0 kg");
            calcBaseVal.setText("0 pts");
            calcBonusVal.setText("+0 pts");
            calcTotalVal.setText("0 pts");
            bannerPointsLbl.setText("0 pts");
            bannerRupiahLbl.setText(
                    weight > Sampah.MAKS_BERAT_KG
                            ? "Maksimal " + (int) Sampah.MAKS_BERAT_KG + " kg"
                            : "Masukkan berat > 0 kg");
            submitBtn.setEnabled(false);
            return;
        }

        try {
            BigDecimal beratDb = Sampah.normalisasiBerat(weight);
            int totalPoin = selectedSampah.hitungPoin(beratDb.doubleValue());
            int basePoin = beratDb
                    .multiply(BigDecimal.valueOf(selectedSampah.getPoinPerKg()))
                    .setScale(0, RoundingMode.HALF_UP)
                    .intValueExact();
            int bonusPoin = Math.max(0, totalPoin - basePoin);
            long rupiah = (long) totalPoin * Customer.NILAI_RUPIAH_PER_POIN;

            calcWeightVal.setText(String.format(Locale.US, "%.2f kg", beratDb.doubleValue()));
            calcBaseVal.setText(UiFactory.formatNumber(basePoin) + " pts");
            calcBonusVal.setText("+" + UiFactory.formatNumber(bonusPoin) + " pts");
            calcTotalVal.setText(UiFactory.formatNumber(totalPoin) + " pts");
            bannerPointsLbl.setText(UiFactory.formatNumber(totalPoin) + " pts");
            bannerRupiahLbl.setText("Setara Rp " + UiFactory.formatNumber(rupiah));
            submitBtn.setEnabled(memberCombo.getSelectedItem() != null && totalPoin > 0);
        } catch (IllegalArgumentException ex) {
            calcWeightVal.setText("0 kg");
            calcBaseVal.setText("0 pts");
            calcBonusVal.setText("+0 pts");
            calcTotalVal.setText("0 pts");
            bannerPointsLbl.setText("0 pts");
            bannerRupiahLbl.setText(ex.getMessage());
            submitBtn.setEnabled(false);
        }
    }

    private double parseWeight() {
        try {
            String raw = weightField.getText().trim().replace(',', '.');
            if (raw.isEmpty()) {
                return 0;
            }
            double val = Double.parseDouble(raw);
            return (Double.isNaN(val) || Double.isInfinite(val)) ? 0 : val;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void resetForm() {
        selectedSampah = wasteTypes[0];
        weightField.setText("5");
        notesArea.setText("");
        updateWasteCardStyles();
        recalculate();
    }

    private void submitDeposit() {
        Customer selected = (Customer) memberCombo.getSelectedItem();
        double rawWeight = parseWeight();
        if (selected == null) {
            JOptionPane.showMessageDialog(
                    this, "Pilih member terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BigDecimal beratDb;
        int expectedPoints;
        try {
            beratDb = Sampah.normalisasiBerat(rawWeight);
            expectedPoints = selectedSampah.hitungPoin(beratDb.doubleValue());
            transaksiDAO.catatSetor(
                    selected, currentAdmin, selectedSampah, beratDb.doubleValue(), notesArea.getText());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Validasi Data", JOptionPane.WARNING_MESSAGE);
            return;
        } catch (RuntimeException ex) {
            if (mainFrame != null) {
                mainFrame.handleDatabaseError("Gagal menyimpan setoran sampah", ex);
            } else {
                JOptionPane.showMessageDialog(
                        this, ex.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }

        notesArea.setText("");
        try {
            if (mainFrame != null) {
                mainFrame.refreshAllData();
            }
        } catch (RuntimeException refreshEx) {
            JOptionPane.showMessageDialog(
                    this,
                    String.format(
                            Locale.US,
                            "Setoran %s (%.2f kg) berhasil dicatat, tetapi gagal memuat ulang tampilan:\n%s",
                            selectedSampah.getNamaKategori(),
                            beratDb.doubleValue(),
                            refreshEx.getMessage()),
                    "Peringatan Refresh",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(
                this,
                String.format(
                        Locale.US,
                        "Setoran %s (%.2f kg) berhasil!\n+%s pts ditambahkan ke %s.",
                        selectedSampah.getNamaKategori(),
                        beratDb.doubleValue(),
                        UiFactory.formatNumber(expectedPoints),
                        selected.getNama()),
                "Setoran Berhasil",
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
        for (JLabel lbl : greenLabels) {
            lbl.setForeground(ThemeManager.green());
        }
        for (JLabel lbl : goldLabels) {
            lbl.setForeground(ThemeManager.gold());
        }
        infoCopyArea.setForeground(ThemeManager.muted());
        UiFactory.styleComboBox(memberCombo);
        UiFactory.styleTextField(weightField, false);
        UiFactory.styleTextAreaInScroll(notesArea, noteScroll);
        updateWasteCardStyles();
        repaint();
    }
}
