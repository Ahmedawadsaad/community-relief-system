package relief.dispatch;

import relief.people.DutyRole;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public class Volunteer {

    private final String id;
    private final String name;
    private final Set<Skill> skills;
    private final Set<DutyRole> duties;
    private final String availability;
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
        this.skills = skills.isEmpty() ? EnumSet.noneOf(Skill.class) : EnumSet.copyOf(skills);
        this.duties = duties.isEmpty() ? EnumSet.noneOf(DutyRole.class) : EnumSet.copyOf(duties);
        this.availability = availability == null ? "" : availability.trim();
        this.available = available;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Set<Skill> getSkills() { return Collections.unmodifiableSet(skills); }
    public Set<DutyRole> getDuties() { return Collections.unmodifiableSet(duties); }
    public String getAvailability() { return availability; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public boolean hasSkill(Skill skill) { return skills.contains(skill); }
    public boolean hasDuty(DutyRole duty) { return duties.contains(duty); }

    @Override public String toString() { return name + " (" + id + ")"; }
}
