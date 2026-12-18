package relief.delivery;

import java.sql.SQLException;

public class ConfirmHandoffCommand implements DispatchCommand {
    private DeliveryService service;
    private long deliveryId;
    private String recipient;

    public ConfirmHandoffCommand(DeliveryService service, long deliveryId, String recipient) {
        this.service = service;
        this.deliveryId = deliveryId;
        this.recipient = recipient;
    }

    @Override
    public String describe() {
        return "Confirm handoff of delivery #" + deliveryId + " to " + recipient;
    }

    @Override
    public void execute() throws SQLException {
        service.confirmHandoff(deliveryId, recipient);
    }
}
