package ui;

import ai.GeminiTriageService;
import ds.KarachiAreaGraph;
import model.Complaint;
import service.ComplaintManager;
import util.CivicGraphicsGenerator;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

public class ReportProblemPanel extends JPanel {
    private static final Color EMERALD = new Color(22, 163, 74);
    private static final Color DARK_GREEN = new Color(21, 128, 61);
    private static final Color MINT_TINT = new Color(220, 252, 231);
    private static final Color CHARCOAL = new Color(17, 24, 39);
    private static final Color SLATE = new Color(75, 85, 99);
    private static final Color SURFACE_GRAY = new Color(248, 250, 252);
    private static final Color CRIMSON = new Color(220, 38, 38);

    private final ComplaintManager manager;
    private final Runnable onSubmitSuccess;

    private final JTextField txtCitizenName;
    private final JComboBox<String> cbArea;
    private final JComboBox<String> cbCategory;
    private final JTextArea txtDescription;
    private final JLabel lblImagePreview;
    private final JLabel lblPhotoFile;
    private final JLabel lblPreviewBadge;
    private final JLabel lblPreviewReason;
    private final JLabel lblPreviewResponder;
    private final JButton btnPreviewAi;
    private final JButton btnSubmit;
    private String selectedImagePath = "BUILTIN:DEFAULT_BEFORE";

