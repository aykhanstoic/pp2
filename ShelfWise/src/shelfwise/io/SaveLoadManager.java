package shelfwise.io;

import shelfwise.model.Book;
import shelfwise.model.BorrowRequest;
import shelfwise.model.CourseReadingPackRequest;
import shelfwise.model.Genre;
import shelfwise.model.LibraryRequest;
import shelfwise.model.ReservationRequest;
import shelfwise.model.ReturnRequest;
import shelfwise.service.InventoryManager;
import shelfwise.service.Library;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SaveLoadManager {

    public void saveState(Path file, Library library) throws IOException {
        InventoryManager inventoryManager = library.getInventoryManager();
        Map<Book, Integer> copies = inventoryManager.getInventorySnapshot();
        List<LibraryRequest> pending = library.listPendingRequests();

        BufferedWriter writer = new BufferedWriter(new FileWriter(file.toFile()));
        try {
            writer.write("BUDGET;" + inventoryManager.getBudget().toPlainString());
            writer.newLine();

            for (Map.Entry<Book, Integer> entry : copies.entrySet()) {
                Book book = entry.getKey();
                writer.write("BOOK;" + book.getIsbn() + ";" + book.getTitle() + ";" + book.getAuthor() + ";"
                        + book.getGenre() + ";" + book.getPrice().toPlainString() + ";" + entry.getValue());
                writer.newLine();
            }

            for (LibraryRequest request : pending) {
                writer.write("REQUEST;" + request.getType() + ";" + request.getRequestId() + ";"
                        + request.getMemberName() + ";" + request.getCreationTime() + ";"
                        + request.getSaveData());
                writer.newLine();
            }
        } finally {
            writer.close();
        }
    }

    public void loadState(Path file, Library library) throws IOException {
        BigDecimal budget = null;
        Map<Book, Integer> loadedCopies = new HashMap<>();
        Map<String, Book> booksByIsbn = new HashMap<>();
        List<LibraryRequest> loadedRequests = new ArrayList<>();

        BufferedReader reader = new BufferedReader(new FileReader(file.toFile()));
        try {
            int lineNumber = 1;
            String line = reader.readLine();
            while (line != null) {
                if (!line.trim().isEmpty()) {
                    try {
                        String[] parts = line.split(";");
                        String lineType = "";
                        if (parts.length > 0) {
                            lineType = parts[0];
                        }
                        if (lineType.equals("BUDGET")) {
                            budget = parseBudget(parts);
                        } else if (lineType.equals("BOOK")) {
                            Book book = parseBook(parts);
                            booksByIsbn.put(book.getIsbn(), book);
                            loadedCopies.put(book, parseCopies(parts));
                        } else if (lineType.equals("REQUEST")) {
                            loadedRequests.add(parseRequest(parts, booksByIsbn));
                        } else {
                            throw new IllegalArgumentException("unknown line type \"" + lineType + "\"");
                        }
                    } catch (RuntimeException e) {
                        throw new IOException("the file is broken at line " + lineNumber + ": " + e.getMessage());
                    }
                }
                line = reader.readLine();
                lineNumber++;
            }
        } finally {
            reader.close();
        }

        if (budget == null) {
            throw new IOException("the file has no BUDGET line");
        }

        InventoryManager inventoryManager = library.getInventoryManager();
        inventoryManager.setBudget(budget);
        for (Map.Entry<Book, Integer> entry : loadedCopies.entrySet()) {
            inventoryManager.setCopies(entry.getKey(), entry.getValue());
        }
        library.replacePendingRequests(loadedRequests);
    }

    private BigDecimal parseBudget(String[] parts) {
        checkFieldCount(parts, 2);
        BigDecimal budget = new BigDecimal(parts[1]);
        if (budget.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("the budget cannot be negative");
        }
        return budget;
    }

    private Book parseBook(String[] parts) {
        checkFieldCount(parts, 7);
        BigDecimal price = new BigDecimal(parts[5]);
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("a book price cannot be negative");
        }
        return new Book(parts[1], parts[2], parts[3], parseGenre(parts[4]), price);
    }

    private Genre parseGenre(String text) {
        for (Genre genre : Genre.values()) {
            if (genre.name().equals(text)) {
                return genre;
            }
        }
        throw new IllegalArgumentException("unknown genre \"" + text + "\"");
    }

    private int parseCopies(String[] parts) {
        int copies = Integer.parseInt(parts[6]);
        if (copies < 0) {
            throw new IllegalArgumentException("the number of copies cannot be negative");
        }
        return copies;
    }

    private LibraryRequest parseRequest(String[] parts, Map<String, Book> booksByIsbn) {
        String type = "";
        if (parts.length > 1) {
            type = parts[1];
        }
        if (type.equals("RETURN")) {
            checkFieldCount(parts, 7);
        } else {
            checkFieldCount(parts, 6);
        }

        String requestId = parts[2];
        String memberName = parts[3];
        LocalDateTime creationTime = LocalDateTime.parse(parts[4]);

        if (type.equals("BORROW")) {
            return new BorrowRequest(requestId, memberName, creationTime, findBook(parts[5], booksByIsbn));
        } else if (type.equals("RETURN")) {
            int daysLate = Integer.parseInt(parts[6]);
            if (daysLate < 0) {
                throw new IllegalArgumentException("days late cannot be negative");
            }
            return new ReturnRequest(requestId, memberName, creationTime, findBook(parts[5], booksByIsbn), daysLate);
        } else if (type.equals("RESERVATION")) {
            return new ReservationRequest(requestId, memberName, creationTime, findBook(parts[5], booksByIsbn));
        } else if (type.equals("READING_PACK")) {
            List<Book> books = new ArrayList<>();
            String[] isbns = parts[5].split(",");
            for (String isbn : isbns) {
                books.add(findBook(isbn, booksByIsbn));
            }
            return new CourseReadingPackRequest(requestId, memberName, creationTime, books);
        } else {
            throw new IllegalArgumentException("unknown request type \"" + type + "\"");
        }
    }

    private Book findBook(String isbn, Map<String, Book> booksByIsbn) {
        Book book = booksByIsbn.get(isbn);
        if (book == null) {
            throw new IllegalArgumentException("no BOOK line before this one has ISBN " + isbn);
        }
        return book;
    }

    private void checkFieldCount(String[] parts, int expected) {
        if (parts.length != expected) {
            throw new IllegalArgumentException("expected " + expected + " fields separated by ';' but found " + parts.length);
        }
    }
}
