package ui;

import service.ComplaintManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame implements ActionListener {
    private final ComplaintManager manager;
    private final JPanel cardPanel;
    private final CardLayout cardLayout;
    private final NavbarPanel navbarPanel;
    private final HomeAboutPanel homePanel;
    private final KarachiMapPanel mapPanel;
    private final ReportProblemPanel reportPanel;
    private final ActiveComplaintsPanel activePanel;
    private final SolvedGalleryPanel solvedPanel;

    public MainFrame() {
        setTitle("FixKarachi - Civic Issue Reporting & AI Triage Platform");
        setSize(1360, 860);
        setMinimumSize(new Dimension(1120, 720));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        manager = new ComplaintManager();

        setLayout(new BorderLayout());

        navbarPanel = new NavbarPanel(this);
        add(navbarPanel, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        homePanel = new HomeAboutPanel(manager, this);
        JScrollPane homeScroll = new JScrollPane(homePanel);
        homeScroll.setBorder(null);
        homeScroll.getVerticalScrollBar().setUnitIncrement(16);

        mapPanel = new KarachiMapPanel(manager, this::refreshAllViews);
        reportPanel = new ReportProblemPanel(manager, () -> {
            refreshAllViews();
            navbarPanel.setActiveTab("ACTIVE");
            cardLayout.show(cardPanel, "ACTIVE");
        });
        activePanel = new ActiveComplaintsPanel(manager, this::refreshAllViews);
        solvedPanel = new SolvedGalleryPanel(manager);

        cardPanel.add(homeScroll, "HOME");
        cardPanel.add(mapPanel, "MAP");
        cardPanel.add(reportPanel, "REPORT");
        cardPanel.add(activePanel, "ACTIVE");
        cardPanel.add(solvedPanel, "SOLVED");

        add(cardPanel, BorderLayout.CENTER);

        navbarPanel.setActiveTab("HOME");
        cardLayout.show(cardPanel, "HOME");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();
        navbarPanel.setActiveTab(cmd);
        if ("HOME".equals(cmd)) {
            homePanel.refreshStats();
            cardLayout.show(cardPanel, "HOME");
        } else if ("MAP".equals(cmd)) {
            mapPanel.refreshMap();
            cardLayout.show(cardPanel, "MAP");
        } else if ("ACTIVE".equals(cmd)) {
            activePanel.reloadFeed();
            cardLayout.show(cardPanel, "ACTIVE");
        } else if ("SOLVED".equals(cmd)) {
            solvedPanel.reloadGallery();
            cardLayout.show(cardPanel, "SOLVED");
        } else if ("REPORT".equals(cmd)) {
            cardLayout.show(cardPanel, "REPORT");
        }
    }

    public void refreshAllViews() {
        homePanel.refreshStats();
        mapPanel.refreshMap();
        activePanel.reloadFeed();
        solvedPanel.reloadGallery();
    }
}
