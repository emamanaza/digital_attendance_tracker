package com.attendance.gui;

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamPanel;
import com.github.sarxos.webcam.WebcamResolution;
import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.attendance.db.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public class AttendanceScanner extends JPanel implements Runnable, ThreadFactory {

    private WebcamPanel panel = null;
    private Webcam webcam = null;
    private Executor executor = Executors.newSingleThreadExecutor(this);
    private JTextArea txtResult;
    private JButton btnBack, btnManual;
    private JPanel camBorder;
    private ScanningOverlay scanningOverlay;

    public AttendanceScanner() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_MAIN);

        // Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(UITheme.BG_MAIN);
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(25, 30, 15, 30));

        JLabel lblHeader = new JLabel("Live QR Scanner");
        lblHeader.setFont(UITheme.FONT_TITLE);
        lblHeader.setForeground(UITheme.TEXT_MAIN);
        pnlHeader.add(lblHeader, BorderLayout.WEST);

        btnBack = new JButton("Back to Dashboard");
        UITheme.applySecondaryButton(btnBack);

        btnManual = new JButton("Manual Entry");
        UITheme.applySecondaryButton(btnManual);

        JPanel pnlHeaderActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlHeaderActions.setBackground(UITheme.BG_MAIN);
        pnlHeaderActions.add(btnManual);
        pnlHeaderActions.add(btnBack);
        
        pnlHeader.add(pnlHeaderActions, BorderLayout.EAST);

        btnBack.addActionListener(e -> {
            stopWebcam();
            MainFrame.getInstance().showPage("Dashboard", new Dashboard());
        });

        btnManual.addActionListener(e -> {
            boolean wasOpen = webcam != null && webcam.isOpen();
            if (wasOpen) {
                // We don't stop the webcam completely to avoid lag, 
                // but we can pause our processing loop logic if we had a flag.
                // However, showing a modal dialog will block the UI thread anyway.
            }
            
            String studentId = (String) JOptionPane.showInputDialog(
                this, 
                "Enter Student ID manually:", 
                "Manual Attendance", 
                JOptionPane.PLAIN_MESSAGE, 
                null, null, ""
            );

            if (studentId != null && !studentId.trim().isEmpty()) {
                // Clear from scannedSession to allow manual retry even if recently scanned
                scannedSession.remove(studentId.trim());
                processScan(studentId.trim());
            }
        });

        add(pnlHeader, BorderLayout.NORTH);

        // Webcam Panel Wrapper
        JPanel pnlCenter = new JPanel(new GridBagLayout());
        pnlCenter.setBackground(UITheme.BG_MAIN);
        
        camBorder = new JPanel(new BorderLayout());
        camBorder.setBackground(UITheme.BG_PANEL);
        camBorder.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        pnlCenter.add(camBorder);
        add(pnlCenter, BorderLayout.CENTER);

        // Logs Panel
        JPanel pnlBottom = new JPanel(new BorderLayout(5, 5));
        pnlBottom.setBackground(UITheme.BG_MAIN);
        pnlBottom.setBorder(BorderFactory.createEmptyBorder(10, 30, 25, 30));
        
        JLabel lblLog = new JLabel("Recent Activity");
        lblLog.setFont(UITheme.FONT_HEADER);
        lblLog.setForeground(UITheme.TEXT_MAIN);
        lblLog.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        pnlBottom.add(lblLog, BorderLayout.NORTH);

        txtResult = new JTextArea(6, 20);
        txtResult.setEditable(false);
        txtResult.setFont(new Font("Consolas", Font.PLAIN, 14));
        txtResult.setBackground(UITheme.BG_PANEL);
        txtResult.setForeground(UITheme.TEXT_MAIN);
        txtResult.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JScrollPane scrollPane = new JScrollPane(txtResult);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));
        pnlBottom.add(scrollPane, BorderLayout.CENTER);

        add(pnlBottom, BorderLayout.SOUTH);

        // Initialize Webcam
        initWebcam();
    }

    private void initWebcam() {
        try {
            java.awt.Dimension size = WebcamResolution.QVGA.getSize();
            webcam = Webcam.getWebcams().get(0);
            webcam.setViewSize(size);
            
            panel = new WebcamPanel(webcam);
            panel.setPreferredSize(size);
            panel.setFPSDisplayed(true);
            
            // Set up Layered Pane for Overlay
            JLayeredPane layeredPane = new JLayeredPane();
            layeredPane.setPreferredSize(size);
            
            panel.setBounds(0, 0, size.width, size.height);
            layeredPane.add(panel, JLayeredPane.DEFAULT_LAYER);
            
            scanningOverlay = new ScanningOverlay();
            scanningOverlay.setBounds(0, 0, size.width, size.height);
            scanningOverlay.setOpaque(false);
            layeredPane.add(scanningOverlay, JLayeredPane.PALETTE_LAYER);
            
            camBorder.add(layeredPane, BorderLayout.CENTER);
            
            executor.execute(this);
            scanningOverlay.startAnimation();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Camera Error!");
        }
    }

    private MultiFormatReader reader = new MultiFormatReader();

    @Override
    public void run() {
        while (true) {
            try { Thread.sleep(30); } catch (Exception e) {}
            if (webcam == null || !webcam.isOpen()) continue;

            BufferedImage image = webcam.getImage();
            if (image == null) continue;

            LuminanceSource source = new BufferedImageLuminanceSource(image);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

            try {
                Result result = reader.decode(bitmap);
                if (result != null) {
                    processScan(result.getText());
                }
            } catch (Exception e) {}
        }
    }

    private java.util.Set<String> scannedSession = new java.util.HashSet<>();

    private synchronized void processScan(String qrData) {
        if (scannedSession.contains(qrData)) {
            return;
        }

        Connection conn = DBConnection.getConnection();
        if (conn == null) return;

        try {
            String sql = "SELECT id, name FROM users WHERE student_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, qrData);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        int dbId = rs.getInt("id");
                        String name = rs.getString("name");
                        
                        String checkSql = "SELECT id FROM attendance WHERE user_id = ? AND attendance_date = ?";
                        try (PreparedStatement pstmtCheck = conn.prepareStatement(checkSql)) {
                            pstmtCheck.setInt(1, dbId);
                            pstmtCheck.setDate(2, Date.valueOf(LocalDate.now()));
                            try (ResultSet rsCheck = pstmtCheck.executeQuery()) {
                                
                                txtResult.append("Scanning: " + qrData + "\n");
                                if (rsCheck.next()) {
                                    txtResult.append(" > ALREADY REGISTERED: " + name + "\n");
                                } else {
                                    String insertSql = "INSERT INTO attendance (user_id, attendance_date, attendance_time) VALUES (?, ?, ?)";
                                    try (PreparedStatement pstmtInsert = conn.prepareStatement(insertSql)) {
                                        pstmtInsert.setInt(1, dbId);
                                        pstmtInsert.setDate(2, Date.valueOf(LocalDate.now()));
                                        pstmtInsert.setTime(3, Time.valueOf(LocalTime.now()));
                                        pstmtInsert.executeUpdate();
                                        
                                        txtResult.append(" > ATTENDANCE SUCCESS: " + name + "\n");
                                    }
                                }
                                scannedSession.add(qrData);
                            }
                        }
                    } else {
                        txtResult.append("Scanning: " + qrData + "\n");
                        txtResult.append(" > UNKNOWN USER!\n");
                        scannedSession.add(qrData);
                    }
                }
            }
        } catch (SQLException ex) {
            txtResult.append(" > ERROR: " + ex.getMessage() + "\n");
        }
    }

    public void stopWebcam() {
        if (webcam != null) webcam.close();
        if (scanningOverlay != null) scanningOverlay.stopAnimation();
    }

    private class ScanningOverlay extends JPanel {
        private int lineY = 0;
        private int direction = 1;
        private Timer timer;
        private final int FRAME_SIZE = 200;
        private final Color SCAN_COLOR = new Color(0, 255, 0, 150);

        public void startAnimation() {
            timer = new Timer(20, e -> {
                lineY += 2 * direction;
                int centerY = getHeight() / 2;
                int startY = centerY - (FRAME_SIZE / 2);
                int endY = centerY + (FRAME_SIZE / 2);

                if (lineY >= endY) {
                    lineY = endY;
                    direction = -1;
                } else if (lineY <= startY) {
                    lineY = startY;
                    direction = 1;
                }
                repaint();
            });
            lineY = (getHeight() / 2) - (FRAME_SIZE / 2);
            timer.start();
        }

        public void stopAnimation() {
            if (timer != null) timer.stop();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int centerX = width / 2;
            int centerY = height / 2;

            int x = centerX - (FRAME_SIZE / 2);
            int y = centerY - (FRAME_SIZE / 2);

            g2.setColor(new Color(0, 0, 0, 100));
            g2.fillRect(0, 0, width, y);
            g2.fillRect(0, y + FRAME_SIZE, width, height - (y + FRAME_SIZE));
            g2.fillRect(0, y, x, FRAME_SIZE);
            g2.fillRect(x + FRAME_SIZE, y, width - (x + FRAME_SIZE), FRAME_SIZE);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(3));
            int len = 20;
            g2.drawLine(x, y, x + len, y);
            g2.drawLine(x, y, x, y + len);
            g2.drawLine(x + FRAME_SIZE, y, x + FRAME_SIZE - len, y);
            g2.drawLine(x + FRAME_SIZE, y, x + FRAME_SIZE, y + len);
            g2.drawLine(x, y + FRAME_SIZE, x + len, y + FRAME_SIZE);
            g2.drawLine(x, y + FRAME_SIZE, x, y + FRAME_SIZE - len);
            g2.drawLine(x + FRAME_SIZE, y + FRAME_SIZE, x + FRAME_SIZE - len, y + FRAME_SIZE);
            g2.drawLine(x + FRAME_SIZE, y + FRAME_SIZE, x + FRAME_SIZE, y + FRAME_SIZE - len);

            g2.setColor(SCAN_COLOR);
            g2.setStroke(new BasicStroke(2));
            g2.drawLine(x + 5, lineY, x + FRAME_SIZE - 5, lineY);

            for (int i = 1; i <= 5; i++) {
                g2.setColor(new Color(0, 255, 0, 150 / (i + 1)));
                g2.drawLine(x + 5, lineY - i, x + FRAME_SIZE - 5, lineY - i);
                g2.drawLine(x + 5, lineY + i, x + FRAME_SIZE - 5, lineY + i);
            }
        }
    }

    @Override
    public Thread newThread(Runnable r) {
        Thread t = new Thread(r, "WebcamThread");
        t.setDaemon(true);
        return t;
    }
}
