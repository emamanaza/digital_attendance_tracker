package com.attendance;

import com.attendance.gui.MainFrame;
import com.attendance.gui.LoginPage;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Set FlatLaf Mac Light Theme
        try {
            System.setProperty("apple.laf.useScreenMenuBar", "true");
            System.setProperty("apple.awt.application.name", "Attendance System");
            System.setProperty("apple.awt.application.appearance", "system");
            com.formdev.flatlaf.themes.FlatMacLightLaf.setup();
        } catch (Exception ex) {
            System.err.println("Failed to initialize FlatMacLightLaf");
        }

        // Start the application using the Single-Window MainFrame
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = MainFrame.getInstance();
            mainFrame.showPage("LoginPage", new LoginPage());
            mainFrame.setVisible(true);
        });
    }
}
