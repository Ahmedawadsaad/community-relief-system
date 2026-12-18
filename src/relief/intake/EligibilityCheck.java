package relief.intake;

import relief.ReliefRequest;

import java.util.List;

public class EligibilityCheck extends RequestCheck {
    @Override
    protected void checkRequest(ReliefRequest request, List<ReliefRequest> existing) {
        int limit = request.getHouseholdSize() * request.maxUnitsPerPerson();
        if (request.getQuantity() > limit) {
            throw new IllegalArgumentException("Not eligible: a " + request.type() + " request for "
                + request.getHouseholdSize() + " person(s) can ask for at most " + limit + " unit(s).");
        }
    }
}
