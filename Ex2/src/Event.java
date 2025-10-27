import java.time.LocalDateTime;
import java.util.UUID;

public abstract class Event {
    private final UUID id;
    private final LocalDateTime timestamp;
    private final String source;

    protected Event(String source) {
        this.id = UUID.randomUUID();
        this.timestamp = LocalDateTime.now();
        this.source = source;
    }

    public UUID getId() { return id; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getSource() { return source; }

    @Override
    public String toString() {
        return "Event{" +
                "id=" + id +
                ", timestamp=" + timestamp +
                ", source='" + source + '\'' +
                '}';
    }
}
