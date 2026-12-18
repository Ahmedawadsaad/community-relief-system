package relief.delivery;

import java.sql.SQLException;

public class CancelDeliveryCommand implements DispatchCommand {
    private final DeliveryService service;
    private final long deliveryId;
    private final String reason;

    public CancelDeliveryCommand(DeliveryService service, long deliveryId, String reason) {
        this.service = service;
        this.deliveryId = deliveryId;
        this.reason = reason;
    }

    @Override public String describe() { return "Cancel delivery #" + deliveryId + ": " + reason; }

    @Override public void execute() throws SQLException { service.cancel(deliveryId, reason); }
}
