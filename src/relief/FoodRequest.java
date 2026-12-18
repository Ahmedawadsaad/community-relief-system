package relief;

import relief.dispatch.Skill;

public class FoodRequest extends ReliefRequest {
    public FoodRequest(long id, RequestData data, Status status, int allocated, String reason, String createdAt) {
        super(id, data, status, allocated, reason, createdAt);
    }

    @Override
    public Type type() {
        return Type.FOOD;
    }

    @Override
    public Skill requiredSkill() {
        return Skill.FOOD_DISTRIBUTION;
    }

    @Override
    public String defaultItem() {
        return "Family Food Kit";
    }

    @Override
    public int maxUnitsPerPerson() {
        return 2;
    }
}
