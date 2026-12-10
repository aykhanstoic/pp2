package shelfwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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
        return null;
    }

    @Override
    public BigDecimal getFee() {
        return null;
    }
}
