package com.attendance.gui;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;

public class UITheme {
    // Premium Light Mode colors
    public static final Color BG_MAIN = new Color(241, 245, 249); // Slate 100 - Stronger off-white background
    public static final Color BG_PANEL = Color.WHITE;
    public static final Color TEXT_MAIN = new Color(15, 23, 42); // Slate 900
    public static final Color TEXT_MUTED = new Color(100, 116, 139); // Slate 500
    public static final Color BORDER_COLOR = new Color(226, 232, 240); // Slate 200
    
    // Indigo Accent (#5850EC)
    public static final Color ACCENT_COLOR = new Color(88, 80, 236); // Indigo 600
    public static final Color ACCENT_HOVER = new Color(79, 70, 229); // Indigo 700
    public static final Color ACCENT_TEXT = Color.WHITE;

    // Typography
    public static final Font FONT_TITLE = new Font("Inter", Font.BOLD, 28);
    public static final Font FONT_HEADER = new Font("Inter", Font.BOLD, 18);
    public static final Font FONT_REGULAR = new Font("Inter", Font.PLAIN, 14);

    // Badge Colors
    public static final Color SUCCESS_BG = new Color(220, 252, 231); // Green 100
    public static final Color SUCCESS_TEXT = new Color(21, 128, 61); // Green 700
    public static final Color WARNING_BG = new Color(254, 243, 199); // Amber 100
    public static final Color WARNING_TEXT = new Color(180, 83, 9); // Amber 700

