package relief.app;

import relief.ReliefRequest;
import relief.RequestData;
import relief.StockItem;
import relief.Warehouse;
import relief.allocation.AllocationPlan;
import relief.allocation.AllocationPolicy;
import relief.audit.AuditEntry;
import relief.delivery.Delivery;
import relief.dispatch.MatchingStrategy;
import relief.dispatch.Skill;
import relief.dispatch.Volunteer;
import relief.donations.Donation;
import relief.kits.KitDefinition;
import relief.people.DutyRole;
import relief.people.PartnerOrganization;

import java.util.List;
import java.util.Set;

public interface ReliefOperations {
    List<PartnerOrganization> listPartners();
    long addPartner(String name, String contact, PartnerOrganization.RecordFormat format);
    void setPartnerActive(long partnerId, boolean active);

    List<Volunteer> listVolunteers();
    Volunteer registerVolunteer(String name, Set<Skill> skills, Set<DutyRole> duties, String availability);
    void updateVolunteer(String volunteerId, Set<DutyRole> duties, String availability);

    List<Donation> listDonations() throws Exception;
    Donation recordDonation(String donor, String item, int quantity, String expirationDate) throws Exception;
    void verifyDonation(long donationId) throws Exception;

    List<Warehouse> listWarehouses();
    List<StockItem> listStock();
    void adjustStock(long itemId, int newQuantity);

    List<KitDefinition> listKits();
    void defineKit(KitDefinition kit);
    KitDefinition duplicateKit(String sourceName, String newName);
    void assembleKits(String kitName, int count);

    List<ReliefRequest> listRequests() throws Exception;
    ReliefRequest submitRequest(ReliefRequest.Type type, RequestData data) throws Exception;
    List<String> importPartnerRecords(long partnerId, String text) throws Exception;
    void approveRequest(long requestId) throws Exception;
    void rejectRequest(long requestId, String reason) throws Exception;

    List<AllocationPlan> previewAllocation(AllocationPolicy policy) throws Exception;
    List<String> commitAllocation(AllocationPolicy policy) throws Exception;

    List<Delivery> listDeliveries();
    List<String> autoAssign(MatchingStrategy strategy) throws Exception;
    void schedulePickup(long deliveryId, String time) throws Exception;
    void confirmPickup(long deliveryId) throws Exception;
    void confirmHandoff(long deliveryId, String recipient) throws Exception;
    void reportFailure(long deliveryId, String reason) throws Exception;
    void retryDelivery(long deliveryId) throws Exception;
    void cancelDelivery(long deliveryId, String reason) throws Exception;

    List<AuditEntry> auditLog();
    String operationsReport() throws Exception;
    String notifications();
}
