package relief.intake;

import relief.ReliefRequest;

import java.util.List;

public class RequiredFieldsCheck extends RequestCheck {

    @Override
    protected void checkRequest(ReliefRequest request, List<ReliefRequest> existing) {
        if (request.beneficiary.isEmpty()) throw new IllegalArgumentException("Beneficiary is required.");
        if (request.details.isEmpty()) throw new IllegalArgumentException("Details is required.");
        if (request.itemName.isEmpty()) throw new IllegalArgumentException("Requested item is required.");
        if (request.urgency == null) throw new IllegalArgumentException("Urgency is required.");
        if (request.householdSize <= 0) throw new IllegalArgumentException("Household size must be at least 1.");
        if (request.quantity <= 0) throw new IllegalArgumentException("Quantity must be at least 1.");
    }
}
