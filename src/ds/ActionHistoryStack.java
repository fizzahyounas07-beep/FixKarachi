package ds;

import model.Complaint;
import java.util.LinkedList;

public class ActionHistoryStack {
    private LinkedList<Complaint> stack;

    public ActionHistoryStack() {
        this.stack = new LinkedList<>();
    }

    public void push(Complaint c) {
        stack.push(c);
    }

    public Complaint pop() {
        if (stack.isEmpty()) return null;
        return stack.pop();
    }

    public Complaint peek() {
        if (stack.isEmpty()) return null;
        return stack.peek();
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }

    public int size() {
        return stack.size();
    }

    public void clear() {
        stack.clear();
    }
}
