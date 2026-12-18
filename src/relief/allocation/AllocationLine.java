package relief.allocation;

import relief.ReliefRequest;

public class AllocationLine {
    private ReliefRequest request;
    private int granted;

    public AllocationLine(ReliefRequest request, int granted) {
        if (granted < 0 || granted > request.outstanding()) {
            throw new IllegalArgumentException("Invalid amount for request #" + request.getId());
        }
        this.request = request;
        this.granted = granted;
    }

    public ReliefRequest getRequest() {
        return request;
    }

    public int getGranted() {
        return granted;
    }

    public int getShortfall() {
        return request.outstanding() - granted;
    }
}
