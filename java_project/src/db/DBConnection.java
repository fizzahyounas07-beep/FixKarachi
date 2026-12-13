package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {
    // EDITABLE: MySQL Connection configuration
    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DB_NAME = "fixkarachi_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static boolean useInMemoryFallback = false;

    public static Connection getConnection() {
        if (useInMemoryFallback) {
            return null;
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME + "?useSSL=false&serverTimezone=UTC";
            return DriverManager.getConnection(url, USER, PASSWORD);
        } catch (Exception e) {
            System.err.println("[FixKarachi DB] MySQL connection failed (" + e.getMessage() + "). Switching to In-Memory Fallback Store for seamless execution.");
            useInMemoryFallback = true;
            return null;
        }
    }

    public static boolean isInMemoryFallback() {
        return useInMemoryFallback;
    }

    public static void initializeDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String rootUrl = "jdbc:mysql://" + HOST + ":" + PORT + "/?useSSL=false&serverTimezone=UTC";
            try (Connection conn = DriverManager.getConnection(rootUrl, USER, PASSWORD);
                 Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            }

            try (Connection conn = getConnection()) {
                if (conn != null) {
                    try (Statement stmt = conn.createStatement()) {
                        String createTableSql = "CREATE TABLE IF NOT EXISTS complaints (" +
                                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "citizen_name VARCHAR(100), " +
                                "area VARCHAR(80), " +
                                "category VARCHAR(80), " +
                                "description TEXT, " +
                                "before_image_path VARCHAR(255), " +
                                "after_image_path VARCHAR(255), " +
                                "urgency_score INT, " +
                                "priority_level VARCHAR(20), " +
                                "ai_summary VARCHAR(255), " +
                                "recommended_responder VARCHAR(120), " +
                                "status VARCHAR(20) DEFAULT 'ACTIVE', " +
                                "solver_name VARCHAR(100), " +
                                "solver_role VARCHAR(60), " +
                                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                                "solved_at TIMESTAMP NULL)";
                        stmt.executeUpdate(createTableSql);
                    }

                    // Safe schema migration for existing fixkarachi_db installations
                    ensureColumnExists(conn, "complaints", "solver_role", "VARCHAR(60) NULL");
                    ensureColumnExists(conn, "complaints", "recommended_responder", "VARCHAR(120) NULL");
                }
            }
        } catch (Exception e) {
            System.err.println("[FixKarachi DB] Initialization notice: " + e.getMessage() + ". In-Memory store active.");
            useInMemoryFallback = true;
        }
    }

    private static void ensureColumnExists(Connection conn, String tableName, String columnName, String columnDefinition) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ? AND COLUMN_NAME = ?";
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setString(1, DB_NAME);
            ps.setString(2, tableName);
            ps.setString(3, columnName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    try (Statement alterStmt = conn.createStatement()) {
                        alterStmt.executeUpdate("ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + columnDefinition);
                    }
                }
            }
        }
    }
}
