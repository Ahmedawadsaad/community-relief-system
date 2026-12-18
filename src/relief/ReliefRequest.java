package relief;

import relief.dispatch.Skill;
import relief.dispatch.Urgency;

public abstract class ReliefRequest {
    public enum Type {
        FOOD, HYGIENE, SHELTER, MEDICAL
    }

    public enum Status {
        SUBMITTED, APPROVED, REJECTED, PARTIALLY_ALLOCATED, ALLOCATED, DELIVERED, PROCESSED
    }

    private long id;
    private Long partnerId;
    private String beneficiary;
    private String details;
    private Urgency urgency;
    private int householdSize;
    private String itemName;
    private int quantity;
    private Status status;
    private int allocated;
    private String reason;
    private String createdAt;

    public ReliefRequest(long id, RequestData data, Status status, int allocated, String reason, String createdAt) {
        this.id = id;
        this.partnerId = data.getPartnerId();
        this.beneficiary = data.getBeneficiary();
        this.details = data.getDetails();
        this.urgency = data.getUrgency();
        this.householdSize = data.getHouseholdSize();
        this.itemName = data.getItemName();
        this.quantity = data.getQuantity();
        this.status = status;
        this.allocated = allocated;
        this.reason = reason;
        this.createdAt = createdAt;
    }

    public abstract Type type();

    public abstract Skill requiredSkill();

    public abstract String defaultItem();

    public abstract int maxUnitsPerPerson();

    public int outstanding() {
        if (allocated >= quantity) {
            return 0;
        }
        return quantity - allocated;
    }

    public boolean isOpenForAllocation() {
        if (status == Status.APPROVED || status == Status.PARTIALLY_ALLOCATED) {
            return outstanding() > 0;
        }
        return false;
    }

    public long getId() {
        return id;
    }

    public Long getPartnerId() {
        return partnerId;
    }

    public String getBeneficiary() {
        return beneficiary;
    }

    public String getDetails() {
        return details;
    }

    public Urgency getUrgency() {
        return urgency;
    }

    public int getHouseholdSize() {
        return householdSize;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public Status getStatus() {
        return status;
    }

    public int getAllocated() {
        return allocated;
    }

    public String getReason() {
        return reason;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
