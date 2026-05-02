package skillstack.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Singleton that manages the SQLite JDBC connection and creates schema on first run. */
public class DatabaseConnection {

    private static final String DB_URL = "jdbc:sqlite:skillstack.db";
    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found. Add sqlite-jdbc JAR to the classpath.", e);
        }
        this.connection = DriverManager.getConnection(DB_URL);
        this.connection.setAutoCommit(true);
        createTables();
    }

    /** Returns the singleton instance, creating it on first call. */
    public static synchronized DatabaseConnection getInstance() throws SQLException {
        if (instance == null || instance.connection.isClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /** Returns the active JDBC connection. */
    public Connection getConnection() {
        return connection;
    }

    private void createTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS users (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  name TEXT NOT NULL," +
                "  email TEXT NOT NULL UNIQUE," +
                "  password TEXT NOT NULL," +
                "  career_goal TEXT" +
                ")"
            );
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS skills (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  user_id INTEGER NOT NULL," +
                "  name TEXT NOT NULL," +
                "  category TEXT NOT NULL," +
                "  proficiency_level TEXT NOT NULL," +
                "  FOREIGN KEY(user_id) REFERENCES users(id)" +
                ")"
            );
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS certifications (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  user_id INTEGER NOT NULL," +
                "  title TEXT NOT NULL," +
                "  issuer TEXT NOT NULL," +
                "  issue_date TEXT," +
                "  expiry_date TEXT," +
                "  credential_id TEXT," +
                "  FOREIGN KEY(user_id) REFERENCES users(id)" +
                ")"
            );
        }
    }
}
