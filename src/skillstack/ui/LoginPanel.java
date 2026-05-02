package skillstack.ui;

import skillstack.model.User;
import skillstack.service.AuthService;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** AWT panel for user login with email and password fields. */
public class LoginPanel extends Panel {

    private final MainFrame frame;
    private final AuthService authService = new AuthService();

    private TextField emailField;
    private TextField passwordField;
    private Label statusLabel;

    public LoginPanel(MainFrame frame) {
        this.frame = frame;
        setBackground(new Color(240, 244, 248));
        buildUI();
    }

    private void buildUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        Label title = new Label("SkillStack", Label.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(new Color(37, 99, 235));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        Label subtitle = new Label("Sign in to your account", Label.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(100, 116, 139));
        gbc.gridy = 1;
        add(subtitle, gbc);

        // Email
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 2;
        add(new Label("Email:"), gbc);
        emailField = new TextField(25);
        gbc.gridx = 1;
        add(emailField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 3;
        add(new Label("Password:"), gbc);
        passwordField = new TextField(25);
        passwordField.setEchoChar('*');
        gbc.gridx = 1;
        add(passwordField, gbc);

        // Status label
        statusLabel = new Label("", Label.CENTER);
        statusLabel.setForeground(Color.RED);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        add(statusLabel, gbc);

        // Login button
        Button loginBtn = new Button("Login");
        loginBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        loginBtn.setBackground(new Color(37, 99, 235));
        loginBtn.setForeground(Color.WHITE);
        gbc.gridy = 5; gbc.gridwidth = 2;
        add(loginBtn, gbc);

        // Register link
        Button registerBtn = new Button("Don't have an account? Register");
        registerBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        registerBtn.setBackground(new Color(240, 244, 248));
        gbc.gridy = 6;
        add(registerBtn, gbc);

        loginBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                doLogin();
            }
        });

        registerBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                statusLabel.setText("");
                frame.showCard(MainFrame.CARD_REGISTER);
            }
        });
    }

    private void doLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter email and password.");
            return;
        }

        User user = authService.login(email, password);
        if (user == null) {
            statusLabel.setText("Invalid email or password. Please try again.");
            return;
        }

        statusLabel.setText("");
        passwordField.setText("");
        frame.setCurrentUser(user);
        frame.showCard(MainFrame.CARD_DASHBOARD);
    }
}
