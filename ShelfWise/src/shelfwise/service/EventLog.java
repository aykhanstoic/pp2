package shelfwise.service;

import java.util.ArrayList;
import java.util.List;

public class EventLog<T> {

    private final List<T> entries = new ArrayList<>();

    public void add(T item) {
    }

    public List<T> last(int n) {
        return null;
    }

    public List<T> all() {
        return null;
    }
}
