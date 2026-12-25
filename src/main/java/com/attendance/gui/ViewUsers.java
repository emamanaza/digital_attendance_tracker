package com.attendance.gui;

import com.attendance.db.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class ViewUsers extends JPanel {

    private JTable tblUsers;
    private JButton btnBack, btnRefresh;

    public ViewUsers() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_MAIN);

        // Header
        JPanel pnlHeader = UITheme.createHeaderPanel("Registered Users");
        add(pnlHeader, BorderLayout.NORTH);

        // Table
        tblUsers = new JTable();
        tblUsers.setRowHeight(35);
        tblUsers.setFont(UITheme.FONT_REGULAR);
        tblUsers.getTableHeader().setFont(UITheme.FONT_REGULAR.deriveFont(Font.BOLD));
        tblUsers.setShowGrid(true);
        tblUsers.setGridColor(UITheme.BORDER_COLOR);
        
        JScrollPane scrollPane = new JScrollPane(tblUsers);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            new javax.swing.border.EmptyBorder(10, 30, 10, 30),
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR)
        ));
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        scrollPane.getViewport().setBackground(UITheme.BG_MAIN);
        add(scrollPane, BorderLayout.CENTER);

        // Footer / Actions
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 20));
        pnlFooter.setBackground(UITheme.BG_MAIN);
        pnlFooter.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        
        Dimension btnSize = new Dimension(125, 32);

        btnBack = new JButton("Dashboard");
        UITheme.applySecondaryButton(btnBack);
        btnBack.setFont(new Font("Inter", Font.BOLD, 12));
        btnBack.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundedBorder(16, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        btnBack.setPreferredSize(btnSize);
        
        btnRefresh = new JButton("Refresh Data");
        UITheme.applySecondaryButton(btnRefresh);
        btnRefresh.setFont(new Font("Inter", Font.BOLD, 12));
        btnRefresh.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundedBorder(16, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        btnRefresh.setPreferredSize(btnSize);

        JButton btnEdit = new JButton("Edit User");
        UITheme.applySecondaryButton(btnEdit);
        btnEdit.setFont(new Font("Inter", Font.BOLD, 12));
        btnEdit.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundedBorder(16, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        btnEdit.setPreferredSize(btnSize);

        JButton btnDelete = new JButton("Delete User");
        UITheme.applyPrimaryButton(btnDelete);
        btnDelete.setFont(new Font("Inter", Font.BOLD, 12));
        btnDelete.putClientProperty("FlatLaf.style", 
            "arc: 16; margin: 4,8,4,8; hoverBackground: " + UITheme.toHex(UITheme.ACCENT_HOVER) + "; focusWidth: 0;"
        );
        btnDelete.setPreferredSize(btnSize);
        
        pnlFooter.add(btnBack);
        pnlFooter.add(btnRefresh);
        pnlFooter.add(btnEdit);
        pnlFooter.add(btnDelete);
        add(pnlFooter, BorderLayout.SOUTH);

        // Logic
        btnRefresh.addActionListener(e -> loadUserData());
        btnBack.addActionListener(e -> {
            MainFrame.getInstance().showPage("Dashboard", new Dashboard());
        });

        btnEdit.addActionListener(e -> {
            int row = tblUsers.getSelectedRow();
            if (row != -1) {
                int modelRow = tblUsers.convertRowIndexToModel(row);
                int userId = Integer.parseInt(tblUsers.getModel().getValueAt(modelRow, 1).toString());
                UpdateUser updateDialog = new UpdateUser(MainFrame.getInstance(), userId);
                updateDialog.setVisible(true);
                if (updateDialog.isUpdated()) {
                    loadUserData();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select User to Edit!");
            }
        });

        btnDelete.addActionListener(e -> {
            int row = tblUsers.getSelectedRow();
            if (row != -1) {
                int confirm = JOptionPane.showConfirmDialog(this, "Delete User?");
                if (confirm == JOptionPane.YES_OPTION) {
                    int modelRow = tblUsers.convertRowIndexToModel(row);
                    int userId = Integer.parseInt(tblUsers.getModel().getValueAt(modelRow, 1).toString());
                    deleteUser(userId);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select User to Delete!");
            }
        });

        loadUserData(); // Initial load
    }

    private java.util.Map<String, ImageIcon> iconCache = new java.util.HashMap<>();

    private void loadUserData() {
        new SwingWorker<UserDataResult, Void>() {
            @Override
            protected UserDataResult doInBackground() throws Exception {
                Connection conn = DBConnection.getConnection();
                if (conn == null) return null;

                Vector<Vector<Object>> data = new Vector<>();
                Vector<String> columnNames = new Vector<>();

                String sql = "SELECT * FROM users ORDER BY student_id ASC";
                try (PreparedStatement pstmt = conn.prepareStatement(sql);
                     ResultSet rs = pstmt.executeQuery()) {

                columnNames.add("SL");
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();
                for (int i = 1; i <= columnCount; i++) {
                    String colName = metaData.getColumnName(i);
                    String formatted = colName.replace("_", " ");
                    StringBuilder sb = new StringBuilder();
                    for (String part : formatted.split(" ")) {
                        if (part.length() > 0) {
                            if (part.equalsIgnoreCase("qr")) sb.append("QR ");
                            else sb.append(Character.toUpperCase(part.charAt(0)))
                                   .append(part.substring(1).toLowerCase()).append(" ");
                        }
                    }
                    columnNames.add(sb.toString().trim());
                }

                int counter = 1;
                while (rs.next()) {
                    Vector<Object> vector = new Vector<>();
                    vector.add(counter++); // Sequential SL
                    for (int i = 1; i <= columnCount; i++) {
                        vector.add(rs.getObject(i));
                    }
                    data.add(vector);
                }
                }
                return new UserDataResult(data, columnNames);
            }

            @Override
            protected void done() {
                try {
                    UserDataResult result = get();
                    if (result == null) return;

                    DefaultTableModel model = new DefaultTableModel(result.data, result.columnNames) {
                        @Override
                        public boolean isCellEditable(int row, int column) { return false; }
                    };
                    tblUsers.setModel(model);

                    // Hide the 'Id' column (at index 1) from the view
                    for (int i = 0; i < tblUsers.getColumnCount(); i++) {
                        if (tblUsers.getColumnName(i).equalsIgnoreCase("Id")) {
                            tblUsers.getColumnModel().removeColumn(tblUsers.getColumnModel().getColumn(i));
                            break;
                        }
                    }

                    // Set custom renderer for QR Path column
                    for (int i = 0; i < tblUsers.getColumnCount(); i++) {
                        if (tblUsers.getColumnName(i).equalsIgnoreCase("QR Path")) {
                            tblUsers.getColumnModel().getColumn(i).setCellRenderer(new DefaultTableCellRenderer() {
                                @Override
                                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                                    JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                                    if (value != null && !value.toString().isEmpty()) {
                                        String path = value.toString();
                                        ImageIcon icon = iconCache.get(path);
                                        if (icon == null) {
                                            java.io.File file = new java.io.File(path);
                                            if (file.exists()) {
                                                icon = new ImageIcon(new ImageIcon(path).getImage().getScaledInstance(25, 25, Image.SCALE_SMOOTH));
                                                iconCache.put(path, icon);
                                            }
                                        }
                                        label.setIcon(icon);
                                        label.setToolTipText("Click to preview QR");
                                    } else {
                                        label.setIcon(null);
                                    }
                                    return label;
                                }
                            });

                            // Add Mouse listener for click preview (ensure only one)
                            for (java.awt.event.MouseListener ml : tblUsers.getMouseListeners()) {
                                if (ml instanceof QRPreviewListener) tblUsers.removeMouseListener(ml);
                            }
                            tblUsers.addMouseListener(new QRPreviewListener());
                            break;
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }.execute();
    }

    private class QRPreviewListener extends java.awt.event.MouseAdapter {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent e) {
            int col = tblUsers.columnAtPoint(e.getPoint());
            int row = tblUsers.rowAtPoint(e.getPoint());
            if (col != -1 && row != -1 && tblUsers.getColumnName(col).equalsIgnoreCase("QR Path")) {
                Object val = tblUsers.getValueAt(row, col);
                if (val != null) showQRPreview(val.toString());
            }
        }
    }

    private void showQRPreview(String path) {
        if (path == null || path.isEmpty()) return;
        JDialog dialog = new JDialog(MainFrame.getInstance(), "QR Code Preview", true);
        dialog.setLayout(new BorderLayout());
        dialog.setBackground(Color.WHITE);
        
        JLabel lblImage = new JLabel(new ImageIcon(path));
        lblImage.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        dialog.add(lblImage, BorderLayout.CENTER);
        
        JButton btnClose = new JButton("Close Preview");
        UITheme.applyPrimaryButton(btnClose);
        btnClose.addActionListener(e -> dialog.dispose());
        
        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlBtn.setBackground(UITheme.BG_MAIN);
        pnlBtn.add(btnClose);
        dialog.add(pnlBtn, BorderLayout.SOUTH);
        
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void deleteUser(int id) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        try {
            String sql = "DELETE FROM users WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                if (pstmt.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Deleted Success!");
                    loadUserData();
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Delete failed: " + ex.getMessage());
        }
    }

    private static class UserDataResult {
        Vector<Vector<Object>> data;
        Vector<String> columnNames;
        UserDataResult(Vector<Vector<Object>> data, Vector<String> columnNames) {
            this.data = data;
            this.columnNames = columnNames;
        }
    }
}