    public ReportProblemPanel(ComplaintManager manager, Runnable onSubmitSuccess) {
        this.manager = manager;
        this.onSubmitSuccess = onSubmitSuccess;
        setLayout(new GridBagLayout());
        setBackground(SURFACE_GRAY);

        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(4, 1, 1, 1, EMERALD),
            BorderFactory.createEmptyBorder(26, 36, 26, 36)
        ));
        formCard.setPreferredSize(new Dimension(640, 720));

        JLabel title = new JLabel("Report a Karachi Civic Problem");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(CHARCOAL);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(title);

        JLabel subtitle = new JLabel("Submit photo evidence across any of Karachi's 18 towns for instant AI hazard prioritization.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(SLATE);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(subtitle);
        formCard.add(Box.createVerticalStrut(18));

        // Citizen Name
        formCard.add(createFieldLabel("Your Name (Optional):"));
        formCard.add(Box.createVerticalStrut(4));
        txtCitizenName = new JTextField("Anonymous Karachiite");
        txtCitizenName.setMaximumSize(new Dimension(568, 36));
        txtCitizenName.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(txtCitizenName);
        formCard.add(Box.createVerticalStrut(12));

        // Area & Category Row
        JPanel rowDropdowns = new JPanel(new GridLayout(1, 2, 16, 0));
        rowDropdowns.setOpaque(false);
        rowDropdowns.setMaximumSize(new Dimension(568, 64));
        rowDropdowns.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel areaBox = new JPanel();
        areaBox.setLayout(new BoxLayout(areaBox, BoxLayout.Y_AXIS));
        areaBox.setOpaque(false);
        areaBox.add(createFieldLabel("Karachi Town / Area (18 Towns):"));
        areaBox.add(Box.createVerticalStrut(4));
        cbArea = new JComboBox<>(KarachiAreaGraph.KARACHI_AREAS);
        cbArea.setMaximumSize(new Dimension(280, 36));
        cbArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        areaBox.add(cbArea);

        JPanel catBox = new JPanel();
        catBox.setLayout(new BoxLayout(catBox, BoxLayout.Y_AXIS));
        catBox.setOpaque(false);
        catBox.add(createFieldLabel("Problem Category:"));
        catBox.add(Box.createVerticalStrut(4));
        String[] categories = {
            "Garbage & Dumping", "Open Manhole / Sewerage",
            "Broken Road / Pothole", "Streetlight / Electric Hazard", "Water Leakage"
        };
        cbCategory = new JComboBox<>(categories);
        cbCategory.setMaximumSize(new Dimension(280, 36));
        cbCategory.setAlignmentX(Component.LEFT_ALIGNMENT);
        catBox.add(cbCategory);

        rowDropdowns.add(areaBox);
        rowDropdowns.add(catBox);
        formCard.add(rowDropdowns);
        formCard.add(Box.createVerticalStrut(12));

        // Description
        formCard.add(createFieldLabel("Problem Description & Exact Landmark:"));
        formCard.add(Box.createVerticalStrut(4));
        txtDescription = new JTextArea(4, 20);
        txtDescription.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        JScrollPane scrollDesc = new JScrollPane(txtDescription);
        scrollDesc.setMaximumSize(new Dimension(568, 86));
        scrollDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(scrollDesc);
        formCard.add(Box.createVerticalStrut(12));

        // Photo Upload & Preview
        JPanel photoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        photoRow.setOpaque(false);
        photoRow.setMaximumSize(new Dimension(568, 86));
        photoRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel photoBtnCol = new JPanel();
        photoBtnCol.setLayout(new BoxLayout(photoBtnCol, BoxLayout.Y_AXIS));
        photoBtnCol.setOpaque(false);

        lblPhotoFile = new JLabel("Default civic graphic selected");
        lblPhotoFile.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblPhotoFile.setForeground(SLATE);

        lblImagePreview = new JLabel(CivicGraphicsGenerator.loadAndScaleImage("BUILTIN:DEFAULT_BEFORE", 115, 76));
        lblImagePreview.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));

        JButton btnChoosePhoto = new JButton("Upload Evidence Photo");
        btnChoosePhoto.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnChoosePhoto.setBackground(CHARCOAL);
        btnChoosePhoto.setForeground(Color.WHITE);
        btnChoosePhoto.setOpaque(true);
        btnChoosePhoto.setBorderPainted(false);
        btnChoosePhoto.setFocusPainted(false);
        btnChoosePhoto.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        btnChoosePhoto.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnChoosePhoto.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Select Before Evidence Photo");
            chooser.setAcceptAllFileFilterUsed(false);
            chooser.addChoosableFileFilter(new FileNameExtensionFilter("Image Files (*.png, *.jpg, *.jpeg)", "png", "jpg", "jpeg"));
            int res = chooser.showOpenDialog(this);
            if (res == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                selectedImagePath = file.getAbsolutePath();
                ImageIcon icon = CivicGraphicsGenerator.loadAndScaleImage(selectedImagePath, 115, 76);
                lblImagePreview.setIcon(icon);
                lblPhotoFile.setText(file.getName());
            }
        });
        photoBtnCol.add(btnChoosePhoto);
        photoBtnCol.add(Box.createVerticalStrut(5));
        photoBtnCol.add(lblPhotoFile);
        photoRow.add(photoBtnCol);
        photoRow.add(lblImagePreview);

        formCard.add(photoRow);
        formCard.add(Box.createVerticalStrut(14));

        // AI Triage Preview Card
        JPanel aiPreviewCard = new JPanel();
        aiPreviewCard.setLayout(new BoxLayout(aiPreviewCard, BoxLayout.Y_AXIS));
        aiPreviewCard.setBackground(SURFACE_GRAY);
        aiPreviewCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        aiPreviewCard.setMaximumSize(new Dimension(568, 125));
        aiPreviewCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel aiHeaderRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aiHeaderRow.setOpaque(false);
        aiHeaderRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel aiTitle = new JLabel("Gemini AI Priority Preview:");
        aiTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        aiTitle.setForeground(CHARCOAL);
        aiHeaderRow.add(aiTitle);

        lblPreviewBadge = new JLabel(" NOT ANALYZED ");
        lblPreviewBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblPreviewBadge.setOpaque(true);
        lblPreviewBadge.setBackground(new Color(226, 232, 240));
        lblPreviewBadge.setForeground(CHARCOAL);
        lblPreviewBadge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        aiHeaderRow.add(lblPreviewBadge);
        aiPreviewCard.add(aiHeaderRow);

        aiPreviewCard.add(Box.createVerticalStrut(6));
        lblPreviewReason = new JLabel("<html>Click <b>Preview AI Priority</b> to inspect the urgency score, reasoning, and recommended responder before submitting.</html>");
        lblPreviewReason.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPreviewReason.setForeground(SLATE);
        lblPreviewReason.setAlignmentX(Component.LEFT_ALIGNMENT);
        aiPreviewCard.add(lblPreviewReason);

        aiPreviewCard.add(Box.createVerticalStrut(4));
        lblPreviewResponder = new JLabel("<html><b>Recommended Responder:</b> -</html>");
        lblPreviewResponder.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPreviewResponder.setForeground(DARK_GREEN);
        lblPreviewResponder.setAlignmentX(Component.LEFT_ALIGNMENT);
        aiPreviewCard.add(lblPreviewResponder);

        formCard.add(aiPreviewCard);
        formCard.add(Box.createVerticalStrut(16));

        // Action Buttons Row: Preview AI Priority + Submit Complaint
        JPanel actionsRow = new JPanel(new GridLayout(1, 2, 14, 0));
        actionsRow.setOpaque(false);
        actionsRow.setMaximumSize(new Dimension(568, 44));
        actionsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnPreviewAi = new JButton("Preview AI Priority");
        btnPreviewAi.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnPreviewAi.setBackground(MINT_TINT);
        btnPreviewAi.setForeground(DARK_GREEN);
        btnPreviewAi.setOpaque(true);
        btnPreviewAi.setBorderPainted(false);
        btnPreviewAi.setFocusPainted(false);
        btnPreviewAi.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPreviewAi.addActionListener(e -> runAiPreview());

        btnSubmit = new JButton("Submit Complaint");
        btnSubmit.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnSubmit.setBackground(EMERALD);
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setOpaque(true);
        btnSubmit.setBorderPainted(false);
        btnSubmit.setFocusPainted(false);
        btnSubmit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSubmit.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) { btnSubmit.setBackground(DARK_GREEN); }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) { btnSubmit.setBackground(EMERALD); }
        });
        btnSubmit.addActionListener(e -> submitComplaint());

        actionsRow.add(btnPreviewAi);
        actionsRow.add(btnSubmit);
        formCard.add(actionsRow);

        add(formCard, new GridBagConstraints());
    }

    private void runAiPreview() {
        String area = (String) cbArea.getSelectedItem();
        String cat = (String) cbCategory.getSelectedItem();
        String desc = txtDescription.getText().trim();
        if (desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a problem description first so AI can analyze the hazard.", "Description Needed", JOptionPane.WARNING_MESSAGE);
            txtDescription.requestFocusInWindow();
            return;
        }

        btnPreviewAi.setEnabled(false);
        btnPreviewAi.setText("Analyzing...");

        SwingWorker<GeminiTriageService.TriageResult, Void> worker = new SwingWorker<>() {
            @Override
            protected GeminiTriageService.TriageResult doInBackground() {
                return GeminiTriageService.analyzeComplaint(cat, area, desc);
            }

            @Override
            protected void done() {
                try {
                    GeminiTriageService.TriageResult res = get();
                    lblPreviewBadge.setText(" " + res.priorityLevel + "  |  SCORE " + res.urgencyScore + "/10 ");
                    lblPreviewBadge.setBackground(getPriorityColor(res.priorityLevel));
                    lblPreviewBadge.setForeground(Color.WHITE);
                    lblPreviewReason.setText("<html><b>AI Reasoning:</b> " + res.summary + "</html>");
                    lblPreviewResponder.setText("<html><b>Recommended Responder:</b> " + res.recommendedResponder + "</html>");
                } catch (Exception ex) {
                    lblPreviewReason.setText("Unable to preview AI triage: " + ex.getMessage());
                } finally {
                    btnPreviewAi.setEnabled(true);
                    btnPreviewAi.setText("Preview AI Priority");
                }
            }
        };
        worker.execute();
    }

    private void submitComplaint() {
        String name = txtCitizenName.getText().trim();
        String area = (String) cbArea.getSelectedItem();
        String cat = (String) cbCategory.getSelectedItem();
        String desc = txtDescription.getText().trim();

        if (desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a description of the civic problem.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            txtDescription.requestFocusInWindow();
            return;
        }

        btnSubmit.setEnabled(false);
        btnSubmit.setText("Running AI Triage...");

        SwingWorker<Complaint, Void> worker = new SwingWorker<>() {
            @Override
            protected Complaint doInBackground() {
                return manager.reportNewComplaintWithResult(name, area, cat, desc, selectedImagePath);
            }

            @Override
            protected void done() {
                btnSubmit.setEnabled(true);
                btnSubmit.setText("Submit Complaint");
                try {
                    Complaint saved = get();
                    JOptionPane.showMessageDialog(
                        ReportProblemPanel.this,
                        "Complaint #" + saved.getId() + " submitted and added to Priority Queue!"
                            + "\n\nPriority Tier: " + saved.getPriorityLevel() + " (Score " + saved.getUrgencyScore() + "/10)"
                            + "\nAI Reasoning: " + saved.getAiSummary()
                            + "\nRecommended Responder: " + saved.getRecommendedResponder(),
                        "AI Triage & Submission Complete",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    // Reset form
                    txtDescription.setText("");
                    txtCitizenName.setText("Anonymous Karachiite");
                    lblImagePreview.setIcon(CivicGraphicsGenerator.loadAndScaleImage("BUILTIN:DEFAULT_BEFORE", 115, 76));
                    lblPhotoFile.setText("Default civic graphic selected");
                    selectedImagePath = "BUILTIN:DEFAULT_BEFORE";
                    lblPreviewBadge.setText(" NOT ANALYZED ");
                    lblPreviewBadge.setBackground(new Color(226, 232, 240));
                    lblPreviewBadge.setForeground(CHARCOAL);
                    lblPreviewReason.setText("<html>Click <b>Preview AI Priority</b> to inspect the urgency score, reasoning, and recommended responder before submitting.</html>");
                    lblPreviewResponder.setText("<html><b>Recommended Responder:</b> -</html>");

                    if (onSubmitSuccess != null) {
                        onSubmitSuccess.run();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ReportProblemPanel.this, "Error submitting complaint: " + ex.getMessage(), "Submission Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private Color getPriorityColor(String priority) {
        if ("CRITICAL".equalsIgnoreCase(priority)) return CRIMSON;
        if ("HIGH".equalsIgnoreCase(priority)) return new Color(234, 88, 12);
        if ("MEDIUM".equalsIgnoreCase(priority)) return new Color(217, 119, 6);
        return EMERALD;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(CHARCOAL);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
}
