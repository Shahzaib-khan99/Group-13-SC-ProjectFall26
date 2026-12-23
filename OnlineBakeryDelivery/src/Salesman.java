public class Salesman {
    private final String id;
    private final String fullName;
    private boolean available;

    public Salesman(String id, String fullName, boolean available) {
        if (id == null || id.trim().isEmpty() || fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Salesman ID and name are required.");
        }
        this.id = id.trim();
        this.fullName = fullName.trim();
        this.available = available;
    }

    public static Salesman defaultSalesman() {
        return new Salesman("S-001", "Ahmed Khan", true);
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
