package com.ecopoint.dbs.ui;

import com.ecopoint.dbs.dao.AdminDAO;
import com.ecopoint.dbs.model.Admin;
import com.ecopoint.dbs.ui.UiFactory.GradientButton;
import com.ecopoint.dbs.ui.UiFactory.RoundedPanel;
import com.ecopoint.dbs.util.ThemeManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Jendela Login Portal Admin EcoPoint (Java Swing).
 */
public class LoginFrame extends JFrame {

    private final AdminDAO adminDAO;
    private JPanel rootPanel;
    private JLabel brandLabel;
    private RoundedPanel loginCard;
    private JLabel eyebrowLabel;
    private JLabel titleLabel;
    private JLabel subtitleLabel;
    private JLabel userLabel;
    private JTextField usernameField;
    private JLabel passLabel;
    private JLabel forgotLabel;
    private JPasswordField passwordField;
    private JLabel errorLabel;
    private GradientButton loginButton;
    private RoundedPanel securePill;
    private JLabel secureTextLabel;
    private JLabel copyrightLabel;
    private JScrollPane centerScroll;

    public LoginFrame() {
        this.adminDAO = new AdminDAO();
        ThemeManager.applyByLocalTime();
        setTitle("EcoPoint - Login Admin");
        setSize(1180, 740);
        setMinimumSize(new Dimension(860, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        applyTheme();
    }

    private void initComponents() {
        rootPanel = new JPanel(new BorderLayout());

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(18, 28, 10, 28));

        JPanel miniBrand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        miniBrand.setOpaque(false);
        JLabel miniLogo = new JLabel(ThemeManager.loadLogo(34));
        brandLabel = new JLabel("EcoPoint");
        brandLabel.setFont(ThemeManager.font(Font.BOLD, 16));
        miniBrand.add(miniLogo);
        miniBrand.add(brandLabel);

        topBar.add(miniBrand, BorderLayout.WEST);

        // Center card wrapper
        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        loginCard = new RoundedPanel(20, ThemeManager::card, ThemeManager::line);
        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setBorder(new EmptyBorder(28, 32, 26, 32));
        loginCard.setMinimumSize(new Dimension(410, 480));
        loginCard.setMaximumSize(new Dimension(440, 620));

        JLabel heroLogo = new JLabel(ThemeManager.loadLogo(76));
        heroLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        eyebrowLabel = new JLabel("ADMIN PORTAL");
        eyebrowLabel.setFont(ThemeManager.font(Font.BOLD, 10));
        eyebrowLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        titleLabel = new JLabel("Selamat datang kembali");
        titleLabel.setFont(ThemeManager.font(Font.BOLD, 21));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        subtitleLabel = new JLabel("Masuk untuk mengelola layanan Bank Sampah Digital.");
        subtitleLabel.setFont(ThemeManager.font(Font.PLAIN, 12));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        userLabel = new JLabel("Username");
        userLabel.setFont(ThemeManager.font(Font.BOLD, 11));
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 5, 0);
        formPanel.add(userLabel, gbc);

        usernameField = new JTextField();
        usernameField.setToolTipText("Masukkan username admin atau operator");
        usernameField.setPreferredSize(new Dimension(346, 38));
        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        formPanel.add(usernameField, gbc);

        JPanel passRow = new JPanel(new BorderLayout());
        passRow.setOpaque(false);
        passLabel = new JLabel("Password");
        passLabel.setFont(ThemeManager.font(Font.BOLD, 11));
        forgotLabel = new JLabel("Lupa password?");
        forgotLabel.setFont(ThemeManager.font(Font.BOLD, 11));
        forgotLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forgotLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                JOptionPane.showMessageDialog(
                        LoginFrame.this,
                        "Hubungi Super Administrator untuk melakukan reset password akun operator.",
                        "Bantuan Akses Admin",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
        passRow.add(passLabel, BorderLayout.WEST);
        passRow.add(forgotLabel, BorderLayout.EAST);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 5, 0);
        formPanel.add(passRow, gbc);

        passwordField = new JPasswordField();
        passwordField.setToolTipText("Masukkan password admin");
        passwordField.setPreferredSize(new Dimension(346, 38));
        passwordField.addActionListener(e -> handleLogin());
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 6, 0);
        formPanel.add(passwordField, gbc);

