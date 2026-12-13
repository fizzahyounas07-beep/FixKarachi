package ui;

import ai.GeminiTriageService;
import service.ComplaintManager;
import util.CivicGraphicsGenerator;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;

public class ReportProblemPanel extends JPanel {

    private ComplaintManager manager;
    private Runnable onSubmitSuccess;

    private JTextField txtCitizenName;
    private JComboBox<String> cbArea;
    private JComboBox<String> cbCategory;
    private JTextArea txtDescription;

    private JLabel lblImagePreview, lblAiPreviewResult;

    private String selectedImagePath = "BUILTIN:DEFAULT_BEFORE";

    // BLUE AND WHITE THEME

    private static final Color NAVY = new Color(23, 59, 103);
    private static final Color BLUE = new Color(45, 125, 210);
    private static final Color SKY = new Color(232, 243, 255);
    private static final Color BACKGROUND = new Color(240, 246, 253);
    private static final Color TEXT = new Color(35, 53, 75);
    private static final Color MUTED = new Color(112, 130, 151);
    private static final Color BORDER = new Color(221, 232, 244);

    private static final int MAX_CARD_WIDTH = 860;

    public ReportProblemPanel(
            ComplaintManager manager,
            Runnable onSubmitSuccess) {

        this.manager = manager;
        this.onSubmitSuccess = onSubmitSuccess;

        setLayout(new BorderLayout());
        setBackground(BACKGROUND);

        // MAIN CARD

        JPanel formCard = new JPanel(new BorderLayout(0, 14)) {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                d.width = Math.min(d.width, MAX_CARD_WIDTH);
                return d;
            }

            @Override
            public Dimension getMaximumSize() {
                Dimension d = super.getMaximumSize();
                d.width = MAX_CARD_WIDTH;
                return d;
            }
        };
        formCard.setBackground(Color.WHITE);

