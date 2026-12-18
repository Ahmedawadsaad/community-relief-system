package relief.intake;

import relief.ReliefRequest;

import java.util.List;

public class DuplicateCheck extends RequestCheck {
    @Override
    protected void checkRequest(ReliefRequest request, List<ReliefRequest> existing) {
        for (ReliefRequest other : existing) {
            if (other.getId() == request.getId()) {
                continue;
            }
            boolean open = other.getStatus() == ReliefRequest.Status.SUBMITTED
                || other.getStatus() == ReliefRequest.Status.APPROVED
                || other.getStatus() == ReliefRequest.Status.PARTIALLY_ALLOCATED;
            if (open && other.type() == request.type()
                    && other.getBeneficiary().equalsIgnoreCase(request.getBeneficiary())) {
                throw new IllegalArgumentException("Duplicate: request #" + other.getId() + " for "
                    + other.getBeneficiary() + " (" + other.type() + ") is still open.");
            }
        }
    }
}
