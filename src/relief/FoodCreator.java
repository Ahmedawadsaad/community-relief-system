package relief;

public class FoodCreator extends RequestCreator {
    @Override
    public ReliefRequest create(long id, RequestData data, ReliefRequest.Status status,
                                int allocated, String reason, String createdAt) {
        return new FoodRequest(id, data, status, allocated, reason, createdAt);
    }
}
