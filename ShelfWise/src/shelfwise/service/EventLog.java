package shelfwise.service;

import java.util.ArrayList;
import java.util.List;

public class EventLog<T> {

    private final List<T> entries = new ArrayList<>();

    public void add(T item) {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public List<T> last(int n) {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public List<T> all() {
        throw new UnsupportedOperationException("TODO: implement");
    }
}
