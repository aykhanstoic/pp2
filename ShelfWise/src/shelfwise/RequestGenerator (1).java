package shelfwise.service;

import shelfwise.model.Book;
import shelfwise.model.BorrowRequest;
import shelfwise.model.CourseReadingPackRequest;
import shelfwise.model.LibraryRequest;
import shelfwise.model.RequestType;
import shelfwise.model.ReservationRequest;
import shelfwise.model.ReturnRequest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;


//I did this commit



public class RequestGenerator implements Runnable {

    private final Library library;
    private final List<Book> catalog;
    private final List<String> memberNames;
    private final Random random = new Random();
    private int nextId = 1;
    private volatile boolean running;

    public RequestGenerator(Library library, List<Book> catalog, List<String> memberNames) {
        this.library = library;
        this.catalog = catalog;
        this.memberNames = memberNames;
        this.running = true;
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(3000 + random.nextInt(2001));
            } catch (InterruptedException e) {
                break;
            }
            if (!running) {
                break;
            }
            library.addRequest(generateRandomRequest());
        }
    }

    public void stop() {
        running = false;
    }

    private LibraryRequest generateRandomRequest() {
        RequestType[] types = RequestType.values();
        RequestType type = types[random.nextInt(types.length)];

        String id = "REQ-" + nextId;
        nextId++;
        String member = memberNames.get(random.nextInt(memberNames.size()));
        LocalDateTime now = LocalDateTime.now();

        LibraryRequest request = null;
        switch (type) {
            case BORROW -> request = new BorrowRequest(id, member, now, randomBook());
            case RETURN -> request = new ReturnRequest(id, member, now, randomBook(), random.nextInt(6));
            case RESERVATION -> request = new ReservationRequest(id, member, now, randomBook());
            case READING_PACK -> request = new CourseReadingPackRequest(id, member, now, randomBooks());
        }
        return request;
    }

    private Book randomBook() {
        return catalog.get(random.nextInt(catalog.size()));
    }

    private List<Book> randomBooks() {
        List<Book> available = new ArrayList<>(catalog);
        List<Book> chosen = new ArrayList<>();
        int count = Math.min(available.size(), 2 + random.nextInt(2));
        for (int i = 0; i < count; i++) {
            int index = random.nextInt(available.size());
            chosen.add(available.remove(index));
        }
        return chosen;
    }
}
