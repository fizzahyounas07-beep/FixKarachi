package main;

import db.DBConnection;
import ui.MainFrame;

import javax.swing.*;

public class FixKarachiApp {
    public static void main(String[] args) {
        // Initialize DB and schema
        DBConnection.initializeDatabase();

        // Set native look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
