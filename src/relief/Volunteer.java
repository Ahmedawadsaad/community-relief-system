package relief;

public final class Volunteer {
    private final long id;
    private final String name;
    private boolean available = true;

    public Volunteer(long id, String name) {
        if (id <= 0) {
            throw new IllegalArgumentException("Volunteer ID must be positive.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Volunteer name is required.");
        }

        this.id = id;
        this.name = name.trim();
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}