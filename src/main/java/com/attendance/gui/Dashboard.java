package com.attendance.gui;

import com.attendance.db.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class Dashboard extends JPanel {

    private JLabel lblTotalUsers, lblPresentToday, lblAbsentToday;
    private JLabel lblPresentRate, lblAbsentRate;
    private JButton btnRegister, btnScan, btnViewUsers, btnViewAttendance, btnLogout;

    public Dashboard() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_MAIN);

        // --- HEADER ---
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(UITheme.BG_MAIN);
        pnlHeader.setBorder(new EmptyBorder(20, 40, 15, 40)); 

        JLabel lblTitle = new JLabel("Dashboard");
        lblTitle.setFont(new Font("Inter", Font.BOLD, 24));
        lblTitle.setForeground(UITheme.TEXT_MAIN);
        pnlHeader.add(lblTitle, BorderLayout.WEST);

        btnLogout = new JButton("Log out") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? new Color(245, 245, 250) : Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        UITheme.applySecondaryButton(btnLogout);
        pnlHeader.add(btnLogout, BorderLayout.EAST);

        add(pnlHeader, BorderLayout.NORTH);

        // --- CENTER CONTENT ---
        JPanel pnlContent = new JPanel(new GridBagLayout());
        pnlContent.setBackground(UITheme.BG_MAIN);
        pnlContent.setBorder(new EmptyBorder(0, 40, 30, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // 1. Stats Row
        JPanel pnlStats = new JPanel(new GridLayout(1, 3, 20, 0));
        pnlStats.setOpaque(false);

        JPanel cardTotal = createStatCard("Total users", "0", null, null, null);
        JPanel cardPresent = createStatCard("Present today", "0", "0% Present", UITheme.SUCCESS_BG, UITheme.SUCCESS_TEXT);
        JPanel cardAbsent = createStatCard("Absent today", "0", "0% absent", UITheme.WARNING_BG, UITheme.WARNING_TEXT);

        pnlStats.add(cardTotal);
        pnlStats.add(cardPresent);
        pnlStats.add(cardAbsent);

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 25, 0); // Increased from 15
        pnlContent.add(pnlStats, gbc);

        // 2. Quick Actions Section Label
        JLabel lblQuick = new JLabel("QUICK ACTIONS");
        lblQuick.setFont(new Font("Inter", Font.BOLD, 12));
        lblQuick.setForeground(UITheme.TEXT_MUTED);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 15, 0); // Increased from 10
        pnlContent.add(lblQuick, gbc);

        // 3. Actions Grid (centered with wide margins)
        JPanel pnlGridWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        pnlGridWrapper.setOpaque(false);
        pnlGridWrapper.setBorder(new EmptyBorder(0, 40, 0, 40)); 

        JPanel pnlActions = new JPanel(new GridLayout(2, 2, 20, 20));
        pnlActions.setOpaque(false);
        pnlActions.setPreferredSize(new Dimension(900, 300)); // Increased from 250

        btnRegister = UITheme.createActionCard("Register user", "Add new users to system.");
        btnScan = UITheme.createActionCard("Scan attendance", "Record QR codes in real time.");
        btnViewUsers = UITheme.createActionCard("Manage users", "Edit the full user list.");
        btnViewAttendance = UITheme.createActionCard("Attendance logs", "Browse daily records.");

        pnlActions.add(btnRegister);
        pnlActions.add(btnScan);
        pnlActions.add(btnViewUsers);
        pnlActions.add(btnViewAttendance);

        pnlGridWrapper.add(pnlActions);
        
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        pnlContent.add(pnlGridWrapper, gbc);

        JScrollPane scroll = new JScrollPane(pnlContent);
        scroll.setBorder(null);
        scroll.setBackground(UITheme.BG_MAIN);
        add(scroll, BorderLayout.CENTER);

        // Action Listeners
        setupActions();
        
        // Load initial stats
        refreshStats();
    }

    private JPanel createStatCard(String title, String initialValue, String badge, Color bg, Color text) {
        JPanel p = UITheme.createStatCard(title, initialValue, badge, bg, text);
        // Extract labels to update them later
        Component[] comps = p.getComponents();
        for (Component c : comps) {
            if (c instanceof JLabel) {
                JLabel l = (JLabel) c;
                if (l.getFont().getSize() == 36) {
                    if (title.contains("Total")) lblTotalUsers = l;
                    else if (title.contains("Present")) lblPresentToday = l;
                    else lblAbsentToday = l;
                }
            } else if (c instanceof JPanel) {
                JPanel bp = (JPanel) c;
                if (bp.getComponents().length > 0 && bp.getComponents()[0] instanceof JLabel) {
                    JLabel bl = (JLabel) bp.getComponents()[0];
                    if (title.contains("Present")) lblPresentRate = bl;
                    else if (title.contains("Absent")) lblAbsentRate = bl;
                }
            }
        }
        return p;
    }

    private void refreshStats() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            // Total Users
            int total = 0;
            String sqlTotal = "SELECT COUNT(*) FROM users";
            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sqlTotal)) {
                if (rs.next()) {
                    total = rs.getInt(1);
                    lblTotalUsers.setText(String.valueOf(total));
                }
            }
            
            // Present Today
            int present = 0;
            String sqlPresent = "SELECT COUNT(DISTINCT user_id) FROM attendance WHERE attendance_date = CURDATE()";
            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sqlPresent)) {
                if (rs.next()) {
                    present = rs.getInt(1);
                    lblPresentToday.setText(String.valueOf(present));
                }
            }
            
            // Absent
            int absent = total - present;
            lblAbsentToday.setText(String.valueOf(absent));
            
            // Rates
            if (total > 0) {
                int pRate = (present * 100) / total;
                int aRate = 100 - pRate;
                lblPresentRate.setText(pRate + "% Present");
                lblAbsentRate.setText(aRate + "% absent");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void setupActions() {
        btnRegister.addActionListener(e -> MainFrame.getInstance().showPage("UserRegistration", new UserRegistration()));
        btnScan.addActionListener(e -> MainFrame.getInstance().showPage("AttendanceScanner", new AttendanceScanner()));
        btnViewUsers.addActionListener(e -> MainFrame.getInstance().showPage("ViewUsers", new ViewUsers()));
        btnViewAttendance.addActionListener(e -> MainFrame.getInstance().showPage("ViewAttendance", new ViewAttendance()));
        btnLogout.addActionListener(e -> MainFrame.getInstance().showPage("LoginPage", new LoginPage()));
    }
}
