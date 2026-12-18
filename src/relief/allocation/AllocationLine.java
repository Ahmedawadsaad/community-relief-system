package relief.allocation;

import relief.ReliefRequest;

public final class AllocationLine {
    private final ReliefRequest request;
    private final int granted;

    public AllocationLine(ReliefRequest request, int granted) {
        if (granted < 0 || granted > request.outstanding())
            throw new IllegalArgumentException("Invalid amount for request #" + request.id);
        this.request = request;
        this.granted = granted;
    }

    public ReliefRequest getRequest() { return request; }
    public int getGranted() { return granted; }
    public int getShortfall() { return request.outstanding() - granted; }
}
