package ds;

import model.Complaint;
import java.util.ArrayList;
import java.util.List;

public class ComplaintBST {
    private static class Node {
        Complaint complaint;
        Node left, right;

        Node(Complaint complaint) {
            this.complaint = complaint;
            left = right = null;
        }
    }

    private Node root;

    public void insert(Complaint complaint) {
        root = insertRec(root, complaint);
    }

    private Node insertRec(Node root, Complaint complaint) {
        if (root == null) {
            return new Node(complaint);
        }
        if (complaint.getId() < root.complaint.getId()) {
            root.left = insertRec(root.left, complaint);
        } else if (complaint.getId() > root.complaint.getId()) {
            root.right = insertRec(root.right, complaint);
        } else {
            root.complaint = complaint; // update if exists
        }
        return root;
    }

    public Complaint searchById(int id) {
        return searchRec(root, id);
    }

    private Complaint searchRec(Node root, int id) {
        if (root == null || root.complaint.getId() == id) {
            return root != null ? root.complaint : null;
        }
        if (id < root.complaint.getId()) {
            return searchRec(root.left, id);
        }
        return searchRec(root.right, id);
    }

    public List<Complaint> inOrderTraversal() {
        List<Complaint> result = new ArrayList<>();
        inOrderRec(root, result);
        return result;
    }

    private void inOrderRec(Node root, List<Complaint> result) {
        if (root != null) {
            inOrderRec(root.left, result);
            result.add(root.complaint);
            inOrderRec(root.right, result);
        }
    }

    /**
     * Replaces the tree with a balanced one built from complaints sorted by id.
     * Inserting the middle item first keeps the height near log n.
     */
    public void buildBalanced(List<Complaint> sortedById) {
        root = buildRange(sortedById, 0, sortedById.size() - 1);
    }

    private Node buildRange(List<Complaint> items, int lo, int hi) {
        if (lo > hi) {
            return null;
        }
        int mid = (lo + hi) >>> 1;
        Node node = new Node(items.get(mid));
        node.left = buildRange(items, lo, mid - 1);
        node.right = buildRange(items, mid + 1, hi);
        return node;
    }

    public void clear() {
        root = null;
    }
}
