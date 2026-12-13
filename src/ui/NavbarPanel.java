package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.geom.Ellipse2D;

public class NavbarPanel extends JPanel {
    private JButton btnHome, btnFund, btnActive, btnSolved, btnReport;
    private ActionListener navListener;

    // BLUE AND WHITE THEME (matching ReportProblemPanel & SolveDialog)
    private static final Color NAVY = new Color(23, 59, 103);
    private static final Color BLUE = new Color(45, 125, 210);
    private static final Color BLUE_HOVER = new Color(30, 103, 180);
    private static final Color TEXT = new Color(35, 53, 75);
    private static final Color MUTED = new Color(112, 130, 151);
    private static final Color BORDER = new Color(221, 232, 244);

    public NavbarPanel(ActionListener listener) {
        this.navListener = listener;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(1200, 64));
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));

        // Left Brand
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 11));
        brandPanel.setOpaque(false);

        JPanel badgeIcon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(NAVY);
                g2.fill(new Ellipse2D.Double(0, 0, 40, 40));
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 17));
                g2.drawString("FK", 10, 26);
            }
        };
        badgeIcon.setPreferredSize(new Dimension(40, 40));
        badgeIcon.setOpaque(false);
        brandPanel.add(badgeIcon);

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        titlePanel.setOpaque(false);
        JLabel lblFix = new JLabel("Fix");
        lblFix.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblFix.setForeground(NAVY);
        JLabel lblKarachi = new JLabel("Karachi");
        lblKarachi.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblKarachi.setForeground(BLUE);
        titlePanel.add(lblFix);
        titlePanel.add(lblKarachi);
        brandPanel.add(titlePanel);

        add(brandPanel, BorderLayout.WEST);

        // Right Navigation & CTA
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 11));
        rightPanel.setOpaque(false);

        btnHome = createNavLink("About & Home", "HOME");
        btnFund = createNavLink("Fund a Problem", "FUND");
        btnActive = createNavLink("Active Complaints", "ACTIVE");
        btnSolved = createNavLink("Solved Gallery", "SOLVED");

        rightPanel.add(btnHome);
        rightPanel.add(btnFund);
        rightPanel.add(btnActive);
        rightPanel.add(btnSolved);

        btnReport = new JButton("+ Report a Problem");
        btnReport.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnReport.setBackground(BLUE);
        btnReport.setForeground(Color.WHITE);
        btnReport.setOpaque(true);
        btnReport.setContentAreaFilled(true);
        btnReport.setFocusPainted(false);
        btnReport.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        btnReport.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReport.setActionCommand("REPORT");
        btnReport.addActionListener(navListener);
        btnReport.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnReport.setBackground(BLUE_HOVER);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnReport.setBackground(BLUE);
            }
        });
        rightPanel.add(btnReport);

        add(rightPanel, BorderLayout.EAST);
    }

    private JButton createNavLink(String text, String command) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setForeground(MUTED);
        btn.setBackground(Color.WHITE);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 11, 6, 11));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setActionCommand(command);
        btn.addActionListener(navListener);

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setForeground(NAVY);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setForeground(MUTED);
            }
        });
        return btn;
    }
}