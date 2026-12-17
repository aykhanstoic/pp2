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


    // ---------------- queue (shared with the generator thread) ----------------

    public synchronized void addRequest(LibraryRequest request) {
        pendingRequests.add(request);
        activityLog.add(new LogEntry(LogLevel.INFO, "New request: " + request));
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


    // ---------------- processing ----------------

    public boolean processNextRequest() {

        LibraryRequest request;
        synchronized (this) { // lock only while taking from the queue
            request = pendingRequests.poll();
        }  if (request == null) {
            return false;
        }

        IDesk desk = findDeskFor(request);
        if (desk == null) {
            recordFailure(request, "No desk can Handle: " + request);
            return false;
        }

        try{
            desk.handle(request);
        } catch (InsufficientCopiesException | InsufficientBudgeException e){
            recordFailure(request, "Failed: " + request + " - " + e.getMessage());
            return false;
        }

        synchronized (this) {
            processedHistory.add(request);
        }
        activityLog.add(new LogEntry(LogLevel.INFO, "Processed: " + request));
        return true;


    }



    private void recordFailure(LibraryRequest request, String message){
        synchronized (this) {
            failedHistory.add(request);
        }
        activityLog.add(new LogEntry(LogLevel.ERROR, message));
    }

    private IDesk findDeskFor(LibraryRequest request) {

        for (IDesk desk : desks) {
            if (desk.canHandle(request)) {
                return desk;
            }
        }
        return null;
         }

    }

    public void orderCopies(Book book, int quantity) throws InsufficientBudgetException {
        inventoryManager.orderCopies(book, quantity);
    }

    //-------------statistics-------------


    public int getProcessedCount() {
        return processedHistory.size();
    }

    public int getFailedCount() {
        return failedHistory.size();
    }

    public String buildStatisticsReport() {

        List<LibraryRequest> processed;
        List<LibraryRequest> failed;


        synchronized (this) { //work on copies, so streams will be safe
            processed = new ArralyList<>(processedHistory);
            failed = new ArrayList<>(failedHistory);
        }
        BigDecimal income = processed.stream().map(LibraryRequest :: getFee).reduce(BigDecimal.ZERO, BigDecimal.add);

        Map<RequestType, Long> perType = processed.stream()
                .collect(Collectors.groupingBy(
                        LibraryRequest::getType,
                        () -> new EnumMap<>(RequestType.class),
                        Collectors.counting()));

        String mostRequested = Stream.concat(processed.stream(), failed.stream())
                .flatMap(r -> r.getRequiredCopies().keySet().stream())
                .collect(Collectors.groupingBy(b -> b, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey().title() + " (" + e.getValue() + " requests)")
                .orElse("none yet");

        List<String> lowStock = inventoryManager.getInventorySnapshot().entrySet().stream()
                .filter(e -> e.getValue() < 2)
                .map(Map.Entry::getKey)
                .sorted(Comparator.comparing(Book::title))
                .map(Book::title)
                .collect(Collectors.toList());

        StringBuilder sb = new StringBuilder();
        sb.append("===== Statistics =====\n");
        sb.append("Processed requests: ").append(processed.size()).append('\n');
        sb.append("Failed requests:    ").append(failed.size()).append('\n');
        sb.append("Total income:       $").append(income).append('\n');
        sb.append("Processed by type:  ").append(perType).append('\n');
        sb.append("Most requested book: ").append(mostRequested).append('\n');
        sb.append("Low stock (<2):     ").append(lowStock.isEmpty() ? "none" : String.join(", ", lowStock)).append('\n');
        return sb.toString();
    }

    }

}
