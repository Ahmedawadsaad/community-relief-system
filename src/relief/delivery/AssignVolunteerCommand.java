package relief.delivery;

public class AssignVolunteerCommand implements DispatchCommand {
    private DeliveryService service;
    private long deliveryId;
    private String volunteerId;

    public AssignVolunteerCommand(DeliveryService service, long deliveryId, String volunteerId) {
        this.service = service;
        this.deliveryId = deliveryId;
        this.volunteerId = volunteerId;
    }

    @Override
    public String describe() {
        return "Assign volunteer " + volunteerId + " to delivery #" + deliveryId;
    }

    @Override
    public void execute() {
        service.assign(deliveryId, volunteerId);
    }
}
