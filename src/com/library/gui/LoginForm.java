package com.library.gui;

import com.library.dao.UserDAO;
import com.library.gui.components.PromptPasswordField;
import com.library.gui.components.PromptTextField;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class LoginForm extends JFrame {

    private PromptTextField txtUsername;
    private PromptPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnCancel;
    private JLabel forgotPasswordLabel;
    private final UserDAO userDAO;

    private static final Color DARK_BACKGROUND = new Color(34, 40, 49);
    private static final Color PRIMARY_BUTTON_COLOR = new Color(0, 123, 255);
    private static final Color CANCEL_BUTTON_COLOR = new Color(108, 117, 125);
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color FORGOT_PASSWORD_COLOR = new Color(0, 123, 255);

    public LoginForm() {
        userDAO = new UserDAO();

        setTitle("Library Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 550);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(DARK_BACKGROUND);
        mainPanel.setLayout(new GridBagLayout());
        add(mainPanel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel iconLabel = new JLabel();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("resources/icons/library_icon.png")) {
            if (is != null) {
                ImageIcon originalIcon = new ImageIcon(ImageIO.read(is));
                Image scaledImg = originalIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                iconLabel.setIcon(new ImageIcon(scaledImg));
            } else {
                iconLabel.setText("📖");
                iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 72));
                iconLabel.setForeground(TEXT_COLOR);
            }
        } catch (IOException e) {
            iconLabel.setText("📖");
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 72));
            iconLabel.setForeground(TEXT_COLOR);
        }
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(iconLabel, gbc);

        JLabel titleLabel = new JLabel("LIBRARY LOGIN");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1;
        mainPanel.add(titleLabel, gbc);

        ImageIcon userIcon = getIcon("resources/icons/user_icon.png", 20);
        txtUsername = new PromptTextField("Username", userIcon);
        txtUsername.setPreferredSize(new Dimension(250, 40));
        gbc.gridy = 2;
        mainPanel.add(txtUsername, gbc);

        ImageIcon lockIcon = getIcon("resources/icons/lock_icon.png", 20);
        txtPassword = new PromptPasswordField("Password", lockIcon);
        txtPassword.setPreferredSize(new Dimension(250, 40));
        gbc.gridy = 3;
        mainPanel.add(txtPassword, gbc);

        btnLogin = new JButton("LOGIN");
        btnLogin.setPreferredSize(new Dimension(120, 40));
        btnLogin.setBackground(PRIMARY_BUTTON_COLOR);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setOpaque(true);
        btnLogin.addActionListener(e -> authenticateUser());
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        mainPanel.add(btnLogin, gbc);
        getRootPane().setDefaultButton(btnLogin);

        btnCancel = new JButton("Cancel");
        btnCancel.setPreferredSize(new Dimension(120, 40));
        btnCancel.setBackground(CANCEL_BUTTON_COLOR);
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnCancel.setFocusPainted(false);
        btnCancel.setBorderPainted(false);
        btnCancel.setOpaque(true);
        btnCancel.addActionListener(e -> System.exit(0));
        gbc.gridx = 1;
        gbc.gridy = 4;
        mainPanel.add(btnCancel, gbc);

        forgotPasswordLabel = new JLabel("Forgot Password?");
        forgotPasswordLabel.setForeground(FORGOT_PASSWORD_COLOR);
        forgotPasswordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        forgotPasswordLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotPasswordLabel.setHorizontalAlignment(SwingConstants.CENTER);
        forgotPasswordLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                JOptionPane.showMessageDialog(
                        LoginForm.this,
                        "Please contact your system administrator to reset your password.",
                        "Forgot Password",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        mainPanel.add(forgotPasswordLabel, gbc);

        setVisible(true);
    }

    private ImageIcon getIcon(String path, int size) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(path)) {
            if (is != null) {
                return new ImageIcon(ImageIO.read(is).getScaledInstance(size, size, Image.SCALE_SMOOTH));
            }
        } catch (IOException e) {
            System.err.println("Failed to load icon from " + path);
        }
        return new ImageIcon(new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB));
    }

    private void authenticateUser() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Username and password are required.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (userDAO.authenticate(username, password)) {
            JOptionPane.showMessageDialog(this, "Login Successful!");
            new MainDashboardForm();
            dispose();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid Username or Password.",
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Warning: Could not apply system LookAndFeel: " + e.getMessage());
        }
        SwingUtilities.invokeLater(LoginForm::new);
    }
}
