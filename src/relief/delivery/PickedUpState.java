package relief.delivery;

public class PickedUpState extends BaseDeliveryState {
    @Override
    public String getName() {
        return "Picked Up";
    }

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
