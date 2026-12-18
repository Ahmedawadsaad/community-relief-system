package relief;

public class MedicalCreator extends RequestCreator {
    @Override
    public ReliefRequest create(long id, RequestData data, ReliefRequest.Status status,
                                int allocated, String reason, String createdAt) {
        return new MedicalRequest(id, data, status, allocated, reason, createdAt);
    }
}
