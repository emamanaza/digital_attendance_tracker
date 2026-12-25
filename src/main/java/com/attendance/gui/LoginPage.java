package com.attendance.gui;

import com.attendance.db.DBConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginPage extends JPanel {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JLabel lblStatus;

    public LoginPage() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_MAIN);

        // Remove the top header to center the card completely
        // Instead of a top-aligned header, we will put the title inside the card

        // Form Panel Wrapper
        JPanel pnlCenter = new JPanel(new GridBagLayout());
        pnlCenter.setBackground(UITheme.BG_MAIN);

        JPanel pnlForm = UITheme.createFormPanel();
        pnlForm.setPreferredSize(new Dimension(420, 560)); // More compact card dimensions
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Form Title & Subtitle
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        
        JLabel lblTitle = new JLabel("Welcome Back", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Inter", Font.BOLD, 36)); // Larger title
        lblTitle.setForeground(UITheme.TEXT_MAIN);
        pnlForm.add(lblTitle, gbc);
        
        gbc.gridy = 1;
        gbc.insets = new Insets(8, 10, 40, 10); // Reduced spacing after subtitle
        JLabel lblSub = new JLabel("Please sign in to continue", SwingConstants.CENTER);
        lblSub.setFont(new Font("Inter", Font.PLAIN, 15));
        lblSub.setForeground(UITheme.TEXT_MUTED);
        pnlForm.add(lblSub, gbc);
        
        // Form Fields
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 10, 8, 10);

        gbc.gridy = 2;
        JLabel lblUser = new JLabel("Username");
        UITheme.applyLabelStyle(lblUser);
        lblUser.setFont(new Font("Inter", Font.BOLD, 14));
        lblUser.setForeground(UITheme.TEXT_MAIN); // Labels are darker in the image
        pnlForm.add(lblUser, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 10, 20, 10); // Reduced spacing between fields
        txtUsername = new JTextField();
        UITheme.applyTextFieldStyle(txtUsername);
        txtUsername.putClientProperty("JTextField.placeholderText", "Enter your username");
        pnlForm.add(txtUsername, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 10, 8, 10);
        JLabel lblPass = new JLabel("Password");
        UITheme.applyLabelStyle(lblPass);
        lblPass.setFont(new Font("Inter", Font.BOLD, 14));
        lblPass.setForeground(UITheme.TEXT_MAIN);
        pnlForm.add(lblPass, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 10, 30, 10); // Reduced spacing before button
        txtPassword = new JPasswordField();
        UITheme.applyTextFieldStyle(txtPassword);
        txtPassword.putClientProperty("JTextField.placeholderText", "Enter your password");
        pnlForm.add(txtPassword, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(10, 10, 10, 10);
        btnLogin = new JButton("Sign In");
        UITheme.applyPrimaryButton(btnLogin);
        btnLogin.setPreferredSize(new Dimension(310, 52)); 
        btnLogin.setMinimumSize(new Dimension(310, 52));
        pnlForm.add(btnLogin, gbc);

        gbc.gridy = 7;
        gbc.insets = new Insets(10, 10, 0, 10);
        lblStatus = new JLabel("", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Inter", Font.BOLD, 13));
        lblStatus.setForeground(new Color(239, 68, 68)); // Red 500
        pnlForm.add(lblStatus, gbc);

        pnlCenter.add(pnlForm);
        add(pnlCenter, BorderLayout.CENTER);

        // Login logic
        btnLogin.addActionListener(e -> performLogin());
    }

    private void performLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("Required Fields!");
            return;
        }

        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            lblStatus.setText("Connection failed");
            return;
        }

        try {
            String sql = "SELECT * FROM admin WHERE BINARY username = ? AND password = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        // Double check in Java to ensure strict case sensitivity
                        if (rs.getString("username").equals(username)) {
                            MainFrame.getInstance().showPage("Dashboard", new Dashboard());
                        } else {
                            lblStatus.setText("Invalid credentials");
                        }
                    } else {
                        lblStatus.setText("Invalid credentials");
                    }
                }
            }
        } catch (SQLException ex) {
            lblStatus.setText("Database error");
        }
    }
}