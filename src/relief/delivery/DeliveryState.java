package relief.delivery;

import relief.dispatch.Volunteer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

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
            case "Pending": return new PendingState();
            case "Assigned": return new AssignedState();
            case "Pickup Scheduled": return new ScheduledState();
            case "Picked Up": return new PickedUpState();
            case "Delivered": return new DeliveredState();
            case "Failed": return new FailedState();
            case "Cancelled": return new CancelledState();
            default: throw new IllegalArgumentException("Unknown delivery state: " + name);
        }
    }
}

abstract class BaseDeliveryState implements DeliveryState {
    private IllegalStateException invalid(String action) {
        return new IllegalStateException(
            "Cannot " + action + " a delivery in the " + getName() + " state.");
    }

    @Override public boolean isFinal() { return false; }

    @Override public void assignTo(Delivery delivery, Volunteer volunteer) { throw invalid("assign"); }

    @Override public void schedulePickup(Delivery delivery, String time) { throw invalid("schedule"); }

    @Override public void confirmPickup(Delivery delivery) { throw invalid("confirm pickup for"); }

    @Override public void confirmHandoff(Delivery delivery, String recipient) { throw invalid("confirm handoff for"); }

    @Override public void reportFailure(Delivery delivery, String reason) { throw invalid("report failure for"); }

    @Override public void retry(Delivery delivery) { throw invalid("retry"); }

    @Override public void cancel(Delivery delivery, String reason) { throw invalid("cancel"); }

    protected void releaseVolunteer(Delivery delivery) {
        Volunteer volunteer = delivery.getVolunteer();
        if (volunteer != null) {
            volunteer.setAvailable(true);
        }
    }

    protected void cancelAndRelease(Delivery delivery, String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("A cancellation reason is required.");
        }
        releaseVolunteer(delivery);
        delivery.setNote("Cancelled: " + reason.trim());
        delivery.setState(new CancelledState());
    }

    protected String checkTime(String time) {
        try {
            LocalDateTime.parse(time.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            return time.trim();
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Pickup time must look like 2026-12-20 10:30");
        }
    }
}

final class PendingState extends BaseDeliveryState {
    @Override public String getName() { return "Pending"; }

    @Override
    public void assignTo(Delivery delivery, Volunteer volunteer) {
        if (volunteer == null) {
            throw new IllegalArgumentException("Volunteer is required.");
        }
        if (!volunteer.isAvailable()) {
            throw new IllegalStateException(volunteer.getName() + " is not available.");
        }
        delivery.setVolunteer(volunteer);
        volunteer.setAvailable(false);
        delivery.setState(new AssignedState());
    }

    @Override
    public void cancel(Delivery delivery, String reason) {
        cancelAndRelease(delivery, reason);
    }
}

final class AssignedState extends BaseDeliveryState {
    @Override public String getName() { return "Assigned"; }

    @Override
    public void schedulePickup(Delivery delivery, String time) {
        delivery.setPickupTime(checkTime(time));
        delivery.setState(new ScheduledState());
    }

    @Override
    public void cancel(Delivery delivery, String reason) {
        cancelAndRelease(delivery, reason);
    }
}

final class ScheduledState extends BaseDeliveryState {
    @Override public String getName() { return "Pickup Scheduled"; }

    @Override
    public void schedulePickup(Delivery delivery, String time) {
        delivery.setPickupTime(checkTime(time));
    }

    @Override
    public void confirmPickup(Delivery delivery) {
        delivery.setState(new PickedUpState());
    }

    @Override
    public void cancel(Delivery delivery, String reason) {
        cancelAndRelease(delivery, reason);
    }
}

final class PickedUpState extends BaseDeliveryState {
    @Override public String getName() { return "Picked Up"; }

    @Override
    public void confirmHandoff(Delivery delivery, String recipient) {
        if (recipient == null || recipient.trim().isEmpty()) {
            throw new IllegalArgumentException("Recipient name is required to confirm the handoff.");
        }
        releaseVolunteer(delivery);
        delivery.setNote("Handed to " + recipient.trim());
        delivery.setState(new DeliveredState());
    }

    @Override
    public void reportFailure(Delivery delivery, String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("A failure reason is required.");
        }
        releaseVolunteer(delivery);
        delivery.setNote("Failed: " + reason.trim());
        delivery.setState(new FailedState());
    }
}

final class FailedState extends BaseDeliveryState {
    @Override public String getName() { return "Failed"; }

    @Override
    public void retry(Delivery delivery) {
        delivery.setVolunteer(null);
        delivery.setPickupTime("");
        delivery.addAttempt();
        delivery.setState(new PendingState());
    }

    @Override
    public void cancel(Delivery delivery, String reason) {
        cancelAndRelease(delivery, reason);
    }
}

final class DeliveredState extends BaseDeliveryState {
    @Override public String getName() { return "Delivered"; }
    @Override public boolean isFinal() { return true; }
}

final class CancelledState extends BaseDeliveryState {
    @Override public String getName() { return "Cancelled"; }
    @Override public boolean isFinal() { return true; }
}
