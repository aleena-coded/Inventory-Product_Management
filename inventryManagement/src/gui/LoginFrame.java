package gui;

import filehandling.FileManager;
import model.Admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class LoginFrame extends JFrame {

    private final Admin admin = new Admin("admin", "admin123");
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        setTitle("Inventory Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 480);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIUtils.PRIMARY);

        JPanel header = new JPanel();
        header.setBackground(UIUtils.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(40, 20, 20, 20));
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel iconLabel = new JLabel("\uD83D\uDCCB", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("Inventory & Sales Manager", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Sign in to continue", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(200, 220, 255));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(iconLabel);
        header.add(Box.createVerticalStrut(10));
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitleLabel);

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createEmptyBorder(30, 35, 30, 35));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.gridwidth = 2;

        gbc.gridy = 0;
        formCard.add(createFieldLabel("Username"), gbc);

        gbc.gridy = 1;
        usernameField = UIUtils.createTextField(20);
        formCard.add(usernameField, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(15, 0, 5, 0);
        formCard.add(createFieldLabel("Password"), gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(5, 0, 5, 0);
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(206, 212, 218)),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        formCard.add(passwordField, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(25, 0, 5, 0);
        JButton loginBtn = UIUtils.createPrimaryButton("Sign In");
        loginBtn.setPreferredSize(new Dimension(200, 38));
        loginBtn.addActionListener(e -> attemptLogin());
        formCard.add(loginBtn, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(15, 0, 0, 0);
        JLabel hintLabel = new JLabel("Default: admin / admin123", SwingConstants.CENTER);
        hintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hintLabel.setForeground(UIUtils.TEXT_MUTED);
        formCard.add(hintLabel, gbc);

        KeyAdapter enterListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    attemptLogin();
                }
            }
        };
        usernameField.addKeyListener(enterListener);
        passwordField.addKeyListener(enterListener);

        root.add(header, BorderLayout.NORTH);
        root.add(formCard, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(UIUtils.TEXT);
        return label;
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            UIUtils.showError(this, "Please enter both username and password.");
            return;
        }

        if (admin.authenticate(username, password)) {
            FileManager.loadAll();
            dispose();
            SwingUtilities.invokeLater(() -> new MainFrame(admin).setVisible(true));
        } else {
            UIUtils.showError(this, "Invalid username or password.");
            passwordField.setText("");
            passwordField.requestFocus();
        }
    }
}
