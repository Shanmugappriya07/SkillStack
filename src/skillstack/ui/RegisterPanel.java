package skillstack.ui;

import skillstack.model.User;
import skillstack.service.AuthService;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** AWT panel for new user registration with name, email, password, and career goal fields. */
public class RegisterPanel extends Panel {

    private final MainFrame frame;
    private final AuthService authService = new AuthService();

    private TextField nameField;
    private TextField emailField;
    private TextField passwordField;
    private TextField careerGoalField;
    private Label statusLabel;

    public RegisterPanel(MainFrame frame) {
        this.frame = frame;
        setBackground(new Color(240, 244, 248));
        buildUI();
    }

    private void buildUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        Label title = new Label("Create Account", Label.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(new Color(37, 99, 235));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        Label subtitle = new Label("Join SkillStack and track your growth", Label.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(100, 116, 139));
        gbc.gridy = 1;
        add(subtitle, gbc);

        gbc.gridwidth = 1;

        // Name
        gbc.gridx = 0; gbc.gridy = 2;
        add(new Label("Full Name:"), gbc);
        nameField = new TextField(25);
        gbc.gridx = 1;
        add(nameField, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 3;
        add(new Label("Email:"), gbc);
        emailField = new TextField(25);
        gbc.gridx = 1;
        add(emailField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 4;
        add(new Label("Password (min 4):"), gbc);
        passwordField = new TextField(25);
        passwordField.setEchoChar('*');
        gbc.gridx = 1;
        add(passwordField, gbc);

        // Career Goal
        gbc.gridx = 0; gbc.gridy = 5;
        add(new Label("Career Goal:"), gbc);
        careerGoalField = new TextField(25);
        gbc.gridx = 1;
        add(careerGoalField, gbc);

        // Status
        statusLabel = new Label("", Label.CENTER);
        statusLabel.setForeground(Color.RED);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        add(statusLabel, gbc);

        // Register button
        Button registerBtn = new Button("Create Account");
        registerBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        registerBtn.setBackground(new Color(22, 163, 74));
        registerBtn.setForeground(Color.WHITE);
        gbc.gridy = 7;
        add(registerBtn, gbc);

        // Back to login
        Button backBtn = new Button("Already have an account? Login");
        backBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        backBtn.setBackground(new Color(240, 244, 248));
        gbc.gridy = 8;
        add(backBtn, gbc);

        registerBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                doRegister();
            }
        });

        backBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                statusLabel.setText("");
                frame.showCard(MainFrame.CARD_LOGIN);
            }
        });
    }

    private void doRegister() {
        String name       = nameField.getText().trim();
        String email      = emailField.getText().trim();
        String password   = passwordField.getText();
        String careerGoal = careerGoalField.getText().trim();

        if (name.isEmpty()) {
            statusLabel.setText("Full name is required."); return;
        }
        if (email.isEmpty() || !email.contains("@")) {
            statusLabel.setText("Please enter a valid email address."); return;
        }
        if (password.length() < 4) {
            statusLabel.setText("Password must be at least 4 characters."); return;
        }

        User user = authService.register(name, email, password, careerGoal);
        if (user == null) {
            statusLabel.setText("Registration failed — email may already be in use.");
            return;
        }

        statusLabel.setForeground(new Color(22, 163, 74));
        statusLabel.setText("Account created! Logging you in...");
        passwordField.setText("");
        frame.setCurrentUser(user);
        frame.showCard(MainFrame.CARD_DASHBOARD);
    }
}
