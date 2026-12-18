package relief;

public class ShelterCreator extends RequestCreator {
    @Override
    public ReliefRequest create(long id, RequestData data, ReliefRequest.Status status,
                                int allocated, String reason, String createdAt) {
        return new ShelterRequest(id, data, status, allocated, reason, createdAt);
    }
}
