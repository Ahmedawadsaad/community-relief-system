package relief.people;

import relief.dispatch.Volunteer;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public class UserSession {
    private UserAccount account;
    private Set<Permission> permissions;

    public UserSession(UserAccount account, Volunteer volunteerProfile) {
        if (account == null) {
            throw new IllegalArgumentException("Account is required.");
        }
        this.account = account;
        EnumSet<Permission> set = EnumSet.copyOf(account.getRole().permissions());
        if (volunteerProfile != null) {
            if (volunteerProfile.hasDuty(DutyRole.INTAKE)) {
                set.add(Permission.RECORD_DONATION);
                set.add(Permission.SUBMIT_REQUEST);
            }
            if (volunteerProfile.hasDuty(DutyRole.REVIEW)) {
                set.add(Permission.REVIEW_REQUEST);
            }
            if (volunteerProfile.hasDuty(DutyRole.DISPATCH)) {
                set.add(Permission.UPDATE_DELIVERY);
            }
        }
        this.permissions = Collections.unmodifiableSet(set);
    }

    public UserAccount account() {
        return account;
    }

    public Set<Permission> permissions() {
        return permissions;
    }

    public boolean can(Permission permission) {
        return permissions.contains(permission);
    }

    public String actorName() {
        return account.getDisplayName() + " (" + account.getRole().label() + ")";
    }
}
