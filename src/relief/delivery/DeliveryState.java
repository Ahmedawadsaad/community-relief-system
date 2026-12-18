package relief.delivery;

import relief.dispatch.Volunteer;

public interface DeliveryState {
    String getName();

    boolean isFinal();

    void assignTo(Delivery delivery, Volunteer volunteer);

    void schedulePickup(Delivery delivery, String time);

    void confirmPickup(Delivery delivery);

    void confirmHandoff(Delivery delivery, String recipient);

    void reportFailure(Delivery delivery, String reason);

    void retry(Delivery delivery);

    void cancel(Delivery delivery, String reason);

    static DeliveryState fromName(String name) {
        switch (name) {
            case "Pending":
                return new PendingState();
            case "Assigned":
                return new AssignedState();
            case "Pickup Scheduled":
                return new ScheduledState();
            case "Picked Up":
                return new PickedUpState();
            case "Delivered":
                return new DeliveredState();
            case "Failed":
                return new FailedState();
            case "Cancelled":
                return new CancelledState();
            default:
                throw new IllegalArgumentException("Unknown delivery state: " + name);
        }
    }
}
