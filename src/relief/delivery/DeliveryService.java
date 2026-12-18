package relief.delivery;

import relief.InventoryService;
import relief.ReliefRequest;
import relief.ReliefRequestFacade;
import relief.dispatch.DispatchRequest;
import relief.dispatch.MatchingStrategy;
import relief.dispatch.Volunteer;
import relief.dispatch.VolunteerMatchingService;
import relief.notify.ReliefEvent;
import relief.notify.ReliefEventPublisher;
import relief.people.DutyRole;
import relief.people.PeopleRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

public class DeliveryService {
    private DeliveryRepository repository;
    private PeopleRepository people;
    private ReliefRequestFacade requests;
    private InventoryService inventory;
    private ReliefEventPublisher publisher;

    public DeliveryService(DeliveryRepository repository, PeopleRepository people,
                           ReliefRequestFacade requests, InventoryService inventory,
                           ReliefEventPublisher publisher) {
        this.repository = repository;
        this.people = people;
        this.requests = requests;
        this.inventory = inventory;
        this.publisher = publisher;
    }

    public Delivery createDelivery(ReliefRequest request, long itemId, int quantity) {
        return repository.create(request.getId(), request.getPartnerId(), itemId, request.getItemName(), quantity);
    }

    public List<Delivery> listDeliveries() {
        return repository.list();
    }

    public Delivery find(long id) {
        return repository.find(id);
    }

    public void assign(long deliveryId, String volunteerId) {
        Volunteer volunteer = people.findVolunteer(volunteerId);
        if (!volunteer.hasDuty(DutyRole.DISPATCH)) {
            throw new IllegalArgumentException(volunteer.getName() + " does not have the DISPATCH duty.");
        }
        Delivery delivery = repository.find(deliveryId);
        delivery.assignTo(volunteer);
        repository.save(delivery);
        publish(ReliefEvent.Kind.VOLUNTEER_ASSIGNED, delivery, volunteer.getName() + " will deliver " + describe(delivery));
    }

    public void schedulePickup(long deliveryId, String time) {
        Delivery delivery = repository.find(deliveryId);
        delivery.schedulePickup(time);
        repository.save(delivery);
        publish(ReliefEvent.Kind.PICKUP_SCHEDULED, delivery, "Pickup for " + describe(delivery) + " at " + delivery.getPickupTime());
    }

    public void confirmPickup(long deliveryId) {
        Delivery delivery = repository.find(deliveryId);
        delivery.confirmPickup();
        repository.save(delivery);
    }

    public void confirmHandoff(long deliveryId, String recipient) throws SQLException {
        Delivery delivery = repository.find(deliveryId);
        delivery.confirmHandoff(recipient);
        repository.save(delivery);
        publish(ReliefEvent.Kind.DELIVERY_DONE, delivery, describe(delivery) + " handed to " + recipient.trim());
        closeRequestIfDone(delivery.getRequestId());
    }

    public void reportFailure(long deliveryId, String reason) {
        Delivery delivery = repository.find(deliveryId);
        delivery.reportFailure(reason);
        repository.save(delivery);
        publish(ReliefEvent.Kind.DELIVERY_FAILED, delivery, describe(delivery) + " failed: " + reason.trim());
    }

    public void retry(long deliveryId) {
        Delivery delivery = repository.find(deliveryId);
        delivery.retry();
        repository.save(delivery);
    }

    public void cancel(long deliveryId, String reason) throws SQLException {
        Delivery delivery = repository.find(deliveryId);
        delivery.cancel(reason);
        repository.save(delivery);
        inventory.releaseStock(delivery.getItemId(), delivery.getQuantity());
        requests.addAllocated(delivery.getRequestId(), -delivery.getQuantity());
        publish(ReliefEvent.Kind.DELIVERY_CANCELLED, delivery,
            describe(delivery) + " cancelled, stock returned to inventory: " + reason.trim());
    }

    public Map<DispatchRequest, Volunteer> suggestVolunteers(MatchingStrategy strategy) throws SQLException {
        List<Volunteer> candidates = new ArrayList<>();
        for (Volunteer volunteer : people.listVolunteers()) {
            if (volunteer.isAvailable() && volunteer.hasDuty(DutyRole.DISPATCH)) {
                candidates.add(volunteer);
            }
        }

        List<DispatchRequest> pending = new ArrayList<>();
        for (Delivery delivery : repository.list()) {
            if (!delivery.getStatus().equals("Pending")) {
                continue;
            }
            ReliefRequest request = requests.findRequest(delivery.getRequestId());
            pending.add(new DispatchRequest(String.valueOf(delivery.getId()), describe(delivery),
                EnumSet.of(request.requiredSkill()), request.getUrgency()));
        }

        VolunteerMatchingService matching = new VolunteerMatchingService(strategy);
        return matching.assignVolunteers(candidates, pending);
    }

    private void closeRequestIfDone(long requestId) throws SQLException {
        ReliefRequest request = requests.findRequest(requestId);
        if (request.getStatus() != ReliefRequest.Status.ALLOCATED) {
            return;
        }
        for (Delivery delivery : repository.list()) {
            if (delivery.getRequestId() == requestId && !delivery.getStatus().equals("Delivered")
                    && !delivery.getStatus().equals("Cancelled")) {
                return;
            }
        }
        requests.markDelivered(requestId);
    }

    private String describe(Delivery delivery) {
        return "delivery #" + delivery.getId() + " (" + delivery.getQuantity() + " x " + delivery.getItemName()
            + " for request #" + delivery.getRequestId() + ")";
    }

    private void publish(ReliefEvent.Kind kind, Delivery delivery, String message) {
        if (publisher != null) {
            publisher.publish(new ReliefEvent(kind, message, delivery.getPartnerId(), null));
        }
    }
}
