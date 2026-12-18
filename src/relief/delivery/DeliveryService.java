package relief.delivery;

import relief.InventoryService;
import relief.ReliefRequest;
import relief.ReliefRequestFacade;
import relief.dispatch.DispatchRequest;
import relief.dispatch.MatchingEngine;
import relief.dispatch.MatchingResult;
import relief.dispatch.MatchingStrategy;
import relief.dispatch.Volunteer;
import relief.dispatch.VolunteerAssignment;
import relief.dispatch.VolunteerMatchingService;
import relief.notify.ReliefEvent;
import relief.notify.ReliefEventPublisher;
import relief.people.DutyRole;
import relief.people.PeopleRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class DeliveryService {

    private final DeliveryRepository repository;
    private final PeopleRepository people;
    private final ReliefRequestFacade requests;
    private final InventoryService inventory;
    private final ReliefEventPublisher publisher;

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
        return repository.create(request.id, request.partnerId, itemId, request.itemName, quantity);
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
        Delivery d = repository.find(deliveryId);
        d.assignTo(volunteer);
        repository.save(d);
        publish(ReliefEvent.Kind.VOLUNTEER_ASSIGNED, d,
            volunteer.getName() + " will deliver " + describe(d));
    }

    public void schedulePickup(long deliveryId, String time) {
        Delivery d = repository.find(deliveryId);
        d.schedulePickup(time);
        repository.save(d);
        publish(ReliefEvent.Kind.PICKUP_SCHEDULED, d, "Pickup for " + describe(d) + " at " + d.getPickupTime());
    }

    public void confirmPickup(long deliveryId) {
        Delivery d = repository.find(deliveryId);
        d.confirmPickup();
        repository.save(d);
    }

    public void confirmHandoff(long deliveryId, String recipient) throws SQLException {
        Delivery d = repository.find(deliveryId);
        d.confirmHandoff(recipient);
        repository.save(d);
        publish(ReliefEvent.Kind.DELIVERY_DONE, d, describe(d) + " handed to " + recipient.trim());
        closeRequestIfDone(d.getRequestId());
    }

    public void reportFailure(long deliveryId, String reason) {
        Delivery d = repository.find(deliveryId);
        d.reportFailure(reason);
        repository.save(d);
        publish(ReliefEvent.Kind.DELIVERY_FAILED, d, describe(d) + " failed: " + reason.trim());
    }

    public void retry(long deliveryId) {
        Delivery d = repository.find(deliveryId);
        d.retry();
        repository.save(d);
    }

    public void cancel(long deliveryId, String reason) throws SQLException {
        Delivery d = repository.find(deliveryId);
        d.cancel(reason);
        repository.save(d);
        inventory.releaseStock(d.getItemId(), d.getQuantity());
        requests.addAllocated(d.getRequestId(), -d.getQuantity());
        publish(ReliefEvent.Kind.DELIVERY_CANCELLED, d,
            describe(d) + " cancelled, stock returned to inventory: " + reason.trim());
    }

    public List<String[]> suggestVolunteers(MatchingStrategy strategy) throws SQLException {
        List<Volunteer> candidates = new ArrayList<>();
        for (Volunteer v : people.listVolunteers()) {
            if (v.isAvailable() && v.hasDuty(DutyRole.DISPATCH)) candidates.add(v);
        }

        List<DispatchRequest> pending = new ArrayList<>();
        for (Delivery d : repository.list()) {
            if (!d.getStatus().equals("Pending")) continue;
            ReliefRequest request = requests.findRequest(d.getRequestId());
            pending.add(new DispatchRequest(String.valueOf(d.getId()), describe(d),
                EnumSet.of(request.requiredSkill()), request.urgency));
        }

        MatchingEngine engine = new MatchingEngine(new VolunteerMatchingService(strategy));
        MatchingResult result = engine.runMatching(candidates, pending);

        List<String[]> pairs = new ArrayList<>();
        for (VolunteerAssignment a : engine.createAssignments(result)) {
            pairs.add(new String[]{a.getRequest().getRequestId(), a.getVolunteer().getId(), a.getVolunteer().getName()});
        }
        return pairs;
    }

    private void closeRequestIfDone(long requestId) throws SQLException {
        ReliefRequest request = requests.findRequest(requestId);
        if (request.status != ReliefRequest.Status.ALLOCATED) return;
        for (Delivery d : repository.list()) {
            if (d.getRequestId() == requestId && !d.getStatus().equals("Delivered")
                    && !d.getStatus().equals("Cancelled")) {
                return;
            }
        }
        requests.markDelivered(requestId);
    }

    private String describe(Delivery d) {
        return "delivery #" + d.getId() + " (" + d.getQuantity() + " x " + d.getItemName()
            + " for request #" + d.getRequestId() + ")";
    }

    private void publish(ReliefEvent.Kind kind, Delivery d, String message) {
        if (publisher != null) {
            publisher.publish(new ReliefEvent(kind, message, d.getPartnerId(), null));
        }
    }
}
