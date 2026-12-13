package ui;

import model.Complaint;
import service.ComplaintManager;
import util.CivicGraphicsGenerator;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.stream.Collectors;

public class SolvedGalleryPanel extends JPanel {
    private static final Color EMERALD = new Color(22, 163, 74);
    private static final Color DARK_GREEN = new Color(21, 128, 61);
    private static final Color MINT_TINT = new Color(220, 252, 231);
    private static final Color CHARCOAL = new Color(17, 24, 39);
    private static final Color SLATE = new Color(75, 85, 99);
    private static final Color SURFACE_GRAY = new Color(248, 250, 252);
    private static final Color CRIMSON = new Color(220, 38, 38);

    private final ComplaintManager manager;
    private final JPanel gridContainer;

    public SolvedGalleryPanel(ComplaintManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout());
        setBackground(SURFACE_GRAY);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 231, 235)),
            BorderFactory.createEmptyBorder(14, 24, 14, 24)
        ));

        JLabel title = new JLabel("Verified Before & After Gallery");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(CHARCOAL);
        header.add(title, BorderLayout.WEST);

        JLabel subtitle = new JLabel("Citizen, NGO & Civic Authority resolutions verified with photographic proof");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(SLATE);
        header.add(subtitle, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        gridContainer = new JPanel(new GridLayout(0, 2, 20, 20));
        gridContainer.setBackground(SURFACE_GRAY);
        gridContainer.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        JScrollPane scroll = new JScrollPane(gridContainer);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        reloadGallery();
    }

    public void reloadGallery() {
        gridContainer.removeAll();
        List<Complaint> solvedList = manager.getAllComplaints().stream()
                .filter(c -> "SOLVED".equalsIgnoreCase(c.getStatus()))
                .collect(Collectors.toList());

        if (solvedList.isEmpty()) {
            JLabel empty = new JLabel("No solved complaints yet. Resolve an active issue with an After photo to feature it here!");
            empty.setFont(new Font("SansSerif", Font.BOLD, 15));
            empty.setForeground(SLATE);
            gridContainer.add(empty);
        } else {
            for (Complaint c : solvedList) {
                gridContainer.add(createSolvedCard(c));
            }
        }
        gridContainer.revalidate();
        gridContainer.repaint();
    }

    private JPanel createSolvedCard(Complaint c) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(3, 1, 1, 1, new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        // Top Header Row
        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel idLabel = new JLabel("ID #" + c.getId() + "  •  " + c.getArea() + "  •  " + c.getCategory());
        idLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        idLabel.setForeground(CHARCOAL);
        topRow.add(idLabel, BorderLayout.WEST);

        JLabel verifiedBadge = new JLabel(" VERIFIED SOLVED ");
        verifiedBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
        verifiedBadge.setOpaque(true);
        verifiedBadge.setBackground(EMERALD);
        verifiedBadge.setForeground(Color.WHITE);
        verifiedBadge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        topRow.add(verifiedBadge, BorderLayout.EAST);

        card.add(topRow);
        card.add(Box.createVerticalStrut(12));

        // Side-by-side BEFORE & AFTER photo frames
        JPanel photosRow = new JPanel(new GridLayout(1, 2, 14, 0));
        photosRow.setOpaque(false);
        photosRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        photosRow.add(createPhotoFrame("BEFORE", c.getBeforeImagePath(), CRIMSON, new Color(254, 226, 226)));
        photosRow.add(createPhotoFrame("AFTER", c.getAfterImagePath(), DARK_GREEN, MINT_TINT));

        card.add(photosRow);
        card.add(Box.createVerticalStrut(14));

        // Metadata Badge Bar (Solved By + Role + Solved Date & Time + Area/Category)
        JPanel metaBox = new JPanel();
        metaBox.setLayout(new BoxLayout(metaBox, BoxLayout.Y_AXIS));
        metaBox.setBackground(MINT_TINT);
        metaBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(187, 247, 208), 1),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        metaBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        String solverName = (c.getSolverName() != null && !c.getSolverName().trim().isEmpty())
            ? c.getSolverName() : "Karachi Civic Volunteer";
        String solverRole = (c.getSolverRole() != null && !c.getSolverRole().trim().isEmpty())
            ? c.getSolverRole() : "Citizen Volunteer";
        String solvedTime = (c.getSolvedAt() != null)
            ? new SimpleDateFormat("yyyy-MM-dd hh:mm a").format(c.getSolvedAt())
            : "Verified Recently";

        JLabel lblSolver = new JLabel("<html><b>Solved By:</b> " + solverName + "  <span style='color:#15803D;'>(" + solverRole + ")</span></html>");
        lblSolver.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSolver.setForeground(CHARCOAL);
        lblSolver.setAlignmentX(Component.LEFT_ALIGNMENT);
        metaBox.add(lblSolver);

        metaBox.add(Box.createVerticalStrut(4));

        JLabel lblWhen = new JLabel("<html><b>Solved Date &amp; Time:</b> " + solvedTime + "   |   <b>Location:</b> " + c.getArea() + "   |   <b>Category:</b> " + c.getCategory() + "</html>");
        lblWhen.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblWhen.setForeground(CHARCOAL);
        lblWhen.setAlignmentX(Component.LEFT_ALIGNMENT);
        metaBox.add(lblWhen);

        card.add(metaBox);
        card.add(Box.createVerticalStrut(10));

        JLabel descLabel = new JLabel("<html><b>Issue Summary:</b> " + c.getDescription() + "</html>");
        descLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        descLabel.setForeground(SLATE);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(descLabel);

        return card;
    }

    private JPanel createPhotoFrame(String label, String imagePath, Color labelColor, Color pillBg) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(SURFACE_GRAY);
        box.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));

        JLabel imgLabel = new JLabel(CivicGraphicsGenerator.loadAndScaleImage(imagePath, 250, 165));
        imgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(imgLabel);

        JPanel captionBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
        captionBar.setBackground(pillBg);
        JLabel textLabel = new JLabel(label);
        textLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        textLabel.setForeground(labelColor);
        captionBar.add(textLabel);
        box.add(captionBar);

        return box;
    }
}
