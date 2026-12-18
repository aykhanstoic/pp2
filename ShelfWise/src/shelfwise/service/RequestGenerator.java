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
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class RequestGenerator implements Runnable {

    private static final AtomicInteger ID_COUNTER = new AtomicInteger(1);

    private final Library library;
    private final List<Book> catalog;
    private final List<String> memberNames;
    private final Random random = new Random();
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
                Thread.currentThread().interrupt();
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

        String id = "REQ-" + ID_COUNTER.getAndIncrement();
        String member = memberNames.get(random.nextInt(memberNames.size()));
        LocalDateTime now = LocalDateTime.now();

        return switch (type) {
            case BORROW -> new BorrowRequest(id, member, now, randomBook());
            case RETURN -> new ReturnRequest(id, member, now, randomBook(), random.nextInt(6));
            case RESERVATION -> new ReservationRequest(id, member, now, randomBook());
            case READING_PACK -> new CourseReadingPackRequest(id, member, now, randomBooks());
        };
    }

    private Book randomBook() {
        return catalog.get(random.nextInt(catalog.size()));
    }

    private List<Book> randomBooks() {
        List<Book> shuffled = new ArrayList<>(catalog);
        Collections.shuffle(shuffled, random);
        int count = Math.min(shuffled.size(), 2 + random.nextInt(2));
        return new ArrayList<>(shuffled.subList(0, count));
    }
}
