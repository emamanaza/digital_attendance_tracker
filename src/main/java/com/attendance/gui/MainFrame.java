package com.attendance.gui;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private static MainFrame instance;
    private JPanel cardPanel;
    private CardLayout cardLayout;
    private Map<String, JPanel> pages = new HashMap<>();

    public MainFrame() {
        instance = this;
        setTitle("Attendance Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        UITheme.applyFrameTheme(this);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setBackground(UITheme.BG_MAIN);
        
        add(cardPanel, BorderLayout.CENTER);
    }

    public static MainFrame getInstance() {
        if (instance == null) {
            new MainFrame();
        }
        return instance;
    }

    public void showPage(String name, JPanel panel) {
        // Remove old version of page if it exists to refresh data/state
        if (pages.containsKey(name)) {
            cardPanel.remove(pages.get(name));
        }
        pages.put(name, panel);
        cardPanel.add(panel, name);
        cardLayout.show(cardPanel, name);
        
        revalidate();
        repaint();
    }
}
