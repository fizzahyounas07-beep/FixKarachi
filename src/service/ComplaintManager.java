package service;

import ai.GeminiTriageService;
import db.ComplaintDAO;
import ds.ActionHistoryStack;
import ds.ComplaintBST;
import ds.KarachiAreaGraph;
import ds.PriorityComplaintQueue;
import model.Complaint;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Coordinates the database with the data structures:
 * the priority queue of active complaints, the BST for lookup by id,
 * the undo stack for solved complaints, and the Karachi area graph.
 */
public class ComplaintManager {
    private final ComplaintDAO dao = new ComplaintDAO();
    private final PriorityComplaintQueue priorityQueue = new PriorityComplaintQueue();
    private final ComplaintBST bst = new ComplaintBST();
    private final ActionHistoryStack actionStack = new ActionHistoryStack();
    private final KarachiAreaGraph areaGraph = new KarachiAreaGraph();

    public ComplaintManager() {
        reloadStructures();
    }

    /** Rebuilds the BST and priority queue from the database. */
    public void reloadStructures() {
        List<Complaint> all = dao.getAllComplaints();

        List<Complaint> byId = new ArrayList<>(all);
        byId.sort(Comparator.comparingInt(Complaint::getId));
        bst.buildBalanced(byId);

        priorityQueue.clear();
        for (Complaint c : all) {
            if ("ACTIVE".equalsIgnoreCase(c.getStatus())) {
                priorityQueue.insert(c);
            }
        }
    }

    public List<Complaint> getAllComplaints() {
        return dao.getAllComplaints();
    }

    /** Active complaints, most urgent first. */
    public List<Complaint> getActivePriorityQueue() {
        return priorityQueue.getSortedList();
    }

    public Complaint searchComplaintById(int id) {
        return bst.searchById(id);
    }

    /** Rates the complaint with Gemini (or the fallback), saves it, and returns its id. */
    public int reportNewComplaint(String citizenName, String area, String category,
                                  String description, String beforeImagePath) {
        String name = isBlank(citizenName) ? "Anonymous Karachiite" : citizenName.trim();
        String safeArea = isBlank(area) ? "Karachi" : area.trim();
        String safeCategory = isBlank(category) ? "General" : category.trim();
        String safeDescription = description == null ? "" : description.trim();

        GeminiTriageService.TriageResult triage =
                GeminiTriageService.analyzeComplaint(safeCategory, safeDescription);

        Complaint c = new Complaint();
        c.setCitizenName(name);
        c.setArea(safeArea);
        c.setCategory(safeCategory);
        c.setDescription(safeDescription);
        c.setBeforeImagePath(beforeImagePath != null ? beforeImagePath : "BUILTIN:DEFAULT_BEFORE");
        c.setUrgencyScore(triage.urgencyScore);
        c.setPriorityLevel(triage.priorityLevel);
        c.setAiSummary(triage.reason);
        c.setRecommendedResponder(triage.recommendedResponder);
        c.setStatus("ACTIVE");

        int id = dao.insertComplaint(c);
        reloadStructures();
        return id;
    }

    /** Marks a complaint solved and records it on the undo stack. */
    public void markAsSolved(int id, String solverName, String solverRole, String afterImagePath) {
        Complaint existing = bst.searchById(id);
        if (existing == null) {
            return;
        }
        String name = isBlank(solverName) ? "Karachi Civic Volunteer" : solverName.trim();
        String role = isBlank(solverRole) ? "Citizen Volunteer" : solverRole.trim();
        String after = afterImagePath != null ? afterImagePath : "BUILTIN:DEFAULT_AFTER";

        dao.updateToSolved(id, name, role, after);
        reloadStructures();

        Complaint solvedCopy = bst.searchById(id);
        if (solvedCopy != null) {
            actionStack.push(solvedCopy);
        }
    }

    /** Undoes the most recent solve. Returns false if there is nothing to undo. */
    public boolean undoLastSolve() {
        Complaint last = actionStack.pop();
        if (last == null) {
            return false;
        }
        dao.revertToActive(last.getId());
        reloadStructures();
        return true;
    }

    public ActionHistoryStack getActionStack() {
        return actionStack;
    }

    public KarachiAreaGraph getAreaGraph() {
        return areaGraph;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
