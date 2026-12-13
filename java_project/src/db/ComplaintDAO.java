package db;

import model.Complaint;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComplaintDAO {
    // In-memory fallback list if MySQL is offline
    private static final List<Complaint> memoryStore = new ArrayList<>();
    private static int memoryIdCounter = 100;

    static {
        seedMemoryStore();
    }

    private static void seedMemoryStore() {
        memoryStore.add(new Complaint(
            1, "Tariq Jamil", "Saddar", "Open Manhole / Sewerage",
            "Deep uncovered sewerage manhole near Empress Market posing extreme danger to pedestrians and motorbikes.",
            "BUILTIN:MANHOLE_BEFORE", null, 10, "CRITICAL",
            "Uncovered deep manhole in Saddar commercial pedestrian zone creates an immediate fatal fall hazard.",
            "KMC Sewerage & Emergency Rescue Team",
            "ACTIVE", null, null, new Timestamp(System.currentTimeMillis() - 86400000L), null
        ));
        memoryStore.add(new Complaint(
            2, "Ayesha Khan", "Gulshan-e-Iqbal", "Garbage & Dumping",
            "Massive garbage pile blocking sidewalk near Block 4 park for over a week with foul odor.",
            "BUILTIN:GARBAGE_BEFORE", null, 8, "HIGH",
            "Uncollected waste accumulation near Gulshan-e-Iqbal residential park creates sanitation and vector-borne disease risks.",
            "SSWMB Sanitation & Solid Waste Unit",
            "ACTIVE", null, null, new Timestamp(System.currentTimeMillis() - 50000000L), null
        ));
        memoryStore.add(new Complaint(
            3, "Farhan Ahmed", "Clifton", "Broken Road / Pothole",
            "Large crater-sized pothole on main Clifton road causing frequent vehicle axle damage.",
            "BUILTIN:POTHOLE_BEFORE", null, 7, "HIGH",
            "Deep road crater on arterial Clifton corridor causes severe traffic bottlenecks and vehicle damage.",
            "KMC Works & Road Engineering Wing",
            "ACTIVE", null, null, new Timestamp(System.currentTimeMillis() - 40000000L), null
        ));
        memoryStore.add(new Complaint(
            4, "Zainab Bibi", "North Nazimabad", "Streetlight / Electric Hazard",
            "Sparking exposed electrical wires hanging from electric pole near school gate during drizzle.",
            "BUILTIN:ELECTRIC_BEFORE", null, 10, "CRITICAL",
            "Live exposed high-voltage wires near North Nazimabad school entrance pose an immediate electrocution hazard.",
            "K-Electric Emergency Fault Crew",
            "ACTIVE", null, null, new Timestamp(System.currentTimeMillis() - 20000000L), null
        ));
        memoryStore.add(new Complaint(
            5, "Bilal Siddiqui", "Korangi", "Open Manhole / Sewerage",
            "Overflowing main sewer line flooding Korangi Industrial Area access road near hospital.",
            "BUILTIN:MANHOLE_BEFORE", null, 9, "CRITICAL",
            "Sewage flooding near Korangi healthcare facility blocks emergency access and spreads contamination.",
            "KMC Sewerage & Emergency Rescue Team",
            "ACTIVE", null, null, new Timestamp(System.currentTimeMillis() - 15000000L), null
        ));
        memoryStore.add(new Complaint(
            6, "Sanaullah Baloch", "Lyari", "Water Leakage",
            "Major potable water line rupture flooding narrow residential lane in Lyari.",
            "BUILTIN:WATER_BEFORE", null, 6, "MEDIUM",
            "Sustained clean water pipeline leak in Lyari wastes municipal supply and weakens street pavement.",
            "Karachi Water & Sewerage Corp (KWSC)",
            "ACTIVE", null, null, new Timestamp(System.currentTimeMillis() - 10000000L), null
        ));
        memoryStore.add(new Complaint(
            7, "Kamran Akmal", "DHA", "Water Leakage",
            "Burst pipeline wasting thousands of gallons of fresh water daily near 26th Street.",
            "BUILTIN:WATER_BEFORE", "BUILTIN:WATER_AFTER", 6, "MEDIUM",
            "Significant municipal water wastage and road erosion risk in DHA.",
            "Karachi Water & Sewerage Corp (KWSC)",
            "SOLVED", "KWSC Rapid Repair Crew", "Government / Civic Authority",
            new Timestamp(System.currentTimeMillis() - 172800000L), new Timestamp(System.currentTimeMillis() - 86400000L)
        ));
        memoryStore.add(new Complaint(
            8, "Dr. Nida", "PECHS", "Garbage & Dumping",
            "Overflowing dumpster near Baloch Colony bridge cleared and disinfected.",
            "BUILTIN:GARBAGE_BEFORE", "BUILTIN:GARBAGE_AFTER", 5, "MEDIUM",
            "Cleared civic sanitation bottleneck and restored pedestrian access in PECHS.",
            "Local Welfare Volunteers (Al-Khidmat / JDC)",
            "SOLVED", "Al-Khidmat Welfare Team", "Welfare Organization / NGO",
            new Timestamp(System.currentTimeMillis() - 259200000L), new Timestamp(System.currentTimeMillis() - 150000000L)
        ));
    }

    public List<Complaint> getAllComplaints() {
        List<Complaint> list = new ArrayList<>();
        if (DBConnection.isInMemoryFallback()) {
            return new ArrayList<>(memoryStore);
        }

        String sql = "SELECT * FROM complaints ORDER BY urgency_score DESC, id DESC";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                return new ArrayList<>(memoryStore);
            }
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    list.add(mapResultSetToComplaint(rs));
                }
            }
            if (list.isEmpty() && !memoryStore.isEmpty()) {
                for (Complaint c : memoryStore) {
                    insertSeededComplaint(conn, c);
                }
                return getAllComplaints();
            }
        } catch (Exception e) {
            System.err.println("[ComplaintDAO] Error fetching from MySQL: " + e.getMessage() + ". Using memory store.");
            return new ArrayList<>(memoryStore);
        }
        return list;
    }

    private void insertSeededComplaint(Connection conn, Complaint c) throws SQLException {
        String sql = "INSERT INTO complaints (citizen_name, area, category, description, before_image_path, after_image_path, urgency_score, priority_level, ai_summary, recommended_responder, status, solver_name, solver_role, created_at, solved_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, c.getCitizenName());
            pstmt.setString(2, c.getArea());
            pstmt.setString(3, c.getCategory());
            pstmt.setString(4, c.getDescription());
            pstmt.setString(5, c.getBeforeImagePath());
            pstmt.setString(6, c.getAfterImagePath());
            pstmt.setInt(7, c.getUrgencyScore());
            pstmt.setString(8, c.getPriorityLevel());
            pstmt.setString(9, c.getAiSummary());
            pstmt.setString(10, c.getRecommendedResponder());
            pstmt.setString(11, c.getStatus());
            pstmt.setString(12, c.getSolverName());
            pstmt.setString(13, c.getSolverRole());
            pstmt.setTimestamp(14, c.getCreatedAt());
            pstmt.setTimestamp(15, c.getSolvedAt());
            pstmt.executeUpdate();
        }
    }

    public int insertComplaint(Complaint c) {
        if (DBConnection.isInMemoryFallback()) {
            c.setId(++memoryIdCounter);
            if (c.getCreatedAt() == null) {
                c.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            }
            memoryStore.add(0, c);
            return c.getId();
        }

        String sql = "INSERT INTO complaints (citizen_name, area, category, description, before_image_path, urgency_score, priority_level, ai_summary, recommended_responder, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'ACTIVE')";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                c.setId(++memoryIdCounter);
                if (c.getCreatedAt() == null) {
                    c.setCreatedAt(new Timestamp(System.currentTimeMillis()));
                }
                memoryStore.add(0, c);
                return c.getId();
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, c.getCitizenName());
                pstmt.setString(2, c.getArea());
                pstmt.setString(3, c.getCategory());
                pstmt.setString(4, c.getDescription());
                pstmt.setString(5, c.getBeforeImagePath());
                pstmt.setInt(6, c.getUrgencyScore());
                pstmt.setString(7, c.getPriorityLevel());
                pstmt.setString(8, c.getAiSummary());
                pstmt.setString(9, c.getRecommendedResponder());
                pstmt.executeUpdate();

                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int generatedId = rs.getInt(1);
                        c.setId(generatedId);
                        return generatedId;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[ComplaintDAO] Insert error: " + e.getMessage() + ". Saving to memory store.");
            c.setId(++memoryIdCounter);
            if (c.getCreatedAt() == null) {
                c.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            }
            memoryStore.add(0, c);
            return c.getId();
        }
        return -1;
    }

    public void updateToSolved(int id, String solverName, String afterImagePath) {
        updateToSolved(id, solverName, "Citizen Volunteer", afterImagePath, new Timestamp(System.currentTimeMillis()));
    }

    public void updateToSolved(int id, String solverName, String solverRole, String afterImagePath, Timestamp solvedAt) {
        Timestamp effectiveSolvedAt = solvedAt != null ? solvedAt : new Timestamp(System.currentTimeMillis());
        if (DBConnection.isInMemoryFallback()) {
            updateToSolvedInMemory(id, solverName, solverRole, afterImagePath, effectiveSolvedAt);
            return;
        }

        String sql = "UPDATE complaints SET status = 'SOLVED', solver_name = ?, solver_role = ?, after_image_path = ?, solved_at = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                updateToSolvedInMemory(id, solverName, solverRole, afterImagePath, effectiveSolvedAt);
                return;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, solverName);
                pstmt.setString(2, solverRole);
                pstmt.setString(3, afterImagePath);
                pstmt.setTimestamp(4, effectiveSolvedAt);
                pstmt.setInt(5, id);
                pstmt.executeUpdate();
            }
        } catch (Exception e) {
            System.err.println("[ComplaintDAO] Update solved error: " + e.getMessage());
            updateToSolvedInMemory(id, solverName, solverRole, afterImagePath, effectiveSolvedAt);
        }
    }

    private void updateToSolvedInMemory(int id, String solverName, String solverRole, String afterImagePath, Timestamp solvedAt) {
        for (Complaint c : memoryStore) {
            if (c.getId() == id) {
                c.setStatus("SOLVED");
                c.setSolverName(solverName);
                c.setSolverRole(solverRole);
                c.setAfterImagePath(afterImagePath);
                c.setSolvedAt(solvedAt);
                break;
            }
        }
    }

    public void revertToActive(int id) {
        if (DBConnection.isInMemoryFallback()) {
            revertInMemory(id);
            return;
        }

        String sql = "UPDATE complaints SET status = 'ACTIVE', solver_name = NULL, solver_role = NULL, after_image_path = NULL, solved_at = NULL WHERE id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                revertInMemory(id);
                return;
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            }
        } catch (Exception e) {
            revertInMemory(id);
        }
    }

    private void revertInMemory(int id) {
        for (Complaint c : memoryStore) {
            if (c.getId() == id) {
                c.setStatus("ACTIVE");
                c.setSolverName(null);
                c.setSolverRole(null);
                c.setAfterImagePath(null);
                c.setSolvedAt(null);
                break;
            }
        }
    }

    private Complaint mapResultSetToComplaint(ResultSet rs) throws SQLException {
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
        c.setRecommendedResponder(getOptionalString(rs, "recommended_responder"));
        c.setStatus(rs.getString("status"));
        c.setSolverName(rs.getString("solver_name"));
        c.setSolverRole(getOptionalString(rs, "solver_role"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        c.setSolvedAt(rs.getTimestamp("solved_at"));
        return c;
    }

    private String getOptionalString(ResultSet rs, String column) {
        try {
            return rs.getString(column);
        } catch (SQLException ignored) {
            return null;
        }
    }
}
