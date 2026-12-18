package relief.app;

import relief.InventoryService;
import relief.ReliefRequest;
import relief.ReliefRequestFacade;
import relief.RequestData;
import relief.StockItem;
import relief.Warehouse;
import relief.allocation.AllocationPlan;
import relief.allocation.AllocationPolicy;
import relief.allocation.AllocationService;
import relief.audit.AuditEntry;
import relief.audit.AuditLog;
import relief.delivery.AssignVolunteerCommand;
import relief.delivery.CancelDeliveryCommand;
import relief.delivery.ConfirmHandoffCommand;
import relief.delivery.ConfirmPickupCommand;
import relief.delivery.Delivery;
import relief.delivery.DeliveryService;
import relief.delivery.DispatchCommand;
import relief.delivery.DispatchInvoker;
import relief.delivery.ReportFailureCommand;
import relief.delivery.RetryDeliveryCommand;
import relief.delivery.SchedulePickupCommand;
import relief.dispatch.DispatchRequest;
import relief.dispatch.MatchingStrategy;
import relief.dispatch.Skill;
import relief.dispatch.Volunteer;
import relief.donations.Donation;
import relief.donations.DonationService;
import relief.intake.PartnerRecordSources;
import relief.kits.KitDefinition;
import relief.kits.KitService;
import relief.notify.ReportService;
import relief.people.DutyRole;
import relief.people.PartnerOrganization;
import relief.people.PeopleRepository;
import relief.people.Role;
import relief.people.UserAccount;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ReliefCoordinator implements ReliefOperations {
    private PeopleRepository people;
    private ReliefRequestFacade requests;
    private DonationService donations;
    private InventoryService inventory;
    private KitService kits;
    private AllocationService allocation;
    private DeliveryService deliveries;
    private DispatchInvoker invoker;
    private AuditLog audit;
    private ReportService reports;
    private String actor = "system";

    public ReliefCoordinator(ReliefSystem system) {
        this.people = system.getPeople();
        this.requests = system.getRequests();
        this.donations = system.getDonations();
        this.inventory = system.getInventory();
        this.kits = system.getKits();
        this.allocation = system.getAllocation();
        this.deliveries = system.getDeliveries();
        this.audit = system.getAudit();
        this.reports = system.getReports();
        this.invoker = new DispatchInvoker(system.getAudit());
    }

    public void setActor(String actor) {
        this.actor = actor;
    }

    @Override
    public List<PartnerOrganization> listPartners() {
        return people.listPartners();
    }

    @Override
    public long addPartner(String name, String contact, PartnerOrganization.RecordFormat format) {
        long id = people.addPartner(name, contact, format);
        audit.record(actor, "Added partner " + name, "DONE");
        return id;
    }

    @Override
    public void setPartnerActive(long partnerId, boolean active) {
        people.setPartnerActive(partnerId, active);
        if (active) {
            audit.record(actor, "Activated partner #" + partnerId, "DONE");
        } else {
            audit.record(actor, "Deactivated partner #" + partnerId, "DONE");
        }
    }

    @Override
    public List<Volunteer> listVolunteers() {
        return people.listVolunteers();
    }

    @Override
    public Volunteer registerVolunteer(String name, Set<Skill> skills, Set<DutyRole> duties, String availability) {
        Volunteer volunteer = people.addVolunteer(name, skills, duties, availability);
        audit.record(actor, "Registered volunteer " + volunteer.getName() + " (" + volunteer.getId() + ")", "DONE");
        return volunteer;
    }

    @Override
    public void updateVolunteer(String volunteerId, Set<DutyRole> duties, String availability) {
        people.updateVolunteerProfile(volunteerId, duties, availability);
        audit.record(actor, "Updated duties of " + volunteerId + " to " + duties, "DONE");
    }

    @Override
    public void setVolunteerAvailable(String volunteerId, boolean available) {
        people.setVolunteerAvailable(volunteerId, available);
    }

    @Override
    public List<UserAccount> listAccounts() {
        return people.listAccounts();
    }

    @Override
    public long addAccount(String username, String displayName, Role role, Long partnerId, String volunteerId) {
        long id = people.addAccount(username, displayName, role, partnerId, volunteerId);
        audit.record(actor, "Created account " + username + " as " + role.label(), "DONE");
        return id;
    }

    @Override
    public List<Donation> listDonations() throws Exception {
        return donations.getAllDonations();
    }

    @Override
    public Donation recordDonation(String donor, String item, int quantity, String expirationDate) throws Exception {
        return donations.registerDonation(donor, item, quantity, expirationDate);
    }

    @Override
    public void verifyDonation(long donationId) throws Exception {
        donations.verifyDonation(donations.findDonation(donationId));
        audit.record(actor, "Verified donation #" + donationId + " into stock", "DONE");
    }

    @Override
    public void rejectDonation(long donationId) throws Exception {
        donations.rejectDonation(donations.findDonation(donationId));
        audit.record(actor, "Rejected donation #" + donationId, "DONE");
    }

    @Override
    public List<Warehouse> listWarehouses() {
        return inventory.getAllWarehouses();
    }

    @Override
    public List<StockItem> listStock() {
        return inventory.listStockItems();
    }

    @Override
    public void addStockItem(String warehouse, String section, String location, String item, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        long id = inventory.findOrCreateItemIn(warehouse, section, location, item);
        if (quantity > 0) {
            inventory.releaseStock(id, quantity);
        }
    }

    @Override
    public void adjustStock(long itemId, int newQuantity) {
        inventory.updateStock(itemId, newQuantity);
        audit.record(actor, "Set stock of " + inventory.getItemName(itemId) + " to " + newQuantity, "DONE");
    }

    @Override
    public List<KitDefinition> listKits() {
        return kits.listKits();
    }

    @Override
    public void defineKit(KitDefinition kit) {
        kits.defineKit(kit);
    }

    @Override
    public KitDefinition duplicateKit(String sourceName, String newName) {
        return kits.duplicateKit(sourceName, newName);
    }

    @Override
    public void assembleKits(String kitName, int count) {
        kits.assembleKits(kitName, count);
        audit.record(actor, "Assembled " + count + " x " + kitName, "DONE");
    }

    @Override
    public List<ReliefRequest> listRequests() throws Exception {
        return requests.listRequests();
    }

    @Override
    public ReliefRequest submitRequest(ReliefRequest.Type type, RequestData data) throws Exception {
        return requests.submitRequest(type, data);
    }

    @Override
    public List<String> importPartnerRecords(long partnerId, String text) throws Exception {
        PartnerOrganization partner = people.findPartner(partnerId);
        if (partner == null) {
            throw new IllegalArgumentException("Partner not found.");
        }
        List<String> result = requests.importRequests(PartnerRecordSources.forFormat(partner.getFormat(), text), partnerId);
        audit.record(actor, "Imported " + partner.getFormat() + " records from " + partner.getName(), result.size() + " record(s)");
        return result;
    }

    @Override
    public String verifyRequest(long requestId) throws Exception {
        return requests.verifyRequest(requestId);
    }

    @Override
    public void approveRequest(long requestId) throws Exception {
        try {
            requests.approveRequest(requestId);
            audit.record(actor, "Approve request #" + requestId, "DONE");
        } catch (IllegalArgumentException e) {
            audit.record(actor, "Approve request #" + requestId, "REFUSED: " + e.getMessage());
            throw e;
        }
    }

    @Override
    public void rejectRequest(long requestId, String reason) throws Exception {
        requests.rejectRequest(requestId, reason);
        audit.record(actor, "Reject request #" + requestId + ": " + reason, "DONE");
    }

    @Override
    public List<AllocationPlan> previewAllocation(AllocationPolicy policy) throws Exception {
        return allocation.preview(policy);
    }

    @Override
    public List<String> commitAllocation(AllocationPolicy policy) throws Exception {
        List<String> result = allocation.commit(policy);
        audit.record(actor, "Allocated stock using " + policy.getName(), result.size() + " line(s)");
        return result;
    }

    @Override
    public List<Delivery> listDeliveries() {
        return deliveries.listDeliveries();
    }

    @Override
    public List<String> autoAssign(MatchingStrategy strategy) throws Exception {
        List<String> result = new ArrayList<>();
        Map<DispatchRequest, Volunteer> matches = deliveries.suggestVolunteers(strategy);
        for (DispatchRequest request : matches.keySet()) {
            Volunteer volunteer = matches.get(request);
            long deliveryId = Long.parseLong(request.getRequestId());
            run(new AssignVolunteerCommand(deliveries, deliveryId, volunteer.getId()));
            result.add("Delivery #" + deliveryId + " -> " + volunteer.getName());
        }
        if (result.isEmpty()) {
            result.add("No pending delivery could be matched to an available volunteer.");
        }
        return result;
    }

    @Override
    public void assignVolunteer(long deliveryId, String volunteerId) throws Exception {
        run(new AssignVolunteerCommand(deliveries, deliveryId, volunteerId));
    }

    @Override
    public void schedulePickup(long deliveryId, String time) throws Exception {
        run(new SchedulePickupCommand(deliveries, deliveryId, time));
    }

    @Override
    public void confirmPickup(long deliveryId) throws Exception {
        run(new ConfirmPickupCommand(deliveries, deliveryId));
    }

    @Override
    public void confirmHandoff(long deliveryId, String recipient) throws Exception {
        run(new ConfirmHandoffCommand(deliveries, deliveryId, recipient));
    }

    @Override
    public void reportFailure(long deliveryId, String reason) throws Exception {
        run(new ReportFailureCommand(deliveries, deliveryId, reason));
    }

    @Override
    public void retryDelivery(long deliveryId) throws Exception {
        run(new RetryDeliveryCommand(deliveries, deliveryId));
    }

    @Override
    public void cancelDelivery(long deliveryId, String reason) throws Exception {
        run(new CancelDeliveryCommand(deliveries, deliveryId, reason));
    }

    @Override
    public List<AuditEntry> auditLog() {
        return audit.list();
    }

    @Override
    public String operationsReport() throws Exception {
        return reports.operationsReport();
    }

    @Override
    public String notifications() {
        return reports.eventLogReport(null);
    }

    public String notificationsFor(long partnerId) {
        return reports.eventLogReport(partnerId);
    }

    private void run(DispatchCommand command) throws Exception {
        invoker.run(command, actor);
    }
}
