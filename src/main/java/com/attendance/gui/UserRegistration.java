package com.attendance.gui;

import com.attendance.db.DBConnection;
import com.attendance.utils.QRUtils;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import javax.swing.border.EmptyBorder;

public class UserRegistration extends JPanel {

    private JTextField txtName, txtEmail, txtContact, txtStudentId;
    private JComboBox<String> cmbBloodGroup;
    private JTextArea txtAddress;
    private JButton btnRegister, btnBack;

    public UserRegistration() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_MAIN);

        // Header
        JPanel pnlHeader = UITheme.createHeaderPanel("Register New User");
        add(pnlHeader, BorderLayout.NORTH);

        // Form Panel Wrapper
        JPanel pnlCenter = new JPanel(new GridBagLayout());
        pnlCenter.setBackground(UITheme.BG_MAIN);
        pnlCenter.setBorder(new EmptyBorder(20, 40, 40, 40)); // Add padding to prevent card clipping

        JPanel pnlForm = UITheme.createFormPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10); // Compact vertical spacing
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(10, 10, 6, 10); // Symmetrical top padding for first row
        JLabel lblId = new JLabel("Student ID:");
        UITheme.applyLabelStyle(lblId);
        pnlForm.add(lblId, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtStudentId = new JTextField(15);
        UITheme.applyTextFieldStyle(txtStudentId);
        pnlForm.add(txtStudentId, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0.0;
        JLabel lblName = new JLabel("Full Name:");
        UITheme.applyLabelStyle(lblName);
        pnlForm.add(lblName, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtName = new JTextField(15);
        UITheme.applyTextFieldStyle(txtName);
        pnlForm.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weightx = 0.0;
        JLabel lblEmail = new JLabel("Email Address:");
        UITheme.applyLabelStyle(lblEmail);
        pnlForm.add(lblEmail, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtEmail = new JTextField(15);
        UITheme.applyTextFieldStyle(txtEmail);
        pnlForm.add(txtEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.weightx = 0.0;
        JLabel lblContact = new JLabel("Contact Number:");
        UITheme.applyLabelStyle(lblContact);
        pnlForm.add(lblContact, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtContact = new JTextField(15);
        UITheme.applyTextFieldStyle(txtContact);
        pnlForm.add(txtContact, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.weightx = 0.0;
        JLabel lblBlood = new JLabel("Blood Group:");
        UITheme.applyLabelStyle(lblBlood);
        pnlForm.add(lblBlood, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        cmbBloodGroup = new JComboBox<>(new String[]{"Select Blood Group", "A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"});
        UITheme.applyComboBoxStyle(cmbBloodGroup);
        pnlForm.add(cmbBloodGroup, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(6, 10, 10, 10); // Symmetrical bottom padding
        JLabel lblAddr = new JLabel("Address:");
        UITheme.applyLabelStyle(lblAddr);
        pnlForm.add(lblAddr, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtAddress = new JTextArea(3, 15);
        txtAddress.setFont(UITheme.FONT_REGULAR);
        txtAddress.setLineWrap(true);
        txtAddress.setWrapStyleWord(true);
        
        JScrollPane scrollAddr = new JScrollPane(txtAddress);
        scrollAddr.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        scrollAddr.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollAddr.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundedBorder(16, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        scrollAddr.setOpaque(false);
        scrollAddr.getViewport().setOpaque(false);
        scrollAddr.setPreferredSize(new Dimension(250, 70)); // Smaller height to fit
        scrollAddr.setMinimumSize(new Dimension(250, 70));
        pnlForm.add(scrollAddr, gbc);

        pnlCenter.add(pnlForm);
        
        // Remove the extra scroll pane since user doesn't want scrolling, 
        // just add it back to the center and ensure it fits.
        add(pnlCenter, BorderLayout.CENTER);

        // Footer / Buttons
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 20));
        pnlFooter.setBackground(UITheme.BG_MAIN);
        
        btnBack = new JButton("Cancel");
        UITheme.applySecondaryButton(btnBack);
        btnBack.setFont(new Font("Inter", Font.BOLD, 12));
        btnBack.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundedBorder(16, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        btnBack.setPreferredSize(new Dimension(125, 32));

        btnRegister = new JButton("Complete");
        UITheme.applyPrimaryButton(btnRegister);
        btnRegister.setFont(new Font("Inter", Font.BOLD, 12));
        btnRegister.putClientProperty("FlatLaf.style", 
            "arc: 16; margin: 4,8,4,8; hoverBackground: " + UITheme.toHex(UITheme.ACCENT_HOVER) + "; focusWidth: 0;"
        );
        btnRegister.setPreferredSize(new Dimension(125, 32));

        pnlFooter.add(btnBack);
        pnlFooter.add(btnRegister);
        add(pnlFooter, BorderLayout.SOUTH);

        // Logic
        btnRegister.addActionListener(e -> registerUser());
        
        btnBack.addActionListener(e -> {
            MainFrame.getInstance().showPage("Dashboard", new Dashboard());
        });
    }

    private void registerUser() {
        String studentId = txtStudentId.getText();
        String name = txtName.getText();
        String email = txtEmail.getText();
        String contact = txtContact.getText();
        String address = txtAddress.getText();

        if (studentId.isEmpty() || name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Required Fields Missing!");
            return;
        }

        if (cmbBloodGroup.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Please Select Blood Group!");
            return;
        }

        Connection conn = DBConnection.getConnection();
        if (conn == null) return;

        try {
            String sql = "INSERT INTO users (student_id, name, email, contact, blood_group, address) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, studentId);
                pstmt.setString(2, name);
                pstmt.setString(3, email);
                pstmt.setString(4, contact);
                pstmt.setString(5, (String) cmbBloodGroup.getSelectedItem());
                pstmt.setString(6, address);
                pstmt.executeUpdate();

                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int dbId = rs.getInt(1);
                        String qrPath = "qr_codes/user_" + studentId + ".png";
                        
                        if (QRUtils.generateQRCode(studentId, qrPath, 250)) {
                            String updateSql = "UPDATE users SET qr_path = ? WHERE id = ?";
                            try (PreparedStatement pstmtUpdate = conn.prepareStatement(updateSql)) {
                                pstmtUpdate.setString(1, qrPath);
                                pstmtUpdate.setInt(2, dbId);
                                pstmtUpdate.executeUpdate();
                                
                                JOptionPane.showMessageDialog(this, "User Register Success!");
                                clearForm();
                            }
                        }
                    }
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    private void clearForm() {
        txtStudentId.setText("");
        txtName.setText("");
        txtEmail.setText("");
        txtContact.setText("");
        cmbBloodGroup.setSelectedIndex(0);
        txtAddress.setText("");
    }
}
