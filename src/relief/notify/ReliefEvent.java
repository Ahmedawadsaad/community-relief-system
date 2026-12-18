package relief.notify;

public class ReliefEvent {
    public enum Kind {
        REQUEST_SUBMITTED,
        REQUEST_PROCESSED,
        REQUEST_APPROVED,
        REQUEST_REJECTED,
        DONATION_RECEIVED,
        STOCK_ALLOCATED,
        STOCK_LOW,
        SHORTAGE_ESCALATED,
        VOLUNTEER_ASSIGNED,
        PICKUP_SCHEDULED,
        DELIVERY_DONE,
        DELIVERY_FAILED,
        DELIVERY_CANCELLED
    }

    private Kind kind;
    private String message;
    private Long partnerId;
    private Integer level;

    public ReliefEvent(Kind kind, String message) {
        this(kind, message, null, null);
    }

    public ReliefEvent(Kind kind, String message, Long partnerId, Integer level) {
        if (kind == null) {
            throw new IllegalArgumentException("Event kind is required.");
        }
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Event message is required.");
        }
        this.kind = kind;
        this.message = message.trim();
        this.partnerId = partnerId;
        this.level = level;
    }

    public Kind getKind() {
        return kind;
    }

    public String getMessage() {
        return message;
    }

    public Long getPartnerId() {
        return partnerId;
    }

    public Integer getLevel() {
        return level;
    }

    @Override
    public String toString() {
        return kind + ": " + message;
    }
}
