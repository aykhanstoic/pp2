package shelfwise.model;

import java.time.LocalDateTime;

public class LogEntry {

    private final LocalDateTime time;
    private final LogLevel level;
    private final String message;

    public LogEntry(LocalDateTime time, LogLevel level, String message) {
        this.time = time;
        this.level = level;
        this.message = message;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public LogLevel getLevel() {
        return level;
    }

    public String getMessage() {
        return message;
    }
}
