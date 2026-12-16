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

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file.toFile()))) {
            writer.write("BUDGET;" + inventoryManager.getBudget());
            writer.newLine();

            for (Map.Entry<Book, Integer> entry : copies.entrySet()) {
                Book book = entry.getKey();
                writer.write("BOOK;" + book.isbn() + ";" + book.title() + ";" + book.author() + ";"
                        + book.genre() + ";" + book.price() + ";" + entry.getValue());
                writer.newLine();
            }

            for (LibraryRequest request : pending) {
                writer.write("REQUEST;" + request.getType() + ";" + request.getRequestId() + ";"
                        + request.getMemberName() + ";" + request.getCreationTime() + ";"
                        + request.getSaveData());
                writer.newLine();
            }
        }
    }

    public void loadState(Path file, Library library) throws IOException {
        InventoryManager inventoryManager = library.getInventoryManager();
        Map<String, Book> booksByIsbn = new HashMap<>();
        List<LibraryRequest> loadedRequests = new ArrayList<>();
        BigDecimal budget = null;

        try (BufferedReader reader = new BufferedReader(new FileReader(file.toFile()))) {
            String line = reader.readLine();
            while (line != null) {
                if (!line.isEmpty()) {
                    String[] parts = line.split(";");
                    if (parts[0].equals("BUDGET")) {
                        budget = new BigDecimal(parts[1]);
                    } else if (parts[0].equals("BOOK")) {
                        Book book = new Book(parts[1], parts[2], parts[3], Genre.valueOf(parts[4]), new BigDecimal(parts[5]));
                        booksByIsbn.put(book.isbn(), book);
                        inventoryManager.setCopies(book, Integer.parseInt(parts[6]));
                    } else if (parts[0].equals("REQUEST")) {
                        LibraryRequest request = parseRequest(parts, booksByIsbn);
                        if (request != null) {
                            loadedRequests.add(request);
                        }
                    }
                }
                line = reader.readLine();
            }
        } catch (RuntimeException e) {
            throw new IOException("Corrupted save file: " + e.getMessage(), e);
        }

        if (budget != null) {
            inventoryManager.setBudget(budget);
        }
        library.replacePendingRequests(loadedRequests);
    }

    private LibraryRequest parseRequest(String[] parts, Map<String, Book> booksByIsbn) {
        String type = parts[1];
        String requestId = parts[2];
        String memberName = parts[3];
        LocalDateTime creationTime = LocalDateTime.parse(parts[4]);

        switch (type) {
            case "BORROW" -> {
                return new BorrowRequest(requestId, memberName, creationTime, booksByIsbn.get(parts[5]));
            }
            case "RETURN" -> {
                return new ReturnRequest(requestId, memberName, creationTime, booksByIsbn.get(parts[5]),
                        Integer.parseInt(parts[6]));
            }
            case "RESERVATION" -> {
                return new ReservationRequest(requestId, memberName, creationTime, booksByIsbn.get(parts[5]));
            }
            case "READING_PACK" -> {
                List<Book> books = new ArrayList<>();
                String[] isbns = parts[5].split(",");
                for (String isbn : isbns) {
                    books.add(booksByIsbn.get(isbn));
                }
                return new CourseReadingPackRequest(requestId, memberName, creationTime, books);
            }
            default -> {
                return null;
            }
        }
    }
}
