package model;

import java.sql.Timestamp;

public class Complaint implements Comparable<Complaint> {
    private int id;
    private String citizenName;
    private String area;
    private String category;
    private String description;
    private String beforeImagePath;
    private String afterImagePath;
    private int urgencyScore; // 1 to 10
    private String priorityLevel; // CRITICAL, HIGH, MEDIUM, LOW
    private String aiSummary;
    private String recommendedResponder;
    private String status; // ACTIVE or SOLVED
    private String solverName;
    private String solverRole;
    private Timestamp createdAt;
    private Timestamp solvedAt;

    public Complaint() {}

    public Complaint(int id, String citizenName, String area, String category, String description,
                     String beforeImagePath, String afterImagePath, int urgencyScore,
                     String priorityLevel, String aiSummary, String status, String solverName,
                     Timestamp createdAt, Timestamp solvedAt) {
        this(id, citizenName, area, category, description, beforeImagePath, afterImagePath,
             urgencyScore, priorityLevel, aiSummary, null, status, solverName, null, createdAt, solvedAt);
    }

    public Complaint(int id, String citizenName, String area, String category, String description,
                     String beforeImagePath, String afterImagePath, int urgencyScore,
                     String priorityLevel, String aiSummary, String recommendedResponder,
                     String status, String solverName, String solverRole,
                     Timestamp createdAt, Timestamp solvedAt) {
        this.id = id;
        this.citizenName = citizenName;
        this.area = area;
        this.category = category;
        this.description = description;
        this.beforeImagePath = beforeImagePath;
        this.afterImagePath = afterImagePath;
        this.urgencyScore = urgencyScore;
        this.priorityLevel = priorityLevel;
        this.aiSummary = aiSummary;
        this.recommendedResponder = recommendedResponder;
        this.status = status;
        this.solverName = solverName;
        this.solverRole = solverRole;
        this.createdAt = createdAt;
        this.solvedAt = solvedAt;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCitizenName() { return citizenName; }
    public void setCitizenName(String citizenName) { this.citizenName = citizenName; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getBeforeImagePath() { return beforeImagePath; }
    public void setBeforeImagePath(String beforeImagePath) { this.beforeImagePath = beforeImagePath; }

    public String getAfterImagePath() { return afterImagePath; }
    public void setAfterImagePath(String afterImagePath) { this.afterImagePath = afterImagePath; }

    public int getUrgencyScore() { return urgencyScore; }
    public void setUrgencyScore(int urgencyScore) { this.urgencyScore = urgencyScore; }

    public String getPriorityLevel() { return priorityLevel; }
    public void setPriorityLevel(String priorityLevel) { this.priorityLevel = priorityLevel; }

    public String getAiSummary() { return aiSummary; }
    public void setAiSummary(String aiSummary) { this.aiSummary = aiSummary; }

    public String getRecommendedResponder() { return recommendedResponder; }
    public void setRecommendedResponder(String recommendedResponder) { this.recommendedResponder = recommendedResponder; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSolverName() { return solverName; }
    public void setSolverName(String solverName) { this.solverName = solverName; }

    public String getSolverRole() { return solverRole; }
    public void setSolverRole(String solverRole) { this.solverRole = solverRole; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getSolvedAt() { return solvedAt; }
    public void setSolvedAt(Timestamp solvedAt) { this.solvedAt = solvedAt; }

    @Override
    public int compareTo(Complaint other) {
        // Max-heap ordering: higher urgency score comes first
        int scoreCmp = Integer.compare(other.urgencyScore, this.urgencyScore);
        if (scoreCmp != 0) return scoreCmp;
        return Integer.compare(other.id, this.id);
    }
}
