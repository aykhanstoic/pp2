package shelfwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class ReturnRequest extends LibraryRequest {

    private final Book book;
    private final int daysLate;

    public ReturnRequest(String requestId, String memberName, LocalDateTime creationTime, Book book, int daysLate) {
        super(requestId, memberName, creationTime);
        this.book = book;
        this.daysLate = daysLate;
    }

    public Book getBook() {
        return book;
    }

    public int getDaysLate() {
        return daysLate;
    }

    @Override
    public RequestType getType() {
        return RequestType.RETURN;
    }

    @Override
    public Map<Book, Integer> getRequiredCopies() {
        return new HashMap<>();
    }

    @Override
    public Map<Book, Integer> getReturnedCopies() {
        Map<Book, Integer> returned = new HashMap<>();
        returned.put(book, 1);
        return returned;
    }

    @Override
    public BigDecimal getFee() {
        return new BigDecimal("0.50").multiply(BigDecimal.valueOf(daysLate));
    }

    @Override
    public String getSaveData() {
        return book.getIsbn() + ";" + daysLate;
    }

    @Override
    public String toString() {
        return super.toString() + " - \"" + book.getTitle() + "\", " + daysLate + " day(s) late";
    }
}
