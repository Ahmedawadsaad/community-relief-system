package relief.dispatch;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public class Volunteer {

    private final String id;
    private final String name;
    private final Set<Skill> skills;
    private boolean available;

    public Volunteer(String id, String name,
                     Set<Skill> skills, boolean available) {

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Volunteer ID is required.");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Volunteer name is required.");
        }

        if (skills == null) {
            throw new IllegalArgumentException("Volunteer skills are required.");
        }

        this.id = id;
        this.name = name;

        this.skills = skills.isEmpty()
                ? EnumSet.noneOf(Skill.class)
                : EnumSet.copyOf(skills);

        this.available = available;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<Skill> getSkills() {
        return Collections.unmodifiableSet(skills);
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public boolean hasSkill(Skill skill) {
        return skills.contains(skill);
    }
}