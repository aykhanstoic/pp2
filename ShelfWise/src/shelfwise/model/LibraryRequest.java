package shelfwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public abstract class LibraryRequest {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String requestId;
    private final String memberName;
    private final LocalDateTime creationTime;

    protected LibraryRequest(String requestId, String memberName, LocalDateTime creationTime) {
        this.requestId = requestId;
        this.memberName = memberName;
        this.creationTime = creationTime;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getMemberName() {
        return memberName;
    }

    public LocalDateTime getCreationTime() {
        return creationTime;
    }

    public abstract RequestType getType();

    public abstract Map<Book, Integer> getRequiredCopies();

    public Map<Book, Integer> getReturnedCopies() {
        return new HashMap<>();
    }

    public abstract BigDecimal getFee();

    public abstract String getSaveData();

    @Override
    public String toString() {
        return "#" + requestId + " " + getType() + " by " + memberName + " at " + creationTime.format(TIME_FORMAT);
    }
}
