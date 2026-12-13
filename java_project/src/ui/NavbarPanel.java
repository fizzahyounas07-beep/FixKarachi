package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;

public class NavbarPanel extends JPanel {
    private static final Color EMERALD = new Color(22, 163, 74);
    private static final Color DARK_GREEN = new Color(21, 128, 61);
    private static final Color MINT_TINT = new Color(220, 252, 231);
    private static final Color CHARCOAL = new Color(17, 24, 39);
    private static final Color SLATE = new Color(75, 85, 99);

    private final JButton btnReport;
    private final ActionListener navListener;
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String activeCommand = "HOME";

    public NavbarPanel(ActionListener listener) {
        this.navListener = listener;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(1200, 66));
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 231, 235)));

        // Left Brand: Custom Graphics2D Emerald Green & Black civic emblem + FixKarachi wordmark
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        brandPanel.setOpaque(false);

        JPanel badgeIcon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Charcoal rounded shield base
                g2.setColor(CHARCOAL);
                g2.fill(new RoundRectangle2D.Double(1, 1, 40, 40, 12, 12));

                // Emerald inner civic circle
                g2.setColor(EMERALD);
                g2.fill(new Ellipse2D.Double(7, 7, 28, 28));

                // Crisp white civic checkmark / pin motif
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(14, 21, 19, 26);
                g2.drawLine(19, 26, 28, 15);
                g2.dispose();
            }
        };
        badgeIcon.setPreferredSize(new Dimension(42, 42));
        badgeIcon.setOpaque(false);
        brandPanel.add(badgeIcon);

        JPanel wordmark = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wordmark.setOpaque(false);
        JLabel lblFix = new JLabel("Fix");
        lblFix.setFont(new Font("SansSerif", Font.BOLD, 23));
        lblFix.setForeground(CHARCOAL);
        JLabel lblKarachi = new JLabel("Karachi");
        lblKarachi.setFont(new Font("SansSerif", Font.BOLD, 23));
        lblKarachi.setForeground(EMERALD);
        wordmark.add(lblFix);
        wordmark.add(lblKarachi);
        brandPanel.add(wordmark);

        add(brandPanel, BorderLayout.WEST);

        // Right navigation tabs & solid Emerald Green CTA
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 13));
        rightPanel.setOpaque(false);

        addNavLink(rightPanel, "About & Home", "HOME");
        addNavLink(rightPanel, "Live Map", "MAP");
        addNavLink(rightPanel, "Active Complaints", "ACTIVE");
        addNavLink(rightPanel, "Solved Gallery", "SOLVED");

        rightPanel.add(Box.createHorizontalStrut(6));

        btnReport = new JButton("Report a Problem");
        btnReport.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnReport.setBackground(EMERALD);
        btnReport.setForeground(Color.WHITE);
        btnReport.setOpaque(true);
        btnReport.setContentAreaFilled(true);
        btnReport.setBorderPainted(false);
        btnReport.setFocusPainted(false);
        btnReport.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        btnReport.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReport.setActionCommand("REPORT");
        btnReport.addActionListener(navListener);
        btnReport.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnReport.setBackground(DARK_GREEN);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnReport.setBackground(EMERALD);
            }
        });
        rightPanel.add(btnReport);

        add(rightPanel, BorderLayout.EAST);
        setActiveTab("HOME");
    }

    private void addNavLink(JPanel container, String text, String command) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setForeground(SLATE);
        btn.setBackground(Color.WHITE);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setActionCommand(command);
        btn.addActionListener(navListener);

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (!command.equals(activeCommand)) {
                    btn.setForeground(CHARCOAL);
                    btn.setBackground(new Color(248, 250, 252));
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                applyTabStyle(btn, command.equals(activeCommand));
            }
        });

        navButtons.put(command, btn);
        container.add(btn);
    }

    private void applyTabStyle(JButton btn, boolean isActive) {
        if (isActive) {
            btn.setBackground(MINT_TINT);
            btn.setForeground(DARK_GREEN);
        } else {
            btn.setBackground(Color.WHITE);
            btn.setForeground(SLATE);
        }
    }

    public void setActiveTab(String command) {
        this.activeCommand = command;
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            applyTabStyle(entry.getValue(), entry.getKey().equals(command));
        }
    }
}
