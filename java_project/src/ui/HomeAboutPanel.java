package ui;

import service.ComplaintManager;
import util.CivicGraphicsGenerator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;

public class HomeAboutPanel extends JPanel {
    private static final Color EMERALD = new Color(22, 163, 74);
    private static final Color DARK_GREEN = new Color(21, 128, 61);
    private static final Color HERO_GREEN = new Color(34, 197, 94);
    private static final Color MINT_TINT = new Color(220, 252, 231);
    private static final Color CHARCOAL = new Color(17, 24, 39);
    private static final Color SLATE = new Color(75, 85, 99);
    private static final Color SURFACE_GRAY = new Color(248, 250, 252);
    private static final Color CRIMSON = new Color(220, 38, 38);

    private final ComplaintManager manager;
    private final JLabel lblTotalReports, lblSolvedCount, lblActiveCount;

    public HomeAboutPanel(ComplaintManager manager, ActionListener mainListener) {
        this.manager = manager;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Color.WHITE);

        // Hero Section
        JPanel heroPanel = new JPanel() {
            private final BufferedImage bg = CivicGraphicsGenerator.generateKarachiSkylineHero(1400, 440);

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
            }
        };
        heroPanel.setPreferredSize(new Dimension(1400, 440));
        heroPanel.setMaximumSize(new Dimension(2400, 440));
        heroPanel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel l1 = new JLabel("Your Street. Your Voice.");
        l1.setFont(new Font("SansSerif", Font.BOLD, 38));
        l1.setForeground(Color.WHITE);
        l1.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleBox.add(l1);

        JLabel l2 = new JLabel("Together, We Fix Karachi.");
        l2.setFont(new Font("SansSerif", Font.BOLD, 38));
        l2.setForeground(HERO_GREEN);
        l2.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleBox.add(l2);

        titleBox.add(Box.createVerticalStrut(14));

        JLabel sub = new JLabel(
            "<html><div style='text-align: center; width: 820px; color: #E5E7EB; font-size: 15px; line-height: 1.45;'>"
            + "From uncollected garbage and broken roads to open manholes&#8212;report civic issues across Karachi with photo evidence. "
            + "AI prioritizes urgent hazards while citizens, welfare groups, and authorities step up with verified Before &amp; After proof."
            + "</div></html>"
        );
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleBox.add(sub);

        titleBox.add(Box.createVerticalStrut(24));

        JPanel btnBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        btnBox.setOpaque(false);

        JButton btnReport = new JButton("Report a Problem");
        btnReport.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnReport.setBackground(EMERALD);
        btnReport.setForeground(Color.WHITE);
        btnReport.setOpaque(true);
        btnReport.setBorderPainted(false);
        btnReport.setFocusPainted(false);
        btnReport.setBorder(BorderFactory.createEmptyBorder(12, 26, 12, 26));
        btnReport.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReport.setActionCommand("REPORT");
        btnReport.addActionListener(mainListener);
        btnReport.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) { btnReport.setBackground(DARK_GREEN); }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) { btnReport.setBackground(EMERALD); }
        });
        btnBox.add(btnReport);

        JButton btnMap = new JButton("Explore Live Map");
        btnMap.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnMap.setBackground(Color.WHITE);
        btnMap.setForeground(CHARCOAL);
        btnMap.setOpaque(true);
        btnMap.setBorderPainted(false);
        btnMap.setFocusPainted(false);
        btnMap.setBorder(BorderFactory.createEmptyBorder(12, 26, 12, 26));
        btnMap.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMap.setActionCommand("MAP");
        btnMap.addActionListener(mainListener);
        btnBox.add(btnMap);

        titleBox.add(btnBox);
        heroPanel.add(titleBox, gbc);
        add(heroPanel);

        // Real-Time Live Counters Section
        JPanel countersPanel = new JPanel(new GridLayout(1, 3, 22, 20));
        countersPanel.setBackground(SURFACE_GRAY);
        countersPanel.setBorder(BorderFactory.createEmptyBorder(24, 50, 24, 50));
        countersPanel.setMaximumSize(new Dimension(2400, 140));

        int total = manager.getAllComplaints().size();
        long solved = manager.getAllComplaints().stream().filter(c -> "SOLVED".equalsIgnoreCase(c.getStatus())).count();
        long active = manager.getAllComplaints().stream().filter(c -> "ACTIVE".equalsIgnoreCase(c.getStatus())).count();

        lblTotalReports = createCounterCard(countersPanel, String.valueOf(total), "Reports Filed Across Karachi", CHARCOAL);
        lblSolvedCount = createCounterCard(countersPanel, String.valueOf(solved), "Verified Resolved With Photo Proof", EMERALD);
        lblActiveCount = createCounterCard(countersPanel, String.valueOf(active), "Active Issues Awaiting Action", CRIMSON);

        add(countersPanel);

        // "How It Works" Section (Green, White & Black)
        JPanel howItWorksPanel = new JPanel();
        howItWorksPanel.setLayout(new BoxLayout(howItWorksPanel, BoxLayout.Y_AXIS));
        howItWorksPanel.setBackground(Color.WHITE);
        howItWorksPanel.setBorder(BorderFactory.createEmptyBorder(28, 50, 36, 50));

        JLabel howTitle = new JLabel("How FixKarachi Works");
        howTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        howTitle.setForeground(CHARCOAL);
        howTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        howItWorksPanel.add(howTitle);
        howItWorksPanel.add(Box.createVerticalStrut(20));

        JPanel cardsGrid = new JPanel(new GridLayout(1, 3, 24, 0));
        cardsGrid.setOpaque(false);

        cardsGrid.add(createStepCard("STEP 01", "Snap & Report",
            "Upload photo evidence of garbage, broken roads, or open manholes in any of Karachi's 18 towns with exact location details."));
        cardsGrid.add(createStepCard("STEP 02", "AI Urgency Triage",
            "Gemini AI evaluates hazard severity (1-10), assigns a priority tier, explains the risk, and pushes critical threats to the top."));
        cardsGrid.add(createStepCard("STEP 03", "Solve & Verify",
            "Citizens, welfare NGOs, or civic teams dispatch via shortest map routes and upload verified After photos to close the case."));

        howItWorksPanel.add(cardsGrid);
        add(howItWorksPanel);
    }

    private JLabel createCounterCard(JPanel parent, String number, String subtitle, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(3, 1, 1, 1, new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));

        JLabel numLabel = new JLabel(number);
        numLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        numLabel.setForeground(accentColor);
        numLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(numLabel);

        card.add(Box.createVerticalStrut(4));

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        subLabel.setForeground(SLATE);
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(subLabel);

        parent.add(card);
        return numLabel;
    }

    private JPanel createStepCard(String stepBadge, String title, String desc) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(SURFACE_GRAY);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, EMERALD),
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1)
            ),
            BorderFactory.createEmptyBorder(20, 22, 20, 22)
        ));

        JLabel badge = new JLabel(" " + stepBadge + " ");
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setOpaque(true);
        badge.setBackground(MINT_TINT);
        badge.setForeground(DARK_GREEN);
        badge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(badge);

        card.add(Box.createVerticalStrut(10));

        JLabel tLabel = new JLabel(title);
        tLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        tLabel.setForeground(CHARCOAL);
        tLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(tLabel);

        card.add(Box.createVerticalStrut(8));

        JLabel dLabel = new JLabel("<html><div style='color: #4B5563; font-size: 13px; line-height: 1.45;'>" + desc + "</div></html>");
        dLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(dLabel);

        return card;
    }

    public void refreshStats() {
        int total = manager.getAllComplaints().size();
        long solved = manager.getAllComplaints().stream().filter(c -> "SOLVED".equalsIgnoreCase(c.getStatus())).count();
        long active = manager.getAllComplaints().stream().filter(c -> "ACTIVE".equalsIgnoreCase(c.getStatus())).count();

        if (lblTotalReports != null) lblTotalReports.setText(String.valueOf(total));
        if (lblSolvedCount != null) lblSolvedCount.setText(String.valueOf(solved));
        if (lblActiveCount != null) lblActiveCount.setText(String.valueOf(active));
    }
}
