package relief.delivery;

import relief.dispatch.Volunteer;

public class Delivery {
    private long id;
    private long requestId;
    private Long partnerId;
    private long itemId;
    private String itemName;
    private int quantity;
    private DeliveryState state;
    private Volunteer volunteer;
    private String pickupTime = "";
    private String note = "";
    private int attempts;

    public Delivery(long id, long requestId, Long partnerId, long itemId, String itemName, int quantity) {
        if (id <= 0 || requestId <= 0) {
            throw new IllegalArgumentException("IDs must be positive.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        this.id = id;
        this.requestId = requestId;
        this.partnerId = partnerId;
        this.itemId = itemId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.state = new PendingState();
        this.attempts = 1;
    }

    public void assignTo(Volunteer volunteer) {
        state.assignTo(this, volunteer);
    }

    public void schedulePickup(String time) {
        state.schedulePickup(this, time);
    }

    public void confirmPickup() {
        state.confirmPickup(this);
    }

    public void confirmHandoff(String recipient) {
        state.confirmHandoff(this, recipient);
    }

    public void reportFailure(String reason) {
        state.reportFailure(this, reason);
    }

    public void retry() {
        state.retry(this);
    }

    public void cancel(String reason) {
        state.cancel(this, reason);
    }

    public long getId() {
        return id;
    }

    public long getRequestId() {
        return requestId;
    }

    public Long getPartnerId() {
        return partnerId;
    }

    public long getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getStatus() {
        return state.getName();
    }

    public Volunteer getVolunteer() {
        return volunteer;
    }

    public String getPickupTime() {
        return pickupTime;
    }

    public String getNote() {
        return note;
    }

    public int getAttempts() {
        return attempts;
    }

    void setState(DeliveryState state) {
        this.state = state;
    }

    void setVolunteer(Volunteer volunteer) {
        this.volunteer = volunteer;
    }

    void setPickupTime(String pickupTime) {
        this.pickupTime = pickupTime;
    }

    void setNote(String note) {
        this.note = note;
    }

    void addAttempt() {
        attempts++;
    }

    void restore(String stateName, Volunteer volunteer, String pickupTime, String note, int attempts) {
        this.state = DeliveryState.fromName(stateName);
        this.volunteer = volunteer;
        this.pickupTime = pickupTime;
        this.note = note;
        this.attempts = attempts;
    }
}
