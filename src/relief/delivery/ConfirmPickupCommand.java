package relief.delivery;

public class ConfirmPickupCommand implements DispatchCommand {
    private DeliveryService service;
    private long deliveryId;

    public ConfirmPickupCommand(DeliveryService service, long deliveryId) {
        this.service = service;
        this.deliveryId = deliveryId;
    }

    @Override
    public String describe() {
        return "Confirm pickup of delivery #" + deliveryId;
    }

    @Override
    public void execute() {
        service.confirmPickup(deliveryId);
    }
}
