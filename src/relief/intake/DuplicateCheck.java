package relief.intake;

import relief.ReliefRequest;

import java.util.List;

public class DuplicateCheck extends RequestCheck {

    @Override
    protected void checkRequest(ReliefRequest request, List<ReliefRequest> existing) {
        for (ReliefRequest other : existing) {
            if (other.id == request.id) continue;
            boolean open = other.status == ReliefRequest.Status.SUBMITTED
                || other.status == ReliefRequest.Status.APPROVED
                || other.status == ReliefRequest.Status.PARTIALLY_ALLOCATED;
            if (open && other.type() == request.type()
                    && other.beneficiary.equalsIgnoreCase(request.beneficiary)) {
                throw new IllegalArgumentException("Duplicate: request #" + other.id + " for "
                    + other.beneficiary + " (" + other.type() + ") is still open.");
            }
        }
    }
}
