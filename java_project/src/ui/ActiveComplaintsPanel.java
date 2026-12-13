package ui;

import model.Complaint;
import service.ComplaintManager;
import util.CivicGraphicsGenerator;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ActiveComplaintsPanel extends JPanel {
    private static final Color EMERALD = new Color(22, 163, 74);
    private static final Color DARK_GREEN = new Color(21, 128, 61);
    private static final Color MINT_TINT = new Color(220, 252, 231);
    private static final Color CHARCOAL = new Color(17, 24, 39);
    private static final Color SLATE = new Color(75, 85, 99);
    private static final Color SURFACE_GRAY = new Color(248, 250, 252);
    private static final Color CRIMSON = new Color(220, 38, 38);

    private final ComplaintManager manager;
    private final Runnable onRefreshCallback;
    private final JPanel feedContainer;
    private final JTextField txtSearchId;
    private final List<JButton> filterButtons = new ArrayList<>();
    private String selectedCategoryFilter = "All";

    public ActiveComplaintsPanel(ComplaintManager manager, Runnable onRefreshCallback) {
        this.manager = manager;
        this.onRefreshCallback = onRefreshCallback;
        setLayout(new BorderLayout());
        setBackground(SURFACE_GRAY);

        // Top Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 231, 235)));

        JLabel filterLabel = new JLabel("Filter:");
        filterLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        filterLabel.setForeground(CHARCOAL);
        toolbar.add(filterLabel);

        String[] cats = {
            "All", "Garbage & Dumping", "Open Manhole / Sewerage",
            "Broken Road / Pothole", "Streetlight / Electric Hazard", "Water Leakage"
        };
        for (String cat : cats) {
            JButton btn = new JButton(cat);
            btn.setFont(new Font("SansSerif", Font.BOLD, 11));
            btn.setFocusPainted(false);
            btn.setOpaque(true);
            btn.setBorderPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            styleFilterButton(btn, cat.equals("All"));
            btn.addActionListener(e -> {
                selectedCategoryFilter = cat;
                for (JButton fb : filterButtons) {
                    styleFilterButton(fb, fb.getText().equals(cat));
                }
                reloadFeed();
            });
            filterButtons.add(btn);
            toolbar.add(btn);
        }

        toolbar.add(Box.createHorizontalStrut(12));

        JLabel searchLabel = new JLabel("BST Search ID:");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        searchLabel.setForeground(CHARCOAL);
        toolbar.add(searchLabel);

        txtSearchId = new JTextField(6);
        toolbar.add(txtSearchId);

        JButton btnSearch = new JButton("Search");
        btnSearch.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnSearch.setBackground(CHARCOAL);
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setOpaque(true);
        btnSearch.setBorderPainted(false);
        btnSearch.setFocusPainted(false);
        btnSearch.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        btnSearch.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSearch.addActionListener(e -> {
            try {
                int id = Integer.parseInt(txtSearchId.getText().trim());
                Complaint c = manager.searchComplaintById(id);
                if (c != null && "ACTIVE".equalsIgnoreCase(c.getStatus())) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Found Active Complaint #" + c.getId()
                            + "\nArea: " + c.getArea()
                            + "\nCategory: " + c.getCategory()
                            + "\nPriority: " + c.getPriorityLevel() + " (Score " + c.getUrgencyScore() + "/10)"
                            + "\nAI Reasoning: " + c.getAiSummary(),
                        "BST Search Result",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                } else {
                    JOptionPane.showMessageDialog(this, "No active complaint found with ID #" + id, "Not Found", JOptionPane.WARNING_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid numeric complaint ID.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        toolbar.add(btnSearch);

        toolbar.add(Box.createHorizontalStrut(10));

        JButton btnUndo = new JButton("Undo Last Solve (Stack)");
        btnUndo.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnUndo.setBackground(CRIMSON);
        btnUndo.setForeground(Color.WHITE);
        btnUndo.setOpaque(true);
        btnUndo.setBorderPainted(false);
        btnUndo.setFocusPainted(false);
        btnUndo.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        btnUndo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnUndo.addActionListener(e -> {
            boolean success = manager.undoLastSolve();
            if (success) {
                JOptionPane.showMessageDialog(this, "Successfully reverted last solved complaint back to ACTIVE!", "Stack Undo", JOptionPane.INFORMATION_MESSAGE);
                reloadFeed();
                if (onRefreshCallback != null) onRefreshCallback.run();
            } else {
                JOptionPane.showMessageDialog(this, "Action history stack is empty. No recent solve to undo.", "Undo Empty", JOptionPane.WARNING_MESSAGE);
            }
        });
        toolbar.add(btnUndo);

        add(toolbar, BorderLayout.NORTH);

        // Feed Container (Scrollable)
        feedContainer = new JPanel();
        feedContainer.setLayout(new BoxLayout(feedContainer, BoxLayout.Y_AXIS));
        feedContainer.setBackground(SURFACE_GRAY);
        feedContainer.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JScrollPane scroll = new JScrollPane(feedContainer);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        reloadFeed();
    }

    private void styleFilterButton(JButton btn, boolean active) {
        if (active) {
            btn.setBackground(EMERALD);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(SURFACE_GRAY);
            btn.setForeground(CHARCOAL);
        }
    }

    public void reloadFeed() {
        feedContainer.removeAll();
        List<Complaint> activeList = manager.getActivePriorityQueue().stream()
                .filter(c -> selectedCategoryFilter.equals("All") || c.getCategory().equalsIgnoreCase(selectedCategoryFilter))
                .collect(Collectors.toList());

        if (activeList.isEmpty()) {
            JPanel empty = new JPanel();
            empty.setBackground(Color.WHITE);
            empty.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
            JLabel emptyLabel = new JLabel("No active complaints found matching filter.");
            emptyLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
            emptyLabel.setForeground(SLATE);
            empty.add(emptyLabel);
            feedContainer.add(empty);
        } else {
            for (Complaint c : activeList) {
                feedContainer.add(createComplaintCard(c));
                feedContainer.add(Box.createVerticalStrut(14));
            }
        }
        feedContainer.revalidate();
        feedContainer.repaint();
    }

    private JPanel createComplaintCard(Complaint c) {
        JPanel card = new JPanel(new BorderLayout(18, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));
        card.setMaximumSize(new Dimension(1320, 175));

        // Left: Before Image
        JLabel imgLabel = new JLabel(CivicGraphicsGenerator.loadAndScaleImage(c.getBeforeImagePath(), 155, 115));
        imgLabel.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
        card.add(imgLabel, BorderLayout.WEST);

        // Center: Details
        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setOpaque(false);

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel idLabel = new JLabel("ID #" + c.getId());
        idLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        idLabel.setForeground(SLATE);
        topRow.add(idLabel);

        String priority = c.getPriorityLevel() != null ? c.getPriorityLevel().toUpperCase() : "MEDIUM";
        JLabel prioBadge = new JLabel(" " + priority + "  |  SCORE " + c.getUrgencyScore() + "/10 ");
        prioBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
        prioBadge.setOpaque(true);
        prioBadge.setBackground(getPriorityColor(priority));
        prioBadge.setForeground(Color.WHITE);
        prioBadge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        topRow.add(prioBadge);

        JLabel areaCat = new JLabel(c.getArea() + "  •  " + c.getCategory());
        areaCat.setFont(new Font("SansSerif", Font.BOLD, 13));
        areaCat.setForeground(CHARCOAL);
        topRow.add(areaCat);

        details.add(topRow);
        details.add(Box.createVerticalStrut(7));

        JLabel descLabel = new JLabel("<html><b>Reported Issue:</b> " + c.getDescription() + "</html>");
        descLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        descLabel.setForeground(CHARCOAL);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        details.add(descLabel);

        details.add(Box.createVerticalStrut(6));

        JLabel aiLabel = new JLabel("<html><b>AI Hazard Reasoning:</b> " + (c.getAiSummary() != null ? c.getAiSummary() : "-") + "</html>");
        aiLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        aiLabel.setForeground(SLATE);
        aiLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        details.add(aiLabel);

        details.add(Box.createVerticalStrut(6));

        String responder = (c.getRecommendedResponder() != null && !c.getRecommendedResponder().trim().isEmpty())
            ? c.getRecommendedResponder() : "Local Welfare Volunteers";
        JLabel responderBadge = new JLabel(" Recommended Responder: " + responder + " ");
        responderBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
        responderBadge.setOpaque(true);
        responderBadge.setBackground(MINT_TINT);
        responderBadge.setForeground(DARK_GREEN);
        responderBadge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        responderBadge.setAlignmentX(Component.LEFT_ALIGNMENT);
        details.add(responderBadge);

        card.add(details, BorderLayout.CENTER);

        // Right: Mark as Solved Button
        JPanel rightBox = new JPanel(new GridBagLayout());
        rightBox.setOpaque(false);

        JButton btnSolve = new JButton("Mark as Solved");
        btnSolve.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnSolve.setBackground(EMERALD);
        btnSolve.setForeground(Color.WHITE);
        btnSolve.setOpaque(true);
        btnSolve.setBorderPainted(false);
        btnSolve.setFocusPainted(false);
        btnSolve.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        btnSolve.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSolve.addActionListener(e -> {
            SolveDialog dialog = new SolveDialog((JFrame) SwingUtilities.getWindowAncestor(this), c.getId(), manager, () -> {
                reloadFeed();
                if (onRefreshCallback != null) onRefreshCallback.run();
            });
            dialog.setVisible(true);
        });
        rightBox.add(btnSolve);

        card.add(rightBox, BorderLayout.EAST);

        return card;
    }

    private Color getPriorityColor(String priority) {
        if ("CRITICAL".equalsIgnoreCase(priority)) return CRIMSON;
        if ("HIGH".equalsIgnoreCase(priority)) return new Color(234, 88, 12);
        if ("MEDIUM".equalsIgnoreCase(priority)) return new Color(217, 119, 6);
        return EMERALD;
    }
}
