package relief;

import relief.dispatch.Skill;

public class HygieneRequest extends ReliefRequest {
    public HygieneRequest(long id, RequestData data, Status status, int allocated, String reason, String createdAt) {
        super(id, data, status, allocated, reason, createdAt);
    }

    @Override
    public Type type() {
        return Type.HYGIENE;
    }

    @Override
    public Skill requiredSkill() {
        return Skill.HYGIENE_SUPPORT;
    }

    @Override
    public String defaultItem() {
        return "Hygiene Kit";
    }

    @Override
    public int maxUnitsPerPerson() {
        return 1;
    }
}
