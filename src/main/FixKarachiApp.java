package main;

import db.DBConnection;
import ui.MainFrame;

import javax.swing.*;

public class FixKarachiApp {
    public static void main(String[] args) {
        // Initialize DB and schema
        DBConnection.initializeDatabase();

        // Set cross-platform look and feel so custom button colors render consistently
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
