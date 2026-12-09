package shelfwise.service;

import shelfwise.desk.IDesk;
import shelfwise.exception.InsufficientBudgetException;
import shelfwise.model.Book;
import shelfwise.model.LibraryRequest;
import shelfwise.model.LogEntry;
import shelfwise.model.RequestType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class Library {

    private final Queue<LibraryRequest> pendingRequests = new LinkedList<>();
    private final List<IDesk> desks;
    private final InventoryManager inventoryManager;
    private final EventLog<LogEntry> activityLog;
    private final List<LibraryRequest> processedHistory = new ArrayList<>();
    private final List<LibraryRequest> failedHistory = new ArrayList<>();

    public Library(List<IDesk> desks, InventoryManager inventoryManager, EventLog<LogEntry> activityLog) {
        this.desks = desks;
        this.inventoryManager = inventoryManager;
        this.activityLog = activityLog;
    }

    public InventoryManager getInventoryManager() {
        return inventoryManager;
    }

    public EventLog<LogEntry> getActivityLog() {
        return activityLog;
    }

    public synchronized void addRequest(LibraryRequest request) {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public synchronized List<LibraryRequest> listPendingRequests() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public synchronized int pendingCount() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public synchronized void replacePendingRequests(List<LibraryRequest> requests) {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public boolean processNextRequest() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    private IDesk findDeskFor(LibraryRequest request) {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public void orderCopies(Book book, int quantity) throws InsufficientBudgetException {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public int getProcessedCount() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public int getFailedCount() {
        throw new UnsupportedOperationException("TODO: implement");
    }

    public String buildStatisticsReport() {
        throw new UnsupportedOperationException("TODO: implement");
    }
}
