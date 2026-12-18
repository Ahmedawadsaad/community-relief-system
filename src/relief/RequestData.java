package relief;

import relief.dispatch.Urgency;

public class RequestData {
    private Long partnerId;
    private String beneficiary;
    private String details;
    private Urgency urgency;
    private int householdSize;
    private String itemName;
    private int quantity;

    public RequestData(String beneficiary, String details) {
        this(null, beneficiary, details, Urgency.MEDIUM, 1, null, 1);
    }

    public RequestData(Long partnerId, String beneficiary, String details, Urgency urgency,
                       int householdSize, String itemName, int quantity) {
        this.partnerId = partnerId;
        this.beneficiary = clean(beneficiary);
        this.details = clean(details);
        this.urgency = urgency;
        this.householdSize = householdSize;
        this.itemName = clean(itemName);
        this.quantity = quantity;
    }

    private String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.trim();
    }

    public RequestData withItem(String item) {
        return new RequestData(partnerId, beneficiary, details, urgency, householdSize, item, quantity);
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
}
