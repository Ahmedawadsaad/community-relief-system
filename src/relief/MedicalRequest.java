package relief;

import relief.dispatch.Skill;

public class MedicalRequest extends ReliefRequest {
    public MedicalRequest(long id, RequestData data, Status status, int allocated, String reason, String createdAt) {
        super(id, data, status, allocated, reason, createdAt);
    }

    @Override
    public Type type() {
        return Type.MEDICAL;
    }

    @Override
    public Skill requiredSkill() {
        return Skill.MEDICAL_AID;
    }

    @Override
    public String defaultItem() {
        return "First Aid Kit";
    }

    @Override
    public int maxUnitsPerPerson() {
        return 1;
    }
}
