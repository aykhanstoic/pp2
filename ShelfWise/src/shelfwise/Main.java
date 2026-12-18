package shelfwise;

import shelfwise.desk.AcademicServicesDesk;
import shelfwise.desk.CirculationDesk;
import shelfwise.desk.IDesk;
import shelfwise.desk.ReservationDesk;
import shelfwise.io.SaveLoadManager;
import shelfwise.model.Book;
import shelfwise.model.Genre;
import shelfwise.model.LogEntry;
import shelfwise.service.EventLog;
import shelfwise.service.InventoryManager;
import shelfwise.service.Library;
import shelfwise.service.RequestGenerator;
import shelfwise.ui.ConsoleUI;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        List<Book> catalog = buildDefaultCatalog();

        Map<Book, Integer> startingCopies = new HashMap<>();
        for (Book book : catalog) {
            startingCopies.put(book, 3);
        }
        InventoryManager inventoryManager = new InventoryManager(startingCopies, new BigDecimal("300.00"));

        List<IDesk> desks = new ArrayList<>();
        desks.add(new CirculationDesk());
        desks.add(new ReservationDesk());
        desks.add(new AcademicServicesDesk());

        EventLog<LogEntry> activityLog = new EventLog<>();
        Library library = new Library(desks, inventoryManager, activityLog);

        List<String> memberNames = new ArrayList<>();
        memberNames.add("Aysel M.");
        memberNames.add("Nigar A.");
        memberNames.add("Murad K.");
        memberNames.add("Leyla H.");
        memberNames.add("Tural S.");
        RequestGenerator requestGenerator = new RequestGenerator(library, catalog, memberNames);

        SaveLoadManager saveLoadManager = new SaveLoadManager();

        if (args.length > 0) {
            try {
                saveLoadManager.loadState(Path.of(args[0]), library);
                System.out.println("Loaded state from " + args[0]);
            } catch (IOException e) {
                System.out.println("Could not load " + args[0] + ": " + e.getMessage());
            } catch (InvalidPathException e) {
                System.out.println("Could not load " + args[0] + ": " + e.getMessage());
            }
        }

        ConsoleUI consoleUI = new ConsoleUI(catalog, library, saveLoadManager, requestGenerator);
        consoleUI.start();
    }

    private static List<Book> buildDefaultCatalog() {
        List<Book> catalog = new ArrayList<>();
        catalog.add(new Book("978-0134685991", "Effective Java", "Joshua Bloch", Genre.PROGRAMMING, new BigDecimal("45.00")));
        catalog.add(new Book("978-0132350884", "Clean Code", "Robert C. Martin", Genre.PROGRAMMING, new BigDecimal("38.00")));
        catalog.add(new Book("978-0596007126", "Head First Design Patterns", "Eric Freeman", Genre.PROGRAMMING, new BigDecimal("40.00")));
        catalog.add(new Book("978-0747532699", "Harry Potter and the Philosopher's Stone", "J.K. Rowling", Genre.FICTION, new BigDecimal("15.00")));
        catalog.add(new Book("978-0062316097", "Sapiens", "Yuval Noah Harari", Genre.NON_FICTION, new BigDecimal("20.00")));
        catalog.add(new Book("978-0553380163", "A Brief History of Time", "Stephen Hawking", Genre.SCIENCE, new BigDecimal("18.00")));
        return catalog;
    }
}
