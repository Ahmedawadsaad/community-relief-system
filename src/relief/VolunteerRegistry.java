package relief;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class VolunteerRegistry {
    private final Map<Long, Volunteer> volunteers =
        new LinkedHashMap<Long, Volunteer>();

    public Volunteer registerVolunteer(long id, String name) {
        if (volunteers.containsKey(id)) {
            throw new IllegalArgumentException("Volunteer ID already exists.");
        }

        Volunteer volunteer = new Volunteer(id, name);
        volunteers.put(id, volunteer);
        return volunteer;
    }

    public Volunteer findById(long id) {
        Volunteer volunteer = volunteers.get(id);
        if (volunteer == null) {
            throw new IllegalArgumentException("Volunteer not found: " + id);
        }
        return volunteer;
    }

    public List<Volunteer> getAvailableVolunteers() {
        List<Volunteer> result = new ArrayList<Volunteer>();
        for (Volunteer volunteer : volunteers.values()) {
            if (volunteer.isAvailable()) {
                result.add(volunteer);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public List<Volunteer> getAllVolunteers() {
        return Collections.unmodifiableList(
            new ArrayList<Volunteer>(volunteers.values()));
    }
}