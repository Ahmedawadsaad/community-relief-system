package relief;

public abstract class RequestCreator {
    public abstract ReliefRequest create(long id, RequestData data, ReliefRequest.Status status,
                                         int allocated, String reason, String createdAt);

    public static RequestCreator forType(ReliefRequest.Type type) {
        if (type == ReliefRequest.Type.FOOD) {
            return new FoodCreator();
        } else if (type == ReliefRequest.Type.HYGIENE) {
            return new HygieneCreator();
        } else if (type == ReliefRequest.Type.SHELTER) {
            return new ShelterCreator();
        } else if (type == ReliefRequest.Type.MEDICAL) {
            return new MedicalCreator();
        }
        throw new IllegalArgumentException("Select a request type.");
    }
}
