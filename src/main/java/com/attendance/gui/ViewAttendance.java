package com.attendance.gui;

import com.attendance.db.DBConnection;
import com.attendance.utils.ExportUtils;
import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.*;
import java.time.format.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.Vector;

public class ViewAttendance extends JPanel {

    private JPanel pnlLogsContainer;
    private JButton btnBack, btnRefresh, btnExport, btnPrint;
    private DatePicker dpFrom, dpTo;

    public ViewAttendance() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_MAIN);

        // Header (Top)
        JPanel pnlHeader = UITheme.createHeaderPanel("Attendance Logs");
        add(pnlHeader, BorderLayout.NORTH);

        // Logs Container (Center)
        pnlLogsContainer = new JPanel();
        pnlLogsContainer.setLayout(new BoxLayout(pnlLogsContainer, BoxLayout.Y_AXIS));
        pnlLogsContainer.setBackground(UITheme.BG_MAIN);
        
        JScrollPane scrollPane = new JScrollPane(pnlLogsContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        scrollPane.getViewport().setBackground(UITheme.BG_MAIN);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        add(scrollPane, BorderLayout.CENTER);

        // Footer Container (South)
        JPanel pnlFooterContainer = new JPanel();
        pnlFooterContainer.setLayout(new BoxLayout(pnlFooterContainer, BoxLayout.Y_AXIS));
        pnlFooterContainer.setBackground(UITheme.BG_MAIN);
        pnlFooterContainer.setBorder(BorderFactory.createEmptyBorder(10, 15, 20, 15));

        // Row 1: Filter Panel
        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        pnlFilter.setBackground(UITheme.BG_MAIN);
        
        JLabel lblFrom = new JLabel("From:");
        UITheme.applyLabelStyle(lblFrom);
        
        DatePickerSettings fromSettings = new DatePickerSettings();
        fromSettings.setAllowKeyboardEditing(false);
        fromSettings.setFormatForDatesCommonEra("dd-MM-yyyy");
        dpFrom = new DatePicker(fromSettings);
        dpFrom.setBackground(UITheme.BG_MAIN);
        
        JLabel lblTo = new JLabel("To:");
        UITheme.applyLabelStyle(lblTo);
        
        DatePickerSettings toSettings = new DatePickerSettings();
        toSettings.setAllowKeyboardEditing(false);
        toSettings.setFormatForDatesCommonEra("dd-MM-yyyy");
        dpTo = new DatePicker(toSettings);
        dpTo.setBackground(UITheme.BG_MAIN);
        
        Dimension btnSize = new Dimension(125, 32);

        JButton btnApplyFilter = new JButton("Filter by Date");
        UITheme.applyPrimaryButton(btnApplyFilter);
        btnApplyFilter.setFont(new Font("Inter", Font.BOLD, 12));
        btnApplyFilter.putClientProperty("FlatLaf.style", 
            "arc: 16; margin: 4,8,4,8; hoverBackground: " + UITheme.toHex(UITheme.ACCENT_HOVER) + "; focusWidth: 0;"
        );
        btnApplyFilter.setPreferredSize(btnSize);
        
        JButton btnReset = new JButton("Clear");
        UITheme.applySecondaryButton(btnReset);
        btnReset.setFont(new Font("Inter", Font.BOLD, 12));
        btnReset.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundedBorder(16, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        btnReset.setPreferredSize(btnSize);

        pnlFilter.add(lblFrom);
        pnlFilter.add(dpFrom);
        pnlFilter.add(lblTo);
        pnlFilter.add(dpTo);
        pnlFilter.add(btnApplyFilter);
        pnlFilter.add(btnReset);
        pnlFooterContainer.add(pnlFilter);

        // Row 2: Action Buttons
        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        pnlActions.setBackground(UITheme.BG_MAIN);
        
        Dimension actionBtnSize = new Dimension(125, 32);

        btnBack = new JButton("Dashboard");
        UITheme.applySecondaryButton(btnBack);
        btnBack.setFont(new Font("Inter", Font.BOLD, 12));
        btnBack.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.RoundedBorder(16, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        btnBack.setPreferredSize(actionBtnSize);
        
        btnRefresh = new JButton("Refresh");
        UITheme.applyPrimaryButton(btnRefresh);
        btnRefresh.setFont(new Font("Inter", Font.BOLD, 12));
        btnRefresh.putClientProperty("FlatLaf.style", 
            "arc: 16; margin: 4,8,4,8; hoverBackground: " + UITheme.toHex(UITheme.ACCENT_HOVER) + "; focusWidth: 0;"
        );
        btnRefresh.setPreferredSize(actionBtnSize);

        btnExport = new JButton("Export Logs");
        UITheme.applyPrimaryButton(btnExport);
        btnExport.setBackground(new Color(40, 167, 69));
        btnExport.setFont(new Font("Inter", Font.BOLD, 12));
        btnExport.putClientProperty("FlatLaf.style", 
            "arc: 16; margin: 4,8,4,8; hoverBackground: " + UITheme.toHex(new Color(34, 139, 58)) + "; focusWidth: 0;"
        );
        btnExport.setPreferredSize(actionBtnSize);

        btnPrint = new JButton("Print Logs");
        UITheme.applyPrimaryButton(btnPrint);
        btnPrint.setBackground(new Color(33, 150, 243));
        btnPrint.setFont(new Font("Inter", Font.BOLD, 12));
        btnPrint.putClientProperty("FlatLaf.style", 
            "arc: 16; margin: 4,8,4,8; hoverBackground: " + UITheme.toHex(new Color(25, 118, 210)) + "; focusWidth: 0;"
        );
        btnPrint.setPreferredSize(actionBtnSize);

        pnlActions.add(btnExport);
        pnlActions.add(btnPrint);
        pnlActions.add(btnRefresh);
        pnlActions.add(btnBack);
        pnlFooterContainer.add(pnlActions);

        add(pnlFooterContainer, BorderLayout.SOUTH);

        // Logic
        btnApplyFilter.addActionListener(e -> loadAttendanceData());
        btnReset.addActionListener(e -> {
            dpFrom.clear();
            dpTo.clear();
            loadAttendanceData();
        });
        btnRefresh.addActionListener(e -> loadAttendanceData());
        btnBack.addActionListener(e -> {
            MainFrame.getInstance().showPage("Dashboard", new Dashboard());
        });

        btnExport.addActionListener(e -> {
            JPopupMenu menu = new JPopupMenu();
            JMenuItem itmCsv = new JMenuItem("Export as CSV");
            JMenuItem itmExcel = new JMenuItem("Export as Excel");
            JMenuItem itmPdf = new JMenuItem("Export as PDF");

            String timeStamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

            itmCsv.addActionListener(ev -> {
                String selectedMonth = showMonthSelectionDialog();
                if (selectedMonth == null) return;
                
                String path = showSaveDialog("attendance_" + timeStamp + ".csv", "csv", "CSV Files");
                if (path != null) {
                    String mStr = selectedMonth.equalsIgnoreCase("All Months") ? "ALL" : selectedMonth;
                    if (ExportUtils.exportMatrixToCSV(mStr, path)) {
                        JOptionPane.showMessageDialog(this, "Success! File saved at: " + path);
                    }
                }
            });

            itmExcel.addActionListener(ev -> {
                String selectedMonth = showMonthSelectionDialog();
                if (selectedMonth == null) return;

                String path = showSaveDialog("attendance_" + timeStamp + ".xlsx", "xlsx", "Excel Files");
                if (path != null) {
                    String mStr = selectedMonth.equalsIgnoreCase("All Months") ? "ALL" : selectedMonth;
                    if (ExportUtils.exportMatrixToExcel(mStr, path)) {
                        JOptionPane.showMessageDialog(this, "Success! File saved at: " + path);
                    }
                }
            });

            itmPdf.addActionListener(ev -> {
                String selectedMonth = showMonthSelectionDialog();
                if (selectedMonth == null) return;

                String path = showSaveDialog("attendance_" + timeStamp + ".pdf", "pdf", "PDF Files");
                if (path != null) {
                    String mStr = selectedMonth.equalsIgnoreCase("All Months") ? "ALL" : selectedMonth;
                    if (ExportUtils.exportMatrixToPDF(mStr, path)) {
                        JOptionPane.showMessageDialog(this, "Success! File saved at: " + path);
                    }
                }
            });

            JMenuItem itmPreview = new JMenuItem("Full Report Preview");
            itmPreview.addActionListener(ev -> {
                String selectedMonth = showMonthSelectionDialog();
                if (selectedMonth == null) return;
                showPdfPreview(selectedMonth);
            });

            menu.add(itmCsv);
            menu.add(itmExcel);
            menu.add(itmPdf);
            menu.addSeparator();
            menu.add(itmPreview);
            menu.show(btnExport, 0, btnExport.getHeight());
        });

        btnPrint.addActionListener(e -> {
            String selectedMonth = showMonthSelectionDialog();
            if (selectedMonth == null) return;
            showPdfPreview(selectedMonth);
        });

        loadAttendanceData();
    }

    private String showSaveDialog(String defaultFilename, String extension, String description) {
        java.awt.FileDialog fileDialog = new java.awt.FileDialog((Frame)null, "Save Exported File", java.awt.FileDialog.SAVE);
        fileDialog.setFile(defaultFilename);
        fileDialog.setVisible(true);
        
        String directory = fileDialog.getDirectory();
        String file = fileDialog.getFile();
        
        if (directory != null && file != null) {
            String path = directory + file;
            if (!path.toLowerCase().endsWith("." + extension)) {
                path += "." + extension;
            }
            return path;
        }
        return null;
    }

    private void showPdfPreview(String selectedMonth) {
        try {
            java.io.File tempPdf = java.io.File.createTempFile("attendance_preview_", ".pdf");
            tempPdf.deleteOnExit();
            String mStr = selectedMonth.equalsIgnoreCase("All Months") ? "ALL" : selectedMonth;
            
            // Show loading cursor
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            
            boolean success = ExportUtils.exportMatrixToPDF(mStr, tempPdf.getAbsolutePath());
            
            // Restore cursor
            setCursor(Cursor.getDefaultCursor());
            
            if (success) {
                // Use MainFrame for parent window
                new PdfPreviewDialog(MainFrame.getInstance(), tempPdf).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to generate preview PDF.");
            }
        } catch (Exception ex) {
            setCursor(Cursor.getDefaultCursor());
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error generating preview: " + ex.getMessage());
        }
    }

    private void loadAttendanceData() {
        pnlLogsContainer.removeAll();
        JLabel lblLoading = new JLabel("Loading attendance logs...");
        lblLoading.setFont(UITheme.FONT_REGULAR);
        lblLoading.setAlignmentX(Component.CENTER_ALIGNMENT);
        pnlLogsContainer.add(Box.createVerticalGlue());
        pnlLogsContainer.add(lblLoading);
        pnlLogsContainer.add(Box.createVerticalGlue());
        pnlLogsContainer.revalidate();
        pnlLogsContainer.repaint();

        LocalDate dateFrom = dpFrom.getDate();
        LocalDate dateTo = dpTo.getDate();

        new SwingWorker<List<DateBlockData>, Void>() {
            @Override
            protected List<DateBlockData> doInBackground() throws Exception {
                List<DateBlockData> blocks = new ArrayList<>();
                Connection conn = DBConnection.getConnection();
                if (conn == null) return blocks;

                boolean hasFrom = (dateFrom != null);
                boolean hasTo = (dateTo != null);

                StringBuilder sql = new StringBuilder(
                    "SELECT d.date as attendance_date, u.student_id, u.name, " +
                    "COALESCE(a.attendance_time, '--:--') as attendance_time, " +
                    "CASE WHEN a.status IS NOT NULL THEN a.status ELSE 'Absent' END as status " +
                    "FROM (" +
                    "    SELECT DISTINCT attendance_date as date FROM attendance " +
                    "    WHERE 1=1 "
                );
                
                if (hasFrom || hasTo) {
                    if (hasFrom && hasTo) sql.append(" AND attendance_date BETWEEN ? AND ? ");
                    else if (hasFrom) sql.append(" AND attendance_date = ? ");
                    else sql.append(" AND attendance_date <= ? ");
                }
                
                if (hasFrom && !hasTo) {
                    sql.append(" UNION SELECT ? ");
                }

                String sortOrder = (hasFrom || hasTo) ? "ASC" : "DESC";
                sql.append(") d CROSS JOIN users u " +
                           "LEFT JOIN attendance a ON a.attendance_date = d.date AND a.user_id = u.id " +
                           "ORDER BY d.date " + sortOrder + ", u.student_id ASC");
                
                try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
                    int paramIdx = 1;
                    if (hasFrom && hasTo) {
                        pstmt.setString(paramIdx++, dateFrom.toString());
                        pstmt.setString(paramIdx++, dateTo.toString());
                    } else if (hasFrom) {
                        pstmt.setString(paramIdx++, dateFrom.toString());
                        pstmt.setString(paramIdx++, dateFrom.toString());
                    } else if (hasTo) {
                        pstmt.setString(paramIdx++, dateTo.toString());
                    }
                    
                    try (ResultSet rs = pstmt.executeQuery()) {
                        String currentDay = null;
                        DateBlockData currentBlock = null;

                        while (rs.next()) {
                            String dateFromDb = rs.getString("attendance_date");
                            if (dateFromDb == null) continue;
                            String displayDate = formatToDisplayDate(dateFromDb);
                            
                            if (currentDay == null || !displayDate.equals(currentDay)) {
                                if (currentBlock != null) blocks.add(currentBlock);
                                currentDay = displayDate;
                                currentBlock = new DateBlockData(displayDate);
                            }
                            
                            String status = rs.getString("status");
                            if ("Present".equalsIgnoreCase(status)) currentBlock.presentCount++;
                            
                            currentBlock.model.addRow(new Object[]{
                                currentBlock.model.getRowCount() + 1, 
                                rs.getString("student_id"), 
                                rs.getString("name"), 
                                rs.getString("attendance_time"), 
                                status
                            });
                        }
                        if (currentBlock != null) blocks.add(currentBlock);
                    }
                }
                return blocks;
            }

            @Override
            protected void done() {
                try {
                    List<DateBlockData> result = get();
                    pnlLogsContainer.removeAll();
                    if (result.isEmpty()) {
                        JLabel lblNoData = new JLabel("No attendance records found.");
                        lblNoData.setFont(UITheme.FONT_REGULAR);
                        lblNoData.setAlignmentX(Component.CENTER_ALIGNMENT);
                        pnlLogsContainer.add(Box.createVerticalGlue());
                        pnlLogsContainer.add(lblNoData);
                        pnlLogsContainer.add(Box.createVerticalGlue());
                    } else {
                        for (DateBlockData data : result) {
                            addDateBlockToPanel(data.date, data.model, data.presentCount);
                        }
                    }
                    pnlLogsContainer.revalidate();
                    pnlLogsContainer.repaint();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(ViewAttendance.this, "Error loading logs: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private static class DateBlockData {
        String date;
        DefaultTableModel model;
        int presentCount = 0;
        DateBlockData(String d) {
            this.date = d;
            this.model = new DefaultTableModel(new Object[]{"SL", "Student ID", "Name", "Time", "Status"}, 0);
        }
    }

    private void addDateBlockToPanel(String date, DefaultTableModel model, int total) {
        JPanel block = new JPanel(new BorderLayout(0, 5));
        UITheme.applyCardStyle(block);
        block.setBorder(BorderFactory.createCompoundBorder(
            block.getBorder(),
            BorderFactory.createEmptyBorder(0, 0, 10, 0)
        ));

        JLabel lblDate = new JLabel("Date: " + date);
        lblDate.setFont(UITheme.FONT_HEADER);
        lblDate.setForeground(UITheme.ACCENT_COLOR);
        block.add(lblDate, BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setRowHeight(32);
        table.setFont(UITheme.FONT_REGULAR);
        table.getTableHeader().setFont(UITheme.FONT_REGULAR.deriveFont(Font.BOLD));
        table.setShowGrid(true);
        table.setGridColor(UITheme.BORDER_COLOR);
        
        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        tableWrapper.add(table.getTableHeader(), BorderLayout.NORTH);
        tableWrapper.add(table, BorderLayout.CENTER);
        block.add(tableWrapper, BorderLayout.CENTER);

        JLabel lblTotal = new JLabel("Total Students Present: " + total);
        lblTotal.setFont(UITheme.FONT_REGULAR);
        lblTotal.setHorizontalAlignment(SwingConstants.LEFT);
        block.add(lblTotal, BorderLayout.SOUTH);

        pnlLogsContainer.add(block);
    }

    private List<String> getAvailableMonths() {
        List<String> months = new ArrayList<>();
        months.add("All Months");
        Connection conn = DBConnection.getConnection();
        if (conn == null) return months;
        try {
            String sql = "SELECT DISTINCT attendance_date FROM attendance ORDER BY attendance_date DESC";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            Set<String> seen = new HashSet<>();
            while (rs.next()) {
                String dStr = rs.getString(1);
                if (dStr == null) continue;
                try {
                    LocalDate date = LocalDate.parse(dStr.split(" ")[0]);
                    String my = date.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH));
                    if (seen.add(my)) {
                        months.add(my);
                    }
                } catch (Exception e) {}
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return months;
    }

    private String showMonthSelectionDialog() {
        List<String> months = getAvailableMonths();
        JComboBox<String> combo = new JComboBox<>(months.toArray(new String[0]));
        UITheme.applyComboBoxStyle(combo);
        
        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Select Records to Export:"));
        panel.add(combo);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Export Options", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            return (String) combo.getSelectedItem();
        }
        return null;
    }

    private String formatToDisplayDate(String sqlDate) {
        if (sqlDate == null || sqlDate.isEmpty()) return "";
        try {
            LocalDate date = LocalDate.parse(sqlDate);
            return date.format(DateTimeFormatter.ofPattern("d-M-yyyy"));
        } catch (DateTimeParseException e) {
            return sqlDate;
        }
    }
}
