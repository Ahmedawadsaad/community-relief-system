package relief.notify;

/** One thing that happened in the system that partners should know about. */
public class ReliefEvent {

    public enum Kind {
        REQUEST_SUBMITTED,
        REQUEST_PROCESSED,
        DONATION_RECEIVED,
        STOCK_LOW,
        VOLUNTEER_ASSIGNED,
        DELIVERY_DONE
    }

    private final Kind kind;
    private final String message;

    public ReliefEvent(Kind kind, String message) {
        if (kind == null) throw new IllegalArgumentException("Event kind is required.");
        if (message == null || message.trim().isEmpty())
            throw new IllegalArgumentException("Event message is required.");
        this.kind = kind;
        this.message = message.trim();
    }

    public Kind getKind() { return kind; }
    public String getMessage() { return message; }

    @Override public String toString() { return kind + ": " + message; }
}
