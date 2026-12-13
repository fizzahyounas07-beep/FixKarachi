
package ui;

import service.ComplaintManager;
import util.CivicGraphicsGenerator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class HomeAboutPanel extends JPanel {

    private ComplaintManager manager;

    private JLabel lblTotalReports;
    private JLabel lblSolvedCount;
    private JLabel lblActiveCount;
    private JLabel lblResolutionRate;

    private static final Color BG = new Color(245, 249, 255);
    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color DARK_BLUE = new Color(30, 64, 175);
    private static final Color NAVY = new Color(30, 41, 59);
    private static final Color TEXT = new Color(30, 41, 59);
    private static final Color MUTED = new Color(100, 116, 139);
    private static final Color BORDER = new Color(219, 231, 247);

    private static class ScrollableContentPanel
            extends JPanel implements Scrollable {

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(
                Rectangle r, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(
                Rectangle r, int orientation, int direction) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private static class RoundedCardPanel extends JPanel {

        private final int radius;
        private final Color fillColor;
        private final Color borderColor;

        RoundedCardPanel(
                int radius, Color fillColor, Color borderColor) {

            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;

            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            Shape shape = new RoundRectangle2D.Double(
                    0.5, 0.5,
                    getWidth() - 1,
                    getHeight() - 1,
                    radius, radius
            );

            g2.setColor(fillColor);
            g2.fill(shape);

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public HomeAboutPanel(
            ComplaintManager manager,
            java.awt.event.ActionListener mainListener) {

        this.manager = manager;

        setLayout(new BorderLayout());
        setBackground(BG);

        JPanel mainContent = new ScrollableContentPanel();

        mainContent.setLayout(
                new BoxLayout(mainContent, BoxLayout.Y_AXIS)
        );

        mainContent.setBackground(BG);

        // HERO SECTION

        JPanel heroPanel = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                CivicGraphicsGenerator.drawKarachiHero(
                        g2, getWidth(), getHeight()
                );

                g2.dispose();
            }
        };

        heroPanel.setPreferredSize(new Dimension(1200, 420));
        heroPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 420)
        );

        heroPanel.setOpaque(true);
        heroPanel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel titleBox = new JPanel();

        titleBox.setOpaque(false);
        titleBox.setLayout(
                new BoxLayout(titleBox, BoxLayout.Y_AXIS)
        );

        JLabel l1 = new JLabel("Your Street. Your Voice.");

        l1.setFont(new Font("SansSerif", Font.BOLD, 38));
        l1.setForeground(Color.WHITE);
        l1.setAlignmentX(Component.CENTER_ALIGNMENT);

        titleBox.add(l1);

        JLabel l2 = new JLabel("Together, We Fix Karachi.");

        l2.setFont(new Font("SansSerif", Font.BOLD, 38));
        l2.setForeground(new Color(147, 197, 253));
        l2.setAlignmentX(Component.CENTER_ALIGNMENT);

        titleBox.add(l2);

        titleBox.add(Box.createVerticalStrut(15));

        JLabel sub = new JLabel(
                "<html><div style='text-align:center;" +
                "width:780px;color:#EFF6FF;font-size:15px;'>" +
                "A transparent civic problem reporting and crowd-funding " +
                "resolution tracking platform for Karachi citizens, " +
                "volunteers, and welfare organizations.</div></html>"
        );

        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        titleBox.add(sub);
        titleBox.add(Box.createVerticalStrut(25));

        JPanel btnBox = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 20, 0)
        );

        btnBox.setOpaque(false);

        JButton btnReport = createButton(
                "Report a Problem",
                BLUE
        );

        btnReport.setActionCommand("REPORT");
        btnReport.addActionListener(mainListener);

        btnBox.add(btnReport);

        JButton btnFund = createButton(
                "Fund a Problem",
                NAVY
        );

        btnFund.setActionCommand("FUND");
        btnFund.addActionListener(mainListener);

        btnBox.add(btnFund);

        titleBox.add(btnBox);

        heroPanel.add(titleBox, gbc);

        mainContent.add(heroPanel);

        // STATISTICS SECTION

        JPanel countersPanel = new JPanel(
                new GridLayout(1, 4, 18, 18)
        );

        countersPanel.setBackground(BG);

        countersPanel.setBorder(
                new EmptyBorder(30, 40, 20, 40)
        );

        countersPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 145)
        );

        lblTotalReports = createCounterCard(
                countersPanel,
                "0",
                "Total Reports",
                BLUE
        );

        lblSolvedCount = createCounterCard(
                countersPanel,
                "0",
                "Problems Resolved",
                new Color(22, 163, 74)
        );

        lblActiveCount = createCounterCard(
                countersPanel,
                "0",
                "Active Problems",
                new Color(234, 88, 12)
        );

        lblResolutionRate = createCounterCard(
                countersPanel,
                "0%",
                "Resolution Rate",
                DARK_BLUE
        );

        mainContent.add(countersPanel);

        // ABOUT SECTION

        JPanel infoPanel = new JPanel();

        infoPanel.setLayout(
                new BoxLayout(infoPanel, BoxLayout.Y_AXIS)
        );

        infoPanel.setBackground(BG);

        infoPanel.setBorder(
                new EmptyBorder(15, 40, 45, 40)
        );

        RoundedCardPanel communityCard =
                new RoundedCardPanel(16, Color.WHITE, BORDER);

        communityCard.setLayout(
                new BoxLayout(communityCard, BoxLayout.Y_AXIS)
        );

        communityCard.setBorder(
                new EmptyBorder(25, 30, 25, 30)
        );

        communityCard.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 210)
        );

        JLabel badgeLabel = new JLabel("COMMUNITY DRIVEN");

        badgeLabel.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        badgeLabel.setForeground(BLUE);
        badgeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        communityCard.add(badgeLabel);

        communityCard.add(Box.createVerticalStrut(14));

        JLabel aboutTitle = new JLabel(
                "Empowering Karachi Citizens for Better Neighborhoods"
        );

        aboutTitle.setFont(
                new Font("SansSerif", Font.BOLD, 23)
        );

        aboutTitle.setForeground(DARK_BLUE);
        aboutTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        communityCard.add(aboutTitle);

        communityCard.add(Box.createVerticalStrut(12));

        JLabel aboutDesc = new JLabel(
                "<html><div style='text-align:center;" +
                "width:820px;color:#64748B;font-size:14px;" +
                "line-height:1.6;'>" +
                "FixKarachi is an independent community platform " +
                "empowering Karachi citizens to report neighborhood " +
                "hazards and connect with volunteer groups, welfare " +
                "organizations, and donors to fund and resolve civic " +
                "issues with verified photo proof.</div></html>"
        );

        aboutDesc.setAlignmentX(Component.CENTER_ALIGNMENT);

        communityCard.add(aboutDesc);

        infoPanel.add(communityCard);

        infoPanel.add(Box.createVerticalStrut(35));

        // HOW IT WORKS

        JLabel howTitle = new JLabel("How It Works");

        howTitle.setFont(
                new Font("SansSerif", Font.BOLD, 25)
        );

        howTitle.setForeground(DARK_BLUE);
        howTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        infoPanel.add(howTitle);

        infoPanel.add(Box.createVerticalStrut(22));

        JPanel cardsGrid = new JPanel(
                new GridLayout(1, 3, 20, 0)
        );

        cardsGrid.setOpaque(false);

        cardsGrid.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 180)
        );

        cardsGrid.add(createStepCard(
                "1. Snap & Report",
                "Upload a photo of garbage, broken roads, or open manholes in your Karachi neighborhood with area & description."
        ));

        cardsGrid.add(createStepCard(
                "2. AI Urgency Triage",
                "Gemini AI evaluates hazard severity (1-10) and places critical safety threats at the top of our Priority Queue."
        ));

        cardsGrid.add(createStepCard(
                "3. Fund & Solve",
                "Pledge funds to unsolved problems or resolve them as a volunteer, uploading verified After photo proof."
        ));

        infoPanel.add(cardsGrid);

        mainContent.add(infoPanel);

        // SCROLL PANE

        JScrollPane scrollPane = new JScrollPane(mainContent);

        scrollPane.setBorder(null);

        scrollPane.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        refreshStats();
    }

    // BUTTON DESIGN

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("SansSerif", Font.BOLD, 14)
        );

        button.setBackground(color);
        button.setForeground(Color.WHITE);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 24, 12, 24
                )
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // STATISTIC CARD

    private JLabel createCounterCard(
            JPanel parent,
            String number,
            String subtitle,
            Color color) {

        RoundedCardPanel card = new RoundedCardPanel(
                15, Color.WHITE, BORDER
        );

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBorder(
                new EmptyBorder(18, 12, 18, 12)
        );

        JLabel numLabel = new JLabel(number);

        numLabel.setFont(
                new Font("SansSerif", Font.BOLD, 30)
        );

        numLabel.setForeground(color);

        numLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(numLabel);

        card.add(Box.createVerticalStrut(7));

        JLabel subLabel = new JLabel(subtitle);

        subLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        subLabel.setForeground(MUTED);

        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(subLabel);

        parent.add(card);

        return numLabel;
    }

    // HOW IT WORKS CARDS

    private JPanel createStepCard(
            String title,
            String desc) {

        RoundedCardPanel card = new RoundedCardPanel(
                15, Color.WHITE, BORDER
        );

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBorder(
                new EmptyBorder(22, 22, 22, 22)
        );

        JLabel tLabel = new JLabel(title);

        tLabel.setFont(
                new Font("SansSerif", Font.BOLD, 17)
        );

        tLabel.setForeground(DARK_BLUE);

        card.add(tLabel);

        card.add(Box.createVerticalStrut(12));

        JLabel dLabel = new JLabel(
                "<html><div style='color:#64748B;" +
                "font-size:13px;line-height:1.5;'>" +
                desc +
                "</div></html>"
        );

        card.add(dLabel);

        return card;
    }

    // REFRESH LIVE STATISTICS

    public void refreshStats() {

        int total = manager.getAllComplaints().size();

        long solved = manager.getAllComplaints()
                .stream()
                .filter(c ->
                        "SOLVED".equalsIgnoreCase(c.getStatus()))
                .count();

        long active = manager.getAllComplaints()
                .stream()
                .filter(c ->
                        "ACTIVE".equalsIgnoreCase(c.getStatus()))
                .count();

        int resolutionRate = total == 0
                ? 0
                : (int) Math.round((solved * 100.0) / total);

        if (lblTotalReports != null) {
            lblTotalReports.setText(String.valueOf(total));
        }

        if (lblSolvedCount != null) {
            lblSolvedCount.setText(String.valueOf(solved));
        }

        if (lblActiveCount != null) {
            lblActiveCount.setText(String.valueOf(active));
        }

        if (lblResolutionRate != null) {
            lblResolutionRate.setText(resolutionRate + "%");
        }
    }
}
