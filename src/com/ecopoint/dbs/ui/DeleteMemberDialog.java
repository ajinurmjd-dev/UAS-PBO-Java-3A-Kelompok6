package com.ecopoint.dbs.ui;

import com.ecopoint.dbs.dao.CustomerDAO;
import com.ecopoint.dbs.model.Admin;
import com.ecopoint.dbs.model.Customer;
import com.ecopoint.dbs.ui.UiFactory.AvatarBadge;
import com.ecopoint.dbs.ui.UiFactory.GradientButton;
import com.ecopoint.dbs.ui.UiFactory.OutlineButton;
import com.ecopoint.dbs.ui.UiFactory.RoundedPanel;
import com.ecopoint.dbs.util.ThemeManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.security.SecureRandom;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Dialog Verifikasi 2 Langkah (Alasan + Simulasi OTP 6-digit Member) untuk menghapus member permanen.
 */
public class DeleteMemberDialog extends JDialog {

    private final Customer customer;
    private final Admin currentAdmin;
    private final CustomerDAO customerDAO;
    private final Runnable onDeleted;
    private final String generatedOtp;

    private JTextArea reasonArea;
    private JTextField otpField;
    private GradientButton confirmButton;

    public DeleteMemberDialog(
            Frame owner,
            Customer customer,
            Admin currentAdmin,
            CustomerDAO customerDAO,
            Runnable onDeleted) {
        super(owner, "Verifikasi 2 Langkah - Hapus Member", true);
        this.customer = java.util.Objects.requireNonNull(customer, "Member tidak boleh kosong.");
        this.currentAdmin = java.util.Objects.requireNonNull(currentAdmin, "Admin tidak boleh kosong.");
        this.customerDAO = java.util.Objects.requireNonNull(customerDAO, "CustomerDAO tidak boleh kosong.");
        this.onDeleted = java.util.Objects.requireNonNull(onDeleted, "Callback tidak boleh kosong.");
        this.generatedOtp = String.valueOf(100000 + new SecureRandom().nextInt(900000));

        Rectangle usable = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int dialogH = Math.min(670, Math.max(480, usable.height - 40));
        setSize(490, dialogH);
        setMinimumSize(new Dimension(440, 480));
        setResizable(true);
        setLocationRelativeTo(owner);
        initComponents();
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void initComponents() {
        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(ThemeManager.card());
        bg.setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("VERIFIKASI 2 LANGKAH");
        eyebrow.setFont(ThemeManager.font(Font.BOLD, 10));
        eyebrow.setForeground(ThemeManager.rose());

        JLabel title = new JLabel("Hapus member permanen?");
        title.setFont(ThemeManager.font(Font.BOLD, 18));
        title.setForeground(ThemeManager.text());

        JLabel copy = new JLabel("Data dan seluruh akses member akan dihapus dari sistem.");
        copy.setFont(ThemeManager.font(Font.PLAIN, 12));
        copy.setForeground(ThemeManager.muted());

        // Member card
        RoundedPanel memberCard = new RoundedPanel(12, ThemeManager::subtleBg, ThemeManager::line);
        memberCard.setLayout(new BorderLayout(12, 0));
        memberCard.setBorder(new EmptyBorder(12, 14, 12, 14));
        memberCard.setMaximumSize(new Dimension(420, 64));

        AvatarBadge avatar = new AvatarBadge(
                UiFactory.initials(customer.getNama()),
                38,
                new Color(0xDF5057),
                new Color(0xEE756E));

        JPanel memberInfo = new JPanel();
        memberInfo.setOpaque(false);
        memberInfo.setLayout(new BoxLayout(memberInfo, BoxLayout.Y_AXIS));
        JLabel nameLbl = new JLabel(customer.getNama());
        nameLbl.putClientProperty("html.disable", Boolean.TRUE);
        nameLbl.setFont(ThemeManager.font(Font.BOLD, 13));
        nameLbl.setForeground(ThemeManager.text());
        JLabel codeLbl = new JLabel(customer.getKodeMember());
        codeLbl.putClientProperty("html.disable", Boolean.TRUE);
        codeLbl.setFont(ThemeManager.font(Font.PLAIN, 11));
        codeLbl.setForeground(ThemeManager.muted());
        memberInfo.add(nameLbl);
        memberInfo.add(codeLbl);

        JLabel ptsLbl = new JLabel(UiFactory.formatNumber(customer.getSaldoPoin()) + " pts");
        ptsLbl.setFont(ThemeManager.font(Font.BOLD, 13));
        ptsLbl.setForeground(ThemeManager.gold());

        memberCard.add(avatar, BorderLayout.WEST);
        memberCard.add(memberInfo, BorderLayout.CENTER);
        memberCard.add(ptsLbl, BorderLayout.EAST);

        // Warning points forfeited
        RoundedPanel warningBox = new RoundedPanel(
                10,
                ThemeManager::goldSoft,
                () -> ThemeManager.isDarkMode() ? new Color(0x6B5825) : new Color(0xF5D06B));
        warningBox.setLayout(new BoxLayout(warningBox, BoxLayout.Y_AXIS));
        warningBox.setBorder(new EmptyBorder(10, 12, 10, 12));
        warningBox.setMaximumSize(new Dimension(430, 72));

        JLabel warnTitle = new JLabel(
                "Sisa " + UiFactory.formatNumber(customer.getSaldoPoin()) + " pts akan hangus");
        warnTitle.setFont(ThemeManager.font(Font.BOLD, 12));
        warnTitle.setForeground(ThemeManager.gold());
        JLabel warnSub = new JLabel("Saldo tidak dapat dipulihkan setelah member dihapus.");
        warnSub.setFont(ThemeManager.font(Font.PLAIN, 11));
        warnSub.setForeground(ThemeManager.muted());
        warningBox.add(warnTitle);
        warningBox.add(Box.createVerticalStrut(2));
        warningBox.add(warnSub);

        JLabel reasonLabel = new JLabel("Alasan penghapusan *");
        reasonLabel.setFont(ThemeManager.font(Font.BOLD, 11));
        reasonLabel.setForeground(ThemeManager.text());

        reasonArea = new JTextArea(2, 20);
        JScrollPane reasonScroll = new JScrollPane(reasonArea);
        UiFactory.styleTextAreaInScroll(reasonArea, reasonScroll);
        reasonScroll.setMaximumSize(new Dimension(430, 76));

        // Simulated OTP notification
        RoundedPanel otpNotice = new RoundedPanel(
                10,
                ThemeManager::greenSoft,
                () -> ThemeManager.isDarkMode() ? new Color(0x2F5E41) : new Color(0x86EFAC));
        otpNotice.setLayout(new BorderLayout(10, 0));
        otpNotice.setBorder(new EmptyBorder(10, 14, 10, 14));
        otpNotice.setMaximumSize(new Dimension(430, 68));

        JPanel noticeText = new JPanel();
        noticeText.setOpaque(false);
        noticeText.setLayout(new BoxLayout(noticeText, BoxLayout.Y_AXIS));
        JLabel simTag = new JLabel("SIMULASI NOTIFIKASI MEMBER");
        simTag.setFont(ThemeManager.font(Font.BOLD, 9));
        simTag.setForeground(ThemeManager.green());
        JLabel simSub = new JLabel("OTP penghapusan untuk " + customer.getKodeMember() + ":");
        simSub.setFont(ThemeManager.font(Font.PLAIN, 11));
        simSub.setForeground(ThemeManager.text());
        noticeText.add(simTag);
        noticeText.add(Box.createVerticalStrut(2));
        noticeText.add(simSub);

        JLabel otpValue = new JLabel(generatedOtp);
        otpValue.setFont(ThemeManager.font(Font.BOLD, 20));
        otpValue.setForeground(ThemeManager.green());

        otpNotice.add(noticeText, BorderLayout.CENTER);
        otpNotice.add(otpValue, BorderLayout.EAST);

        JLabel otpLabel = new JLabel("Masukkan 6 digit OTP *");
        otpLabel.setFont(ThemeManager.font(Font.BOLD, 11));
        otpLabel.setForeground(ThemeManager.text());

        otpField = new JTextField();
        UiFactory.styleTextField(otpField, false);
        otpField.setHorizontalAlignment(SwingConstants.CENTER);
        otpField.setFont(ThemeManager.font(Font.BOLD, 16));
        otpField.setPreferredSize(new Dimension(380, 44));
        otpField.setMaximumSize(new Dimension(430, 48));
        otpField.addActionListener(e -> {
            if (confirmButton.isEnabled()) {
                executeDelete();
            }
        });

        // Footer actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.setMaximumSize(new Dimension(420, 44));

        OutlineButton cancelButton = new OutlineButton(
                "Batal", 10, ThemeManager::text, ThemeManager::card, ThemeManager::line);
        cancelButton.addActionListener(e -> dispose());

        confirmButton = new GradientButton(
                "Konfirmasi Hapus", 10, new Color(0xDC2626), new Color(0xEF4444));
        confirmButton.setEnabled(false);
        confirmButton.addActionListener(e -> executeDelete());

        actions.add(cancelButton);
        actions.add(confirmButton);

        DocumentListener validator = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                validateInputs();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                validateInputs();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                validateInputs();
            }
        };
        reasonArea.getDocument().addDocumentListener(validator);
        otpField.getDocument().addDocumentListener(validator);

