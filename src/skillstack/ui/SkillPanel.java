package skillstack.ui;

import skillstack.model.Skill;
import skillstack.model.Skill.ProficiencyLevel;
import skillstack.service.SkillService;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/** AWT panel for adding, viewing, and deleting skills using a HashSet internally. */
public class SkillPanel extends Panel {

    private final MainFrame frame;
    private final SkillService skillService = new SkillService();

    private TextField nameField;
    private TextField categoryField;
    private Choice levelChoice;
    private TextArea skillListArea;
    private Label statusLabel;

    private final List<Skill> displayedSkills = new ArrayList<>();

    public SkillPanel(MainFrame frame) {
        this.frame = frame;
        setBackground(new Color(240, 244, 248));
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout(8, 8));

        // ── TOP: title + back button ──────────────────────────────────────
        Panel topPanel = new Panel(new BorderLayout());
        topPanel.setBackground(new Color(37, 99, 235));

        Label title = new Label("  Manage Skills", Label.LEFT);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        topPanel.add(title, BorderLayout.CENTER);

        Button backBtn = new Button("← Dashboard");
        backBtn.setBackground(new Color(30, 64, 175));
        backBtn.setForeground(Color.WHITE);
        topPanel.add(backBtn, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // ── CENTER: form + list ───────────────────────────────────────────
        Panel centerPanel = new Panel(new GridBagLayout());
        centerPanel.setBackground(new Color(240, 244, 248));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Skill Name
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        centerPanel.add(new Label("Skill Name:"), gbc);
        nameField = new TextField(20);
        gbc.gridx = 1; gbc.weightx = 1;
        centerPanel.add(nameField, gbc);

        // Category
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        centerPanel.add(new Label("Category:"), gbc);
        categoryField = new TextField(20);
        gbc.gridx = 1; gbc.weightx = 1;
        centerPanel.add(categoryField, gbc);

        // Proficiency
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        centerPanel.add(new Label("Proficiency:"), gbc);
        levelChoice = new Choice();
        for (ProficiencyLevel lvl : ProficiencyLevel.values()) levelChoice.add(lvl.name());
        gbc.gridx = 1; gbc.weightx = 1;
        centerPanel.add(levelChoice, gbc);

        // Status label
        statusLabel = new Label("", Label.CENTER);
        statusLabel.setForeground(Color.RED);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        centerPanel.add(statusLabel, gbc);

        // Buttons
        Panel btnRow = new Panel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        btnRow.setBackground(new Color(240, 244, 248));
        Button addBtn = new Button("Add Skill");
        addBtn.setBackground(new Color(37, 99, 235));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        Button deleteBtn = new Button("Delete Selected (by line#)");
        deleteBtn.setBackground(new Color(220, 38, 38));
        deleteBtn.setForeground(Color.WHITE);
        btnRow.add(addBtn);
        btnRow.add(deleteBtn);
        gbc.gridy = 4;
        centerPanel.add(btnRow, gbc);

        // Skill list
        Label listLabel = new Label("Your Skills (HashSet — no duplicates by name):");
        listLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        gbc.gridy = 5;
        centerPanel.add(listLabel, gbc);

        skillListArea = new TextArea("", 10, 60, TextArea.SCROLLBARS_VERTICAL_ONLY);
        skillListArea.setEditable(false);
        skillListArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        gbc.gridy = 6; gbc.weighty = 1; gbc.fill = GridBagConstraints.BOTH;
        centerPanel.add(skillListArea, gbc);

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
                addSkill();
            }
        });

        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteSelected();
            }
        });
    }

    /** Refreshes the skill list from the database; called each time this panel is shown. */
    public void refresh() {
        if (frame.getCurrentUser() == null) return;
        HashSet<Skill> skills = skillService.getSkillsForUser(frame.getCurrentUser().getId());
        displayedSkills.clear();
        displayedSkills.addAll(skills);
        renderList();
        statusLabel.setText("");
    }

    private void renderList() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < displayedSkills.size(); i++) {
            Skill s = displayedSkills.get(i);
            sb.append(String.format("[%d] %-25s | %-20s | %s%n",
                i + 1, s.getName(), s.getCategory(), s.getProficiencyLevel().name()));
        }
        if (displayedSkills.isEmpty()) sb.append("No skills added yet.");
        skillListArea.setText(sb.toString());
    }

    private void addSkill() {
        String name     = nameField.getText().trim();
        String category = categoryField.getText().trim();
        ProficiencyLevel level = ProficiencyLevel.valueOf(levelChoice.getSelectedItem());

        if (name.isEmpty()) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Skill name is required.");
            return;
        }
        if (category.isEmpty()) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Category is required.");
            return;
        }

        int userId = frame.getCurrentUser().getId();
        Skill saved = skillService.addSkill(userId, name, category, level);
        if (saved == null) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Failed to save skill. Check logs.");
            return;
        }

        nameField.setText("");
        categoryField.setText("");
        statusLabel.setForeground(new Color(22, 163, 74));
        statusLabel.setText("Skill '" + saved.getName() + "' added successfully.");
        refresh();
    }

    private void deleteSelected() {
        String input = skillListArea.getSelectedText();
        if (input == null || input.trim().isEmpty()) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Select a line in the list then click delete, or enter line # below.");
            return;
        }
        // Try to parse first "[N]" from selection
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
            if (lineNum < 1 || lineNum > displayedSkills.size()) {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Invalid line number.");
                return;
            }
            Skill toDelete = displayedSkills.get(lineNum - 1);
            boolean ok = skillService.deleteSkill(toDelete.getId());
            if (ok) {
                statusLabel.setForeground(new Color(22, 163, 74));
                statusLabel.setText("Skill '" + toDelete.getName() + "' deleted.");
                refresh();
            } else {
                statusLabel.setForeground(Color.RED);
                statusLabel.setText("Failed to delete skill.");
            }
        } catch (NumberFormatException ex) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Please select the full line including [N] to delete.");
        }
    }
}
