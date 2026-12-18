package relief.allocation;

import relief.ReliefRequest;

import java.util.List;

public interface AllocationPolicy {

    String getName();

    List<AllocationLine> allocate(List<ReliefRequest> requests, int available);
}
