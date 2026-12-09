package shelfwise.service;

import shelfwise.model.Book;
import shelfwise.model.LibraryRequest;

import java.util.List;

public class RequestGenerator implements Runnable {

    private final Library library;
    private final List<Book> catalog;
    private final List<String> memberNames;
    private volatile boolean running;

    public RequestGenerator(Library library, List<Book> catalog, List<String> memberNames) {
        this.library = library;
        this.catalog = catalog;
        this.memberNames = memberNames;
        this.running = true;
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public void stop() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    private LibraryRequest generateRandomRequest() {
        throw new UnsupportedOperationException("TODO: implement");
    }
}
