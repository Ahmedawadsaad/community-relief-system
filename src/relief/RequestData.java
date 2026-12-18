package relief;

import relief.dispatch.Urgency;

public final class RequestData {
    public final String beneficiary, details, itemName;
    public final Long partnerId;
    public final Urgency urgency;
    public final int householdSize, quantity;

    public RequestData(String beneficiary, String details) {
        this(null, beneficiary, details, Urgency.MEDIUM, 1, null, 1);
    }

    public RequestData(Long partnerId, String beneficiary, String details, Urgency urgency,
                       int householdSize, String itemName, int quantity) {
        this.partnerId = partnerId;
        this.beneficiary = trim(beneficiary);
        this.details = trim(details);
        this.urgency = urgency;
        this.householdSize = householdSize;
        this.itemName = trim(itemName);
        this.quantity = quantity;
    }

    RequestData withItem(String item) {
        return new RequestData(partnerId, beneficiary, details, urgency, householdSize, item, quantity);
    }

    private static String trim(String s) { return s == null ? "" : s.trim(); }
}
