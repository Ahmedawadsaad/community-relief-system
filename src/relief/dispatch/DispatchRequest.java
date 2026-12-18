package relief.dispatch;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public class DispatchRequest {
    private String requestId;
    private String description;
    private Set<Skill> requiredSkills;
    private Urgency urgency;

    public DispatchRequest(String requestId, String description, Set<Skill> requiredSkills, Urgency urgency) {
        if (requestId == null || requestId.trim().isEmpty()) {
            throw new IllegalArgumentException("Request ID is required.");
        }

        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description is required.");
        }

        if (requiredSkills == null || requiredSkills.isEmpty()) {
            throw new IllegalArgumentException("Required skills cannot be empty.");
        }

        if (urgency == null) {
            throw new IllegalArgumentException("Urgency is required.");
        }

        this.requestId = requestId;
        this.description = description;
        this.requiredSkills = EnumSet.copyOf(requiredSkills);
        this.urgency = urgency;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getDescription() {
        return description;
    }

    public Set<Skill> getRequiredSkills() {
        return Collections.unmodifiableSet(requiredSkills);
    }

    public Urgency getUrgency() {
        return urgency;
    }
}
