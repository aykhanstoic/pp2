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
    }

    public synchronized List<LibraryRequest> listPendingRequests() {
        return null;
    }

    public synchronized int pendingCount() {
        return 0;
    }

    public synchronized void replacePendingRequests(List<LibraryRequest> requests) {
    }

    public boolean processNextRequest() {
        return false;
    }

    private IDesk findDeskFor(LibraryRequest request) {
        return null;
    }

    public void orderCopies(Book book, int quantity) throws InsufficientBudgetException {
    }

    public int getProcessedCount() {
        return 0;
    }

    public int getFailedCount() {
        return 0;
    }

    public String buildStatisticsReport() {
        return null;
    }
}
