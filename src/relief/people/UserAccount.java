package relief.people;

public class UserAccount {
    private long id;
    private String username;
    private String displayName;
    private Role role;
    private Long partnerId;
    private String volunteerId;

    public UserAccount(long id, String username, String displayName, Role role, Long partnerId, String volunteerId) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (displayName == null || displayName.trim().isEmpty()) {
            throw new IllegalArgumentException("Display name is required.");
        }
        if (role == null) {
            throw new IllegalArgumentException("Role is required.");
        }
        if (role == Role.PARTNER_REP && partnerId == null) {
            throw new IllegalArgumentException("A partner representative must belong to a partner.");
        }
        if (role == Role.VOLUNTEER && (volunteerId == null || volunteerId.isEmpty())) {
            throw new IllegalArgumentException("A volunteer account must be linked to a volunteer profile.");
        }
        this.id = id;
        this.username = username.trim();
        this.displayName = displayName.trim();
        this.role = role;
        this.partnerId = partnerId;
        this.volunteerId = volunteerId;
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Role getRole() {
        return role;
    }

    public Long getPartnerId() {
        return partnerId;
    }

    public String getVolunteerId() {
        return volunteerId;
    }

    @Override
    public String toString() {
        return displayName + " — " + role.label();
    }
}
