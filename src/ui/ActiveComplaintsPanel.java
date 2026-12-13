package ui;

import model.Complaint;
import service.ComplaintManager;
import util.CivicGraphicsGenerator;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ActiveComplaintsPanel extends JPanel {

    private ComplaintManager manager;
    private Runnable onRefreshCallback;

    private JPanel feedContainer;
    private JTextField txtSearchId;
    private JLabel lblResultCount;

    private String selectedCategoryFilter = "All";
    private final List<JButton> filterButtons = new ArrayList<>();

    private final Color BLUE = new Color(37, 99, 235);
    private final Color DARK_BLUE = new Color(29, 78, 216);
    private final Color LIGHT_BLUE = new Color(239, 246, 255);
    private final Color BG = new Color(247, 250, 255);
    private final Color TEXT = new Color(30, 41, 59);
    private final Color BORDER = new Color(219, 229, 242);

    private static class ScrollableFeedPanel extends JPanel implements Scrollable {

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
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

    public ActiveComplaintsPanel(ComplaintManager manager, Runnable onRefreshCallback) {

        this.manager = manager;
        this.onRefreshCallback = onRefreshCallback;

        setLayout(new BorderLayout());
        setBackground(BG);

        // ================= TOOLBAR =================

        JPanel toolbar = new JPanel();
        toolbar.setLayout(new BoxLayout(toolbar, BoxLayout.Y_AXIS));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));

        // Category Filter Row

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        filterRow.setBackground(Color.WHITE);
        filterRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel filterLabel = new JLabel("FILTER BY CATEGORY");
        filterLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        filterLabel.setForeground(new Color(71, 85, 105));
        filterRow.add(filterLabel);

        String[] cats = {
                "All",
                "Garbage & Dumping",
                "Open Manhole / Sewerage",
                "Broken Road / Pothole",
                "Streetlight / Electric Hazard",
                "Water Leakage"
        };

        for (String cat : cats) {

            JButton btn = new JButton(cat);

            btn.setFont(new Font("SansSerif", Font.BOLD, 11));
            btn.setFocusPainted(false);
            btn.setOpaque(true);
            btn.setContentAreaFilled(true);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            styleFilterButton(btn, cat.equals(selectedCategoryFilter));

            btn.addActionListener(e -> {

                selectedCategoryFilter = cat;

                for (JButton fb : filterButtons) {
                    styleFilterButton(
                            fb,
                            fb.getText().equals(selectedCategoryFilter)
                    );
                }

                reloadFeed();
            });

            filterButtons.add(btn);
            filterRow.add(btn);
        }

        // Search and Actions Row

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        actionRow.setBackground(Color.WHITE);
        actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel searchLabel = new JLabel("SEARCH COMPLAINT");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        searchLabel.setForeground(new Color(71, 85, 105));

        actionRow.add(searchLabel);

        txtSearchId = new JTextField(18);
        txtSearchId.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtSearchId.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        txtSearchId.setToolTipText(
                "Search by complaint ID, area, category or description"
        );

        actionRow.add(txtSearchId);

        JButton btnSearch = createButton("BST Search", BLUE);
        JButton btnClear = createButton("Clear", new Color(100, 116, 139));
        JButton btnUndo = createButton(
                "Undo Last Solve (Stack)",
                new Color(220, 38, 38)
        );

        actionRow.add(btnSearch);
        actionRow.add(btnClear);
        actionRow.add(Box.createHorizontalStrut(12));
        actionRow.add(btnUndo);

        // BST Search

        btnSearch.addActionListener(e -> {

            try {

                int id = Integer.parseInt(txtSearchId.getText().trim());

                Complaint c = manager.searchComplaintById(id);

                if (c != null &&
                        "ACTIVE".equalsIgnoreCase(c.getStatus())) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Complaint Found!\n\n" +
                                    "ID: #" + c.getId() +
                                    "\nArea: " + c.getArea() +
                                    "\nCategory: " + c.getCategory() +
                                    "\nPriority: " + c.getPriorityLevel(),
                            "BST Search Result",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    selectedCategoryFilter = "All";

                    for (JButton fb : filterButtons) {
                        styleFilterButton(fb, fb.getText().equals("All"));
                    }

                    reloadFeed();

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "No active complaint found with ID #" + id,
                            "Not Found",
                            JOptionPane.WARNING_MESSAGE
                    );
                }

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter a valid numeric Complaint ID.",
                        "Invalid ID",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        // Live Search

        txtSearchId.getDocument().addDocumentListener(new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                reloadFeed();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                reloadFeed();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                reloadFeed();
            }
        });

        // Clear Search

        btnClear.addActionListener(e -> {
            txtSearchId.setText("");
            selectedCategoryFilter = "All";

            for (JButton fb : filterButtons) {
                styleFilterButton(fb, fb.getText().equals("All"));
            }

            reloadFeed();
        });

        // Undo Stack

        btnUndo.addActionListener(e -> {

            boolean success = manager.undoLastSolve();

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Last solved complaint successfully reverted to ACTIVE!",
                        "Stack Undo",
                        JOptionPane.INFORMATION_MESSAGE
                );

                reloadFeed();

                if (onRefreshCallback != null) {
                    onRefreshCallback.run();
                }

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Action history stack is empty.",
                        "Undo Empty",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });

        toolbar.add(filterRow);
        toolbar.add(actionRow);

        add(toolbar, BorderLayout.NORTH);

        // ================= COMPLAINT FEED =================

        JPanel feedHeader = new JPanel(new BorderLayout());
        feedHeader.setBackground(BG);
        feedHeader.setBorder(BorderFactory.createEmptyBorder(18, 24, 8, 24));

        JLabel heading = new JLabel("Active Complaints");
        heading.setFont(new Font("SansSerif", Font.BOLD, 21));
        heading.setForeground(DARK_BLUE);

        lblResultCount = new JLabel("0 complaints");
        lblResultCount.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblResultCount.setForeground(BLUE);

        feedHeader.add(heading, BorderLayout.WEST);
        feedHeader.add(lblResultCount, BorderLayout.EAST);

        feedContainer = new ScrollableFeedPanel();
        feedContainer.setLayout(new BoxLayout(feedContainer, BoxLayout.Y_AXIS));
        feedContainer.setBackground(BG);
        feedContainer.setBorder(
                BorderFactory.createEmptyBorder(12, 24, 20, 24)
        );

        JScrollPane scroll = new JScrollPane(feedContainer);
        scroll.setBorder(null);
        scroll.setBackground(BG);
        scroll.getViewport().setBackground(BG);
        scroll.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.getVerticalScrollBar().setUnitIncrement(18);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(BG);
        centerPanel.add(feedHeader, BorderLayout.NORTH);
        centerPanel.add(scroll, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        reloadFeed();
    }

    // ================= BUTTON DESIGN =================

    private JButton createButton(String text, Color color) {

        JButton btn = new JButton(text);

        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.setBorder(BorderFactory.createEmptyBorder(9, 15, 9, 15));

        Color original = color;

        btn.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(original.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(original);
            }
        });

        return btn;
    }

    // ================= FILTER BUTTON DESIGN =================

    private void styleFilterButton(JButton btn, boolean active) {

        if (active) {

            btn.setBackground(BLUE);
            btn.setForeground(Color.WHITE);

            btn.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(BLUE, 1, true),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));

        } else {

            btn.setBackground(Color.WHITE);
            btn.setForeground(new Color(51, 65, 85));

            btn.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(BORDER, 1, true),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
        }
    }

    // ================= RELOAD FEED =================

    public void reloadFeed() {

        if (feedContainer == null) return;

        feedContainer.removeAll();

        String searchText = txtSearchId == null
                ? ""
                : txtSearchId.getText().trim().toLowerCase();

        List<Complaint> activeList = manager.getActivePriorityQueue()
                .stream()
                .filter(c ->
                        selectedCategoryFilter.equals("All") ||
                                c.getCategory().equalsIgnoreCase(
                                        selectedCategoryFilter
                                )
                )
                .filter(c ->
                        searchText.isEmpty() ||
                                String.valueOf(c.getId()).contains(searchText) ||
                                safe(c.getArea()).contains(searchText) ||
                                safe(c.getCategory()).contains(searchText) ||
                                safe(c.getDescription()).contains(searchText)
                )
                .collect(Collectors.toList());

        lblResultCount.setText(
                activeList.size() +
                        (activeList.size() == 1
                                ? " complaint found"
                                : " complaints found")
        );

        if (activeList.isEmpty()) {

            JPanel empty = new JPanel();
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.setBackground(Color.WHITE);
            empty.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(BORDER, 1, true),
                    BorderFactory.createEmptyBorder(30, 20, 30, 20)
            ));

            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

            JLabel icon = new JLabel("!");
            icon.setFont(new Font("SansSerif", Font.BOLD, 26));
            icon.setForeground(BLUE);
            icon.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel message = new JLabel(
                    "No Active Complaints Found"
            );
            message.setFont(new Font("SansSerif", Font.BOLD, 16));
            message.setForeground(TEXT);
            message.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel subMessage = new JLabel(
                    "Try changing your category filter or search keyword."
            );
            subMessage.setFont(new Font("SansSerif", Font.PLAIN, 12));
            subMessage.setForeground(new Color(100, 116, 139));
            subMessage.setAlignmentX(Component.CENTER_ALIGNMENT);

            empty.add(icon);
            empty.add(Box.createVerticalStrut(5));
            empty.add(message);
            empty.add(Box.createVerticalStrut(5));
            empty.add(subMessage);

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

    private String safe(String value) {
        return value == null ? "" : value.toLowerCase();
    }

    // ================= COMPLAINT CARD =================

    private JPanel createComplaintCard(Complaint c) {

        JPanel card = new JPanel(new BorderLayout(18, 0));

        card.setBackground(Color.WHITE);

        Border normalBorder = BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(15, 17, 16, 17)
        );

        Border hoverBorder = BorderFactory.createCompoundBorder(
                new LineBorder(BLUE, 2, true),
                BorderFactory.createEmptyBorder(14, 16, 15, 16)
        );

        card.setBorder(normalBorder);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Image

        JLabel imgLabel = new JLabel(
                CivicGraphicsGenerator.loadAndScaleImage(
                        c.getBeforeImagePath(), 125, 105
                )
        );

        imgLabel.setPreferredSize(new Dimension(125, 105));
        JPanel leftBox = new JPanel(new GridBagLayout());
        leftBox.setOpaque(false);
        leftBox.add(imgLabel);
        card.add(leftBox, BorderLayout.WEST);

        // Details

        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setOpaque(false);

        // Top Row

        JPanel topRow = new JPanel(new FlowLayout(
                FlowLayout.LEFT, 9, 0
        ));
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel idLabel = new JLabel("ID #" + c.getId());
        idLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        idLabel.setForeground(BLUE);

        topRow.add(idLabel);

        boolean critical = "CRITICAL".equalsIgnoreCase(
                c.getPriorityLevel()
        );

        JLabel priority = new JLabel(
                " " + c.getPriorityLevel() +
                        "  |  Score " + c.getUrgencyScore() + "/10 "
        );

        priority.setFont(new Font("SansSerif", Font.BOLD, 10));
        priority.setOpaque(true);

        priority.setBackground(
                critical
                        ? new Color(254, 226, 226)
                        : new Color(219, 234, 254)
        );

        priority.setForeground(
                critical
                        ? new Color(185, 28, 28)
                        : DARK_BLUE
        );

        priority.setBorder(
                BorderFactory.createEmptyBorder(4, 7, 4, 7)
        );

        topRow.add(priority);

        details.add(topRow);
        details.add(Box.createVerticalStrut(7));

        // Area and Category

        JLabel area = new JLabel(
                c.getArea() + "  |  " + c.getCategory()
        );

        area.setFont(new Font("SansSerif", Font.BOLD, 13));
        area.setForeground(TEXT);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);

        details.add(area);
        details.add(Box.createVerticalStrut(6));

        // Description

        JLabel description = new JLabel(
                "<html><div style='width:580px'><b>Description:</b> " +
                        safeHtml(c.getDescription()) +
                        "</div></html>"
        );

        description.setFont(new Font("SansSerif", Font.PLAIN, 12));
        description.setForeground(new Color(71, 85, 105));
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        details.add(description);
        details.add(Box.createVerticalStrut(5));

        // AI Summary

        JLabel ai = new JLabel(
                "<html><div style='width:580px'><b>AI Triage:</b> " +
                        safeHtml(c.getAiSummary()) +
                        "</div></html>"
        );

        ai.setFont(new Font("SansSerif", Font.ITALIC, 11));
        ai.setForeground(new Color(71, 85, 105));
        ai.setAlignmentX(Component.LEFT_ALIGNMENT);

        details.add(ai);
        details.add(Box.createVerticalStrut(5));

        // Recommended Responder

        String responder = c.getRecommendedResponder() != null
                ? c.getRecommendedResponder()
                : "Municipal Authority";

        JLabel recommended = new JLabel(
                "<html><div style='width:580px'>Recommended Responder: " +
                        safeHtml(responder) +
                        "</div></html>"
        );

        recommended.setFont(new Font("SansSerif", Font.BOLD, 11));
        recommended.setForeground(new Color(22, 101, 52));
        recommended.setAlignmentX(Component.LEFT_ALIGNMENT);

        details.add(recommended);

        card.add(details, BorderLayout.CENTER);

        // Right Action

        JPanel rightBox = new JPanel(new GridBagLayout());
        rightBox.setOpaque(false);

        JButton btnSolve = createButton(
                "Mark as Solved",
                new Color(37, 99, 235)
        );

        btnSolve.setFont(new Font("SansSerif", Font.BOLD, 12));

        btnSolve.addActionListener(e -> {

            SolveDialog dialog = new SolveDialog(
                    (JFrame) SwingUtilities.getWindowAncestor(this),
                    c.getId(),
                    manager,
                    () -> {

                        reloadFeed();

                        if (onRefreshCallback != null) {
                            onRefreshCallback.run();
                        }
                    }
            );

            dialog.setVisible(true);
        });

        rightBox.add(btnSolve);

        card.add(rightBox, BorderLayout.EAST);

        // Keep vertical height dynamic while filling horizontal width in BoxLayout
        Dimension pref = card.getPreferredSize();
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, pref.height + 8));

        // Interactive Card Hover Effect

        card.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(hoverBorder);
                card.setBackground(LIGHT_BLUE);
                card.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(normalBorder);
                card.setBackground(Color.WHITE);
                card.repaint();
            }
        });

        return card;
    }

    private String safeHtml(String value) {

        if (value == null) return "";

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}