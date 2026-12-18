package relief.delivery;

import relief.dispatch.Volunteer;

public class PendingState extends BaseDeliveryState {
    @Override
    public String getName() {
        return "Pending";
    }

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
