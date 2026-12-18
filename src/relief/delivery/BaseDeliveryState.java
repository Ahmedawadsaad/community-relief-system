package relief.delivery;

import relief.dispatch.Volunteer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class BaseDeliveryState implements DeliveryState {
    private IllegalStateException invalid(String action) {
        return new IllegalStateException("Cannot " + action + " a delivery in the " + getName() + " state.");
    }

    @Override
    public boolean isFinal() {
        return false;
    }

    @Override
    public void assignTo(Delivery delivery, Volunteer volunteer) {
        throw invalid("assign");
    }

    @Override
    public void schedulePickup(Delivery delivery, String time) {
        throw invalid("schedule");
    }

    @Override
    public void confirmPickup(Delivery delivery) {
        throw invalid("confirm pickup for");
    }

    @Override
    public void confirmHandoff(Delivery delivery, String recipient) {
        throw invalid("confirm handoff for");
    }

    @Override
    public void reportFailure(Delivery delivery, String reason) {
        throw invalid("report failure for");
    }

    @Override
    public void retry(Delivery delivery) {
        throw invalid("retry");
    }

    @Override
    public void cancel(Delivery delivery, String reason) {
        throw invalid("cancel");
    }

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
