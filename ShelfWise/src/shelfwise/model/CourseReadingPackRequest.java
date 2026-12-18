package shelfwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CourseReadingPackRequest extends LibraryRequest {

    private final List<Book> books;

    public CourseReadingPackRequest(String requestId, String memberName, LocalDateTime creationTime, List<Book> books) {
        super(requestId, memberName, creationTime);
        this.books = new ArrayList<>(books);
    }

    public List<Book> getBooks() {
        return new ArrayList<>(books);
    }

    @Override
    public RequestType getType() {
        return RequestType.READING_PACK;
    }

    @Override
    public Map<Book, Integer> getRequiredCopies() {
        Map<Book, Integer> required = new HashMap<>();
        for (Book book : books) {
            if (required.containsKey(book)) {
                required.put(book, required.get(book) + 1);
            } else {
                required.put(book, 1);
            }
        }
        return required;
    }

    @Override
    public BigDecimal getFee() {
        BigDecimal fee = BigDecimal.ZERO;
        for (int i = 0; i < books.size(); i++) {
            fee = fee.add(new BigDecimal("1.00"));
        }
        return fee;
    }

    @Override
    public String getSaveData() {
        String isbns = "";
        for (int i = 0; i < books.size(); i++) {
            if (i > 0) {
                isbns = isbns + ",";
            }
            isbns = isbns + books.get(i).getIsbn();
        }
        return isbns;
    }

    @Override
    public String toString() {
        String titles = "";
        for (int i = 0; i < books.size(); i++) {
            if (i > 0) {
                titles = titles + ", ";
            }
            titles = titles + "\"" + books.get(i).getTitle() + "\"";
        }
        return super.toString() + " - " + titles;
    }
}
