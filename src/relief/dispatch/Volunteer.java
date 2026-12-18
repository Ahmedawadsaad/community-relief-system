package relief.dispatch;

import relief.people.DutyRole;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public class Volunteer {
    private String id;
    private String name;
    private Set<Skill> skills;
    private Set<DutyRole> duties;
    private String availability;
    private boolean available;

    public Volunteer(String id, String name, Set<Skill> skills, boolean available) {
        this(id, name, skills, EnumSet.of(DutyRole.DISPATCH), "", available);
    }

    public Volunteer(String id, String name, Set<Skill> skills, Set<DutyRole> duties,
                     String availability, boolean available) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Volunteer ID is required.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Volunteer name is required.");
        }
        if (skills == null) {
            throw new IllegalArgumentException("Volunteer skills are required.");
        }
        if (duties == null) {
            throw new IllegalArgumentException("Volunteer duties are required.");
        }

        this.id = id.trim();
        this.name = name.trim();
        this.skills = EnumSet.noneOf(Skill.class);
        this.skills.addAll(skills);
        this.duties = EnumSet.noneOf(DutyRole.class);
        this.duties.addAll(duties);
        if (availability == null) {
            this.availability = "";
        } else {
            this.availability = availability.trim();
        }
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

    public Set<DutyRole> getDuties() {
        return Collections.unmodifiableSet(duties);
    }

    public String getAvailability() {
        return availability;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public boolean hasDuty(DutyRole duty) {
        return duties.contains(duty);
    }

    @Override
    public String toString() {
        return name + " (" + id + ")";
    }
}
