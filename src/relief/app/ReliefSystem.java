package relief.app;

import relief.InventoryRepository;
import relief.InventoryService;
import relief.ReliefRequestFacade;
import relief.allocation.AllocationService;
import relief.audit.AuditLog;
import relief.data.Database;
import relief.delivery.DeliveryRepository;
import relief.delivery.DeliveryService;
import relief.donations.DonationRepository;
import relief.donations.DonationService;
import relief.kits.KitRepository;
import relief.kits.KitService;
import relief.notify.EventStore;
import relief.notify.PartnerNotifier;
import relief.notify.ReliefEvent;
import relief.notify.ReliefEventPublisher;
import relief.notify.ReportService;
import relief.notify.ShortageEscalator;
import relief.people.PeopleRepository;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Arrays;

public final class ReliefSystem {

    public final ReliefEventPublisher publisher = new ReliefEventPublisher();
    public final PartnerNotifier partnerNotifier;
    public final ShortageEscalator escalator = new ShortageEscalator(5);
    public final EventStore eventStore;
    public final PeopleRepository people;
    public final ReliefRequestFacade requests;
    public final InventoryService inventory;
    public final DonationService donations;
    public final KitService kits;
    public final DeliveryService deliveries;
    public final AllocationService allocation;
    public final AuditLog audit;
    public final ReportService reports;

    public ReliefSystem(Path file) throws SQLException {
        Database db = new Database(file);

        partnerNotifier = new PartnerNotifier(Arrays.asList(
            ReliefEvent.Kind.REQUEST_SUBMITTED, ReliefEvent.Kind.REQUEST_APPROVED,
            ReliefEvent.Kind.REQUEST_REJECTED, ReliefEvent.Kind.REQUEST_PROCESSED,
            ReliefEvent.Kind.DONATION_RECEIVED, ReliefEvent.Kind.STOCK_ALLOCATED,
            ReliefEvent.Kind.VOLUNTEER_ASSIGNED, ReliefEvent.Kind.PICKUP_SCHEDULED,
            ReliefEvent.Kind.DELIVERY_DONE, ReliefEvent.Kind.DELIVERY_FAILED,
            ReliefEvent.Kind.DELIVERY_CANCELLED));
        eventStore = new EventStore(db);
        publisher.subscribe(partnerNotifier);
        publisher.subscribe(escalator);
        publisher.subscribe(eventStore);

        people = new PeopleRepository(db);
        requests = new ReliefRequestFacade(file, publisher, people);
        inventory = new InventoryService(new InventoryRepository(file), publisher, 5);
        donations = new DonationService(new DonationRepository(file), inventory, publisher);
        kits = new KitService(new KitRepository(db), inventory);
        deliveries = new DeliveryService(new DeliveryRepository(db, people), people, requests, inventory, publisher);
        allocation = new AllocationService(requests, inventory, deliveries, publisher);
        audit = new AuditLog(db);
        reports = new ReportService(inventory, requests, publisher, partnerNotifier, escalator);
        reports.connect(deliveries, donations, eventStore);
    }
}
