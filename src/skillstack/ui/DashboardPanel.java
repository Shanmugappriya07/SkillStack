package skillstack.ui;

import skillstack.model.Certification;
import skillstack.model.Skill;
import skillstack.model.User;
import skillstack.service.CertificationService;
import skillstack.service.ResumeService;
import skillstack.service.SerializationService;
import skillstack.service.SkillService;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.HashSet;

/** AWT dashboard panel showing skill/cert counts and export buttons; calls refresh() on each visit. */
public class DashboardPanel extends Panel {

    private final MainFrame frame;
    private final SkillService skillService           = new SkillService();
    private final CertificationService certService    = new CertificationService();
    private final ResumeService resumeService         = new ResumeService();
    private final SerializationService serializeService = new SerializationService();

    private Label welcomeLabel;
    private Label careerLabel;
    private Label skillCountLabel;
    private Label certCountLabel;
    private Label statusLabel;

    public DashboardPanel(MainFrame frame) {
        this.frame = frame;
        setBackground(new Color(240, 244, 248));
        buildUI();
    }

    private void buildUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 16, 10, 16);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        // App title
        Label appTitle = new Label("SkillStack Dashboard", Label.CENTER);
        appTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        appTitle.setForeground(new Color(37, 99, 235));
        gbc.gridy = 0; gbc.gridwidth = 3;
        add(appTitle, gbc);

        // Welcome
        welcomeLabel = new Label("Welcome!", Label.CENTER);
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        welcomeLabel.setForeground(new Color(30, 41, 59));
        gbc.gridy = 1;
        add(welcomeLabel, gbc);

        // Career goal
        careerLabel = new Label("", Label.CENTER);
        careerLabel.setFont(new Font("SansSerif", Font.ITALIC, 13));
        careerLabel.setForeground(new Color(100, 116, 139));
        gbc.gridy = 2;
        add(careerLabel, gbc);

        // Separator
        gbc.gridy = 3;
        add(new Label("─────────────────────────────────────────────", Label.CENTER), gbc);

        // Stats row
        gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;

        skillCountLabel = new Label("Skills: 0", Label.CENTER);
        skillCountLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        skillCountLabel.setForeground(new Color(37, 99, 235));
        gbc.gridy = 4; gbc.gridx = 0;
        add(skillCountLabel, gbc);

        certCountLabel = new Label("Certifications: 0", Label.CENTER);
        certCountLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        certCountLabel.setForeground(new Color(22, 163, 74));
        gbc.gridx = 2;
        add(certCountLabel, gbc);

        // Action buttons
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.gridwidth = 3;

        Button manageSkillsBtn = new Button("Manage Skills");
        manageSkillsBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        manageSkillsBtn.setBackground(new Color(37, 99, 235));
        manageSkillsBtn.setForeground(Color.WHITE);
        gbc.gridy = 5; gbc.gridx = 0;
        add(manageSkillsBtn, gbc);

        Button manageCertsBtn = new Button("Manage Certifications");
        manageCertsBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        manageCertsBtn.setBackground(new Color(22, 163, 74));
        manageCertsBtn.setForeground(Color.WHITE);
        gbc.gridy = 6;
        add(manageCertsBtn, gbc);

        Button resumeBtn = new Button("Export Resume (.txt)");
        resumeBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        resumeBtn.setBackground(new Color(234, 88, 12));
        resumeBtn.setForeground(Color.WHITE);
        gbc.gridy = 7;
        add(resumeBtn, gbc);

        Button snapshotBtn = new Button("Save Profile Snapshot (.ser)");
        snapshotBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        snapshotBtn.setBackground(new Color(109, 40, 217));
        snapshotBtn.setForeground(Color.WHITE);
        gbc.gridy = 8;
        add(snapshotBtn, gbc);

        Button logoutBtn = new Button("Logout");
        logoutBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        logoutBtn.setBackground(new Color(200, 200, 200));
        gbc.gridy = 9;
        add(logoutBtn, gbc);

        // Status label for feedback
        statusLabel = new Label("", Label.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(22, 163, 74));
        gbc.gridy = 10;
        add(statusLabel, gbc);

        // Listeners
        manageSkillsBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.showCard(MainFrame.CARD_SKILLS);
            }
        });

        manageCertsBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.showCard(MainFrame.CARD_CERTS);
            }
        });

        resumeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportResume();
            }
        });

        snapshotBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveSnapshot();
            }
        });

        logoutBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.logout();
            }
        });
    }

    /** Refreshes labels with current user data; called every time this panel becomes visible. */
    public void refresh() {
        User user = frame.getCurrentUser();
        if (user == null) return;

        welcomeLabel.setText("Welcome back, " + user.getName() + "!");
        String goal = user.getCareerGoal();
        careerLabel.setText(goal != null && !goal.isEmpty() ? "Goal: " + goal : "");

        HashSet<Skill> skills = skillService.getSkillsForUser(user.getId());
        HashSet<Certification> certs = certService.getCertificationsForUser(user.getId());

        user.setSkills(skills);
        user.setCertifications(certs);

        skillCountLabel.setText("Skills: " + skills.size());
        certCountLabel.setText("Certifications: " + certs.size());
        statusLabel.setText("");
    }

    private void exportResume() {
        User user = frame.getCurrentUser();
        if (user == null) { statusLabel.setText("Not logged in."); return; }

        try {
            HashSet<Skill> skills = skillService.getSkillsForUser(user.getId());
            HashSet<Certification> certs = certService.getCertificationsForUser(user.getId());
            String path = resumeService.generateResume(user, skills, certs);
            statusLabel.setForeground(new Color(22, 163, 74));
            statusLabel.setText("Resume saved to: " + path);
        } catch (IOException e) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Error saving resume: " + e.getMessage());
        }
    }

    private void saveSnapshot() {
        User user = frame.getCurrentUser();
        if (user == null) { statusLabel.setText("Not logged in."); return; }

        try {
            HashSet<Skill> skills = skillService.getSkillsForUser(user.getId());
            HashSet<Certification> certs = certService.getCertificationsForUser(user.getId());
            user.setSkills(skills);
            user.setCertifications(certs);
            String path = serializeService.saveSnapshot(user);
            statusLabel.setForeground(new Color(109, 40, 217));
            statusLabel.setText("Snapshot saved: " + path);
        } catch (IOException e) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText("Error saving snapshot: " + e.getMessage());
        }
    }
}