        errorLabel = new JLabel(" ");
        errorLabel.setFont(ThemeManager.font(Font.BOLD, 11));
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 8, 0);
        formPanel.add(errorLabel, gbc);

        loginButton = new GradientButton(
                "Masuk ke Portal", 10, new Color(0xE5555C), new Color(0xEF7770));
        loginButton.setPreferredSize(new Dimension(346, 42));
        loginButton.addActionListener(e -> handleLogin());
        gbc.gridy = 5;
        gbc.insets = new Insets(2, 0, 12, 0);
        formPanel.add(loginButton, gbc);

        securePill = new RoundedPanel(10, ThemeManager::subtleBg, ThemeManager::line);
        securePill.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 9));
        securePill.setMaximumSize(new Dimension(360, 44));
        secureTextLabel = new JLabel("Autentikasi PBKDF2 · Sistem internal EcoPoint");
        secureTextLabel.setFont(ThemeManager.font(Font.PLAIN, 11));
        securePill.add(secureTextLabel);

        loginCard.add(heroLogo);
        loginCard.add(Box.createVerticalStrut(12));
        loginCard.add(eyebrowLabel);
        loginCard.add(Box.createVerticalStrut(4));
        loginCard.add(titleLabel);
        loginCard.add(Box.createVerticalStrut(4));
        loginCard.add(subtitleLabel);
        loginCard.add(Box.createVerticalStrut(20));
        loginCard.add(formPanel);
        loginCard.add(securePill);

        copyrightLabel = new JLabel("EcoPoint - Data Bank Sampah", SwingConstants.CENTER);
        copyrightLabel.setFont(ThemeManager.font(Font.PLAIN, 11));
        copyrightLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        stack.add(loginCard);
        stack.add(Box.createVerticalStrut(16));
        stack.add(copyrightLabel);
        centerWrap.add(stack);

        centerScroll = new JScrollPane(centerWrap);
        centerScroll.getVerticalScrollBar().setUnitIncrement(16);

        rootPanel.add(topBar, BorderLayout.NORTH);
        rootPanel.add(centerScroll, BorderLayout.CENTER);
        setContentPane(rootPanel);
    }

    private void applyTheme() {
        rootPanel.setBackground(ThemeManager.bg());
        brandLabel.setForeground(ThemeManager.text());
        eyebrowLabel.setForeground(ThemeManager.rose());
        titleLabel.setForeground(ThemeManager.text());
        subtitleLabel.setForeground(ThemeManager.muted());
        userLabel.setForeground(ThemeManager.text());
        passLabel.setForeground(ThemeManager.text());
        forgotLabel.setForeground(ThemeManager.rose());
        errorLabel.setForeground(ThemeManager.danger());
        secureTextLabel.setForeground(ThemeManager.muted());
        copyrightLabel.setForeground(ThemeManager.muted());
        UiFactory.styleTextField(usernameField, false);
        UiFactory.stylePasswordField(passwordField);
        UiFactory.styleScrollPane(centerScroll, ThemeManager.bg(), false);
        rootPanel.repaint();
    }

    public void handleLogin() {
        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();
        if (username.isEmpty() || password.length == 0) {
            java.util.Arrays.fill(password, '\0');
            errorLabel.setText("Username dan password wajib diisi.");
            return;
        }
        Admin admin;
        try {
            admin = adminDAO.login(username, password);
        } catch (RuntimeException ex) {
            errorLabel.setText("Koneksi PostgreSQL bermasalah.");
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Gagal Terhubung ke PostgreSQL",
                    JOptionPane.ERROR_MESSAGE);
            return;
        } finally {
            java.util.Arrays.fill(password, '\0');
        }

        if (admin == null) {
            errorLabel.setText("Username atau password salah.");
            return;
        }
        errorLabel.setText(" ");
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame(admin);
            mainFrame.setVisible(true);
            dispose();
        });
    }
}
