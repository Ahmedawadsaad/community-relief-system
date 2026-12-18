package relief.intake;

import relief.ReliefRequest;

import java.util.List;

public class RequiredFieldsCheck extends RequestCheck {
    @Override
    protected void checkRequest(ReliefRequest request, List<ReliefRequest> existing) {
        if (request.getBeneficiary().isEmpty()) {
            throw new IllegalArgumentException("Beneficiary is required.");
        }
        if (request.getDetails().isEmpty()) {
            throw new IllegalArgumentException("Details is required.");
        }
        if (request.getItemName().isEmpty()) {
            throw new IllegalArgumentException("Requested item is required.");
        }
        if (request.getUrgency() == null) {
            throw new IllegalArgumentException("Urgency is required.");
        }
        if (request.getHouseholdSize() <= 0) {
            throw new IllegalArgumentException("Household size must be at least 1.");
        }
        if (request.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
    }
}
