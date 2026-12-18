package shelfwise.service;

import shelfwise.desk.IDesk;
import shelfwise.exception.InsufficientBudgetException;
import shelfwise.exception.InsufficientCopiesException;
import shelfwise.model.Book;
import shelfwise.model.LibraryRequest;
import shelfwise.model.LogEntry;
import shelfwise.model.LogLevel;
import shelfwise.model.RequestType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.stream.Collectors;
import java.util.stream.Stream;


//I did this commit.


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
        pendingRequests.add(request);
        log(LogLevel.INFO, "New request: " + request);
    }

    public synchronized List<LibraryRequest> listPendingRequests() {
        return new ArrayList<>(pendingRequests);
    }

    public synchronized int pendingCount() {
        return pendingRequests.size();
    }

    public synchronized void replacePendingRequests(List<LibraryRequest> requests) {
        pendingRequests.clear();
        pendingRequests.addAll(requests);
    }

    public boolean processNextRequest() {
        LibraryRequest request;
        synchronized (this) {
            request = pendingRequests.poll();
        }
        if (request == null) {
            return false;
        }

        IDesk desk = findDeskFor(request);
        if (desk == null) {
            recordFailure(request, "No desk can handle: " + request);
            return false;
        }

        try {
            desk.handle(request, inventoryManager);
        } catch (InsufficientCopiesException e) {
            recordFailure(request, "Failed at " + desk.getDeskName() + ": " + request + " - " + e.getMessage());
            return false;
        } catch (InsufficientBudgetException e) {
            recordFailure(request, "Failed at " + desk.getDeskName() + ": " + request + " - " + e.getMessage());
            return false;
        }

        synchronized (this) {
            processedHistory.add(request);
        }
        log(LogLevel.INFO, "Processed at " + desk.getDeskName() + ": " + request);
        return true;
    }

    private void recordFailure(LibraryRequest request, String message) {
        synchronized (this) {
            failedHistory.add(request);
        }
        log(LogLevel.ERROR, message);
    }

    private void log(LogLevel level, String message) {
        activityLog.add(new LogEntry(LocalDateTime.now(), level, message));
    }

    private IDesk findDeskFor(LibraryRequest request) {
        for (IDesk desk : desks) {
            if (desk.canHandle(request)) {
                return desk;
            }
        }
        return null;
    }

    public void orderCopies(Book book, int quantity) throws InsufficientBudgetException {
        inventoryManager.orderCopies(book, quantity);
    }

    public synchronized int getProcessedCount() {
        return processedHistory.size();
    }

    public synchronized int getFailedCount() {
        return failedHistory.size();
    }

    public String buildStatisticsReport() {
        List<LibraryRequest> processed;
        List<LibraryRequest> failed;
        synchronized (this) {
            processed = new ArrayList<>(processedHistory);
            failed = new ArrayList<>(failedHistory);
        }

        BigDecimal income = processed.stream()
                .map(LibraryRequest::getFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<RequestType, Long> perType = processed.stream()
                .collect(Collectors.groupingBy(LibraryRequest::getType, Collectors.counting()));

        String mostRequested = Stream.concat(processed.stream(), failed.stream())
                .flatMap(r -> r.getRequiredCopies().keySet().stream())
                .collect(Collectors.groupingBy(b -> b, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey().getTitle() + " (" + e.getValue() + " requests)")
                .orElse("none yet");

        List<String> lowStock = inventoryManager.getInventorySnapshot().entrySet().stream()
                .filter(e -> e.getValue() < 2)
                .map(Map.Entry::getKey)
                .sorted(Comparator.comparing(Book::getTitle))
                .map(Book::getTitle)
                .collect(Collectors.toList());

        StringBuilder sb = new StringBuilder();
        sb.append("===== Statistics =====\n");
        sb.append("Processed requests:  ").append(processed.size()).append('\n');
        sb.append("Failed requests:     ").append(failed.size()).append('\n');
        sb.append("Total income:        $").append(income).append('\n');
        String typeText = "none yet";
        if (!perType.isEmpty()) {
            typeText = perType.toString();
        }
        String lowStockText = "none";
        if (!lowStock.isEmpty()) {
            lowStockText = String.join(", ", lowStock);
        }

        sb.append("Processed by type:   ").append(typeText).append('\n');
        sb.append("Most requested book: ").append(mostRequested).append('\n');
        sb.append("Low stock (<2):      ").append(lowStockText).append('\n');
        return sb.toString();
    }
}
