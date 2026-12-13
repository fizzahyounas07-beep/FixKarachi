package ds;

import model.Complaint;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PriorityComplaintQueue {
    private List<Complaint> heap;

    public PriorityComplaintQueue() {
        this.heap = new ArrayList<>();
    }

    public void insert(Complaint c) {
        heap.add(c);
        upheap(heap.size() - 1);
    }

    public Complaint extractMax() {
        if (heap.isEmpty()) return null;
        Complaint max = heap.get(0);
        Complaint last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            downheap(0);
        }
        return max;
    }

    public Complaint peekMax() {
        if (heap.isEmpty()) return null;
        return heap.get(0);
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public int size() {
        return heap.size();
    }

    public List<Complaint> getSortedList() {
        List<Complaint> copy = new ArrayList<>(heap);
        Collections.sort(copy); // uses Complaint.compareTo (max urgency first)
        return copy;
    }

    public void clear() {
        heap.clear();
    }

    private void upheap(int i) {
        int p = (i - 1) / 2;
        while (i > 0 && heap.get(i).compareTo(heap.get(p)) < 0) { // compareTo returns negative if 'this' > 'other' in urgency
            // swap
            Complaint temp = heap.get(i);
            heap.set(i, heap.get(p));
            heap.set(p, temp);
            i = p;
            p = (i - 1) / 2;
        }
    }

    private void downheap(int i) {
        int size = heap.size();
        while (2 * i + 1 < size) {
            int left = 2 * i + 1;
            int right = left + 1;
            int largest = left;

            if (right < size && heap.get(right).compareTo(heap.get(left)) < 0) {
                largest = right;
            }

            if (heap.get(largest).compareTo(heap.get(i)) < 0) {
                Complaint temp = heap.get(i);
                heap.set(i, heap.get(largest));
                heap.set(largest, temp);
                i = largest;
            } else {
                break;
            }
        }
    }
}
