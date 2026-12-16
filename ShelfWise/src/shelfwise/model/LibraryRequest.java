package shelfwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public abstract class LibraryRequest {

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

    public abstract BigDecimal getFee();

    public abstract String getSaveData();

    @Override
    public String toString() {
        return "#" + requestId + " " + getType() + " " + memberName;
    }
}
