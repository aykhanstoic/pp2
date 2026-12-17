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
        while (running) {
            try{
                Thread.sleep(3000 + random.nextInt(2001));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // restore flag
                break;
            }
            if(!running) {
                break; // stop() was called while sleeping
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
        Book book = randomBook();

        return switch (type) {
            case BORROW -> new BorrowRequest(id, member, book);
            case RETURN -> new ReturnRequest(id, member, book, random.nextInt(6)); // 0-5 days late
            case RESERVATION -> new ReservationRequest(id, member, book);
            case COURSE_READING_PACK -> new CourseReadingPackRequest(id, member, randomBooks());
        };
    }
}