        content.add(alignLeft(eyebrow));
        content.add(Box.createVerticalStrut(4));
        content.add(alignLeft(title));
        content.add(Box.createVerticalStrut(4));
        content.add(alignLeft(copy));
        content.add(Box.createVerticalStrut(14));
        content.add(alignLeft(memberCard));
        content.add(Box.createVerticalStrut(10));
        content.add(alignLeft(warningBox));
        content.add(Box.createVerticalStrut(12));
        content.add(alignLeft(reasonLabel));
        content.add(Box.createVerticalStrut(5));
        content.add(alignLeft(reasonScroll));
        content.add(Box.createVerticalStrut(12));
        content.add(alignLeft(otpNotice));
        content.add(Box.createVerticalStrut(12));
        content.add(alignLeft(otpLabel));
        content.add(Box.createVerticalStrut(5));
        content.add(alignLeft(otpField));
        content.add(Box.createVerticalStrut(16));
        content.add(alignLeft(actions));

        JScrollPane dialogScroll = new JScrollPane(content);
        UiFactory.styleScrollPane(dialogScroll, ThemeManager.card(), false);
        dialogScroll.getVerticalScrollBar().setUnitIncrement(16);
        bg.add(dialogScroll, BorderLayout.CENTER);
        setContentPane(bg);
    }

    private <T extends java.awt.Component> T alignLeft(T comp) {
        if (comp instanceof javax.swing.JComponent jc) {
            jc.setAlignmentX(LEFT_ALIGNMENT);
        }
        return comp;
    }

    private void validateInputs() {
        boolean ready = !reasonArea.getText().trim().isEmpty()
                && generatedOtp.equals(otpField.getText().trim());
        confirmButton.setEnabled(ready);
    }

    private void executeDelete() {
        java.awt.Window owner = getOwner();
        try {
            customerDAO.deleteWithAudit(customer, currentAdmin, reasonArea.getText().trim());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Validasi Data", JOptionPane.WARNING_MESSAGE);
            return;
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
            return;
        }

        dispose();
        try {
            onDeleted.run();
        } catch (RuntimeException refreshEx) {
            JOptionPane.showMessageDialog(
                    owner,
                    "Member "
                            + customer.getKodeMember()
                            + " berhasil dihapus, tetapi gagal memuat ulang tampilan:\n"
                            + refreshEx.getMessage(),
                    "Peringatan Refresh",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(
                owner,
                "Member " + customer.getKodeMember() + " berhasil dihapus dan dicatat di Audit Log.",
                "Penghapusan Berhasil",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
