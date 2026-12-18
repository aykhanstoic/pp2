package shelfwise.service;

import java.util.ArrayList;
import java.util.List;

public class EventLog<T> {

    private final List<T> entries = new ArrayList<>();

    public synchronized void add(T item) {
        entries.add(item);
    }

    public synchronized List<T> last(int n) {
        if (n <= 0) {
            return new ArrayList<>();
        }

        int start = Math.max(0, entries.size() - n);

        return new ArrayList<>(entries.subList(start, entries.size()));
    }

    public synchronized List<T> all() {
        return new ArrayList<>(entries);
    }
}
