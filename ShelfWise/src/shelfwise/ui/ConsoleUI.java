package shelfwise.ui;

import shelfwise.io.SaveLoadManager;
import shelfwise.model.Book;
import shelfwise.service.Library;
import shelfwise.service.RequestGenerator;

import java.util.List;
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
    }

    private void printHeader() {
    }

    private void printMenu() {
    }

    private int readMenuChoice() {
        return 0;
    }

    private void handleViewPendingRequests() {
    }

    private void handleProcessNextRequest() {
    }

    private void handleViewInventoryAndBudget() {
    }

    private void handleOrderNewCopies() {
    }

    private void handleViewActivityLog() {
    }

    private void handleLibraryStatistics() {
    }

    private void handleSaveState() {
    }

    private void handleLoadState() {
    }

    private void handleExit() {
    }
}
