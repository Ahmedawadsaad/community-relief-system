package relief.app;

import relief.ReliefRequest;
import relief.RequestData;
import relief.StockItem;
import relief.Warehouse;
import relief.allocation.AllocationPlan;
import relief.allocation.AllocationPolicy;
import relief.audit.AuditEntry;
import relief.audit.AuditLog;
import relief.delivery.Delivery;
import relief.dispatch.MatchingStrategy;
import relief.dispatch.Skill;
import relief.dispatch.Volunteer;
import relief.donations.Donation;
import relief.kits.KitDefinition;
import relief.people.DutyRole;
import relief.people.PartnerOrganization;
import relief.people.Permission;
import relief.people.Role;
import relief.people.UserAccount;
import relief.people.UserSession;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class SecuredOperations implements ReliefOperations {
    private ReliefCoordinator real;
    private UserSession session;
    private AuditLog audit;

    public SecuredOperations(ReliefCoordinator real, UserSession session, AuditLog audit) {
        this.real = real;
        this.session = session;
        this.audit = audit;
        real.setActor(session.actorName());
    }

    private void require(Permission permission, String action) {
        if (!session.can(permission)) {
            audit.record(session.actorName(), action, "DENIED: missing " + permission);
            throw new SecurityException(session.account().getRole().label() + " accounts cannot " + action + ".");
        }
    }

    private Long ownPartner() {
        if (session.account().getRole() == Role.PARTNER_REP) {
            return session.account().getPartnerId();
        }
        return null;
    }

    private void requireOwnDelivery(long deliveryId, String action) {
        if (session.account().getRole() != Role.VOLUNTEER) {
            return;
        }
        for (Delivery delivery : real.listDeliveries()) {
            if (delivery.getId() == deliveryId) {
                if (delivery.getVolunteer() == null || !delivery.getVolunteer().getId().equals(session.account().getVolunteerId())) {
                    audit.record(session.actorName(), action + " #" + deliveryId, "DENIED: not their delivery");
                    throw new SecurityException("You can only update deliveries assigned to you.");
                }
                return;
            }
        }
    }

    @Override
    public List<PartnerOrganization> listPartners() {
        return real.listPartners();
    }

    @Override
    public long addPartner(String name, String contact, PartnerOrganization.RecordFormat format) {
        require(Permission.MANAGE_PEOPLE, "add partners");
        return real.addPartner(name, contact, format);
    }

    @Override
    public void setPartnerActive(long partnerId, boolean active) {
        require(Permission.MANAGE_PEOPLE, "change partners");
        real.setPartnerActive(partnerId, active);
    }

    @Override
    public List<Volunteer> listVolunteers() {
        return real.listVolunteers();
    }

    @Override
    public Volunteer registerVolunteer(String name, Set<Skill> skills, Set<DutyRole> duties, String availability) {
        require(Permission.MANAGE_PEOPLE, "register volunteers");
        return real.registerVolunteer(name, skills, duties, availability);
    }

    @Override
    public void updateVolunteer(String volunteerId, Set<DutyRole> duties, String availability) {
        require(Permission.MANAGE_PEOPLE, "assign volunteer duties");
        real.updateVolunteer(volunteerId, duties, availability);
    }

    @Override
    public void setVolunteerAvailable(String volunteerId, boolean available) {
        boolean self = volunteerId.equals(session.account().getVolunteerId());
        if (!self) {
            require(Permission.MANAGE_PEOPLE, "change another volunteer's availability");
        }
        real.setVolunteerAvailable(volunteerId, available);
    }

    @Override
    public List<UserAccount> listAccounts() {
        require(Permission.MANAGE_PEOPLE, "view accounts");
        return real.listAccounts();
    }

    @Override
    public long addAccount(String username, String displayName, Role role, Long partnerId, String volunteerId) {
        require(Permission.MANAGE_PEOPLE, "create accounts");
        return real.addAccount(username, displayName, role, partnerId, volunteerId);
    }

    @Override
    public List<Donation> listDonations() throws Exception {
        return real.listDonations();
    }

    @Override
    public Donation recordDonation(String donor, String item, int quantity, String expirationDate) throws Exception {
        require(Permission.RECORD_DONATION, "record donations");
        return real.recordDonation(donor, item, quantity, expirationDate);
    }

    @Override
    public void verifyDonation(long donationId) throws Exception {
        require(Permission.MANAGE_INVENTORY, "verify donations");
        real.verifyDonation(donationId);
    }

    @Override
    public void rejectDonation(long donationId) throws Exception {
        require(Permission.MANAGE_INVENTORY, "reject donations");
        real.rejectDonation(donationId);
    }

    @Override
    public List<Warehouse> listWarehouses() {
        return real.listWarehouses();
    }

    @Override
    public List<StockItem> listStock() {
        return real.listStock();
    }

    @Override
    public void addStockItem(String warehouse, String section, String location, String item, int quantity) {
        require(Permission.MANAGE_INVENTORY, "add stock");
        real.addStockItem(warehouse, section, location, item, quantity);
    }

    @Override
    public void adjustStock(long itemId, int newQuantity) {
        require(Permission.MANAGE_INVENTORY, "adjust stock");
        real.adjustStock(itemId, newQuantity);
    }

    @Override
    public List<KitDefinition> listKits() {
        return real.listKits();
    }

    @Override
    public void defineKit(KitDefinition kit) {
        require(Permission.MANAGE_INVENTORY, "define kits");
        real.defineKit(kit);
    }

    @Override
    public KitDefinition duplicateKit(String sourceName, String newName) {
        require(Permission.MANAGE_INVENTORY, "define kits");
        return real.duplicateKit(sourceName, newName);
    }

    @Override
    public void assembleKits(String kitName, int count) {
        require(Permission.MANAGE_INVENTORY, "assemble kits");
        real.assembleKits(kitName, count);
    }

    @Override
    public List<ReliefRequest> listRequests() throws Exception {
        Long partner = ownPartner();
        if (partner == null) {
            return real.listRequests();
        }
        List<ReliefRequest> own = new ArrayList<>();
        for (ReliefRequest request : real.listRequests()) {
            if (partner.equals(request.getPartnerId())) {
                own.add(request);
            }
        }
        return own;
    }

    @Override
    public ReliefRequest submitRequest(ReliefRequest.Type type, RequestData data) throws Exception {
        require(Permission.SUBMIT_REQUEST, "submit requests");
        Long partner = ownPartner();
        if (partner != null && !partner.equals(data.getPartnerId())) {
            throw new SecurityException("You can only submit requests for your own organization.");
        }
        return real.submitRequest(type, data);
    }

    @Override
    public List<String> importPartnerRecords(long partnerId, String text) throws Exception {
        require(Permission.SUBMIT_REQUEST, "import partner records");
        Long partner = ownPartner();
        if (partner != null && partner != partnerId) {
            throw new SecurityException("You can only import records for your own organization.");
        }
        return real.importPartnerRecords(partnerId, text);
    }

    @Override
    public String verifyRequest(long requestId) throws Exception {
        require(Permission.REVIEW_REQUEST, "verify requests");
        return real.verifyRequest(requestId);
    }

    @Override
    public void approveRequest(long requestId) throws Exception {
        require(Permission.REVIEW_REQUEST, "approve requests");
        real.approveRequest(requestId);
    }

    @Override
    public void rejectRequest(long requestId, String reason) throws Exception {
        require(Permission.REVIEW_REQUEST, "reject requests");
        real.rejectRequest(requestId, reason);
    }

    @Override
    public List<AllocationPlan> previewAllocation(AllocationPolicy policy) throws Exception {
        require(Permission.ALLOCATE_STOCK, "plan allocations");
        return real.previewAllocation(policy);
    }

    @Override
    public List<String> commitAllocation(AllocationPolicy policy) throws Exception {
        require(Permission.ALLOCATE_STOCK, "allocate stock");
        return real.commitAllocation(policy);
    }

    @Override
    public List<Delivery> listDeliveries() {
        List<Delivery> all = real.listDeliveries();
        if (session.account().getRole() == Role.VOLUNTEER) {
            List<Delivery> mine = new ArrayList<>();
            for (Delivery delivery : all) {
                if (delivery.getVolunteer() != null && delivery.getVolunteer().getId().equals(session.account().getVolunteerId())) {
                    mine.add(delivery);
                }
            }
            return mine;
        }
        Long partner = ownPartner();
        if (partner == null) {
            return all;
        }
        List<Delivery> own = new ArrayList<>();
        for (Delivery delivery : all) {
            if (partner.equals(delivery.getPartnerId())) {
                own.add(delivery);
            }
        }
        return own;
    }

    @Override
    public List<String> autoAssign(MatchingStrategy strategy) throws Exception {
        require(Permission.ASSIGN_DISPATCH, "assign volunteers");
        return real.autoAssign(strategy);
    }

    @Override
    public void assignVolunteer(long deliveryId, String volunteerId) throws Exception {
        require(Permission.ASSIGN_DISPATCH, "assign volunteers");
        real.assignVolunteer(deliveryId, volunteerId);
    }

    @Override
    public void schedulePickup(long deliveryId, String time) throws Exception {
        require(Permission.ASSIGN_DISPATCH, "schedule pickups");
        real.schedulePickup(deliveryId, time);
    }

    @Override
    public void confirmPickup(long deliveryId) throws Exception {
        require(Permission.UPDATE_DELIVERY, "confirm pickups");
        requireOwnDelivery(deliveryId, "Confirm pickup");
        real.confirmPickup(deliveryId);
    }

    @Override
    public void confirmHandoff(long deliveryId, String recipient) throws Exception {
        require(Permission.UPDATE_DELIVERY, "confirm handoffs");
        requireOwnDelivery(deliveryId, "Confirm handoff");
        real.confirmHandoff(deliveryId, recipient);
    }

    @Override
    public void reportFailure(long deliveryId, String reason) throws Exception {
        require(Permission.UPDATE_DELIVERY, "report failed deliveries");
        requireOwnDelivery(deliveryId, "Report failure");
        real.reportFailure(deliveryId, reason);
    }

    @Override
    public void retryDelivery(long deliveryId) throws Exception {
        require(Permission.ASSIGN_DISPATCH, "retry deliveries");
        real.retryDelivery(deliveryId);
    }

    @Override
    public void cancelDelivery(long deliveryId, String reason) throws Exception {
        require(Permission.ASSIGN_DISPATCH, "cancel deliveries");
        real.cancelDelivery(deliveryId, reason);
    }

    @Override
    public List<AuditEntry> auditLog() {
        require(Permission.ASSIGN_DISPATCH, "view the audit log");
        return real.auditLog();
    }

    @Override
    public String operationsReport() throws Exception {
        require(Permission.VIEW_REPORTS, "view reports");
        return real.operationsReport();
    }

    @Override
    public String notifications() {
        Long partner = ownPartner();
        if (partner == null) {
            return real.notifications();
        }
        return real.notificationsFor(partner);
    }
}
