import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Keeps reports in memory. T may be Item or any subclass of it. */
public class ItemRegister<T extends Item> {
    private final List<T> items = new ArrayList<>();        // keeps the order of reports
    private final Map<Integer, T> itemsById = new HashMap<>(); // fast search by ID
    private final Set<Integer> usedIds = new HashSet<>();   // rejects duplicate IDs
    // long avoids wrapping when the final valid integer ID has been allocated.
    private long nextId = InputValidator.MIN_ITEM_ID;

    /** Returns the next unused positive-format ID, or fails rather than overflowing. */
    public synchronized int generateId() {
        ensureConsistent();
        while (nextId <= Integer.MAX_VALUE && usedIds.contains((int) nextId)) {
            nextId++;
        }
        if (nextId > Integer.MAX_VALUE) {
            throw new IllegalStateException("No more item IDs are available.");
        }
        return (int) nextId++;
    }

    /** Returns false if the ID is already taken. */
    public synchronized boolean add(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot register a null item.");
        }
        item.validateForPersistence();
        ensureConsistent();
        int id = item.getId();
        if (usedIds.contains(id)) {
            return false;
        }
        items.add(item);
        itemsById.put(id, item);
        usedIds.add(id);
        if (nextId <= id) {
            nextId = (long) id + 1;
        }
        ensureConsistent();
        return true;
    }

    /** Returns null if there is no such ID. */
    public synchronized T findById(int id) {
        ensureConsistent();
        if (id < InputValidator.MIN_ITEM_ID) {
            return null;
        }
        return itemsById.get(id);
    }

    public synchronized List<T> getOpenItems() {
        ensureConsistent();
        List<T> open = new ArrayList<>();
        for (T item : items) {
            if (item.getStatus() == ItemStatus.OPEN) {
                open.add(item);
            }
        }
        return open;
    }

    /** Returns a copy so outside code cannot change our list. */
    public synchronized List<T> getAll() {
        ensureConsistent();
        return new ArrayList<>(items);
    }

    /** Detects null, duplicate, missing, or mismatched entries across the three indexes. */
    private void ensureConsistent() {
        if (items.size() != itemsById.size() || items.size() != usedIds.size()) {
            throw new IllegalStateException("Item register collections are out of sync.");
        }
        Set<Integer> observedIds = new HashSet<>();
        for (T item : items) {
            if (item == null) {
                throw new IllegalStateException("Item register contains a null record.");
            }
            item.validateForPersistence();
            int id = item.getId();
            if (!observedIds.add(id) || itemsById.get(id) != item || !usedIds.contains(id)) {
                throw new IllegalStateException("Item register contains duplicate or mismatched ID " + id + ".");
            }
        }
        if (!observedIds.equals(usedIds) || !observedIds.equals(itemsById.keySet())) {
            throw new IllegalStateException("Item register indexes do not contain the same IDs.");
        }
    }
}
