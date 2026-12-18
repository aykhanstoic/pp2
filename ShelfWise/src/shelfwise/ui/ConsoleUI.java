package shelfwise.ui;

import shelfwise.exception.InsufficientBudgetException;
import shelfwise.io.SaveLoadManager;
import shelfwise.model.Book;
import shelfwise.model.LibraryRequest;
import shelfwise.model.LogEntry;
import shelfwise.service.InventoryManager;
import shelfwise.service.Library;
import shelfwise.service.RequestGenerator;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleUI {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Scanner scanner = new Scanner(System.in);
    private final List<Book> catalog;
    private final Library library;
    private final SaveLoadManager saveLoadManager;
    private final RequestGenerator requestGenerator;
    private final Thread generatorThread;

    public ConsoleUI(List<Book> catalog, Library library, SaveLoadManager saveLoadManager, RequestGenerator requestGenerator) {
        this.catalog = catalog;
        this.library = library;
        this.saveLoadManager = saveLoadManager;
        this.requestGenerator = requestGenerator;
        this.generatorThread = new Thread(requestGenerator);
        this.generatorThread.setDaemon(true);
    }

    public void start() {
        generatorThread.start();
        boolean running = true;
        while (running) {
            printHeader();
            printMenu();
            int choice = readMenuChoice();
            switch (choice) {
                case 1 -> handleViewPendingRequests();
                case 2 -> handleProcessNextRequest();
                case 3 -> handleViewInventoryAndBudget();
                case 4 -> handleOrderNewCopies();
                case 5 -> handleViewActivityLog();
                case 6 -> handleLibraryStatistics();
                case 7 -> handleSaveState();
                case 8 -> handleLoadState();
                case 0 -> {
                    handleExit();
                    running = false;
                }
                default -> System.out.println("Invalid option. Please choose a number from the menu.");
            }
        }
    }

    private void printHeader() {
        System.out.println();
        System.out.println("======================================================");
        System.out.println(" SHELFWISE CITY LIBRARY");
        System.out.println(" Pending: " + library.pendingCount()
                + " | Budget: $" + library.getInventoryManager().getBudget()
                + " | Processed: " + library.getProcessedCount()
                + " | Failed: " + library.getFailedCount());
        System.out.println("======================================================");
    }

    private void printMenu() {
        System.out.println(" 1. View Pending Requests");
        System.out.println(" 2. Process Next Request");
        System.out.println(" 3. View Inventory & Budget");
        System.out.println(" 4. Order New Copies");
        System.out.println(" 5. View Activity Log");
        System.out.println(" 6. Library Statistics");
        System.out.println(" 7. Save State");
        System.out.println(" 8. Load State");
        System.out.println(" 0. Exit");
        System.out.print("Choose an option: ");
    }

    private int readMenuChoice() {
        if (!scanner.hasNextLine()) {
            return 0;
        }
        String line = scanner.nextLine().trim();
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private String readLine() {
        if (!scanner.hasNextLine()) {
            return "";
        }
        return scanner.nextLine().trim();
    }

    private int readNumber() {
        try {
            return Integer.parseInt(readLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void handleViewPendingRequests() {
        List<LibraryRequest> pending = library.listPendingRequests();
        if (pending.isEmpty()) {
            System.out.println("There are no pending requests.");
            return;
        }
        System.out.println("Pending requests (next to be processed first):");
        for (LibraryRequest request : pending) {
            System.out.println("  " + request);
        }
    }

    private void handleProcessNextRequest() {
        if (library.pendingCount() == 0) {
            System.out.println("There are no pending requests to process.");
            return;
        }
        boolean success = library.processNextRequest();
        if (success) {
            System.out.println("Request processed successfully.");
        } else {
            System.out.println("The request could not be completed. See the activity log for the reason.");
        }
    }

    private void handleViewInventoryAndBudget() {
        InventoryManager inventoryManager = library.getInventoryManager();
        System.out.println("Budget: $" + inventoryManager.getBudget());
        System.out.println("Copies in stock:");
        for (Book book : catalog) {
            System.out.println("  " + book.getTitle() + ": " + inventoryManager.getCopiesOf(book));
        }
        Map<Book, Integer> snapshot = inventoryManager.getInventorySnapshot();
        for (Map.Entry<Book, Integer> entry : snapshot.entrySet()) {
            if (!catalog.contains(entry.getKey())) {
                System.out.println("  " + entry.getKey().getTitle() + ": " + entry.getValue());
            }
        }
    }

    private void handleOrderNewCopies() {
        System.out.println("Catalog:");
        for (int i = 0; i < catalog.size(); i++) {
            Book book = catalog.get(i);
            System.out.println("  " + (i + 1) + ". " + book.getTitle() + " - $" + book.getPrice());
        }

        System.out.print("Choose a book number: ");
        int bookChoice = readNumber();
        if (bookChoice < 1 || bookChoice > catalog.size()) {
            System.out.println("Please enter a book number from 1 to " + catalog.size() + ".");
            return;
        }

        System.out.print("How many copies? ");
        int quantity = readNumber();
        if (quantity < 1) {
            System.out.println("Please enter a whole number of copies, at least 1.");
            return;
        }

        Book chosenBook = catalog.get(bookChoice - 1);
        try {
            library.orderCopies(chosenBook, quantity);
            System.out.println("Ordered " + quantity + " copies of \"" + chosenBook.getTitle() + "\".");
        } catch (InsufficientBudgetException e) {
            System.out.println("Could not order copies: " + e.getMessage());
        }
    }

    private void handleViewActivityLog() {
        List<LogEntry> recent = library.getActivityLog().last(10);
        if (recent.isEmpty()) {
            System.out.println("The activity log is empty.");
            return;
        }
        System.out.println("Last " + recent.size() + " log entries:");
        for (LogEntry entry : recent) {
            System.out.println("  " + entry.getTime().format(TIME_FORMAT) + " [" + entry.getLevel() + "] " + entry.getMessage());
        }
    }

    private void handleLibraryStatistics() {
        System.out.println(library.buildStatisticsReport());
    }

    private void handleSaveState() {
        System.out.print("Enter a file name to save to: ");
        String fileName = readLine();
        if (fileName.isEmpty()) {
            System.out.println("No file name entered. Nothing was saved.");
            return;
        }
        try {
            saveLoadManager.saveState(Path.of(fileName), library);
            System.out.println("State saved to " + fileName);
        } catch (IOException e) {
            System.out.println("Could not save state: " + e.getMessage());
        } catch (InvalidPathException e) {
            System.out.println("Could not save state: " + e.getMessage());
        }
    }

    private void handleLoadState() {
        System.out.print("Enter a file name to load from: ");
        String fileName = readLine();
        if (fileName.isEmpty()) {
            System.out.println("No file name entered. Nothing was loaded.");
            return;
        }
        try {
            saveLoadManager.loadState(Path.of(fileName), library);
            System.out.println("State loaded from " + fileName);
        } catch (IOException e) {
            System.out.println("Could not load state: " + e.getMessage());
        } catch (InvalidPathException e) {
            System.out.println("Could not load state: " + e.getMessage());
        }
    }

    private void handleExit() {
        requestGenerator.stop();
        System.out.println("Goodbye!");
    }
}
