package ui;

import service.ComplaintManager;
import util.CivicGraphicsGenerator;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SolveDialog extends JDialog {

    private JTextField txtSolverName;
    private JComboBox<String> cbSolverRole;
    private JLabel lblPreview;

    private String solvedImagePath = "BUILTIN:DEFAULT_AFTER";

    // Sky Blue Theme
    private final Color NAVY = new Color(23, 59, 103);
    private final Color BLUE = new Color(45, 125, 210);
    private final Color SKY = new Color(235, 245, 255);
    private final Color BACKGROUND = new Color(244, 248, 253);
    private final Color MUTED = new Color(112, 130, 151);
    private final Color BORDER = new Color(215, 228, 243);
    private final Color GREEN = new Color(22, 163, 106);

    public SolveDialog(
            JFrame parent,
            int complaintId,
            ComplaintManager manager,
            Runnable onSuccess) {

        super(parent, "Verify Complaint Resolution", true);

        setSize(570, 650);
        setMinimumSize(new Dimension(530, 600));
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND);

        createHeader(complaintId);
        createForm(complaintId, manager, onSuccess);
    }

    // ================= HEADER =================

    private void createHeader(int complaintId) {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(20, 26, 20, 26));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(
                titles, BoxLayout.Y_AXIS
        ));

        JLabel title = new JLabel("Verify Resolution");
        title.setFont(new Font("SansSerif", Font.BOLD, 23));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Complaint #" + complaintId + "  |  Upload resolution details"
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(210, 226, 245));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        titles.add(title);
        titles.add(Box.createVerticalStrut(6));
        titles.add(subtitle);

        header.add(titles, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);
    }

    // ================= FORM =================

    private void createForm(
            int complaintId,
            ComplaintManager manager,
            Runnable onSuccess) {

        JPanel form = new JPanel() {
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
        form.setLayout(new BoxLayout(
                form, BoxLayout.Y_AXIS
        ));

        form.setBackground(BACKGROUND);
        form.setBorder(new EmptyBorder(20, 26, 20, 26));

        // Section heading
        JLabel sectionTitle = new JLabel("Resolution Information");
        sectionTitle.setFont(
                new Font("SansSerif", Font.BOLD, 16)
        );
        sectionTitle.setForeground(NAVY);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(sectionTitle);
        form.add(Box.createVerticalStrut(15));

        // Solver name
        addFieldLabel(form, "Solver / Organization Name");

        txtSolverName = new JTextField(
                "Ali Raza / JDC Welfare Team"
        );

        styleTextField(txtSolverName);
        form.add(txtSolverName);
        form.add(Box.createVerticalStrut(14));

        // Solver role
        addFieldLabel(form, "Solver Role");

        String[] roles = {
                "Citizen Volunteer",
                "Welfare Organization / NGO",
                "Government / Civic Authority"
        };

        cbSolverRole = new JComboBox<>(roles);
        styleComboBox(cbSolverRole);

        form.add(cbSolverRole);
        form.add(Box.createVerticalStrut(14));

        // Timestamp card
        JPanel timeCard = new JPanel(new BorderLayout(12, 0));
        timeCard.setBackground(Color.WHITE);
        timeCard.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(11, 14, 11, 14)
        ));

        JLabel clock = new JLabel("◷");
        clock.setFont(new Font("SansSerif", Font.BOLD, 22));
        clock.setForeground(BLUE);
        clock.setVerticalAlignment(SwingConstants.CENTER);

        String currentTimestamp = new SimpleDateFormat(
                "dd MMM yyyy, hh:mm a"
        ).format(new Date());

        JLabel timestamp = new JLabel(
                "<html><b>Resolution Timestamp</b><br>" +
                currentTimestamp + "</html>"
        );

        timestamp.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );
        timestamp.setForeground(MUTED);

        timeCard.add(clock, BorderLayout.WEST);
        timeCard.add(timestamp, BorderLayout.CENTER);
        timeCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        timeCard.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 68)
        );

        form.add(timeCard);
        form.add(Box.createVerticalStrut(16));

        // Photo section
        JLabel photoTitle = new JLabel("Resolution Proof Photo");
        photoTitle.setFont(
                new Font("SansSerif", Font.BOLD, 14)
        );
        photoTitle.setForeground(NAVY);
        photoTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(photoTitle);
        form.add(Box.createVerticalStrut(8));

        JPanel photoCard = new JPanel(new BorderLayout(15, 0));
        photoCard.setBackground(Color.WHITE);

        photoCard.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(12, 14, 12, 14)
        ));

        // Photo preview
        lblPreview = new JLabel();
        lblPreview.setPreferredSize(new Dimension(135, 105));
        lblPreview.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        lblPreview.setBorder(new LineBorder(BORDER, 1, true));
        lblPreview.setBackground(SKY);
        lblPreview.setOpaque(true);

        updatePreview();

        // Upload information
        JPanel uploadInfo = new JPanel();
        uploadInfo.setOpaque(false);
        uploadInfo.setLayout(new BoxLayout(
                uploadInfo, BoxLayout.Y_AXIS
        ));

        JLabel uploadHeading = new JLabel("After Resolution Image");
        uploadHeading.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );
        uploadHeading.setForeground(NAVY);
        uploadHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel uploadText = new JLabel(
                "<html><body style='width:220px'>" +
                "Select a photo showing the completed " +
                "civic repair or resolution." +
                "</body></html>"
        );

        uploadText.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );
        uploadText.setForeground(MUTED);
        uploadText.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnChoose = createButton(
                "Choose Photo", BLUE
        );
        btnChoose.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnChoose.addActionListener(e -> choosePhoto());

        uploadInfo.add(uploadHeading);
        uploadInfo.add(Box.createVerticalStrut(5));
        uploadInfo.add(uploadText);
        uploadInfo.add(Box.createVerticalStrut(10));
        uploadInfo.add(btnChoose);

        photoCard.add(lblPreview, BorderLayout.WEST);
        photoCard.add(uploadInfo, BorderLayout.CENTER);

        photoCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        photoCard.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 145)
        );

        form.add(photoCard);
        form.add(Box.createVerticalStrut(18));

        // Submit button
        JButton btnSubmit = createButton(
                "✓   Confirm Resolution", NAVY
        );

        btnSubmit.setFont(
                new Font("SansSerif", Font.BOLD, 14)
        );

        btnSubmit.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSubmit.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 46)
        );
        btnSubmit.setPreferredSize(new Dimension(450, 46));

        btnSubmit.addActionListener(e -> {

            String solver = txtSolverName.getText().trim();
            String role = (String) cbSolverRole.getSelectedItem();

            if (solver.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter solver or organization name.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE
                );
                txtSolverName.requestFocus();
                return;
            }

            manager.markAsSolved(
                    complaintId,
                    solver,
                    role,
                    solvedImagePath
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Complaint #" + complaintId +
                    " marked as SOLVED and saved to MySQL!",
                    "Resolution Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            dispose();

            if (onSuccess != null) {
                onSuccess.run();
            }
        });

        form.add(btnSubmit);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        scroll.setBackground(BACKGROUND);
        scroll.getViewport().setBackground(BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(15);

        add(scroll, BorderLayout.CENTER);

        getRootPane().setDefaultButton(btnSubmit);
    }

    // ================= FIELD LABEL =================

    private void addFieldLabel(JPanel form, String text) {

        JLabel label = new JLabel(text);

        label.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        label.setForeground(NAVY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(label);
        form.add(Box.createVerticalStrut(6));
    }

    // ================= TEXT FIELD =================

    private void styleTextField(JTextField field) {

        field.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        field.setForeground(new Color(45, 60, 80));
        field.setBackground(Color.WHITE);

        field.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(9, 12, 9, 12)
        ));

        field.setPreferredSize(new Dimension(450, 42));
        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 42)
        );

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    // ================= COMBO BOX =================

    private void styleComboBox(JComboBox<String> combo) {

        combo.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        combo.setBackground(Color.WHITE);
        combo.setForeground(NAVY);

        combo.setBorder(new LineBorder(BORDER, 1, true));

        combo.setPreferredSize(new Dimension(450, 42));
        combo.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 42)
        );

        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    // ================= BUTTON =================

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setOpaque(true);
        button.setContentAreaFilled(true);

        button.setFocusPainted(false);
        button.setBorder(
                new EmptyBorder(10, 16, 10, 16)
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        Color hover = color.equals(NAVY)
                ? new Color(35, 83, 137)
                : new Color(30, 103, 180);

        button.addMouseListener(new java.awt.event.MouseAdapter() {

            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(hover);
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(color);
            }
        });

        return button;
    }

    // ================= PHOTO UPLOAD =================

    private void choosePhoto() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Select Resolution Proof Photo");

        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            File file = chooser.getSelectedFile();

            solvedImagePath = file.getAbsolutePath();

            updatePreview();
        }
    }

    private void updatePreview() {

        ImageIcon icon =
                CivicGraphicsGenerator.loadAndScaleImage(
                        solvedImagePath, 135, 105
                );

        if (icon != null && icon.getIconWidth() > 0) {

            lblPreview.setIcon(icon);
            lblPreview.setText("");

        } else {

            lblPreview.setIcon(null);
            lblPreview.setText("Preview unavailable");
        }
    }
}