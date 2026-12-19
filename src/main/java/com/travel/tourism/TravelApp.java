package com.travel.tourism;

import java.awt.Font;
import java.util.Enumeration;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.travel.tourism.ui.LoginFrame;
import com.travel.tourism.util.UIHelper;

/**
 * TravelApp - Main application entry point for the Travel &amp; Tourism Management System.
 *
 * <p>Demonstrates desktop application lifecycle initialization, modern Swing
 * Look &amp; Feel styling (FlatLaf integration with graceful fallback), global typography
 * configuration, and thread-safe Event Dispatch Thread (EDT) execution.</p>
 *
 * <p>PBL Project combining Database Management Systems (MySQL + JDBC) and
 * Object-Oriented Programming (Java 17+).</p>
 *
 * @author Travel &amp; Tourism Management System Team
 * @version 1.0
 */
public class TravelApp {

    public static void main(String[] args) {
        // Set Look and Feel: Attempt FlatLaf for modern UI, fallback to System
        try {
            // Use reflection or direct call for FlatLaf to ensure clean fallback
            try {
                Class<?> flatLafClass = Class.forName("com.formdev.flatlaf.FlatLightLaf");
                java.lang.reflect.Method setupMethod = flatLafClass.getMethod("setup");
                setupMethod.invoke(null);
            } catch (ClassNotFoundException e) {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            }
        } catch (Exception e) {
            System.err.println("Notice: Using default system look and feel (" + e.getMessage() + ")");
        }

        // Apply clean modern font family across all standard Swing component defaults
        setGlobalFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Launch the initial Login window safely on the Swing Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            } catch (Exception e) {
                System.err.println("Fatal error starting application: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    /**
     * Helper to set default font across all Swing components.
     *
     * @param defaultFont the font to apply
     */
    private static void setGlobalFont(Font defaultFont) {
        try {
            Enumeration<Object> keys = UIManager.getDefaults().keys();
            while (keys.hasMoreElements()) {
                Object key = keys.nextElement();
                Object value = UIManager.get(key);
                if (value instanceof javax.swing.plaf.FontUIResource) {
                    UIManager.put(key, defaultFont);
                }
            }
        } catch (Exception ignored) {
        }
    }
}