    static {
        // Enable anti-aliasing globally
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // Set global arc (corner radius) for all components - Modern Rounded
        UIManager.put("Button.arc", 16);
        UIManager.put("Component.arc", 32);
        UIManager.put("TextComponent.arc", 16);
        UIManager.put("CheckBox.arc", 6);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        
        UIManager.put("TableHeader.background", BG_PANEL);
        UIManager.put("TableHeader.separatorColor", BORDER_COLOR);
        UIManager.put("TableHeader.bottomSeparatorColor", BORDER_COLOR);
        UIManager.put("TableHeader.font", FONT_HEADER);
        UIManager.put("Table.font", FONT_REGULAR);
        
        // Hover and Focus Smoothness
        UIManager.put("Button.hoverBackground", new Color(241, 245, 249)); // Slate 100
        UIManager.put("Button.focusedBackground", new Color(241, 245, 249));
        UIManager.put("TextComponent.focusedBorderColor", BORDER_COLOR);
        UIManager.put("ComboBox.focusedBorderColor", BORDER_COLOR);
        UIManager.put("Component.focusWidth", 0);
        UIManager.put("Button.focusWidth", 0);
        
        // Additional smoothness
        UIManager.put("ScrollPane.smoothScrolling", true);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 0));
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false); // Modern minimal look
        UIManager.put("Table.alternateRowColor", new Color(248, 250, 252));
        UIManager.put("Table.selectionBackground", new Color(226, 232, 240));
        UIManager.put("Table.selectionForeground", TEXT_MAIN);
        UIManager.put("Table.rowHeight", 40); // Taller rows
    }

    public static void applyFrameTheme(JFrame frame) {
        frame.getContentPane().setBackground(BG_MAIN);
    }
    
    public static void applyDialogTheme(JDialog dialog) {
        dialog.getContentPane().setBackground(BG_MAIN);
    }

    public static JPanel createHeaderPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_MAIN);
        panel.setBorder(new EmptyBorder(25, 30, 15, 30));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(TEXT_MAIN);
        panel.add(lblTitle, BorderLayout.WEST);

        return panel;
    }

    public static JPanel createStatCard(String title, String value, String badgeText, Color badgeBg, Color badgeTextCol) {
        JPanel card = new RoundedPanel(24, BG_PANEL);
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(24, BORDER_COLOR),
            new EmptyBorder(22, 25, 22, 25)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Inter", Font.PLAIN, 15));
        lblTitle.setForeground(TEXT_MUTED);
        card.add(lblTitle, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(8, 0, 8, 0);
        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Inter", Font.BOLD, 36));
        lblValue.setForeground(TEXT_MAIN);
        card.add(lblValue, gbc);

        if (badgeText != null && !badgeText.isEmpty()) {
            gbc.gridy = 2;
            gbc.insets = new Insets(0, 0, 0, 0);
            
            JPanel pnlBadge = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
            pnlBadge.setBackground(badgeBg);
            pnlBadge.putClientProperty("FlatLaf.style", "arc: 999;");
            
            JLabel lblBadge = new JLabel(badgeText);
            lblBadge.setFont(new Font("Inter", Font.BOLD, 12));
            lblBadge.setForeground(badgeTextCol);
            pnlBadge.add(lblBadge);
            
            card.add(pnlBadge, gbc);
        }

        return card;
    }

    public static JButton createActionCard(String title, String desc) {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? new Color(240, 240, 248) : BG_PANEL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setLayout(new BorderLayout(20, 20));
        btn.putClientProperty("FlatLaf.style", "arc: 24;");
        btn.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(24, BORDER_COLOR),
            new EmptyBorder(26, 35, 26, 35)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Text Content
        JPanel pnlText = new JPanel(new GridLayout(2, 1, 0, 6));
        pnlText.setOpaque(false);
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Inter", Font.BOLD, 20));
        lblTitle.setForeground(TEXT_MAIN);
        
        JLabel lblDesc = new JLabel("<html><body style='width: 280px;'>" + desc + "</body></html>");
        lblDesc.setFont(new Font("Inter", Font.PLAIN, 15));
        lblDesc.setForeground(TEXT_MUTED);
        
        pnlText.add(lblTitle);
        pnlText.add(lblDesc);
        
        btn.add(pnlText, BorderLayout.CENTER);

        return btn;
    }

    public static void applyPrimaryButton(JButton btn) {
        btn.setBackground(ACCENT_COLOR);
        btn.setForeground(ACCENT_TEXT);
        btn.setFont(new Font("Inter", Font.BOLD, 15));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // FlatLaf properties - Modern Rounded shape and smooth hover
        btn.putClientProperty("FlatLaf.style", 
            "arc: 16; " +
            "margin: 12,20,12,20; " +
            "hoverBackground: " + toHex(ACCENT_HOVER) + "; " +
            "focusWidth: 0;"
        );
    }

    public static String toHex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    public static void applySecondaryButton(JButton btn) {
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBackground(BG_PANEL);
        btn.setForeground(TEXT_MAIN);
        btn.setFont(new Font("Inter", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.putClientProperty("FlatLaf.style", "arc: 16;");
        btn.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(16, BORDER_COLOR),
            new EmptyBorder(8, 20, 8, 20) 
        ));
        
        // Custom painting to handle rounded background without artifacts
        btn.addPropertyChangeListener("ancestor", e -> {
            // We use a listener or just override if possible, but since we can't 
            // easily override a passed-in button without a wrapper, 
            // we'll use a trick or just rely on FlatLaf if it's already a specialized button.
        });
    }
    
    public static void applyMenuButtonStyle(JButton btn) {
        btn.setBackground(BG_PANEL);
        btn.setPreferredSize(new Dimension(250, 130));
        btn.putClientProperty("FlatLaf.style", "background: #ffffff; [light]hoverBackground: #f8fafc; arc: 24;");
        btn.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(24, BORDER_COLOR),
            new EmptyBorder(18, 18, 18, 18)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
    
    public static JButton createMenuButton(String title, String desc) {
        // Clean, elegant text layout without logos
        String html = String.format("<html><div style='text-align: center; margin-top: 8px;'><b style='font-size:18px; color:#0F172A;'>%s</b><br><br><span style='font-size:13px; color:#64748B;'>%s</span></div></html>", title, desc);
        JButton btn = new JButton(html);
        UITheme.applyMenuButtonStyle(btn);
        return btn;
    }
    public static void applyCardStyle(JPanel pnl) {
        // Special case: we can't easily change the class of an existing panel, 
        // but we can set it to non-opaque and override its paint if it was a custom class.
        // For existing panels, we'll ensure they are non-opaque and have the right background.
        pnl.setOpaque(false);
        pnl.putClientProperty("FlatLaf.style", "arc: 24;");
        pnl.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(24, BORDER_COLOR),
            new EmptyBorder(35, 45, 35, 45)
        ));
    }

    public static JPanel createFormPanel() {
        JPanel panel = new RoundedPanel(24, BG_PANEL);
        panel.setLayout(new GridBagLayout());
        applyCardStyle(panel);
        return panel;
    }
    
    public static void applyLabelStyle(JLabel lbl) {
        lbl.setFont(FONT_REGULAR);
        lbl.setForeground(TEXT_MUTED);
    }
    
    public static void applyTextFieldStyle(JTextField txt) {
        txt.setFont(FONT_REGULAR);
        txt.setForeground(TEXT_MAIN);
        // Use FlatLaf style for modern rounded shape and margin
        txt.putClientProperty("FlatLaf.style", 
            "arc: 16; " +
            "margin: 0,22,0,22; " +
            "focusWidth: 0;"
        );
        txt.setPreferredSize(new Dimension(310, 48));
        txt.setMinimumSize(new Dimension(310, 48));
    }

    public static void applyComboBoxStyle(JComboBox<?> cmb) {
        cmb.setFont(FONT_REGULAR);
        cmb.setForeground(TEXT_MAIN);
        cmb.setBackground(BG_PANEL);
        cmb.setPreferredSize(new Dimension(280, 42));
        cmb.setMinimumSize(new Dimension(280, 42));
        // Modern rounded dropdown style
        cmb.putClientProperty("FlatLaf.style",
            "arc: 16; " +
            "buttonBackground: #f8fafc;" +
            "buttonArrowColor: #64748B;" +
            "arrowType: chevron;" +
            "buttonStyle: none;"
        );
        // Use a consistent border with rounding
        cmb.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(16, BORDER_COLOR),
            BorderFactory.createEmptyBorder(5, 14, 5, 5)
        ));
    }

    /**
     * Minimalist rotating spinner for loading states
     */
    public static class LoadingSpinner extends JComponent {
        private double angle = 0;
        private Timer timer;

        public LoadingSpinner(int size) {
            setPreferredSize(new Dimension(size, size));
            timer = new Timer(15, e -> {
                angle += 0.25; // High speed
                repaint();
            });
        }

        public void start() { timer.start(); }
        public void stop() { timer.stop(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            
            int w = getWidth();
            int h = getHeight();
            int s = Math.min(w, h) - 6;
            
            g2.translate(w / 2, h / 2);
            g2.rotate(angle);
            
            g2.setColor(ACCENT_COLOR);
            g2.drawArc(-s/2, -s/2, s, s, 0, 280);
            g2.dispose();
        }
    }

    /**
     * Custom Rounded Border to ensure consistent corner radius across all components.
     */
    public static class RoundedBorder extends javax.swing.border.AbstractBorder {
        private final int radius;
        private final Color color;

        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }
        
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }
    }

    /**
     * A JPanel with a rounded background to prevent "white corner" artifacts.
     */
    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bgColor;

        RoundedPanel(int radius, Color bgColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
