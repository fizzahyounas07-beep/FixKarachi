package db;

import model.Complaint;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes complaints. If MySQL is unavailable, complaints are kept
 * in memory for the current session so the app keeps working.
 */
public class ComplaintDAO {
    private static final List<Complaint> memoryStore = new ArrayList<>();
    private static int memoryIdCounter = 100;

    public List<Complaint> getAllComplaints() {
        String sql = "SELECT * FROM complaints ORDER BY urgency_score DESC, id DESC";
        List<Complaint> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            System.err.println("[ComplaintDAO] Read failed, using memory store: " + e.getMessage());
            return new ArrayList<>(memoryStore);
        }
    }

    /** Inserts a new active complaint. Returns the generated id. */
    public int insertComplaint(Complaint c) {
        String sql = "INSERT INTO complaints (citizen_name, area, category, description, before_image_path, "
                + "urgency_score, priority_level, ai_summary, recommended_responder, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'ACTIVE')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, clip(c.getCitizenName(), 100));
            ps.setString(2, clip(c.getArea(), 80));
            ps.setString(3, clip(c.getCategory(), 80));
            ps.setString(4, c.getDescription());
            ps.setString(5, clip(c.getBeforeImagePath(), 255));
            ps.setInt(6, c.getUrgencyScore());
            ps.setString(7, clip(c.getPriorityLevel(), 20));
            ps.setString(8, clip(c.getAiSummary(), 255));
            ps.setString(9, clip(c.getRecommendedResponder(), 100));
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    c.setId(keys.getInt(1));
                    return c.getId();
                }
            }
            return -1;
        } catch (SQLException e) {
            System.err.println("[ComplaintDAO] Insert failed, using memory store: " + e.getMessage());
            c.setId(++memoryIdCounter);
            c.setStatus("ACTIVE");
            c.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            memoryStore.add(0, c);
            return c.getId();
        }
    }

    public void updateToSolved(int id, String solverName, String solverRole, String afterImagePath) {
        String sql = "UPDATE complaints SET status = 'SOLVED', solver_name = ?, solver_role = ?, "
                + "after_image_path = ?, solved_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clip(solverName, 100));
            ps.setString(2, clip(solverRole, 60));
            ps.setString(3, clip(afterImagePath, 255));
            ps.setInt(4, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[ComplaintDAO] Mark solved failed, using memory store: " + e.getMessage());
            for (Complaint c : memoryStore) {
                if (c.getId() == id) {
                    c.setStatus("SOLVED");
                    c.setSolverName(solverName);
                    c.setSolverRole(solverRole);
                    c.setAfterImagePath(afterImagePath);
                    c.setSolvedAt(new Timestamp(System.currentTimeMillis()));
                }
            }
        }
    }

    public void revertToActive(int id) {
        String sql = "UPDATE complaints SET status = 'ACTIVE', solver_name = NULL, solver_role = NULL, "
                + "after_image_path = NULL, solved_at = NULL WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[ComplaintDAO] Revert failed, using memory store: " + e.getMessage());
            for (Complaint c : memoryStore) {
                if (c.getId() == id) {
                    c.setStatus("ACTIVE");
                    c.setSolverName(null);
                    c.setSolverRole(null);
                    c.setAfterImagePath(null);
                    c.setSolvedAt(null);
                }
            }
        }
    }

    private static Complaint mapRow(ResultSet rs) throws SQLException {
        Complaint c = new Complaint();
        c.setId(rs.getInt("id"));
        c.setCitizenName(rs.getString("citizen_name"));
        c.setArea(rs.getString("area"));
        c.setCategory(rs.getString("category"));
        c.setDescription(rs.getString("description"));
        c.setBeforeImagePath(rs.getString("before_image_path"));
        c.setAfterImagePath(rs.getString("after_image_path"));
        c.setUrgencyScore(rs.getInt("urgency_score"));
        c.setPriorityLevel(rs.getString("priority_level"));
        c.setAiSummary(rs.getString("ai_summary"));
        c.setRecommendedResponder(rs.getString("recommended_responder"));
        c.setStatus(rs.getString("status"));
        c.setSolverName(rs.getString("solver_name"));
        c.setSolverRole(rs.getString("solver_role"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        c.setSolvedAt(rs.getTimestamp("solved_at"));
        return c;
    }

    /** Trims a value and cuts it to the column size, so MySQL never rejects the row. */
    private static String clip(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.length() > maxLength ? trimmed.substring(0, maxLength) : trimmed;
    }
}
