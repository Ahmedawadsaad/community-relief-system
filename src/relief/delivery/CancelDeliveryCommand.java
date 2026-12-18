package relief.delivery;

import java.sql.SQLException;

public class CancelDeliveryCommand implements DispatchCommand {
    private DeliveryService service;
    private long deliveryId;
    private String reason;

    public CancelDeliveryCommand(DeliveryService service, long deliveryId, String reason) {
        this.service = service;
        this.deliveryId = deliveryId;
        this.reason = reason;
    }

    @Override
    public String describe() {
        return "Cancel delivery #" + deliveryId + ": " + reason;
    }

    @Override
    public void execute() throws SQLException {
        service.cancel(deliveryId, reason);
    }
}
