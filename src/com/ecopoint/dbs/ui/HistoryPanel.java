package com.ecopoint.dbs.ui;

import com.ecopoint.dbs.dao.TransaksiDAO;
import com.ecopoint.dbs.model.AuditLog;
import com.ecopoint.dbs.model.Transaksi;
import com.ecopoint.dbs.ui.UiFactory.OutlineButton;
import com.ecopoint.dbs.ui.UiFactory.RoundedPanel;
import com.ecopoint.dbs.util.ThemeManager;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

/**
 * Halaman Riwayat Transaksi (Immutable Ledger) & Log Aktivitas Admin (Menu 4).
 */
public class HistoryPanel extends JPanel {

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"));

    private final MainFrame mainFrame;
    private final TransaksiDAO transaksiDAO;
    private String activeSubTab = "TRANSACTIONS";
    private String loadedSchemaTab;
    private Timer searchDebounceTimer;

    private OutlineButton trxTabBtn;
    private OutlineButton logTabBtn;
    private JLabel ledgerText;
    private JTextField searchField;
    private JComboBox<String> typeFilterCombo;
    private DefaultTableModel tableModel;
    private JTable table;
    private JScrollPane scrollPane;
    private JLabel footerCountLabel;

    private final List<JLabel> primaryLabels = new ArrayList<>();
    private final List<JLabel> mutedLabels = new ArrayList<>();
    private final List<JLabel> eyebrowLabels = new ArrayList<>();

    public HistoryPanel(TransaksiDAO transaksiDAO) {
        this(null, transaksiDAO);
    }

    public HistoryPanel(MainFrame mainFrame, TransaksiDAO transaksiDAO) {
        this.mainFrame = mainFrame;
        this.transaksiDAO = transaksiDAO;
        setOpaque(false);
        setLayout(new BorderLayout());
        initComponents();
        if (mainFrame == null) {
            refreshData();
        }
        applyTheme();
    }

