
package ui;

import model.Complaint;
import service.ComplaintManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class FundProblemPanel extends JPanel {

    private ComplaintManager manager;
    private JComboBox<String> cbActiveComplaints;
    private JTextField txtDonorName, txtPhoneEmail, txtAmount;
    private JTextArea txtMessage;
    private JPanel pledgesContainer;

    // BLUE AND WHITE THEME
    private static final Color BLUE = new Color(30, 100, 220);
    private static final Color DARK_BLUE = new Color(30, 100, 220);
    private static final Color NAVY = new Color(35, 48, 70);
    private static final Color BG = new Color(245, 248, 253);
    private static final Color LIGHT_BLUE = new Color(232, 241, 255);
    private static final Color BORDER = new Color(220, 230, 243);
    private static final Color MUTED = new Color(107, 122, 145);

    public static class Pledge {
        int complaintId;
        String complaintTitle;
        String donorName;
        String contact;
        double amount;
        String message;

        public Pledge(int complaintId, String complaintTitle,
                      String donorName, String contact,
                      double amount, String message) {

            this.complaintId = complaintId;
            this.complaintTitle = complaintTitle;
            this.donorName = donorName;
            this.contact = contact;
            this.amount = amount;
            this.message = message;
        }
    }

    private static List<Pledge> pledgesList = new ArrayList<>();

    static {
        pledgesList.add(new Pledge(
                1, "Saddar - Open Manhole",
                "Ahmed Khan", "0300-1234567",
                5000.0,
                "Please fix this urgently before someone gets hurt."
        ));

        pledgesList.add(new Pledge(
                2, "Gulshan-e-Iqbal - Garbage Dumping",
                "Fatima Ali", "fatima.donor@gmail.com",
                3000.0,
                "Willing to sponsor cleanup crew and garbage bags."
        ));
    }

    public FundProblemPanel(ComplaintManager manager) {

        this.manager = manager;

        setLayout(new BorderLayout());
        setBackground(BG);

        add(createHeader(), BorderLayout.NORTH);

        JPanel mainContent = new JPanel(new GridLayout(1, 2, 20, 0));
        mainContent.setBackground(BG);
        mainContent.setBorder(new EmptyBorder(22, 25, 22, 25));

        mainContent.add(createFormCard());
        mainContent.add(createPledgesCard());

        add(mainContent, BorderLayout.CENTER);

        reloadPledges();
    }

    // HEADER

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);

        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(18, 28, 18, 25)
        ));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Civic Crowdfunding");
        title.setFont(new Font("SansSerif", Font.BOLD, 23));
        title.setForeground(BLUE);

        JLabel subtitle = new JLabel(
                "Support unresolved civic problems through community funding."
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);

        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(subtitle);

        JLabel tag = new JLabel("COMMUNITY SUPPORT");
        tag.setFont(new Font("SansSerif", Font.BOLD, 10));
        tag.setForeground(BLUE);
        tag.setOpaque(true);
        tag.setBackground(LIGHT_BLUE);
        tag.setBorder(new EmptyBorder(8, 12, 8, 12));

        header.add(textPanel, BorderLayout.WEST);
        header.add(tag, BorderLayout.EAST);

        return header;
    }

    // FORM CARD

    private JPanel createFormCard() {

        JPanel card = createCard();

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(5, 5, 10, 5));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel heading = new JLabel("Fund an Unsolved Problem");
        heading.setFont(new Font("SansSerif", Font.BOLD, 17));
        heading.setForeground(BLUE);

        JLabel description = new JLabel(
                "Provide financial support to help resolve a civic issue."
        );
        description.setFont(new Font("SansSerif", Font.PLAIN, 11));
        description.setForeground(MUTED);

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 5, 0);
        content.add(heading, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        content.add(description, gbc);

        addFieldLabel(content, gbc, 2, "Select Active Problem");

        List<Complaint> actives = manager.getActivePriorityQueue();

        String[] options = actives.stream()
                .map(c -> "ID #" + c.getId() + " - "
                        + c.getArea() + " (" + c.getCategory() + ")")
                .toArray(String[]::new);

        if (options.length == 0) {
            options = new String[]{"No active problems available"};
        }

        cbActiveComplaints = new JComboBox<>(options);
        styleComboBox(cbActiveComplaints);
        addField(content, gbc, 3, cbActiveComplaints);

        addFieldLabel(content, gbc, 4, "Donor / Funder Name");

        txtDonorName = new JTextField("Anonymous Funder");
        styleTextField(txtDonorName);
        addField(content, gbc, 5, txtDonorName);

        addFieldLabel(content, gbc, 6, "Contact Information");

        txtPhoneEmail = new JTextField("0333-9876543 / donor@gmail.com");
        styleTextField(txtPhoneEmail);
        addField(content, gbc, 7, txtPhoneEmail);

        addFieldLabel(content, gbc, 8, "Pledge Amount (PKR)");

        txtAmount = new JTextField("5000");
        styleTextField(txtAmount);
        addField(content, gbc, 9, txtAmount);

        addFieldLabel(content, gbc, 10,
                "Message for Volunteer / Third Party Solver");

        txtMessage = new JTextArea(4, 20);
        txtMessage.setFont(new Font("SansSerif", Font.PLAIN, 12));
        txtMessage.setForeground(NAVY);
        txtMessage.setBackground(Color.WHITE);
        txtMessage.setLineWrap(true);
        txtMessage.setWrapStyleWord(true);
        txtMessage.setBorder(new EmptyBorder(9, 10, 9, 10));

        JScrollPane messageScroll = new JScrollPane(txtMessage);
        messageScroll.setBorder(new LineBorder(BORDER, 1, true));
        messageScroll.setPreferredSize(new Dimension(200, 85));

        addField(content, gbc, 11, messageScroll);

        JScrollPane formScroll = new JScrollPane(content);
        formScroll.setBorder(null);
        formScroll.setBackground(Color.WHITE);
        formScroll.getViewport().setBackground(Color.WHITE);

        formScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        formScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );
        formScroll.getVerticalScrollBar().setUnitIncrement(16);

        // SUBMIT BUTTON

        JButton submit = new JButton("Submit Funding Pledge");
        submit.setFont(new Font("SansSerif", Font.BOLD, 13));
        submit.setForeground(Color.WHITE);
        submit.setBackground(BLUE);
        submit.setFocusPainted(false);
        submit.setOpaque(true);
        submit.setBorderPainted(false);
        submit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submit.setPreferredSize(new Dimension(220, 43));

        submit.addActionListener(e -> submitPledge());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(submit);

        card.add(formScroll, BorderLayout.CENTER);
        card.add(buttonPanel, BorderLayout.SOUTH);

        return card;
    }

    // PLEDGES CARD

    private JPanel createPledgesCard() {

        JPanel card = createCard();

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);

        JLabel heading = new JLabel("Active Funding Pledges");
        heading.setFont(new Font("SansSerif", Font.BOLD, 17));
        heading.setForeground(BLUE);

        JLabel description = new JLabel(
                "Community members supporting unresolved problems."
        );
        description.setFont(new Font("SansSerif", Font.PLAIN, 11));
        description.setForeground(MUTED);

        top.add(heading);
        top.add(Box.createVerticalStrut(5));
        top.add(description);
        top.add(Box.createVerticalStrut(18));

        pledgesContainer = new JPanel();
        pledgesContainer.setLayout(new BoxLayout(
                pledgesContainer, BoxLayout.Y_AXIS
        ));
        pledgesContainer.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(pledgesContainer);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        card.add(top, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);

        return card;
    }

    // FIELD HELPERS

    private void addFieldLabel(JPanel panel, GridBagConstraints gbc,
                               int row, String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(BLUE);

        gbc.gridy = row;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 7, 0);

        panel.add(label, gbc);
    }

    private void addField(JPanel panel, GridBagConstraints gbc,
                          int row, JComponent field) {

        gbc.gridy = row;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 14, 0);

        panel.add(field, gbc);
    }

    private void styleTextField(JTextField field) {

        field.setFont(new Font("SansSerif", Font.PLAIN, 12));
        field.setForeground(NAVY);
        field.setBackground(Color.WHITE);

        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));

        field.setPreferredSize(new Dimension(200, 39));
    }

    private void styleComboBox(JComboBox<String> combo) {

        combo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        combo.setBackground(Color.WHITE);
        combo.setForeground(NAVY);
        combo.setPreferredSize(new Dimension(200, 39));
    }

    private JPanel createCard() {

        JPanel card = new JPanel(new BorderLayout(0, 15));
        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(22, 22, 22, 22)
        ));

        return card;
    }

    // SUBMIT PLEDGE

    private void submitPledge() {

        String selectedProb =
                (String) cbActiveComplaints.getSelectedItem();

        if (selectedProb == null ||
                selectedProb.contains("No active")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a valid active problem to fund.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        String donor = txtDonorName.getText().trim();
        String contact = txtPhoneEmail.getText().trim();
        String amtStr = txtAmount.getText().trim();
        String msg = txtMessage.getText().trim();

        if (donor.isEmpty() || contact.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill donor name and contact information.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {

            double amount = Double.parseDouble(amtStr);

            if (!Double.isFinite(amount) || amount <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Pledge amount must be greater than zero.",
                        "Invalid Amount",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            pledgesList.add(0, new Pledge(
                    1, selectedProb, donor, contact, amount, msg
            ));

            JOptionPane.showMessageDialog(
                    this,
                    "Funding pledge successfully posted!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            txtMessage.setText("");
            reloadPledges();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid numeric pledge amount.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // RELOAD PLEDGES

    public void reloadPledges() {

        if (cbActiveComplaints != null) {

            List<Complaint> actives =
                    manager.getActivePriorityQueue();

            DefaultComboBoxModel<String> model =
                    new DefaultComboBoxModel<>();

            if (actives.isEmpty()) {
                model.addElement("No active problems available");
            } else {
                for (Complaint c : actives) {
                    model.addElement(
                            "ID #" + c.getId() + " - "
                                    + c.getArea() + " ("
                                    + c.getCategory() + ")"
                    );
                }
            }

            cbActiveComplaints.setModel(model);
        }

        pledgesContainer.removeAll();

        if (pledgesList.isEmpty()) {

            JLabel empty = new JLabel("No funding pledges yet.");
            empty.setFont(new Font("SansSerif", Font.PLAIN, 13));
            empty.setForeground(MUTED);

            pledgesContainer.add(empty);

        } else {

            for (Pledge p : pledgesList) {

                JPanel pledgeCard = new JPanel();
                pledgeCard.setLayout(new BoxLayout(
                        pledgeCard, BoxLayout.Y_AXIS
                ));

                pledgeCard.setBackground(new Color(248, 251, 255));
                pledgeCard.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(15, 15, 15, 15)
                ));

                pledgeCard.setAlignmentX(Component.LEFT_ALIGNMENT);
                pledgeCard.setMaximumSize(
                        new Dimension(Integer.MAX_VALUE, 180)
                );

                JLabel problem = new JLabel(p.complaintTitle);
                problem.setFont(new Font("SansSerif", Font.BOLD, 14));
                problem.setForeground(BLUE);
                problem.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel donor = new JLabel(
                        "<html><b>Funder:</b> " + p.donorName
                                + " &nbsp;&nbsp; <b>Amount:</b> PKR "
                                + String.format("%.0f", p.amount)
                                + "</html>"
                );

                donor.setFont(new Font("SansSerif", Font.PLAIN, 12));
                donor.setForeground(NAVY);
                donor.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel contact = new JLabel(
                        "<html><b>Contact:</b> " + p.contact + "</html>"
                );

                contact.setFont(new Font("SansSerif", Font.PLAIN, 12));
                contact.setForeground(BLUE);
                contact.setAlignmentX(Component.LEFT_ALIGNMENT);

                pledgeCard.add(problem);
                pledgeCard.add(Box.createVerticalStrut(10));
                pledgeCard.add(donor);
                pledgeCard.add(Box.createVerticalStrut(8));
                pledgeCard.add(contact);

                if (p.message != null && !p.message.isEmpty()) {

                    JLabel message = new JLabel(
                            "<html><i>\"" + p.message + "\"</i></html>"
                    );

                    message.setFont(
                            new Font("SansSerif", Font.ITALIC, 11)
                    );
                    message.setForeground(MUTED);
                    message.setAlignmentX(Component.LEFT_ALIGNMENT);

                    pledgeCard.add(Box.createVerticalStrut(10));
                    pledgeCard.add(message);
                }

                pledgesContainer.add(pledgeCard);
                pledgesContainer.add(Box.createVerticalStrut(12));
            }
        }

        pledgesContainer.revalidate();
        pledgesContainer.repaint();
    }
}
