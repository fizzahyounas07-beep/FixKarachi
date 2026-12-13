package ui;

import model.Complaint;
import service.ComplaintManager;
import util.CivicGraphicsGenerator;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SolveDialog extends JDialog {
    private static final Color EMERALD = new Color(22, 163, 74);
    private static final Color DARK_GREEN = new Color(21, 128, 61);
    private static final Color MINT_TINT = new Color(220, 252, 231);
    private static final Color CHARCOAL = new Color(17, 24, 39);
    private static final Color SLATE = new Color(75, 85, 99);
    private static final Color SURFACE_GRAY = new Color(248, 250, 252);
    private static final Color CRIMSON = new Color(220, 38, 38);

    private final JTextField txtSolverName;
    private final JComboBox<String> cbSolverRole;
    private final JLabel lblPreview;
    private final JLabel lblPhotoStatus;
    private String solvedImagePath = null;
    private boolean photoUploaded = false;

    public SolveDialog(JFrame parent, int complaintId, ComplaintManager manager, Runnable onSuccess) {
        super(parent, "Verify & Mark Complaint #" + complaintId + " as Solved", true);
        setSize(540, 620);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        Complaint complaint = manager.searchComplaintById(complaintId);
        LocalDateTime now = LocalDateTime.now();
        String formattedTime = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a"));
        Timestamp solvedTimestamp = Timestamp.valueOf(now);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        form.setBackground(Color.WHITE);

        // 1. Complaint Summary Header
        JPanel headerCard = new JPanel();
        headerCard.setLayout(new BoxLayout(headerCard, BoxLayout.Y_AXIS));
        headerCard.setBackground(SURFACE_GRAY);
        headerCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        headerCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerCard.setMaximumSize(new Dimension(480, 95));

        JPanel headerTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        headerTop.setOpaque(false);
        headerTop.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblId = new JLabel("Complaint #" + complaintId);
        lblId.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblId.setForeground(CHARCOAL);
        headerTop.add(lblId);

        String priority = (complaint != null && complaint.getPriorityLevel() != null)
            ? complaint.getPriorityLevel().toUpperCase() : "MEDIUM";
        int score = complaint != null ? complaint.getUrgencyScore() : 5;
        JLabel prioBadge = new JLabel(" " + priority + " (" + score + "/10) ");
        prioBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
        prioBadge.setOpaque(true);
        prioBadge.setBackground(getPriorityColor(priority));
        prioBadge.setForeground(Color.WHITE);
        prioBadge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        headerTop.add(prioBadge);
        headerCard.add(headerTop);

        headerCard.add(Box.createVerticalStrut(6));
        String areaText = complaint != null ? complaint.getArea() : "Karachi";
        String catText = complaint != null ? complaint.getCategory() : "Civic Issue";
        JLabel lblMeta = new JLabel("Area: " + areaText + "   |   Category: " + catText);
        lblMeta.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblMeta.setForeground(SLATE);
        lblMeta.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerCard.add(lblMeta);

        form.add(headerCard);
        form.add(Box.createVerticalStrut(16));

        // 2. Solver Name (Required)
        form.add(createFieldLabel("Solver / Team Name (Required — e.g., Ali Raza, JDC / Edhi Welfare Team, KMC Ward 4):"));
        form.add(Box.createVerticalStrut(4));
        txtSolverName = new JTextField();
        txtSolverName.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtSolverName.setMaximumSize(new Dimension(480, 36));
        txtSolverName.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(txtSolverName);
        form.add(Box.createVerticalStrut(14));

        // 3. Solved By Role
        form.add(createFieldLabel("Solved By Role:"));
        form.add(Box.createVerticalStrut(4));
        String[] roles = {
            "Citizen Volunteer",
            "Welfare Organization / NGO",
            "Government / Civic Authority"
        };
        cbSolverRole = new JComboBox<>(roles);
        cbSolverRole.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cbSolverRole.setMaximumSize(new Dimension(480, 36));
        cbSolverRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(cbSolverRole);
        form.add(Box.createVerticalStrut(14));

        // 4. Resolution Date & Time (Auto-filled)
        form.add(createFieldLabel("Resolution Date & Time (Auto-Recorded):"));
        form.add(Box.createVerticalStrut(4));
        JTextField txtSolvedTime = new JTextField(formattedTime);
        txtSolvedTime.setEditable(false);
        txtSolvedTime.setFont(new Font("SansSerif", Font.BOLD, 13));
        txtSolvedTime.setBackground(MINT_TINT);
        txtSolvedTime.setForeground(DARK_GREEN);
        txtSolvedTime.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(187, 247, 208), 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        txtSolvedTime.setMaximumSize(new Dimension(480, 36));
        txtSolvedTime.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(txtSolvedTime);
        form.add(Box.createVerticalStrut(14));

        // 5. Upload After Proof Photo (Required)
        form.add(createFieldLabel("Upload After Proof Photo (PNG, JPG, JPEG — Required):"));
        form.add(Box.createVerticalStrut(6));

        JPanel photoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        photoRow.setOpaque(false);
        photoRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        photoRow.setMaximumSize(new Dimension(480, 118));

        JPanel btnCol = new JPanel();
        btnCol.setLayout(new BoxLayout(btnCol, BoxLayout.Y_AXIS));
        btnCol.setOpaque(false);

        lblPhotoStatus = new JLabel("No photo uploaded yet");
        lblPhotoStatus.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblPhotoStatus.setForeground(CRIMSON);

        lblPreview = new JLabel(CivicGraphicsGenerator.loadAndScaleImage("BUILTIN:DEFAULT_AFTER", 150, 100));
        lblPreview.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225), 1));

        JButton btnChoose = new JButton("Upload After Photo");
        btnChoose.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnChoose.setBackground(CHARCOAL);
        btnChoose.setForeground(Color.WHITE);
        btnChoose.setOpaque(true);
        btnChoose.setBorderPainted(false);
        btnChoose.setFocusPainted(false);
        btnChoose.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        btnChoose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnChoose.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Select After Resolution Proof Photo");
            chooser.setAcceptAllFileFilterUsed(false);
            chooser.addChoosableFileFilter(new FileNameExtensionFilter("Image Files (*.png, *.jpg, *.jpeg)", "png", "jpg", "jpeg"));
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                solvedImagePath = f.getAbsolutePath();
                photoUploaded = true;
                lblPreview.setIcon(CivicGraphicsGenerator.loadAndScaleImage(solvedImagePath, 150, 100));
                lblPhotoStatus.setText("Ready: " + f.getName());
                lblPhotoStatus.setForeground(DARK_GREEN);
            }
        });
        btnCol.add(btnChoose);
        btnCol.add(Box.createVerticalStrut(8));
        btnCol.add(lblPhotoStatus);

        photoRow.add(btnCol);
        photoRow.add(lblPreview);

        form.add(photoRow);
        form.add(Box.createVerticalStrut(20));

        // Confirm Button
        JButton btnSubmit = new JButton("Confirm & Mark as Solved");
        btnSubmit.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnSubmit.setBackground(EMERALD);
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setOpaque(true);
        btnSubmit.setBorderPainted(false);
        btnSubmit.setFocusPainted(false);
        btnSubmit.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSubmit.setMaximumSize(new Dimension(480, 44));
        btnSubmit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSubmit.addActionListener(e -> {
            String solver = txtSolverName.getText().trim();
            if (solver.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Please enter the Solver / Team Name (e.g., Ali Raza, JDC / Edhi Welfare Team, or KMC Ward 4).",
                    "Solver Name Required",
                    JOptionPane.WARNING_MESSAGE
                );
                txtSolverName.requestFocusInWindow();
                return;
            }
            if (!photoUploaded || solvedImagePath == null) {
                JOptionPane.showMessageDialog(
                    this,
                    "Please upload an After proof photo (.png, .jpg, or .jpeg) before confirming resolution.",
                    "After Proof Photo Required",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            String role = (String) cbSolverRole.getSelectedItem();
            manager.markAsSolved(complaintId, solver, role, solvedImagePath, solvedTimestamp);
            JOptionPane.showMessageDialog(
                this,
                "Complaint #" + complaintId + " verified as SOLVED by " + solver + " (" + role + ") at " + formattedTime + ".",
                "Resolution Recorded",
                JOptionPane.INFORMATION_MESSAGE
            );
            dispose();
            if (onSuccess != null) onSuccess.run();
        });
        form.add(btnSubmit);

        add(form, BorderLayout.CENTER);
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(CHARCOAL);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private Color getPriorityColor(String priority) {
        if ("CRITICAL".equalsIgnoreCase(priority)) return CRIMSON;
        if ("HIGH".equalsIgnoreCase(priority)) return new Color(234, 88, 12);
        if ("MEDIUM".equalsIgnoreCase(priority)) return new Color(217, 119, 6);
        return EMERALD;
    }
}
