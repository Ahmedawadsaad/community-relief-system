package relief;

import static relief.ReliefRequest.*;

abstract class RequestCreator {
    abstract ReliefRequest create(long id, String name, String details, Status status);

    static RequestCreator forType(Type type) {
        if (type == null) throw new IllegalArgumentException("Select a request type.");
        switch (type) {
            case FOOD: return new FoodCreator();
            case MEDICAL: return new MedicalCreator();
            case SHELTER: return new ShelterCreator();
            default: throw new AssertionError(type);
        }
    }
}

final class FoodRequest extends ReliefRequest {
    FoodRequest(long id, String name, String details, Status status) {
        super(id, name, details, status);
    }
    @Override public Type type() { return Type.FOOD; }
}

final class FoodCreator extends RequestCreator {
    @Override ReliefRequest create(long id, String name, String details, Status status) {
        return new FoodRequest(id, name, details, status);
    }
}

final class MedicalRequest extends ReliefRequest {
    MedicalRequest(long id, String name, String details, Status status) {
        super(id, name, details, status);
    }
    @Override public Type type() { return Type.MEDICAL; }
}

final class MedicalCreator extends RequestCreator {
    @Override ReliefRequest create(long id, String name, String details, Status status) {
        return new MedicalRequest(id, name, details, status);
    }
}

final class ShelterRequest extends ReliefRequest {
    ShelterRequest(long id, String name, String details, Status status) {
        super(id, name, details, status);
    }
    @Override public Type type() { return Type.SHELTER; }
}

final class ShelterCreator extends RequestCreator {
    @Override ReliefRequest create(long id, String name, String details, Status status) {
        return new ShelterRequest(id, name, details, status);
    }
}
