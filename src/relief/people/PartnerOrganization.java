package relief.people;

public class PartnerOrganization {
    public enum RecordFormat {
        CSV, KEY_VALUE, MANUAL
    }

    private long id;
    private String name;
    private String contact;
    private RecordFormat format;
    private boolean active;

    public PartnerOrganization(long id, String name, String contact, RecordFormat format, boolean active) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Partner name is required.");
        }
        if (format == null) {
            throw new IllegalArgumentException("Record format is required.");
        }
        this.id = id;
        this.name = name.trim();
        if (contact == null) {
            this.contact = "";
        } else {
            this.contact = contact.trim();
        }
        this.format = format;
        this.active = active;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getContact() {
        return contact;
    }

    public RecordFormat getFormat() {
        return format;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public String toString() {
        if (active) {
            return name;
        }
        return name + " (inactive)";
    }
}
