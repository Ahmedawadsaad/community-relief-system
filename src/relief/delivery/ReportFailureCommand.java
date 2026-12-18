package relief.delivery;

public class ReportFailureCommand implements DispatchCommand {
    private DeliveryService service;
    private long deliveryId;
    private String reason;

    public ReportFailureCommand(DeliveryService service, long deliveryId, String reason) {
        this.service = service;
        this.deliveryId = deliveryId;
        this.reason = reason;
    }

    @Override
    public String describe() {
        return "Report failure of delivery #" + deliveryId + ": " + reason;
    }

    @Override
    public void execute() {
        service.reportFailure(deliveryId, reason);
    }
}