    private void initComponents() {
        RoundedPanel card = new RoundedPanel(14, ThemeManager::card, ThemeManager::line);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));

        // Top section
        JPanel topStack = new JPanel();
        topStack.setOpaque(false);
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JPanel headLeft = new JPanel();
        headLeft.setOpaque(false);
        headLeft.setLayout(new BoxLayout(headLeft, BoxLayout.Y_AXIS));
        JLabel eye = new JLabel("AKTIVITAS SISTEM");
        eye.setFont(ThemeManager.font(Font.BOLD, 10));
        eyebrowLabels.add(eye);
        JLabel title = new JLabel("Riwayat & Audit Log");
        title.setFont(ThemeManager.font(Font.BOLD, 18));
        primaryLabels.add(title);
        headLeft.add(eye);
        headLeft.add(Box.createVerticalStrut(2));
        headLeft.add(title);

        OutlineButton exportBtn = new OutlineButton(
                "Ekspor CSV", 10, ThemeManager::text, ThemeManager::card, ThemeManager::line);
        exportBtn.addActionListener(e -> exportCsv());

        head.add(headLeft, BorderLayout.WEST);
        head.add(exportBtn, BorderLayout.EAST);

        // Sub-tabs row
        RoundedPanel tabStrip = new RoundedPanel(10, ThemeManager::subtleBg, ThemeManager::line);
        tabStrip.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 4));
        tabStrip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        trxTabBtn = new OutlineButton(
                "Riwayat Transaksi (0)", 8, ThemeManager::text, ThemeManager::card, ThemeManager::line);
        trxTabBtn.addActionListener(e -> {
            activeSubTab = "TRANSACTIONS";
            refreshData();
        });

        logTabBtn = new OutlineButton(
                "Log Aktivitas Admin (0)", 8, ThemeManager::muted, ThemeManager::subtleBg, ThemeManager::line);
        logTabBtn.addActionListener(e -> {
            activeSubTab = "AUDIT";
            refreshData();
        });

        tabStrip.add(trxTabBtn);
        tabStrip.add(logTabBtn);

        // Immutable ledger banner
        RoundedPanel ledgerBanner = new RoundedPanel(
                10, ThemeManager::greenSoft, () -> ThemeManager.isDarkMode() ? new java.awt.Color(0x2F5E41) : new java.awt.Color(0x86EFAC));
        ledgerBanner.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        ledgerBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        ledgerText = new JLabel(
                "<html><b>Immutable ledger</b> · Data transaksi bersifat permanen dan tidak dapat diubah atau dihapus.</html>");
        ledgerText.setFont(ThemeManager.font(Font.PLAIN, 11));
        ledgerBanner.add(ledgerText);

        // Search & Filter
        JPanel tools = new JPanel(new BorderLayout(10, 0));
        tools.setOpaque(false);
        tools.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        searchField = new UiFactory.SearchTextField(
                "Cari riwayat transaksi, kode member, atau aktivitas...");
        searchField.setPreferredSize(new Dimension(300, 36));
        searchField.setToolTipText("Cari transaksi, kode member, atau aktivitas...");
        searchDebounceTimer = new Timer(220, e -> populateTable());
        searchDebounceTimer.setRepeats(false);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                searchDebounceTimer.restart();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                searchDebounceTimer.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                searchDebounceTimer.restart();
            }
        });

        typeFilterCombo = new JComboBox<>(new String[] {"Semua Tipe", "SETOR", "TARIK"});
        typeFilterCombo.setPreferredSize(new Dimension(150, 36));
        typeFilterCombo.addActionListener(e -> populateTable());

        tools.add(searchField, BorderLayout.CENTER);
        tools.add(typeFilterCombo, BorderLayout.EAST);

        topStack.add(alignLeft(head));
        topStack.add(Box.createVerticalStrut(12));
        topStack.add(alignLeft(tabStrip));
        topStack.add(Box.createVerticalStrut(10));
        topStack.add(alignLeft(ledgerBanner));
        topStack.add(Box.createVerticalStrut(10));
        topStack.add(alignLeft(tools));

        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel) {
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
        table.setRowHeight(42);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new HistoryRenderer());

        scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        footerCountLabel = new JLabel("Menampilkan 0 entri");
        footerCountLabel.setFont(ThemeManager.font(Font.PLAIN, 11));
        mutedLabels.add(footerCountLabel);

        card.add(topStack, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(footerCountLabel, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
    }

    private <T extends Component> T alignLeft(T comp) {
        if (comp instanceof javax.swing.JComponent jc) {
            jc.setAlignmentX(LEFT_ALIGNMENT);
        }
        return comp;
    }

    public void refreshData() {
        try {
            int trxCount = transaksiDAO.countTransactions();
            int logCount = transaksiDAO.countAuditLogs();
            trxTabBtn.setText("Riwayat Transaksi (" + trxCount + ")");
            logTabBtn.setText("Log Aktivitas Admin (" + logCount + ")");
        } catch (RuntimeException ex) {
            reportDatabaseError("Gagal memuat ringkasan riwayat", ex);
            return;
        }

        boolean isTrx = "TRANSACTIONS".equals(activeSubTab);
        typeFilterCombo.setVisible(isTrx);
        updateTabButtonStyles();
        populateTable();
    }

    private void updateTabButtonStyles() {
        boolean isTrx = "TRANSACTIONS".equals(activeSubTab);
        if (isTrx) {
            trxTabBtn.setSuppliers(ThemeManager::rose, ThemeManager::card, ThemeManager::rose);
            logTabBtn.setSuppliers(ThemeManager::muted, ThemeManager::subtleBg, ThemeManager::line);
        } else {
            logTabBtn.setSuppliers(ThemeManager::rose, ThemeManager::card, ThemeManager::rose);
            trxTabBtn.setSuppliers(ThemeManager::muted, ThemeManager::subtleBg, ThemeManager::line);
        }
    }

    private void populateTable() {
        String kw = searchField == null ? "" : searchField.getText().trim();
        try {
            if ("TRANSACTIONS".equals(activeSubTab)) {
                String filter = typeFilterCombo == null
                        ? "Semua Tipe"
                        : String.valueOf(typeFilterCombo.getSelectedItem());
                List<Transaksi> rows = transaksiDAO.findAll(filter, kw);
                Object[][] data = buildTransactionRows(rows);
                if (!"TRANSACTIONS".equals(loadedSchemaTab)) {
                    tableModel.setDataVector(
                            data,
                            new String[] {
                                "ID TRANSAKSI", "WAKTU", "MEMBER", "TIPE", "DETAIL", "PERUBAHAN", "ADMIN"
                            });
                    configureTransactionColumns();
                    loadedSchemaTab = "TRANSACTIONS";
                } else {
                    tableModel.setRowCount(0);
                    for (Object[] row : data) {
                        tableModel.addRow(row);
                    }
                }
                footerCountLabel.setText("Menampilkan " + rows.size() + " riwayat transaksi");
            } else {
                List<AuditLog> logs = transaksiDAO.findAllLogs(kw);
                Object[][] data = buildAuditRows(logs);
                if (!"AUDIT".equals(loadedSchemaTab)) {
                    tableModel.setDataVector(
                            data,
                            new String[] {"ID LOG", "WAKTU", "ADMIN", "AKTIVITAS", "TARGET", "DETAIL"});
                    configureAuditColumns();
                    loadedSchemaTab = "AUDIT";
                } else {
                    tableModel.setRowCount(0);
                    for (Object[] row : data) {
                        tableModel.addRow(row);
                    }
                }
                footerCountLabel.setText("Menampilkan " + logs.size() + " log aktivitas admin");
            }
            if (mainFrame != null) {
                mainFrame.updateDbBadge(true);
            }
            table.repaint();
        } catch (RuntimeException ex) {
            reportDatabaseError("Gagal memuat data tabel riwayat", ex);
        }
    }

    private void reportDatabaseError(String context, RuntimeException ex) {
        if (mainFrame != null) {
            mainFrame.handleDatabaseError(context, ex);
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    context + ": " + ex.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void configureTransactionColumns() {
        TableColumnModel cm = table.getColumnModel();
        if (cm.getColumnCount() == 7) {
            int[] minWidths = {88, 122, 155, 104, 145, 90, 108};
            int[] prefWidths = {92, 130, 175, 112, 160, 98, 118};
            for (int i = 0; i < 7; i++) {
                cm.getColumn(i).setMinWidth(minWidths[i]);
                cm.getColumn(i).setPreferredWidth(prefWidths[i]);
            }
        }
    }

    private void configureAuditColumns() {
        TableColumnModel cm = table.getColumnModel();
        if (cm.getColumnCount() == 6) {
            int[] minWidths = {80, 122, 110, 118, 88, 240};
            int[] prefWidths = {86, 132, 124, 128, 94, 290};
            for (int i = 0; i < 6; i++) {
                cm.getColumn(i).setMinWidth(minWidths[i]);
                cm.getColumn(i).setPreferredWidth(prefWidths[i]);
            }
        }
    }

    private Object[][] buildTransactionRows(List<Transaksi> rows) {
        Object[][] data = new Object[rows.size()][7];
        for (int i = 0; i < rows.size(); i++) {
            Transaksi t = rows.get(i);
            boolean isSetor = "SETOR".equalsIgnoreCase(t.getJenisTransaksi());
            String detail = isSetor
                    ? String.format(Locale.US, "%s · %.2f kg", t.getKategoriSampah(), t.getBeratKg())
                    : (t.getMetodeTarik() + " · Rp " + UiFactory.formatNumber(t.getNilaiRupiah()));
            String change = (isSetor ? "+" : "-") + UiFactory.formatNumber(t.getPoin()) + " pts";

            data[i][0] = "TRX-" + String.format("%04d", t.getIdTransaksi());
            data[i][1] = t.getTanggal() != null ? t.getTanggal().format(TIME_FMT) : "-";
            data[i][2] = t.getKodeMemberSnapshot() + " · " + t.getNamaMemberSnapshot();
            data[i][3] = isSetor ? "Setor Sampah" : "Tarik " + t.getMetodeTarik();
            data[i][4] = detail;
            data[i][5] = change;
            data[i][6] = t.getNamaAdmin();
        }
        return data;
    }

    private Object[][] buildAuditRows(List<AuditLog> logs) {
        Object[][] data = new Object[logs.size()][6];
        for (int i = 0; i < logs.size(); i++) {
            AuditLog l = logs.get(i);
            data[i][0] = "LOG-" + String.format("%04d", l.getIdLog());
            data[i][1] = l.getWaktu() != null ? l.getWaktu().format(TIME_FMT) : "-";
            data[i][2] = l.getNamaAdmin();
            data[i][3] = l.getAksi();
            data[i][4] = l.getTargetKodeMember();
            data[i][5] = l.getDetailAktivitas();
        }
        return data;
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(
                "TRANSACTIONS".equals(activeSubTab) ? "riwayat_transaksi.csv" : "audit_log.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File target = chooser.getSelectedFile();
        if (!target.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            File parent = target.getParentFile();
            target = (parent != null)
                    ? new File(parent, target.getName() + ".csv")
                    : new File(target.getName() + ".csv");
        }
        if (target.exists()) {
            int overwrite = JOptionPane.showConfirmDialog(
                    this,
                    "File " + target.getName() + " sudah ada. Timpa file?",
                    "Konfirmasi Timpa File",
                    JOptionPane.YES_NO_OPTION);
            if (overwrite != JOptionPane.YES_OPTION) {
                return;
            }
        }
        try (PrintWriter out = new PrintWriter(new FileWriter(target, StandardCharsets.UTF_8))) {
            for (int c = 0; c < tableModel.getColumnCount(); c++) {
                if (c > 0) {
                    out.print(',');
                }
                out.print(escapeCsv(tableModel.getColumnName(c)));
            }
            out.println();
            for (int r = 0; r < tableModel.getRowCount(); r++) {
                for (int c = 0; c < tableModel.getColumnCount(); c++) {
                    if (c > 0) {
                        out.print(',');
                    }
                    Object val = tableModel.getValueAt(r, c);
                    out.print(escapeCsv(val == null ? "" : val.toString()));
                }
                out.println();
            }
            JOptionPane.showMessageDialog(
                    this, "File CSV berhasil disimpan ke:\n" + target.getAbsolutePath(),
                    "Ekspor Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal ekspor CSV: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String escapeCsv(String v) {
        String safe = v;
        String trimmedLeading = safe.stripLeading();
        if (!trimmedLeading.isEmpty()) {
            char first = trimmedLeading.charAt(0);
            if (first == '=' || first == '+' || first == '-' || first == '@'
                    || safe.charAt(0) == '\t' || safe.charAt(0) == '\r' || safe.charAt(0) == '\n') {
                safe = "'" + safe;
            }
        }
        return "\"" + safe.replace("\"", "\"\"") + "\"";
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
        ledgerText.setForeground(ThemeManager.green());
        updateTabButtonStyles();
        UiFactory.styleTextField(searchField, false);
        UiFactory.styleComboBox(typeFilterCombo);
        UiFactory.styleTable(table, scrollPane);
        table.repaint();
        repaint();
    }

    private class HistoryRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            JLabel c = (JLabel) super.getTableCellRendererComponent(
                    tbl, value, isSelected, hasFocus, row, col);
            c.putClientProperty("html.disable", Boolean.TRUE);
            c.setBorder(new EmptyBorder(0, 10, 0, 10));
            c.setBackground(isSelected ? ThemeManager.selectedRowBg() : ThemeManager.card());
            String text = value == null ? "" : value.toString();

            if (col == 0) {
                c.setForeground(ThemeManager.rose());
                c.setFont(ThemeManager.font(Font.BOLD, 12));
            } else if ("TRANSACTIONS".equals(activeSubTab) && col == 5) {
                c.setFont(ThemeManager.font(Font.BOLD, 12));
                c.setForeground(text.startsWith("+") ? ThemeManager.green() : ThemeManager.danger());
            } else if (col == 2) {
                c.setForeground(ThemeManager.text());
                c.setFont(ThemeManager.font(Font.BOLD, 12));
            } else {
                c.setForeground(ThemeManager.muted());
                c.setFont(ThemeManager.font(Font.PLAIN, 12));
            }
            return c;
        }
    }
}
