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

        List<T> result = new ArrayList<>();
        for (int i = start; i < entries.size(); i++) {
            result.add(entries.get(i));
        }
        return result;
    }

    public synchronized List<T> all() {
        return new ArrayList<>(entries);
    }
}
