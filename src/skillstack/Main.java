package skillstack;

import skillstack.dao.DatabaseConnection;
import skillstack.ui.MainFrame;

import java.sql.SQLException;

/** Application entry point — initialises the database and launches the AWT MainFrame. */
public class Main {

    public static void main(String[] args) {
        // Initialise the database (creates tables on first run)
        try {
            DatabaseConnection.getInstance();
        } catch (SQLException e) {
            System.err.println("FATAL: Could not connect to SQLite database.");
            System.err.println(e.getMessage());
            System.err.println("Make sure sqlite-jdbc-3.45.1.0.jar is on the classpath.");
            System.exit(1);
        }

        // Launch AWT UI on the Event Dispatch Thread equivalent (AWT thread)
        MainFrame mainFrame = new MainFrame();
        mainFrame.setVisible(true);
    }
}
