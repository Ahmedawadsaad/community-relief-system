package relief.delivery;

public class FailedState extends BaseDeliveryState {
    @Override
    public String getName() {
        return "Failed";
    }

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
