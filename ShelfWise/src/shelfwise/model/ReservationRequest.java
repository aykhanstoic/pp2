package shelfwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public class ReservationRequest extends LibraryRequest {

    private final Book book;

    public ReservationRequest(String requestId, String memberName, LocalDateTime creationTime, Book book) {
        super(requestId, memberName, creationTime);
        this.book = book;
    }

    public Book getBook() {
        return book;
    }

    @Override
    public RequestType getType() {
        return RequestType.RESERVATION;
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
