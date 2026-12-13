package ui;

import service.ComplaintManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame implements ActionListener {
    private ComplaintManager manager;
    private JPanel cardPanel;
    private CardLayout cardLayout;
    private NavbarPanel navbarPanel;
    private HomeAboutPanel homePanel;
    private FundProblemPanel fundPanel;
    private ReportProblemPanel reportPanel;
    private ActiveComplaintsPanel activePanel;
    private SolvedGalleryPanel solvedPanel;

    public MainFrame() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        setTitle("FixKarachi - Civic Crowdfunding & Problem Resolution Platform");
        setSize(1350, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        manager = new ComplaintManager();

        setLayout(new BorderLayout());

        navbarPanel = new NavbarPanel(this);
        add(navbarPanel, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        homePanel = new HomeAboutPanel(manager, this);
        fundPanel = new FundProblemPanel(manager);
        reportPanel = new ReportProblemPanel(manager, () -> {
            refreshAllViews();
            cardLayout.show(cardPanel, "ACTIVE");
        });
        activePanel = new ActiveComplaintsPanel(manager, this::refreshAllViews);
        solvedPanel = new SolvedGalleryPanel(manager);

        cardPanel.add(homePanel, "HOME");
        cardPanel.add(fundPanel, "FUND");
        cardPanel.add(reportPanel, "REPORT");
        cardPanel.add(activePanel, "ACTIVE");
        cardPanel.add(solvedPanel, "SOLVED");

        add(cardPanel, BorderLayout.CENTER);

        cardLayout.show(cardPanel, "HOME");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();
        if (cmd.equals("HOME")) {
            homePanel.refreshStats();
            cardLayout.show(cardPanel, "HOME");
        } else if (cmd.equals("FUND")) {
            fundPanel.reloadPledges();
            cardLayout.show(cardPanel, "FUND");
        } else if (cmd.equals("ACTIVE")) {
            activePanel.reloadFeed();
            cardLayout.show(cardPanel, "ACTIVE");
        } else if (cmd.equals("SOLVED")) {
            solvedPanel.reloadGallery();
            cardLayout.show(cardPanel, "SOLVED");
        } else if (cmd.equals("REPORT")) {
            cardLayout.show(cardPanel, "REPORT");
        }
    }

    public void refreshAllViews() {
        homePanel.refreshStats();
        activePanel.reloadFeed();
        solvedPanel.reloadGallery();
        fundPanel.reloadPledges();
    }
}