        formCard.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(20, 30, 20, 30)
        ));

        // HEADER

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Report a Karachi Civic Problem");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(NAVY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Help improve your city by reporting civic issues"
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);

        formCard.add(header, BorderLayout.NORTH);

        // FORM CONTENT

        JPanel fields = new JPanel() {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                Container parent = getParent();
                if (parent instanceof JViewport && parent.getWidth() > 0) {
                    d.width = parent.getWidth();
                }
                return d;
            }
        };
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setBackground(Color.WHITE);
        fields.setBorder(new EmptyBorder(4, 2, 10, 6));

        // NAME

        txtCitizenName = new JTextField("Anonymous Karachiite");
        styleInput(txtCitizenName);

        fields.add(createField(
                "Your Name (Optional):",
                txtCitizenName
        ));

        fields.add(Box.createVerticalStrut(11));

        // AREA

        String[] areas = {
                "Clifton", "DHA", "Saddar", "PECHS",
                "Bahadurabad", "Tariq Road",
                "Gulshan-e-Iqbal",
                "Gulzar-e-Hijri (Scheme 33)",
                "North Nazimabad", "Nazimabad",
                "FB Area", "Lyari", "Kemari",
                "SITE", "Orangi Town", "Korangi",
                "Landhi", "Malir"
        };

        cbArea = new JComboBox<>(areas);
        styleComboBox(cbArea);

        fields.add(createField(
                "Karachi Town / Landmark:",
                cbArea
        ));

        fields.add(Box.createVerticalStrut(11));

        // CATEGORY

        String[] categories = {
                "Garbage & Dumping",
                "Open Manhole / Sewerage",
                "Broken Road / Pothole",
                "Streetlight / Electric Hazard",
                "Water Leakage"
        };

        cbCategory = new JComboBox<>(categories);
        styleComboBox(cbCategory);

        fields.add(createField(
                "Problem Category:",
                cbCategory
        ));

        fields.add(Box.createVerticalStrut(11));

        // DESCRIPTION

        txtDescription = new JTextArea(4, 20);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );
        txtDescription.setForeground(TEXT);
        txtDescription.setBackground(Color.WHITE);
        txtDescription.setBorder(
                new EmptyBorder(8, 10, 8, 10)
        );

        JScrollPane scrollDesc = new JScrollPane(txtDescription);
        scrollDesc.setBorder(new LineBorder(BORDER, 1));
        scrollDesc.setPreferredSize(new Dimension(500, 96));
        scrollDesc.setMinimumSize(new Dimension(200, 96));
        scrollDesc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
        scrollDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        fields.add(createField(
                "Problem Description & Exact Landmark:",
                scrollDesc
        ));

        fields.add(Box.createVerticalStrut(14));

        // AI ASSESSMENT

        lblAiPreviewResult = new JLabel(
                "<html><b>AI Priority Preview</b><br>"
                + "Click Preview AI Priority to analyze your complaint."
                + "</html>"
        );

        lblAiPreviewResult.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );
        lblAiPreviewResult.setForeground(TEXT);
        lblAiPreviewResult.setBorder(
                new EmptyBorder(11, 14, 11, 14)
        );
        lblAiPreviewResult.setOpaque(true);
        lblAiPreviewResult.setBackground(SKY);

        JPanel aiPanel = new JPanel(new BorderLayout());
        aiPanel.setOpaque(false);
        aiPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        aiPanel.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(BORDER, 1, true),
                "AI Assessment",
                TitledBorder.LEADING,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13),
                NAVY
        ));

        aiPanel.add(lblAiPreviewResult, BorderLayout.CENTER);
        aiPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 112)
        );

        fields.add(aiPanel);

        fields.add(Box.createVerticalStrut(12));

        // PHOTO SECTION

        JPanel photoSection = new JPanel(new BorderLayout());
        photoSection.setOpaque(false);
        photoSection.setAlignmentX(Component.LEFT_ALIGNMENT);

        photoSection.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(BORDER, 1, true),
                "Problem Photo",
                TitledBorder.LEADING,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13),
                NAVY
        ));

        JPanel photoRow = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 14, 8)
        );
        photoRow.setOpaque(false);
        photoRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        // CHOOSE PHOTO

        JButton btnChoosePhoto = createButton(
                "Choose Photo", BLUE
        );

        btnChoosePhoto.addActionListener(e -> {

            JFileChooser chooser = new JFileChooser();

            if (chooser.showOpenDialog(this)
                    == JFileChooser.APPROVE_OPTION) {

                File file = chooser.getSelectedFile();

                selectedImagePath = file.getAbsolutePath();

                ImageIcon preview =
                        CivicGraphicsGenerator.loadAndScaleImage(
                                selectedImagePath, 150, 82
                        );

                lblImagePreview.setText("");
                lblImagePreview.setIcon(preview);
            }
        });

        photoRow.add(btnChoosePhoto);

        // IMAGE PREVIEW

        lblImagePreview = new JLabel(
                CivicGraphicsGenerator.loadAndScaleImage(
                        "BUILTIN:DEFAULT_BEFORE", 150, 82
                )
        );

        lblImagePreview.setPreferredSize(
                new Dimension(160, 90)
        );

        lblImagePreview.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        lblImagePreview.setBorder(
                new LineBorder(BORDER, 1)
        );

        photoRow.add(lblImagePreview);

        // AI PREVIEW BUTTON

        JButton btnPreviewAi = createButton(
                "Preview AI Priority", NAVY
        );

        btnPreviewAi.addActionListener(e -> {

            String cat = (String) cbCategory.getSelectedItem();
            String desc = txtDescription.getText().trim();

            GeminiTriageService.TriageResult tr =
                    GeminiTriageService.analyzeComplaint(
                            cat,
                            desc.isEmpty() ? cat : desc
                    );

            lblAiPreviewResult.setText(
                    "<html><b>AI Triage:</b> Score "
                    + tr.urgencyScore
                    + "/10 (" + tr.priorityLevel + ") - "
                    + tr.reason
                    + "<br><b>Responder:</b> "
                    + tr.recommendedResponder
                    + "</html>"
            );
        });

        photoRow.add(btnPreviewAi);

        photoSection.add(photoRow, BorderLayout.CENTER);
        photoSection.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 130)
        );

        fields.add(photoSection);

        // SCROLL PANE

        JScrollPane formScroll = new JScrollPane(fields);

        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        formScroll.setVerticalScrollBarPolicy(
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        formScroll.getViewport().setBackground(Color.WHITE);
        formScroll.getVerticalScrollBar().setUnitIncrement(16);

        formCard.add(formScroll, BorderLayout.CENTER);

        // SUBMIT BUTTON

        JButton btnSubmit = createButton(
                "Submit Complaint & Run AI Triage",
                NAVY
        );

        btnSubmit.setFont(
                new Font("SansSerif", Font.BOLD, 14)
        );

        btnSubmit.setPreferredSize(
                new Dimension(320, 44)
        );

        btnSubmit.addActionListener(e -> {

            String name = txtCitizenName.getText().trim();
            String area = (String) cbArea.getSelectedItem();
            String cat = (String) cbCategory.getSelectedItem();
            String desc = txtDescription.getText().trim();

            if (desc.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter a description of the civic problem.",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            manager.reportNewComplaint(
                    name, area, cat, desc, selectedImagePath
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Complaint successfully reported! "
                    + "Gemini AI has evaluated its urgency "
                    + "and placed it in the Priority Queue.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // RESET FORM

            txtDescription.setText("");
            txtCitizenName.setText("Anonymous Karachiite");

            lblImagePreview.setIcon(
                    CivicGraphicsGenerator.loadAndScaleImage(
                            "BUILTIN:DEFAULT_BEFORE", 150, 82
                    )
            );

            selectedImagePath = "BUILTIN:DEFAULT_BEFORE";

            lblAiPreviewResult.setText(
                    "<html><b>AI Priority Preview</b><br>"
                    + "Click Preview AI Priority to analyze your complaint."
                    + "</html>"
            );

            if (onSubmitSuccess != null) {
                onSubmitSuccess.run();
            }
        });

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(6, 0, 0, 0));
        footer.add(btnSubmit);

        formCard.add(footer, BorderLayout.SOUTH);

        // CENTER CARD WITH SIDE SPACERS

        JPanel cardWrapper = new JPanel(new GridBagLayout());
        cardWrapper.setBackground(BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();

        // Left spacer
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JPanel leftSpacer = new JPanel();
        leftSpacer.setOpaque(false);
        cardWrapper.add(leftSpacer, gbc);

        // Center card
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(14, 16, 14, 16);
        cardWrapper.add(formCard, gbc);

        // Right spacer
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JPanel rightSpacer = new JPanel();
        rightSpacer.setOpaque(false);
        cardWrapper.add(rightSpacer, gbc);

        add(cardWrapper, BorderLayout.CENTER);
    }

    // FIELD CREATION

    private JPanel createField(
            String labelText,
            JComponent input) {

        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );
        label.setForeground(NAVY);

        panel.add(label, BorderLayout.NORTH);
        panel.add(input, BorderLayout.CENTER);

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        int maxHeight = (input instanceof JScrollPane) ? 130 : 66;
        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, maxHeight)
        );

        return panel;
    }

    // TEXT INPUT STYLING

    private void styleInput(JComponent input) {

        input.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        input.setBackground(Color.WHITE);
        input.setForeground(TEXT);

        input.setPreferredSize(
                new Dimension(500, 38)
        );
        input.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );
        input.setAlignmentX(Component.LEFT_ALIGNMENT);

        input.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1),
                new EmptyBorder(5, 9, 5, 9)
        ));
    }

    // DROPDOWN STYLING (clean single box without inner double border)

    private void styleComboBox(JComboBox<String> combo) {

        combo.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT);

        combo.setPreferredSize(
                new Dimension(500, 38)
        );
        combo.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);

        combo.setBorder(new LineBorder(BORDER, 1));
    }

    // BUTTON STYLING

    private JButton createButton(
            String text, Color background) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        button.setBackground(background);
        button.setForeground(Color.WHITE);

        button.setOpaque(true);
        button.setContentAreaFilled(true);

        button.setBorder(new EmptyBorder(
                10, 18, 10, 18
        ));

        button.setFocusPainted(false);
        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }
}