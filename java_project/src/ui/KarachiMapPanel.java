package ui;

import ds.KarachiAreaGraph;
import model.Complaint;
import service.ComplaintManager;
import util.CivicGraphicsGenerator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class KarachiMapPanel extends JPanel {
    private static final Color EMERALD = new Color(22, 163, 74);
    private static final Color DARK_GREEN = new Color(21, 128, 61);
    private static final Color MINT_TINT = new Color(220, 252, 231);
    private static final Color CHARCOAL = new Color(17, 24, 39);
    private static final Color SLATE = new Color(75, 85, 99);
    private static final Color LAND_BG = new Color(248, 250, 252);
    private static final Color SEA_BG = new Color(186, 230, 253);
    private static final Color CRIMSON = new Color(220, 38, 38);

    // Normalized [x, y] coordinates (0.0 - 1.0) matching Karachi's real 18-town geography
    private static final Map<String, double[]> AREA_NORM_COORDS = new LinkedHashMap<>();
    static {
        AREA_NORM_COORDS.put("Orangi Town",               new double[]{0.14, 0.21});
        AREA_NORM_COORDS.put("SITE",                      new double[]{0.20, 0.39});
        AREA_NORM_COORDS.put("Kemari",                    new double[]{0.13, 0.71});
        AREA_NORM_COORDS.put("Lyari",                     new double[]{0.26, 0.56});
        AREA_NORM_COORDS.put("North Nazimabad",           new double[]{0.35, 0.18});
        AREA_NORM_COORDS.put("Nazimabad",                 new double[]{0.34, 0.36});
        AREA_NORM_COORDS.put("FB Area",                   new double[]{0.49, 0.22});
        AREA_NORM_COORDS.put("Saddar",                    new double[]{0.38, 0.60});
        AREA_NORM_COORDS.put("Clifton",                   new double[]{0.38, 0.79});
        AREA_NORM_COORDS.put("DHA",                       new double[]{0.53, 0.83});
        AREA_NORM_COORDS.put("PECHS",                     new double[]{0.49, 0.55});
        AREA_NORM_COORDS.put("Tariq Road",                new double[]{0.55, 0.45});
        AREA_NORM_COORDS.put("Bahadurabad",               new double[]{0.61, 0.35});
        AREA_NORM_COORDS.put("Gulshan-e-Iqbal",           new double[]{0.67, 0.24});
        AREA_NORM_COORDS.put("Gulzar-e-Hijri (Scheme 33)",new double[]{0.81, 0.14});
        AREA_NORM_COORDS.put("Korangi",                   new double[]{0.69, 0.68});
        AREA_NORM_COORDS.put("Landhi",                    new double[]{0.85, 0.72});
        AREA_NORM_COORDS.put("Malir",                     new double[]{0.84, 0.44});
    }

    private final ComplaintManager manager;
    private final Runnable onSolveCallback;

    private String selectedCategory = "All";
    private boolean showWelfareGraph = true;
    private String selectedArea = "Saddar";
    private Complaint selectedComplaint = null;

    private final JPanel centerCardPanel;
    private final CardLayout centerCardLayout;
    private final JPanel mapCanvas;
    private final JPanel gridContainer;
    private final JButton btnMapView, btnGridView;
    private final List<JButton> categoryButtons = new ArrayList<>();

    // Right Inspector components
    private final JPanel inspectorPanel;
    private final JLabel lblAreaTitle, lblAreaStatusBadge, lblDispatchRoute;
    private final JComboBox<String> cbAreaComplaints;
    private final JLabel lblInsPhoto, lblInsMeta, lblInsPriority, lblInsDesc, lblInsAi, lblInsResponder;
    private final JButton btnMarkSolved;
    private List<Complaint> currentAreaComplaints = new ArrayList<>();
    private boolean updatingCombo = false;

    public KarachiMapPanel(ComplaintManager manager, Runnable onSolveCallback) {
        this.manager = manager;
        this.onSolveCallback = onSolveCallback;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Top Control Bar (View toggle + Category Filters + Dispatch route toggle)
        JPanel topWrapper = new JPanel(new BorderLayout());
        topWrapper.setBackground(LAND_BG);
        topWrapper.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 231, 235)));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        filterBar.setOpaque(false);

        JLabel filterLabel = new JLabel("Category:");
        filterLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        filterLabel.setForeground(CHARCOAL);
        filterBar.add(filterLabel);

        String[] categories = {
            "All", "Garbage & Dumping", "Open Manhole / Sewerage",
            "Broken Road / Pothole", "Streetlight / Electric Hazard", "Water Leakage"
        };
        for (String cat : categories) {
            JButton btn = new JButton(cat);
            btn.setFont(new Font("SansSerif", Font.BOLD, 11));
            btn.setFocusPainted(false);
            btn.setOpaque(true);
            btn.setBorderPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(6, 11, 6, 11));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            styleCategoryButton(btn, cat.equals("All"));
            btn.addActionListener(e -> {
                selectedCategory = cat;
                for (JButton b : categoryButtons) {
                    styleCategoryButton(b, b.getText().equals(cat));
                }
                refreshMap();
            });
            categoryButtons.add(btn);
            filterBar.add(btn);
        }

        topWrapper.add(filterBar, BorderLayout.CENTER);

        // View Toggle & Dijkstra Route Checkbox on right of top bar
        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        rightControls.setOpaque(false);

        JCheckBox chkWelfare = new JCheckBox("Dispatch Route (Dijkstra)", true);
        chkWelfare.setFont(new Font("SansSerif", Font.BOLD, 12));
        chkWelfare.setForeground(CHARCOAL);
        chkWelfare.setOpaque(false);
        rightControls.add(chkWelfare);

        btnMapView = new JButton("Karachi Map View");
        btnGridView = new JButton("Area Status Grid View");
        styleViewToggle(btnMapView, true);
        styleViewToggle(btnGridView, false);

        rightControls.add(btnMapView);
        rightControls.add(btnGridView);
        topWrapper.add(rightControls, BorderLayout.EAST);

        add(topWrapper, BorderLayout.NORTH);

        // Center Area: CardLayout between Map Canvas and Area Status Grid
        centerCardLayout = new CardLayout();
        centerCardPanel = new JPanel(centerCardLayout);

        mapCanvas = createMapCanvas();
        chkWelfare.addActionListener(e -> {
            showWelfareGraph = chkWelfare.isSelected();
            mapCanvas.repaint();
        });
        centerCardPanel.add(mapCanvas, "MAP_VIEW");

        gridContainer = new JPanel(new GridLayout(0, 3, 14, 14));
        gridContainer.setBackground(LAND_BG);
        gridContainer.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JScrollPane gridScroll = new JScrollPane(gridContainer);
        gridScroll.setBorder(null);
        gridScroll.getVerticalScrollBar().setUnitIncrement(16);
        centerCardPanel.add(gridScroll, "GRID_VIEW");

        btnMapView.addActionListener(e -> {
            styleViewToggle(btnMapView, true);
            styleViewToggle(btnGridView, false);
            centerCardLayout.show(centerCardPanel, "MAP_VIEW");
            mapCanvas.repaint();
        });
        btnGridView.addActionListener(e -> {
            styleViewToggle(btnMapView, false);
            styleViewToggle(btnGridView, true);
            rebuildAreaGrid();
            centerCardLayout.show(centerCardPanel, "GRID_VIEW");
        });

        add(centerCardPanel, BorderLayout.CENTER);

        // Right-hand Live Area Inspector
        inspectorPanel = new JPanel();
        inspectorPanel.setLayout(new BoxLayout(inspectorPanel, BoxLayout.Y_AXIS));
        inspectorPanel.setPreferredSize(new Dimension(370, 700));
        inspectorPanel.setBackground(Color.WHITE);
        inspectorPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(229, 231, 235)),
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        JLabel insHeader = new JLabel("Live Area Inspector");
        insHeader.setFont(new Font("SansSerif", Font.BOLD, 18));
        insHeader.setForeground(CHARCOAL);
        insHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        inspectorPanel.add(insHeader);
        inspectorPanel.add(Box.createVerticalStrut(10));

        JPanel areaHeaderRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        areaHeaderRow.setOpaque(false);
        areaHeaderRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        areaHeaderRow.setMaximumSize(new Dimension(340, 32));

        lblAreaTitle = new JLabel("Saddar");
        lblAreaTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblAreaTitle.setForeground(CHARCOAL);
        areaHeaderRow.add(lblAreaTitle);

        lblAreaStatusBadge = new JLabel(" 0 Active ");
        lblAreaStatusBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblAreaStatusBadge.setOpaque(true);
        lblAreaStatusBadge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        areaHeaderRow.add(lblAreaStatusBadge);
        inspectorPanel.add(areaHeaderRow);

        inspectorPanel.add(Box.createVerticalStrut(8));

        lblDispatchRoute = new JLabel("<html><b>Dispatch Route:</b> -</html>");
        lblDispatchRoute.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblDispatchRoute.setForeground(DARK_GREEN);
        lblDispatchRoute.setAlignmentX(Component.LEFT_ALIGNMENT);
        inspectorPanel.add(lblDispatchRoute);

        inspectorPanel.add(Box.createVerticalStrut(12));

        JLabel lblSelectIssue = new JLabel("Active Issues in This Location:");
        lblSelectIssue.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblSelectIssue.setForeground(SLATE);
        lblSelectIssue.setAlignmentX(Component.LEFT_ALIGNMENT);
        inspectorPanel.add(lblSelectIssue);
        inspectorPanel.add(Box.createVerticalStrut(4));

        cbAreaComplaints = new JComboBox<>();
        cbAreaComplaints.setMaximumSize(new Dimension(334, 34));
        cbAreaComplaints.setAlignmentX(Component.LEFT_ALIGNMENT);
        cbAreaComplaints.addActionListener(e -> {
            if (updatingCombo) return;
            int idx = cbAreaComplaints.getSelectedIndex();
            if (idx >= 0 && idx < currentAreaComplaints.size()) {
                selectedComplaint = currentAreaComplaints.get(idx);
                renderSelectedComplaintDetails();
            }
        });
        inspectorPanel.add(cbAreaComplaints);

        inspectorPanel.add(Box.createVerticalStrut(12));

        lblInsPhoto = new JLabel();
        lblInsPhoto.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblInsPhoto.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
        inspectorPanel.add(lblInsPhoto);

        inspectorPanel.add(Box.createVerticalStrut(10));

        lblInsPriority = new JLabel(" PRIORITY ");
        lblInsPriority.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblInsPriority.setOpaque(true);
        lblInsPriority.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        lblInsPriority.setAlignmentX(Component.LEFT_ALIGNMENT);
        inspectorPanel.add(lblInsPriority);

        inspectorPanel.add(Box.createVerticalStrut(8));

        lblInsMeta = new JLabel("Category: -");
        lblInsMeta.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblInsMeta.setForeground(CHARCOAL);
        lblInsMeta.setAlignmentX(Component.LEFT_ALIGNMENT);
        inspectorPanel.add(lblInsMeta);

        inspectorPanel.add(Box.createVerticalStrut(6));

        lblInsDesc = new JLabel("<html>Description: -</html>");
        lblInsDesc.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblInsDesc.setForeground(SLATE);
        lblInsDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        inspectorPanel.add(lblInsDesc);

        inspectorPanel.add(Box.createVerticalStrut(8));

        lblInsAi = new JLabel("<html><b>AI Reasoning:</b> -</html>");
        lblInsAi.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblInsAi.setForeground(CHARCOAL);
        lblInsAi.setAlignmentX(Component.LEFT_ALIGNMENT);
        inspectorPanel.add(lblInsAi);

        inspectorPanel.add(Box.createVerticalStrut(6));

        lblInsResponder = new JLabel("<html><b>Responder:</b> -</html>");
        lblInsResponder.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblInsResponder.setForeground(DARK_GREEN);
        lblInsResponder.setAlignmentX(Component.LEFT_ALIGNMENT);
        inspectorPanel.add(lblInsResponder);

        inspectorPanel.add(Box.createVerticalGlue());
        inspectorPanel.add(Box.createVerticalStrut(12));

        btnMarkSolved = new JButton("Mark as Solved");
        btnMarkSolved.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnMarkSolved.setBackground(EMERALD);
        btnMarkSolved.setForeground(Color.WHITE);
        btnMarkSolved.setOpaque(true);
        btnMarkSolved.setBorderPainted(false);
        btnMarkSolved.setFocusPainted(false);
        btnMarkSolved.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnMarkSolved.setMaximumSize(new Dimension(334, 42));
        btnMarkSolved.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMarkSolved.addActionListener(e -> {
            if (selectedComplaint != null) {
                SolveDialog dialog = new SolveDialog(
                    (JFrame) SwingUtilities.getWindowAncestor(this),
                    selectedComplaint.getId(),
                    manager,
                    () -> {
                        refreshMap();
                        if (onSolveCallback != null) onSolveCallback.run();
                    }
                );
                dialog.setVisible(true);
            }
        });
        inspectorPanel.add(btnMarkSolved);

        add(inspectorPanel, BorderLayout.EAST);

        refreshMap();
    }

    private JPanel createMapCanvas() {
        JPanel canvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // 1. Land Background (#F8FAFC)
                g2.setColor(LAND_BG);
                g2.fillRect(0, 0, w, h);

                // Subtle grid lines for clean GIS aesthetic
                g2.setColor(new Color(226, 232, 240, 120));
                g2.setStroke(new BasicStroke(1f));
                for (int gx = 0; gx < w; gx += 60) g2.drawLine(gx, 0, gx, h);
                for (int gy = 0; gy < h; gy += 60) g2.drawLine(0, gy, w, gy);

                // 2. Arabian Sea & Harbour Coastline along West/South (#BAE6FD)
                Path2D seaPoly = new Path2D.Double();
                seaPoly.moveTo(0, h * 0.56);
                seaPoly.curveTo(w * 0.10, h * 0.62, w * 0.14, h * 0.78, w * 0.25, h * 0.80);
                seaPoly.curveTo(w * 0.35, h * 0.83, w * 0.45, h * 0.88, w * 0.62, h * 0.90);
                seaPoly.curveTo(w * 0.76, h * 0.91, w * 0.90, h * 0.88, w, h * 0.86);
                seaPoly.lineTo(w, h);
                seaPoly.lineTo(0, h);
                seaPoly.closePath();

                g2.setColor(SEA_BG);
                g2.fill(seaPoly);

                // Crisp coastline border
                g2.setColor(new Color(56, 189, 248));
                g2.setStroke(new BasicStroke(2.5f));
                g2.draw(seaPoly);

                g2.setColor(new Color(3, 105, 161));
                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                g2.drawString("ARABIAN SEA  &  KARACHI HARBOUR", (int) (w * 0.16), (int) (h * 0.94));

                // 3. Major Karachi Highways
                drawHighway(g2, w, h, "Mauripur Rd", "Kemari", "Lyari", "SITE");
                drawHighway(g2, w, h, "Shahrah-e-Faisal", "Saddar", "PECHS", "Malir");
                drawHighway(g2, w, h, "University Rd", "Tariq Road", "Bahadurabad", "Gulshan-e-Iqbal");
                drawHighway(g2, w, h, "Super Highway (M-9)", "Gulshan-e-Iqbal", "Gulzar-e-Hijri (Scheme 33)");
                drawHighway(g2, w, h, "Rashid Minhas Rd", "FB Area", "Gulshan-e-Iqbal", "Korangi");
                drawHighway(g2, w, h, "Korangi Rd", "DHA", "Korangi", "Landhi");

                // Secondary connectors
                drawRoadConnector(g2, w, h, "Orangi Town", "North Nazimabad");
                drawRoadConnector(g2, w, h, "Orangi Town", "SITE");
                drawRoadConnector(g2, w, h, "North Nazimabad", "Nazimabad");
                drawRoadConnector(g2, w, h, "North Nazimabad", "FB Area");
                drawRoadConnector(g2, w, h, "Nazimabad", "SITE");
                drawRoadConnector(g2, w, h, "Nazimabad", "Saddar");
                drawRoadConnector(g2, w, h, "Saddar", "Clifton");
                drawRoadConnector(g2, w, h, "Clifton", "DHA");
                drawRoadConnector(g2, w, h, "Landhi", "Malir");

                // 4. Dijkstra Shortest Welfare Dispatch Route
                if (showWelfareGraph && selectedArea != null) {
                    List<String> path = manager.getAreaGraph().findShortestPath("Saddar", selectedArea);
                    if (path.size() >= 2) {
                        g2.setColor(EMERALD);
                        g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{8f, 6f}, 0));
                        for (int i = 0; i < path.size() - 1; i++) {
                            Point p1 = getAreaPoint(path.get(i), w, h);
                            Point p2 = getAreaPoint(path.get(i + 1), w, h);
                            if (p1 != null && p2 != null) {
                                g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                            }
                        }
                    }
                }

                // Group active complaints by normalized area
                Map<String, List<Complaint>> byArea = getFilteredActiveByArea();

                // 5. Draw all 18 town nodes, labels, and Red Alert Markers
                for (String areaName : KarachiAreaGraph.KARACHI_AREAS) {
                    Point pt = getAreaPoint(areaName, w, h);
                    if (pt == null) continue;

                    List<Complaint> activeList = byArea.getOrDefault(areaName, Collections.emptyList());
                    int count = activeList.size();
                    boolean isSelected = areaName.equalsIgnoreCase(selectedArea);

                    if (count > 0) {
                        // Subtle outer crimson alert ring
                        g2.setColor(new Color(220, 38, 38, 52));
                        g2.fillOval(pt.x - 21, pt.y - 21, 42, 42);

                        // Selected highlight ring
                        if (isSelected) {
                            g2.setColor(CHARCOAL);
                            g2.setStroke(new BasicStroke(3f));
                            g2.drawOval(pt.x - 19, pt.y - 19, 38, 38);
                        }

                        // Prominent Red circular pin
                        g2.setColor(CRIMSON);
                        g2.fillOval(pt.x - 14, pt.y - 14, 28, 28);
                        g2.setColor(Color.WHITE);
                        g2.setStroke(new BasicStroke(2f));
                        g2.drawOval(pt.x - 14, pt.y - 14, 28, 28);

                        // Count badge inside pin
                        String cntStr = String.valueOf(count);
                        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                        FontMetrics fm = g2.getFontMetrics();
                        g2.drawString(cntStr, pt.x - fm.stringWidth(cntStr) / 2, pt.y + fm.getAscent() / 2 - 2);
                    } else {
                        if (isSelected) {
                            g2.setColor(CHARCOAL);
                            g2.setStroke(new BasicStroke(2.5f));
                            g2.drawOval(pt.x - 14, pt.y - 14, 28, 28);
                        }

                        // Subtle neutral/green dot for clear area
                        g2.setColor(MINT_TINT);
                        g2.fillOval(pt.x - 10, pt.y - 10, 20, 20);
                        g2.setColor(EMERALD);
                        g2.setStroke(new BasicStroke(2f));
                        g2.drawOval(pt.x - 10, pt.y - 10, 20, 20);
                        g2.fillOval(pt.x - 4, pt.y - 4, 8, 8);
                    }

                    // Crisp Area Label Pill below marker
                    String shortLabel = areaName.equals("Gulzar-e-Hijri (Scheme 33)") ? "Gulzar-e-Hijri (Sch 33)" : areaName;
                    g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                    FontMetrics fm = g2.getFontMetrics();
                    int pillW = fm.stringWidth(shortLabel) + 12;
                    int pillH = 18;
                    int pillX = Math.max(6, Math.min(w - pillW - 6, pt.x - pillW / 2));
                    int pillY = pt.y + (count > 0 ? 18 : 13);

                    g2.setColor(isSelected ? CHARCOAL : new Color(255, 255, 255, 235));
                    g2.fillRoundRect(pillX, pillY, pillW, pillH, 8, 8);
                    g2.setColor(isSelected ? CHARCOAL : (count > 0 ? new Color(252, 165, 165) : new Color(203, 213, 225)));
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawRoundRect(pillX, pillY, pillW, pillH, 8, 8);

                    g2.setColor(isSelected ? Color.WHITE : CHARCOAL);
                    g2.drawString(shortLabel, pillX + 6, pillY + 13);
                }

                // 6. Clean Legend Box (Top-Left)
                drawLegend(g2);

                g2.dispose();
            }
        };

        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int mx = e.getX();
                int my = e.getY();
                int w = canvas.getWidth();
                int h = canvas.getHeight();

                String closestArea = null;
                double closestDist = Double.MAX_VALUE;
                for (String areaName : KarachiAreaGraph.KARACHI_AREAS) {
                    Point pt = getAreaPoint(areaName, w, h);
                    if (pt == null) continue;
                    double d = Math.hypot(mx - pt.x, my - pt.y);
                    if (d <= 30 && d < closestDist) {
                        closestDist = d;
                        closestArea = areaName;
                    }
                }
                if (closestArea != null) {
                    selectArea(closestArea);
                }
            }
        });
        canvas.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return canvas;
    }

    private void drawHighway(Graphics2D g2, int w, int h, String label, String... nodes) {
        g2.setColor(new Color(203, 213, 225));
        g2.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < nodes.length - 1; i++) {
            Point p1 = getAreaPoint(nodes[i], w, h);
            Point p2 = getAreaPoint(nodes[i + 1], w, h);
            if (p1 != null && p2 != null) {
                g2.drawLine(p1.x, p1.y, p2.x, p2.y);
            }
        }
        // Highway subtle center line
        g2.setColor(new Color(241, 245, 249));
        g2.setStroke(new BasicStroke(1.2f));
        for (int i = 0; i < nodes.length - 1; i++) {
            Point p1 = getAreaPoint(nodes[i], w, h);
            Point p2 = getAreaPoint(nodes[i + 1], w, h);
            if (p1 != null && p2 != null) {
                g2.drawLine(p1.x, p1.y, p2.x, p2.y);
            }
        }
        if (nodes.length >= 2) {
            Point a = getAreaPoint(nodes[0], w, h);
            Point b = getAreaPoint(nodes[1], w, h);
            if (a != null && b != null) {
                g2.setColor(new Color(100, 116, 139));
                g2.setFont(new Font("SansSerif", Font.ITALIC, 10));
                g2.drawString(label, (a.x + b.x) / 2 - 28, (a.y + b.y) / 2 - 6);
            }
        }
    }

    private void drawRoadConnector(Graphics2D g2, int w, int h, String u, String v) {
        Point p1 = getAreaPoint(u, w, h);
        Point p2 = getAreaPoint(v, w, h);
        if (p1 != null && p2 != null) {
            g2.setColor(new Color(226, 232, 240));
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawLine(p1.x, p1.y, p2.x, p2.y);
        }
    }

    private void drawLegend(Graphics2D g2) {
        g2.setColor(new Color(255, 255, 255, 235));
        g2.fillRoundRect(14, 14, 225, 76, 10, 10);
        g2.setColor(new Color(203, 213, 225));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(14, 14, 225, 76, 10, 10);

        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.setColor(CRIMSON);
        g2.fillOval(24, 24, 12, 12);
        g2.setColor(CHARCOAL);
        g2.drawString("Active Civic Issues (Count)", 44, 34);

        g2.setColor(EMERALD);
        g2.fillOval(24, 44, 12, 12);
        g2.setColor(CHARCOAL);
        g2.drawString("Clear Town (0 Active)", 44, 54);

        g2.setColor(EMERALD);
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{4f, 4f}, 0));
        g2.drawLine(23, 70, 38, 70);
        g2.setColor(CHARCOAL);
        g2.drawString("Dijkstra Dispatch Route", 44, 74);
    }

    private Point getAreaPoint(String areaName, int w, int h) {
        String normalized = KarachiAreaGraph.normalizeAreaName(areaName);
        double[] norm = AREA_NORM_COORDS.get(normalized);
        if (norm == null) return null;
        int padX = 30;
        int padY = 24;
        int usableW = Math.max(200, w - padX * 2);
        int usableH = Math.max(200, h - padY * 2);
        return new Point((int) (padX + norm[0] * usableW), (int) (padY + norm[1] * usableH));
    }

    private Map<String, List<Complaint>> getFilteredActiveByArea() {
        List<Complaint> active = manager.getActivePriorityQueue().stream()
                .filter(c -> selectedCategory.equals("All") || c.getCategory().equalsIgnoreCase(selectedCategory))
                .collect(Collectors.toList());

        Map<String, List<Complaint>> grouped = new HashMap<>();
        for (Complaint c : active) {
            String key = KarachiAreaGraph.normalizeAreaName(c.getArea());
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(c);
        }
        return grouped;
    }

    private void rebuildAreaGrid() {
        gridContainer.removeAll();
        Map<String, List<Complaint>> byArea = getFilteredActiveByArea();

        for (String areaName : KarachiAreaGraph.KARACHI_AREAS) {
            List<Complaint> list = byArea.getOrDefault(areaName, Collections.emptyList());
            boolean hasIssues = !list.isEmpty();
            boolean isSelected = areaName.equalsIgnoreCase(selectedArea);

            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(Color.WHITE);
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(isSelected ? CHARCOAL : (hasIssues ? new Color(252, 165, 165) : new Color(187, 247, 208)), isSelected ? 2 : 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
            ));

            JLabel lblName = new JLabel(areaName);
            lblName.setFont(new Font("SansSerif", Font.BOLD, 14));
            lblName.setForeground(CHARCOAL);
            lblName.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(lblName);
            card.add(Box.createVerticalStrut(8));

            JLabel lblStatus = new JLabel(hasIssues ? (" " + list.size() + " Active Issue" + (list.size() > 1 ? "s" : "") + " ") : " Clear (0 Active) ");
            lblStatus.setFont(new Font("SansSerif", Font.BOLD, 11));
            lblStatus.setOpaque(true);
            lblStatus.setBackground(hasIssues ? CRIMSON : MINT_TINT);
            lblStatus.setForeground(hasIssues ? Color.WHITE : DARK_GREEN);
            lblStatus.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            lblStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(lblStatus);

            if (hasIssues) {
                card.add(Box.createVerticalStrut(8));
                Complaint top = list.get(0);
                JLabel lblTop = new JLabel("<html>Top: <b>" + top.getPriorityLevel() + "</b> (" + top.getUrgencyScore() + "/10) - " + top.getCategory() + "</html>");
                lblTop.setFont(new Font("SansSerif", Font.PLAIN, 11));
                lblTop.setForeground(SLATE);
                lblTop.setAlignmentX(Component.LEFT_ALIGNMENT);
                card.add(lblTop);
            }

            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    selectArea(areaName);
                    rebuildAreaGrid();
                }
            });

            gridContainer.add(card);
        }

        gridContainer.revalidate();
        gridContainer.repaint();
    }

    public void selectArea(String areaName) {
        this.selectedArea = KarachiAreaGraph.normalizeAreaName(areaName);
        updateInspector();
        mapCanvas.repaint();
    }

    public void refreshMap() {
        updateInspector();
        rebuildAreaGrid();
        mapCanvas.repaint();
    }

    private void updateInspector() {
        if (selectedArea == null) {
            selectedArea = "Saddar";
        }
        lblAreaTitle.setText(selectedArea);

        Map<String, List<Complaint>> byArea = getFilteredActiveByArea();
        currentAreaComplaints = byArea.getOrDefault(selectedArea, Collections.emptyList());

        int cnt = currentAreaComplaints.size();
        if (cnt > 0) {
            lblAreaStatusBadge.setText(" " + cnt + " Active Alert" + (cnt > 1 ? "s" : "") + " ");
            lblAreaStatusBadge.setBackground(CRIMSON);
            lblAreaStatusBadge.setForeground(Color.WHITE);
        } else {
            lblAreaStatusBadge.setText(" Clear (0 Active) ");
            lblAreaStatusBadge.setBackground(MINT_TINT);
            lblAreaStatusBadge.setForeground(DARK_GREEN);
        }

        // Dijkstra shortest dispatch route from Saddar Civic Hub
        List<String> path = manager.getAreaGraph().findShortestPath("Saddar", selectedArea);
        if (path.isEmpty()) {
            lblDispatchRoute.setText("<html><b>Dispatch Route:</b> Direct local dispatch</html>");
        } else if (path.size() == 1) {
            lblDispatchRoute.setText("<html><b>Dispatch Route:</b> Central Hub (" + selectedArea + ") - 0.0 km</html>");
        } else {
            double km = manager.getAreaGraph().getPathDistance(path);
            lblDispatchRoute.setText("<html><b>Welfare Route (Dijkstra):</b> " + String.join(" -> ", path) + String.format(" (%.1f km)", km) + "</html>");
        }

        updatingCombo = true;
        cbAreaComplaints.removeAllItems();
        if (currentAreaComplaints.isEmpty()) {
            cbAreaComplaints.addItem("No active issues in this area");
            cbAreaComplaints.setEnabled(false);
            selectedComplaint = null;
        } else {
            for (Complaint c : currentAreaComplaints) {
                cbAreaComplaints.addItem("#" + c.getId() + " [" + c.getPriorityLevel() + " " + c.getUrgencyScore() + "/10] " + c.getCategory());
            }
            cbAreaComplaints.setEnabled(true);
            cbAreaComplaints.setSelectedIndex(0);
            selectedComplaint = currentAreaComplaints.get(0);
        }
        updatingCombo = false;

        renderSelectedComplaintDetails();
    }

    private void renderSelectedComplaintDetails() {
        if (selectedComplaint != null) {
            lblInsPhoto.setIcon(CivicGraphicsGenerator.loadAndScaleImage(selectedComplaint.getBeforeImagePath(), 330, 140));
            lblInsPhoto.setVisible(true);

            String p = selectedComplaint.getPriorityLevel() != null ? selectedComplaint.getPriorityLevel().toUpperCase() : "MEDIUM";
            lblInsPriority.setText(" " + p + "  |  URGENCY " + selectedComplaint.getUrgencyScore() + "/10 ");
            lblInsPriority.setBackground(getPriorityColor(p));
            lblInsPriority.setForeground(Color.WHITE);
            lblInsPriority.setVisible(true);

            lblInsMeta.setText("ID #" + selectedComplaint.getId() + "  |  " + selectedComplaint.getCategory());
            lblInsDesc.setText("<html><b>Reported Issue:</b> " + selectedComplaint.getDescription() + "</html>");
            lblInsAi.setText("<html><b>AI Reasoning:</b> " + (selectedComplaint.getAiSummary() != null ? selectedComplaint.getAiSummary() : "-") + "</html>");
            String responder = selectedComplaint.getRecommendedResponder() != null && !selectedComplaint.getRecommendedResponder().isEmpty()
                ? selectedComplaint.getRecommendedResponder() : "Local Welfare Volunteers";
            lblInsResponder.setText("<html><b>Recommended Responder:</b> " + responder + "</html>");
            btnMarkSolved.setEnabled(true);
            btnMarkSolved.setBackground(EMERALD);
        } else {
            lblInsPhoto.setIcon(CivicGraphicsGenerator.loadAndScaleImage("BUILTIN:DEFAULT_AFTER", 330, 140));
            lblInsPriority.setText(" ALL CLEAR ");
            lblInsPriority.setBackground(MINT_TINT);
            lblInsPriority.setForeground(DARK_GREEN);
            lblInsMeta.setText("No active complaints in " + selectedArea);
            lblInsDesc.setText("<html>Click any <b>Red Alert Marker</b> on the Karachi map to inspect active civic issues, AI triage details, and dispatch routes.</html>");
            lblInsAi.setText("<html><b>AI Reasoning:</b> Area currently has zero pending hazards for this filter.</html>");
            lblInsResponder.setText("<html><b>Recommended Responder:</b> Standby</html>");
            btnMarkSolved.setEnabled(false);
            btnMarkSolved.setBackground(new Color(148, 163, 184));
        }

        inspectorPanel.revalidate();
        inspectorPanel.repaint();
    }

    private Color getPriorityColor(String priority) {
        if ("CRITICAL".equalsIgnoreCase(priority)) return CRIMSON;
        if ("HIGH".equalsIgnoreCase(priority)) return new Color(234, 88, 12);
        if ("MEDIUM".equalsIgnoreCase(priority)) return new Color(217, 119, 6);
        return EMERALD;
    }

    private void styleCategoryButton(JButton btn, boolean active) {
        if (active) {
            btn.setBackground(EMERALD);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(Color.WHITE);
            btn.setForeground(CHARCOAL);
        }
    }

    private void styleViewToggle(JButton btn, boolean active) {
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (active) {
            btn.setBackground(CHARCOAL);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(Color.WHITE);
            btn.setForeground(CHARCOAL);
        }
    }
}
