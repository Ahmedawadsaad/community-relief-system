package relief;

public abstract class ReliefRequest {
    public enum Type { FOOD, MEDICAL, SHELTER }
    public enum Status { SUBMITTED, PROCESSED }
    public final long id;
    public final String beneficiary, details;
    public final Status status;

    ReliefRequest(long id, String beneficiary, String details, Status status) {
        this.id = id;
        this.beneficiary = beneficiary;
        this.details = details;
        this.status = status;
    }

    public abstract Type type();
}
