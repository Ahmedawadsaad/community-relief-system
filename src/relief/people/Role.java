package relief.people;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public enum Role {
    COORDINATOR("Coordinator", EnumSet.allOf(Permission.class)),
    WAREHOUSE_STAFF("Warehouse staff", EnumSet.of(Permission.VIEW_REPORTS,
        Permission.RECORD_DONATION, Permission.MANAGE_INVENTORY)),
    DONOR("Donor", EnumSet.of(Permission.VIEW_REPORTS, Permission.RECORD_DONATION)),
    PARTNER_REP("Partner representative", EnumSet.of(Permission.VIEW_REPORTS,
        Permission.SUBMIT_REQUEST)),
    VOLUNTEER("Volunteer", EnumSet.of(Permission.VIEW_REPORTS));

    private String label;
    private Set<Permission> permissions;

    Role(String label, Set<Permission> permissions) {
        this.label = label;
        this.permissions = Collections.unmodifiableSet(permissions);
    }

    public String label() {
        return label;
    }

    public Set<Permission> permissions() {
        return permissions;
    }

    @Override
    public String toString() {
        return label;
    }
}
