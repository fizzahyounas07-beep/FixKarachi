
package ui;

import model.Complaint;
import service.ComplaintManager;
import util.CivicGraphicsGenerator;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.stream.Collectors;

public class SolvedGalleryPanel extends JPanel {

    private ComplaintManager manager;
    private JPanel gridContainer;
    private JLabel totalLabel;
    private JLabel verifiedLabel;

    private final Color NAVY = new Color(23, 59, 103);
    private final Color BLUE = new Color(45, 125, 210);
    private final Color SKY = new Color(232, 243, 255);
    private final Color BACKGROUND = new Color(240, 246, 253);
    private final Color TEXT = new Color(35, 53, 75);
    private final Color MUTED = new Color(112, 130, 151);
    private final Color GREEN = new Color(22, 163, 106);
    private final Color RED = new Color(220, 65, 65);
    private final Color BORDER = new Color(221, 232, 244);

    public SolvedGalleryPanel(ComplaintManager manager) {

        this.manager = manager;

        setLayout(new BorderLayout());
        setBackground(BACKGROUND);

        createHeader();
        createGallery();
        reloadGallery();
    }

    // HEADER

    private void createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);

        header.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(22, 30, 22, 30)
        ));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(
                titlePanel, BoxLayout.Y_AXIS
        ));

        JLabel title = new JLabel("Solved Complaints Gallery");
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        title.setForeground(NAVY);

        JLabel subtitle = new JLabel(
                "Successfully resolved civic issues across Karachi"
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(7));
        titlePanel.add(subtitle);

        JPanel badge = new JPanel(new FlowLayout(
                FlowLayout.CENTER, 12, 9
        ));
        badge.setBackground(SKY);
        badge.setBorder(new LineBorder(
                new Color(195, 219, 244), 1, true
        ));

        JLabel verified = new JLabel("✓  VERIFIED GALLERY");
        verified.setFont(new Font("SansSerif", Font.BOLD, 11));
        verified.setForeground(BLUE);

        badge.add(verified);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(badge, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    // GALLERY

    private void createGallery() {

        JPanel main = new JPanel(new BorderLayout(0, 20));
        main.setBackground(BACKGROUND);
        main.setBorder(new EmptyBorder(24, 30, 24, 30));

        JPanel stats = new JPanel(new GridLayout(1, 2, 18, 0));
        stats.setOpaque(false);

        JPanel totalCard = createStatCard(
                "TOTAL RESOLVED COMPLAINTS", "0", BLUE
        );

        JPanel verifiedCard = createStatCard(
                "VERIFIED SUCCESSFUL CASES", "0", GREEN
        );

        totalLabel = (JLabel) totalCard.getClientProperty("valueLabel");
        verifiedLabel = (JLabel) verifiedCard.getClientProperty("valueLabel");

        stats.add(totalCard);
        stats.add(verifiedCard);

        gridContainer = new JPanel(new GridLayout(0, 2, 20, 20));
        gridContainer.setBackground(BACKGROUND);
        gridContainer.setBorder(new EmptyBorder(2, 2, 12, 2));

        JScrollPane scroll = new JScrollPane(gridContainer);
        scroll.setBorder(null);
        scroll.setBackground(BACKGROUND);
        scroll.getViewport().setBackground(BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        scroll.getHorizontalScrollBar().setUnitIncrement(15);

        main.add(stats, BorderLayout.NORTH);
        main.add(scroll, BorderLayout.CENTER);

        add(main, BorderLayout.CENTER);
    }

    // STATISTICS CARD

    private JPanel createStatCard(
            String heading, String value, Color accent) {

        JPanel card = new JPanel(new BorderLayout(14, 0));
        card.setBackground(Color.WHITE);

        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(17, 20, 17, 20)
        ));

        JPanel indicator = new JPanel();
        indicator.setPreferredSize(new Dimension(5, 45));
        indicator.setBackground(accent);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(
                content, BoxLayout.Y_AXIS
        ));

        JLabel headingLabel = new JLabel(heading);
        headingLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        headingLabel.setForeground(MUTED);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 27));
        valueLabel.setForeground(accent);

        content.add(headingLabel);
        content.add(Box.createVerticalStrut(5));
        content.add(valueLabel);

        card.add(indicator, BorderLayout.WEST);
        card.add(content, BorderLayout.CENTER);

        card.putClientProperty("valueLabel", valueLabel);

        return card;
    }

    // RELOAD GALLERY

    public void reloadGallery() {

        gridContainer.removeAll();

        List<Complaint> solvedList = manager.getAllComplaints()
                .stream()
                .filter(c -> "SOLVED".equalsIgnoreCase(c.getStatus()))
                .collect(Collectors.toList());

        totalLabel.setText(String.valueOf(solvedList.size()));
        verifiedLabel.setText(String.valueOf(solvedList.size()));

        if (solvedList.isEmpty()) {

            gridContainer.setLayout(new BorderLayout());

            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setBackground(Color.WHITE);

            emptyPanel.setBorder(new CompoundBorder(
                    new LineBorder(BORDER, 1, true),
                    new EmptyBorder(40, 20, 40, 20)
            ));

            JLabel empty = new JLabel(
                    "No solved complaints available yet."
            );

            empty.setFont(new Font("SansSerif", Font.BOLD, 16));
            empty.setForeground(MUTED);

            emptyPanel.add(empty);
            gridContainer.add(emptyPanel, BorderLayout.CENTER);

        } else {

            gridContainer.setLayout(new GridLayout(0, 2, 20, 20));

            for (Complaint c : solvedList) {
                gridContainer.add(createSolvedCard(c));
            }
        }

        gridContainer.revalidate();
        gridContainer.repaint();
    }

    // COMPLAINT CARD

    private JPanel createSolvedCard(Complaint c) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);

        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(18, 18, 18, 18)
        ));

        // Heading

        JPanel heading = new JPanel(new BorderLayout(8, 0));
        heading.setOpaque(false);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel id = new JLabel("COMPLAINT #" + c.getId());
        id.setFont(new Font("SansSerif", Font.BOLD, 16));
        id.setForeground(NAVY);

        JLabel status = new JLabel("✓ SOLVED");
        status.setFont(new Font("SansSerif", Font.BOLD, 10));
        status.setForeground(GREEN);
        status.setOpaque(true);
        status.setBackground(new Color(225, 246, 237));
        status.setBorder(new EmptyBorder(6, 10, 6, 10));

        heading.add(id, BorderLayout.WEST);
        heading.add(status, BorderLayout.EAST);

        card.add(heading);
        card.add(Box.createVerticalStrut(9));

        JLabel location = new JLabel(
                safe(c.getArea()) + "   |   " + safe(c.getCategory())
        );

        location.setFont(new Font("SansSerif", Font.PLAIN, 12));
        location.setForeground(MUTED);
        location.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(location);
        card.add(Box.createVerticalStrut(16));

        // Before and After Images

        JPanel photos = new JPanel(new GridLayout(1, 2, 12, 0));
        photos.setOpaque(false);
        photos.setAlignmentX(Component.LEFT_ALIGNMENT);

        photos.add(createImagePanel(
                c.getBeforeImagePath(), "BEFORE", RED
        ));

        photos.add(createImagePanel(
                c.getAfterImagePath(), "AFTER - VERIFIED", GREEN
        ));

        card.add(photos);
        card.add(Box.createVerticalStrut(16));

        card.add(createDivider());
        card.add(Box.createVerticalStrut(13));

        // Resolution Information

        addInfo(card, "Resolved By",
                safeDefault(c.getSolverName(), "Civic Volunteer"));

        addInfo(card, "Role",
                safeDefault(c.getSolverRole(), "Citizen Volunteer"));

        String time = "N/A";

        if (c.getSolvedAt() != null) {
            time = new SimpleDateFormat(
                    "dd MMM yyyy, hh:mm a"
            ).format(c.getSolvedAt());
        }

        addInfo(card, "Resolved On", time);

        // Description

        card.add(Box.createVerticalStrut(8));

        JLabel descTitle = new JLabel("ISSUE DESCRIPTION");
        descTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        descTitle.setForeground(BLUE);
        descTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(descTitle);
        card.add(Box.createVerticalStrut(8));

        JTextArea description = new JTextArea(
                safe(c.getDescription())
        );

        description.setFont(new Font("SansSerif", Font.PLAIN, 12));
        description.setForeground(TEXT);
        description.setBackground(SKY);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setEditable(false);
        description.setFocusable(false);
        description.setBorder(new EmptyBorder(11, 12, 11, 12));
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(description);

        return card;
    }

    // IMAGE PANEL

    private JPanel createImagePanel(
            String path, String caption, Color color) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setBackground(new Color(247, 250, 255));

        panel.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(8, 8, 10, 8)
        ));

        JLabel image = new JLabel();

        image.setPreferredSize(new Dimension(220, 140));
        image.setMinimumSize(new Dimension(220, 140));
        image.setMaximumSize(new Dimension(220, 140));

        image.setAlignmentX(Component.CENTER_ALIGNMENT);
        image.setHorizontalAlignment(SwingConstants.CENTER);

        ImageIcon icon = CivicGraphicsGenerator.loadAndScaleImage(
                path, 220, 140
        );

        if (icon != null && icon.getIconWidth() > 0) {
            image.setIcon(icon);
        } else {
            image.setText("Image unavailable");
            image.setFont(new Font("SansSerif", Font.PLAIN, 11));
            image.setForeground(MUTED);
        }

        JLabel label = new JLabel(caption);
        label.setFont(new Font("SansSerif", Font.BOLD, 10));
        label.setForeground(color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(image);
        panel.add(Box.createVerticalStrut(9));
        panel.add(label);

        return panel;
    }

    // INFORMATION ROW

    private void addInfo(
            JPanel card, String heading, String value) {

        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel(heading);
        title.setFont(new Font("SansSerif", Font.BOLD, 12));
        title.setForeground(NAVY);

        JLabel detail = new JLabel(value);
        detail.setFont(new Font("SansSerif", Font.PLAIN, 12));
        detail.setForeground(MUTED);

        row.add(title, BorderLayout.WEST);
        row.add(detail, BorderLayout.CENTER);

        card.add(row);
        card.add(Box.createVerticalStrut(9));
    }

    // DIVIDER

    private JPanel createDivider() {

        JPanel line = new JPanel();
        line.setBackground(BORDER);

        line.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, 1
        ));

        line.setPreferredSize(new Dimension(100, 1));
        line.setAlignmentX(Component.LEFT_ALIGNMENT);

        return line;
    }

    // SAFE VALUES

    private String safe(String value) {
        return value == null || value.trim().isEmpty()
                ? "Not specified" : value;
    }

    private String safeDefault(String value, String fallback) {
        return value == null || value.trim().isEmpty()
                ? fallback : value;
    }
}
