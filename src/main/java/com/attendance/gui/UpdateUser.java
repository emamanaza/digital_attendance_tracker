package com.attendance.gui;

import com.attendance.db.DBConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class UpdateUser extends JDialog {

    private JTextField txtName, txtEmail, txtContact, txtStudentId;
    private JComboBox<String> cmbBloodGroup;
    private JTextArea txtAddress;
    private JButton btnUpdate, btnCancel;
    private int userId;
    private boolean updated = false;

    public UpdateUser(Frame parent, int userId) {
        super(parent, "Update User", true);
        this.userId = userId;
        
        setSize(500, 620);
        setLocationRelativeTo(parent);
        setResizable(false);
        setLayout(new BorderLayout());

        // Apply Theme
        UITheme.applyDialogTheme(this);
        getContentPane().setBackground(Color.WHITE);

        // Header
        JPanel pnlHeader = UITheme.createHeaderPanel("Edit User Details");
        pnlHeader.setBackground(Color.WHITE);
        add(pnlHeader, BorderLayout.NORTH);

        // Form panel
        JPanel pnlCenter = new JPanel(new GridBagLayout());
        pnlCenter.setBackground(Color.WHITE);

        JPanel pnlForm = UITheme.createFormPanel();
        // Override for more compact dialog layout
        pnlForm.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundedBorder(24, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(25, 40, 45, 40)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(10, 10, 6, 10); // Symmetry top padding
        JLabel lblId = new JLabel("Student ID:");
        UITheme.applyLabelStyle(lblId);
        pnlForm.add(lblId, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(10, 10, 6, 10);
        txtStudentId = new JTextField(15);
        txtStudentId.setEditable(false);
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
        gbc.insets = new Insets(6, 10, 10, 10); // Symmetry bottom padding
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
        scrollAddr.setPreferredSize(new Dimension(250, 70));
        scrollAddr.setMinimumSize(new Dimension(250, 70));
        pnlForm.add(scrollAddr, gbc);

        pnlCenter.add(pnlForm);
        add(pnlCenter, BorderLayout.CENTER);

        // Footer
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 20));
        pnlFooter.setBackground(Color.WHITE);
        pnlFooter.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        btnCancel = new JButton("Cancel");
        UITheme.applySecondaryButton(btnCancel);
        btnCancel.setFont(new Font("Inter", Font.BOLD, 12));
        btnCancel.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundedBorder(16, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        btnCancel.setPreferredSize(new Dimension(125, 32));

        btnUpdate = new JButton("Save Changes");
        UITheme.applyPrimaryButton(btnUpdate);
        btnUpdate.setFont(new Font("Inter", Font.BOLD, 12));
        btnUpdate.putClientProperty("FlatLaf.style", 
            "arc: 16; margin: 4,8,4,8; hoverBackground: " + UITheme.toHex(UITheme.ACCENT_HOVER) + "; focusWidth: 0;"
        );
        btnUpdate.setPreferredSize(new Dimension(125, 32));

        pnlFooter.add(btnCancel);
        pnlFooter.add(btnUpdate);
        add(pnlFooter, BorderLayout.SOUTH);

        // Load existing data
        loadUserData();

        // Logic
        btnUpdate.addActionListener(e -> updateDetails());
        btnCancel.addActionListener(e -> dispose());
    }

    private void loadUserData() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        try {
            String sql = "SELECT * FROM users WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        txtStudentId.setText(rs.getString("student_id"));
                        txtName.setText(rs.getString("name"));
                        txtEmail.setText(rs.getString("email"));
                        txtContact.setText(rs.getString("contact"));
                        String bg = rs.getString("blood_group");
                        if (bg != null) cmbBloodGroup.setSelectedItem(bg);
                        txtAddress.setText(rs.getString("address"));
                    }
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateDetails() {
        if (cmbBloodGroup.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Please Select Blood Group!");
            return;
        }

        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        try {
            String sql = "UPDATE users SET name = ?, email = ?, contact = ?, blood_group = ?, address = ? WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, txtName.getText());
                pstmt.setString(2, txtEmail.getText());
                pstmt.setString(3, txtContact.getText());
                pstmt.setString(4, (String) cmbBloodGroup.getSelectedItem());
                pstmt.setString(5, txtAddress.getText());
                pstmt.setInt(6, userId);
                
                if (pstmt.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Update Success!");
                    updated = true;
                    dispose();
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Update error: " + ex.getMessage());
        }
    }

    public boolean isUpdated() {
        return updated;
    }
}
