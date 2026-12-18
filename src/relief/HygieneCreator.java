package relief;

public class HygieneCreator extends RequestCreator {
    @Override
    public ReliefRequest create(long id, RequestData data, ReliefRequest.Status status,
                                int allocated, String reason, String createdAt) {
        return new HygieneRequest(id, data, status, allocated, reason, createdAt);
    }
}
