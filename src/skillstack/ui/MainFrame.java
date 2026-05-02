package skillstack.ui;

import skillstack.model.User;

import java.awt.*;

/** Main AWT Frame that hosts all panels via CardLayout — no Swing used anywhere. */
public class MainFrame extends Frame {

    private static final long serialVersionUID = 1L;

    public static final String CARD_LOGIN    = "LOGIN";
    public static final String CARD_REGISTER = "REGISTER";
    public static final String CARD_DASHBOARD = "DASHBOARD";
    public static final String CARD_SKILLS   = "SKILLS";
    public static final String CARD_CERTS    = "CERTS";

    private final CardLayout cardLayout = new CardLayout();
    private final Panel cardPanel       = new Panel(cardLayout);

    private User currentUser;

    // Panels
    private LoginPanel        loginPanel;
    private RegisterPanel     registerPanel;
    private DashboardPanel    dashboardPanel;
    private SkillPanel        skillPanel;
    private CertificationPanel certPanel;

    public MainFrame() {
        super("SkillStack — Skill & Certification Manager");
        setSize(750, 580);
        setLocationRelativeTo(null);
        setBackground(new Color(240, 244, 248));
        setLayout(new BorderLayout());

        buildPanels();
        add(cardPanel, BorderLayout.CENTER);
        showCard(CARD_LOGIN);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                System.exit(0);
            }
        });
    }

    private void buildPanels() {
        loginPanel     = new LoginPanel(this);
        registerPanel  = new RegisterPanel(this);
        dashboardPanel = new DashboardPanel(this);
        skillPanel     = new SkillPanel(this);
        certPanel      = new CertificationPanel(this);

        cardPanel.add(loginPanel,     CARD_LOGIN);
        cardPanel.add(registerPanel,  CARD_REGISTER);
        cardPanel.add(dashboardPanel, CARD_DASHBOARD);
        cardPanel.add(skillPanel,     CARD_SKILLS);
        cardPanel.add(certPanel,      CARD_CERTS);
    }

    /** Switches the visible card and refreshes data-dependent panels. */
    public void showCard(String name) {
        cardLayout.show(cardPanel, name);
        if (CARD_DASHBOARD.equals(name) && dashboardPanel != null) {
            dashboardPanel.refresh();
        }
        if (CARD_SKILLS.equals(name) && skillPanel != null) {
            skillPanel.refresh();
        }
        if (CARD_CERTS.equals(name) && certPanel != null) {
            certPanel.refresh();
        }
    }

    /** Called after login/register to store the authenticated user. */
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    /** Returns the currently logged-in user. */
    public User getCurrentUser() {
        return currentUser;
    }

    /** Logs out and returns to the login screen. */
    public void logout() {
        this.currentUser = null;
        showCard(CARD_LOGIN);
    }
}
