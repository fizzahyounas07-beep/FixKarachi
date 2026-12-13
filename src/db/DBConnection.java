package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Opens MySQL connections and creates the database and table on startup.
 */
public class DBConnection {
    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DB_NAME = "fixkarachi_db";

    // Login comes from environment variables so no password is stored in the code.
    // See README.md for how to set FIXKARACHI_DB_USER and FIXKARACHI_DB_PASSWORD.
    private static final String USER = envOr("FIXKARACHI_DB_USER", "root");
    private static final String PASSWORD = envOr("FIXKARACHI_DB_PASSWORD", "");

    private static final String OPTIONS =
            "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Karachi";

    private static final String SERVER_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + OPTIONS;
    private static final String DB_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME + OPTIONS;

    private static volatile boolean connectionFailed = false;

    /** Returns a new connection to the FixKarachi database. Caller must close it. */
    public static Connection getConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
            connectionFailed = false;
            return conn;
        } catch (SQLException e) {
            connectionFailed = true;
            throw e;
        }
    }

    /** True when the last connection attempt failed and in-memory storage is being used. */
    public static boolean isInMemoryFallback() {
        return connectionFailed;
    }

    /** Creates the database, the complaints table and its indexes if they do not exist. */
    public static void initializeDatabase() {
        try {
            try (Connection server = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
                 Statement stmt = server.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            }

            try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS complaints (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "citizen_name VARCHAR(100) NOT NULL DEFAULT 'Anonymous Karachiite', " +
                        "area VARCHAR(80) NOT NULL, " +
                        "category VARCHAR(80) NOT NULL, " +
                        "description TEXT, " +
                        "before_image_path VARCHAR(255), " +
                        "after_image_path VARCHAR(255), " +
                        "urgency_score INT NOT NULL DEFAULT 5, " +
                        "priority_level VARCHAR(20) NOT NULL DEFAULT 'MEDIUM', " +
                        "ai_summary VARCHAR(255), " +
                        "recommended_responder VARCHAR(100), " +
                        "status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', " +
                        "solver_name VARCHAR(100), " +
                        "solver_role VARCHAR(60), " +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                        "solved_at TIMESTAMP NULL)");

                // Older databases may be missing these columns. Adding them again fails harmlessly.
                addColumnIfMissing(stmt, "recommended_responder", "VARCHAR(100)");
                addColumnIfMissing(stmt, "solver_role", "VARCHAR(60)");

                // Indexes for the queries the app runs most: active list and per-area lookups.
                createIndexIfMissing(stmt, "idx_status_urgency", "complaints (status, urgency_score)");
                createIndexIfMissing(stmt, "idx_area", "complaints (area)");
            }
            System.out.println("[FixKarachi DB] Connected to '" + DB_NAME + "'.");
        } catch (SQLException e) {
            connectionFailed = true;
            System.err.println("[FixKarachi DB] Could not set up MySQL: " + e.getMessage()
                    + ". Check FIXKARACHI_DB_USER and FIXKARACHI_DB_PASSWORD. "
                    + "Using in-memory storage for this session.");
        }
    }

    private static void addColumnIfMissing(Statement stmt, String column, String type) {
        try {
            stmt.executeUpdate("ALTER TABLE complaints ADD COLUMN " + column + " " + type);
        } catch (SQLException ignored) {
            // Column already exists.
        }
    }

    private static void createIndexIfMissing(Statement stmt, String name, String target) {
        try {
            stmt.executeUpdate("CREATE INDEX " + name + " ON " + target);
        } catch (SQLException ignored) {
            // Index already exists.
        }
    }

    private static String envOr(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
