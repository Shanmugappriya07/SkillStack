package skillstack.ui;

import skillstack.model.Certification;
import skillstack.service.CertificationService;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/** AWT panel for adding, viewing, and deleting certifications stored in a HashSet. */
public class CertificationPanel extends Panel {

    private final MainFrame frame;
    private final CertificationService certService = new CertificationService();

    private TextField titleField;
    private TextField issuerField;
    private TextField issueDateField;
    private TextField expiryDateField;
    private TextField credentialIdField;
    private TextArea certListArea;
    private Label statusLabel;

    private final List<Certification> displayedCerts = new ArrayList<>();

    public CertificationPanel(MainFrame frame) {
        this.frame = frame;
        setBackground(new Color(240, 244, 248));
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout(8, 8));

        // ── TOP ───────────────────────────────────────────────────────────
        Panel topPanel = new Panel(new BorderLayout());
        topPanel.setBackground(new Color(22, 163, 74));

        Label title = new Label("  Manage Certifications", Label.LEFT);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        topPanel.add(title, BorderLayout.CENTER);

        Button backBtn = new Button("← Dashboard");
        backBtn.setBackground(new Color(15, 118, 56));
        backBtn.setForeground(Color.WHITE);
        topPanel.add(backBtn, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // ── CENTER: form + list ───────────────────────────────────────────
        Panel centerPanel = new Panel(new GridBagLayout());
        centerPanel.setBackground(new Color(240, 244, 248));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(centerPanel, gbc, "Cert Title:", titleField = new TextField(20), 0);
        addFormRow(centerPanel, gbc, "Issuer:", issuerField = new TextField(20), 1);
        addFormRow(centerPanel, gbc, "Issue Date (YYYY-MM-DD):", issueDateField = new TextField(15), 2);
        addFormRow(centerPanel, gbc, "Expiry Date (YYYY-MM-DD):", expiryDateField = new TextField(15), 3);
        addFormRow(centerPanel, gbc, "Credential ID:", credentialIdField = new TextField(20), 4);

        // Status
        statusLabel = new Label("", Label.CENTER);
        statusLabel.setForeground(Color.RED);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        centerPanel.add(statusLabel, gbc);

        // Buttons
        Panel btnRow = new Panel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        btnRow.setBackground(new Color(240, 244, 248));
        Button addBtn = new Button("Add Certification");
        addBtn.setBackground(new Color(22, 163, 74));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        Button deleteBtn = new Button("Delete Selected (by line#)");
        deleteBtn.setBackground(new Color(220, 38, 38));
        deleteBtn.setForeground(Color.WHITE);
        btnRow.add(addBtn);
        btnRow.add(deleteBtn);
        gbc.gridy = 6;
        centerPanel.add(btnRow, gbc);

        // List header
        Label listLabel = new Label("Your Certifications (HashSet — deduplicates by credential ID):");
        listLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        gbc.gridy = 7;
        centerPanel.add(listLabel, gbc);

        certListArea = new TextArea("", 8, 60, TextArea.SCROLLBARS_VERTICAL_ONLY);
        certListArea.setEditable(false);
        certListArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        gbc.gridy = 8; gbc.weighty = 1; gbc.fill = GridBagConstraints.BOTH;
        centerPanel.add(certListArea, gbc);

        add(centerPanel, BorderLayout.CENTER);

        // Listeners
        backBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.showCard(MainFrame.CARD_DASHBOARD);
            }
        });

        addBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addCertification();
            }
        });

        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteSelected();
            }
        });
    }

    private void addFormRow(Panel parent, GridBagConstraints gbc, String labelText, TextField field, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.gridwidth = 1;
        parent.add(new Label(labelText), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        parent.add(field, gbc);
    }

    /** Refreshes the certification list from the database each time this panel is shown. */
    public void refresh() {
        if (frame.getCurrentUser() == null) return;
        HashSet<Certification> certs = certService.getCertificationsForUser(frame.getCurrentUser().getId());
        displayedCerts.clear();
        displayedCerts.addAll(certs);
        renderList();
        statusLabel.setText("");
    }

    private void renderList() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < displayedCerts.size(); i++) {
            Certification c = displayedCerts.get(i);
            sb.append(String.format("[%d] %-30s | %-20s | %s%n",
                i + 1, c.getTitle(), c.getIssuer(), c.getIssueDate()));
            sb.append(String.format("     Expiry: %-15s | ID: %s%n",
                c.getExpiryDate().isEmpty() ? "None" : c.getExpiryDate(),
                c.getCredentialId()));
        }
        if (displayedCerts.isEmpty()) sb.append("No certifications added yet.");
        certListArea.setText(sb.toString());
    }

    private void addCertification() {
        String certTitle    = titleField.getText().trim();
        String issuer       = issuerField.getText().trim();
        String issueDate    = issueDateField.getText().trim();
        String expiryDate   = expiryDateField.getText().trim();
        String credentialId = credentialIdField.getText().trim();

        if (certTitle.isEmpty()) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Certification title is required."); return;
        }
        if (issuer.isEmpty()) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Issuer is required."); return;
        }

        int userId = frame.getCurrentUser().getId();
        Certification saved = certService.addCertification(userId, certTitle, issuer, issueDate, expiryDate, credentialId);
        if (saved == null) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Failed to save certification."); return;
        }

        titleField.setText(""); issuerField.setText("");
        issueDateField.setText(""); expiryDateField.setText(""); credentialIdField.setText("");
        statusLabel.setForeground(new Color(22, 163, 74));
        statusLabel.setText("Certification '" + saved.getTitle() + "' added.");
        refresh();
    }

    private void deleteSelected() {
        String input = certListArea.getSelectedText();
        if (input == null || input.trim().isEmpty()) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Select a line in the list then click delete.");
            return;
        }
        try {
            String trimmed = input.trim();
            int start = trimmed.indexOf('[');
            int end   = trimmed.indexOf(']');
            if (start < 0 || end < 0 || end <= start) {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Select the full line including [line#].");
                return;
            }
            int lineNum = Integer.parseInt(trimmed.substring(start + 1, end));
            if (lineNum < 1 || lineNum > displayedCerts.size()) {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Invalid line number.");
                return;
            }
            Certification toDelete = displayedCerts.get(lineNum - 1);
            boolean ok = certService.deleteCertification(toDelete.getId());
            if (ok) {
                statusLabel.setForeground(new Color(22, 163, 74));
                statusLabel.setText("Certification '" + toDelete.getTitle() + "' deleted.");
                refresh();
            } else {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Failed to delete certification.");
            }
        } catch (NumberFormatException ex) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Please select the full line including [N].");
        }
    }
}
