package relief.delivery;

public class AssignedState extends BaseDeliveryState {
    @Override
    public String getName() {
        return "Assigned";
    }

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
