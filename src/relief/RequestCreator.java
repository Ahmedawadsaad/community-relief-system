package relief;

import relief.dispatch.Skill;

import static relief.ReliefRequest.*;

abstract class RequestCreator {
    abstract ReliefRequest create(long id, RequestData data, Status status, int allocated, String reason, String createdAt);

    ReliefRequest create(long id, String name, String details, Status status) {
        return create(id, new RequestData(name, details), status, 0, "", "");
    }

    static RequestCreator forType(Type type) {
        if (type == null) throw new IllegalArgumentException("Select a request type.");
        switch (type) {
            case FOOD: return new FoodCreator();
            case HYGIENE: return new HygieneCreator();
            case MEDICAL: return new MedicalCreator();
            case SHELTER: return new ShelterCreator();
            default: throw new AssertionError(type);
        }
    }
}

final class FoodRequest extends ReliefRequest {
    FoodRequest(long id, RequestData d, Status s, int a, String r, String c) { super(id, d, s, a, r, c); }
    @Override public Type type() { return Type.FOOD; }
    @Override public Skill requiredSkill() { return Skill.FOOD_DISTRIBUTION; }
    @Override public String defaultItem() { return "Family Food Kit"; }
    @Override public int maxUnitsPerPerson() { return 2; }
}

final class FoodCreator extends RequestCreator {
    @Override ReliefRequest create(long id, RequestData d, Status s, int a, String r, String c) {
        return new FoodRequest(id, d, s, a, r, c);
    }
}

final class HygieneRequest extends ReliefRequest {
    HygieneRequest(long id, RequestData d, Status s, int a, String r, String c) { super(id, d, s, a, r, c); }
    @Override public Type type() { return Type.HYGIENE; }
    @Override public Skill requiredSkill() { return Skill.HYGIENE_SUPPORT; }
    @Override public String defaultItem() { return "Hygiene Kit"; }
    @Override public int maxUnitsPerPerson() { return 1; }
}

final class HygieneCreator extends RequestCreator {
    @Override ReliefRequest create(long id, RequestData d, Status s, int a, String r, String c) {
        return new HygieneRequest(id, d, s, a, r, c);
    }
}

final class MedicalRequest extends ReliefRequest {
    MedicalRequest(long id, RequestData d, Status s, int a, String r, String c) { super(id, d, s, a, r, c); }
    @Override public Type type() { return Type.MEDICAL; }
    @Override public Skill requiredSkill() { return Skill.MEDICAL_AID; }
    @Override public String defaultItem() { return "First Aid Kit"; }
    @Override public int maxUnitsPerPerson() { return 1; }
}

final class MedicalCreator extends RequestCreator {
    @Override ReliefRequest create(long id, RequestData d, Status s, int a, String r, String c) {
        return new MedicalRequest(id, d, s, a, r, c);
    }
}

final class ShelterRequest extends ReliefRequest {
    ShelterRequest(long id, RequestData d, Status s, int a, String r, String c) { super(id, d, s, a, r, c); }
    @Override public Type type() { return Type.SHELTER; }
    @Override public Skill requiredSkill() { return Skill.SHELTER_SUPPORT; }
    @Override public String defaultItem() { return "Shelter Kit"; }
    @Override public int maxUnitsPerPerson() { return 1; }
}

final class ShelterCreator extends RequestCreator {
    @Override ReliefRequest create(long id, RequestData d, Status s, int a, String r, String c) {
        return new ShelterRequest(id, d, s, a, r, c);
    }
}
