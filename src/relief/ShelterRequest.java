package relief;

import relief.dispatch.Skill;

public class ShelterRequest extends ReliefRequest {
    public ShelterRequest(long id, RequestData data, Status status, int allocated, String reason, String createdAt) {
        super(id, data, status, allocated, reason, createdAt);
    }

    @Override
    public Type type() {
        return Type.SHELTER;
    }

    @Override
    public Skill requiredSkill() {
        return Skill.SHELTER_SUPPORT;
    }

    @Override
    public String defaultItem() {
        return "Shelter Kit";
    }

    @Override
    public int maxUnitsPerPerson() {
        return 1;
    }
}
