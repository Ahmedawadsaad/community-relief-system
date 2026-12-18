package relief.delivery;

public class RetryDeliveryCommand implements DispatchCommand {
    private DeliveryService service;
    private long deliveryId;

    public RetryDeliveryCommand(DeliveryService service, long deliveryId) {
        this.service = service;
        this.deliveryId = deliveryId;
    }

    @Override
    public String describe() {
        return "Retry delivery #" + deliveryId;
    }

    @Override
    public void execute() {
        service.retry(deliveryId);
    }
}
