package shelfwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class CourseReadingPackRequest extends LibraryRequest {

    private final List<Book> books;

    public CourseReadingPackRequest(String requestId, String memberName, LocalDateTime creationTime, List<Book> books) {
        super(requestId, memberName, creationTime);
        this.books = books;
    }

    public List<Book> getBooks() {
        return books;
    }

    @Override
    public RequestType getType() {
        return RequestType.READING_PACK;
    }

    @Override
    public Map<Book, Integer> getRequiredCopies() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    @Override
    public BigDecimal getFee() {
        throw new UnsupportedOperationException("TODO: implement");
    }
}
