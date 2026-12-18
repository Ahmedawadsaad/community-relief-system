package relief.people;

public final class PartnerOrganization {
    public enum RecordFormat { CSV, KEY_VALUE, MANUAL }

    private final long id;
    private final String name;
    private final String contact;
    private final RecordFormat format;
    private final boolean active;

    public PartnerOrganization(long id, String name, String contact, RecordFormat format, boolean active) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Partner name is required.");
        if (format == null) throw new IllegalArgumentException("Record format is required.");
        this.id = id;
        this.name = name.trim();
        this.contact = contact == null ? "" : contact.trim();
        this.format = format;
        this.active = active;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public String getContact() { return contact; }
    public RecordFormat getFormat() { return format; }
    public boolean isActive() { return active; }
    @Override public String toString() { return name + (active ? "" : " (inactive)"); }
}
