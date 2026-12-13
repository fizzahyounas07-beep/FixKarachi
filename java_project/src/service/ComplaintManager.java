package service;

import ai.GeminiTriageService;
import db.ComplaintDAO;
import ds.ActionHistoryStack;
import ds.ComplaintBST;
import ds.KarachiAreaGraph;
import ds.PriorityComplaintQueue;
import model.Complaint;

import java.sql.Timestamp;
import java.util.List;

public class ComplaintManager {
    private ComplaintDAO dao;
    private PriorityComplaintQueue priorityQueue;
    private ComplaintBST bst;
    private ActionHistoryStack actionStack;
    private KarachiAreaGraph areaGraph;

    public ComplaintManager() {
        this.dao = new ComplaintDAO();
        this.priorityQueue = new PriorityComplaintQueue();
        this.bst = new ComplaintBST();
        this.actionStack = new ActionHistoryStack();
        this.areaGraph = new KarachiAreaGraph();
        reloadStructures();
    }

    public void reloadStructures() {
        priorityQueue.clear();
        bst.clear();
        List<Complaint> all = dao.getAllComplaints();
        for (Complaint c : all) {
            bst.insert(c);
            if ("ACTIVE".equalsIgnoreCase(c.getStatus())) {
                priorityQueue.insert(c);
            }
        }
    }

    public List<Complaint> getAllComplaints() {
        return dao.getAllComplaints();
    }

    public List<Complaint> getActivePriorityQueue() {
        return priorityQueue.getSortedList();
    }

    public Complaint searchComplaintById(int id) {
        return bst.searchById(id);
    }

    public Complaint reportNewComplaintWithResult(String citizenName, String area, String category, String description, String beforeImagePath) {
        if (citizenName == null || citizenName.trim().isEmpty()) {
            citizenName = "Anonymous Karachiite";
        }
        GeminiTriageService.TriageResult triage = GeminiTriageService.analyzeComplaint(category, area, description);

        Complaint c = new Complaint();
        c.setCitizenName(citizenName.trim());
        c.setArea(area);
        c.setCategory(category);
        c.setDescription(description.trim());
        c.setBeforeImagePath(beforeImagePath != null ? beforeImagePath : "BUILTIN:DEFAULT_BEFORE");
        c.setUrgencyScore(triage.urgencyScore);
        c.setPriorityLevel(triage.priorityLevel);
        c.setAiSummary(triage.summary);
        c.setRecommendedResponder(triage.recommendedResponder);
        c.setStatus("ACTIVE");

        int id = dao.insertComplaint(c);
        c.setId(id);

        reloadStructures();
        return c;
    }

    public int reportNewComplaint(String citizenName, String area, String category, String description, String beforeImagePath) {
        return reportNewComplaintWithResult(citizenName, area, category, description, beforeImagePath).getId();
    }

    public void markAsSolved(int id, String solverName, String afterImagePath) {
        markAsSolved(id, solverName, "Citizen Volunteer", afterImagePath, new Timestamp(System.currentTimeMillis()));
    }

    public void markAsSolved(int id, String solverName, String solverRole, String afterImagePath, Timestamp solvedAt) {
        if (solverName == null || solverName.trim().isEmpty()) {
            solverName = "Karachi Civic Volunteer";
        }
        if (solverRole == null || solverRole.trim().isEmpty()) {
            solverRole = "Citizen Volunteer";
        }
        Complaint c = bst.searchById(id);
        if (c != null) {
            dao.updateToSolved(id, solverName.trim(), solverRole.trim(), afterImagePath != null ? afterImagePath : "BUILTIN:DEFAULT_AFTER", solvedAt);
            reloadStructures();
            Complaint solvedCopy = bst.searchById(id);
            if (solvedCopy != null) {
                actionStack.push(solvedCopy);
            }
        }
    }

    public boolean undoLastSolve() {
        Complaint c = actionStack.pop();
        if (c != null) {
            dao.revertToActive(c.getId());
            reloadStructures();
            return true;
        }
        return false;
    }

    public ActionHistoryStack getActionStack() {
        return actionStack;
    }

    public KarachiAreaGraph getAreaGraph() {
        return areaGraph;
    }
}
