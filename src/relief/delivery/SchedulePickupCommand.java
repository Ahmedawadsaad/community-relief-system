package relief.delivery;

public class SchedulePickupCommand implements DispatchCommand {
    private final DeliveryService service;
    private final long deliveryId;
    private final String time;

    public SchedulePickupCommand(DeliveryService service, long deliveryId, String time) {
        this.service = service;
        this.deliveryId = deliveryId;
        this.time = time;
    }

    @Override public String describe() { return "Schedule pickup of delivery #" + deliveryId + " at " + time; }

    @Override public void execute() { service.schedulePickup(deliveryId, time); }
}
