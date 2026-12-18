package relief.delivery;

public class ScheduledState extends BaseDeliveryState {
    @Override
    public String getName() {
        return "Pickup Scheduled";
    }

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
