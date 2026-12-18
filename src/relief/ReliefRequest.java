package relief;

import relief.dispatch.Skill;
import relief.dispatch.Urgency;

public abstract class ReliefRequest {
    public enum Type { FOOD, HYGIENE, SHELTER, MEDICAL }
    public enum Status { SUBMITTED, APPROVED, REJECTED, PARTIALLY_ALLOCATED, ALLOCATED, DELIVERED, PROCESSED }

    public final long id;
    public final String beneficiary, details;
    public final Status status;
    public final Long partnerId;
    public final Urgency urgency;
    public final int householdSize;
    public final String itemName;
    public final int quantity;
    public final int allocated;
    public final String reason;
    public final String createdAt;

    ReliefRequest(long id, String beneficiary, String details, Status status) {
        this(id, new RequestData(beneficiary, details), status, 0, "", "");
    }

    ReliefRequest(long id, RequestData data, Status status, int allocated, String reason, String createdAt) {
        this.id = id;
        this.beneficiary = data.beneficiary;
        this.details = data.details;
        this.status = status;
        this.partnerId = data.partnerId;
        this.urgency = data.urgency;
        this.householdSize = data.householdSize;
        this.itemName = data.itemName;
        this.quantity = data.quantity;
        this.allocated = allocated;
        this.reason = reason == null ? "" : reason;
        this.createdAt = createdAt == null ? "" : createdAt;
    }

    public abstract Type type();

    public abstract Skill requiredSkill();

    public abstract String defaultItem();

    public abstract int maxUnitsPerPerson();

    public int outstanding() { return Math.max(0, quantity - allocated); }

    public boolean isOpenForAllocation() {
        return (status == Status.APPROVED || status == Status.PARTIALLY_ALLOCATED) && outstanding() > 0;
    }
}
