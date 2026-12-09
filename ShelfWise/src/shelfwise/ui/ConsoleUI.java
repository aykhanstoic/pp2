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
        throw new UnsupportedOperationException("TODO: implement");
    }

    private void printHeader() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    private void printMenu() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    private int readMenuChoice() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    private void handleViewPendingRequests() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    private void handleProcessNextRequest() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    private void handleViewInventoryAndBudget() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    private void handleOrderNewCopies() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    private void handleViewActivityLog() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    private void handleLibraryStatistics() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    private void handleSaveState() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    private void handleLoadState() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    private void handleExit() {
        throw new UnsupportedOperationException("TODO: implement");
    }
}
