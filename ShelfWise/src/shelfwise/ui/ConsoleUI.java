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
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleUI {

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
        String line = scanner.nextLine();
        try {
            return Integer.parseInt(line.trim());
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
        for (LibraryRequest request : pending) {
            System.out.println(request);
        }
    }

    private void handleProcessNextRequest() {
        boolean success = library.processNextRequest();
        if (success) {
            System.out.println("Request processed successfully.");
        } else {
            System.out.println("No request was processed. The queue may be empty, or the request could not be handled.");
        }
    }

    private void handleViewInventoryAndBudget() {
        InventoryManager inventoryManager = library.getInventoryManager();
        System.out.println("Budget: $" + inventoryManager.getBudget());
        Map<Book, Integer> snapshot = inventoryManager.getInventorySnapshot();
        for (Map.Entry<Book, Integer> entry : snapshot.entrySet()) {
            System.out.println(entry.getKey().title() + ": " + entry.getValue());
        }
    }

    private void handleOrderNewCopies() {
        System.out.println("Catalog:");
        for (int i = 0; i < catalog.size(); i++) {
            Book book = catalog.get(i);
            System.out.println((i + 1) + ". " + book.title() + " - $" + book.price());
        }

        System.out.print("Choose a book number: ");
        int bookChoice;
        try {
            bookChoice = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("That is not a valid number.");
            return;
        }
        if (bookChoice < 1 || bookChoice > catalog.size()) {
            System.out.println("There is no book with that number.");
            return;
        }

        System.out.print("How many copies? ");
        int quantity;
        try {
            quantity = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("That is not a valid number.");
            return;
        }
        if (quantity < 0) {
            System.out.println("Quantity cannot be negative.");
            return;
        }

        Book chosenBook = catalog.get(bookChoice - 1);
        try {
            library.orderCopies(chosenBook, quantity);
            System.out.println("Ordered " + quantity + " copies of \"" + chosenBook.title() + "\".");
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
        for (LogEntry entry : recent) {
            System.out.println(entry.time() + " [" + entry.level() + "] " + entry.message());
        }
    }

    private void handleLibraryStatistics() {
        System.out.println(library.buildStatisticsReport());
    }

    private void handleSaveState() {
        System.out.print("Enter a file name to save to: ");
        String fileName = scanner.nextLine().trim();
        try {
            saveLoadManager.saveState(Path.of(fileName), library);
            System.out.println("State saved to " + fileName);
        } catch (IOException e) {
            System.out.println("Could not save state: " + e.getMessage());
        }
    }

    private void handleLoadState() {
        System.out.print("Enter a file name to load from: ");
        String fileName = scanner.nextLine().trim();
        try {
            saveLoadManager.loadState(Path.of(fileName), library);
            System.out.println("State loaded from " + fileName);
        } catch (IOException e) {
            System.out.println("Could not load state: " + e.getMessage());
        }
    }

    private void handleExit() {
        requestGenerator.stop();
        System.out.println("Goodbye!");
    }
}
