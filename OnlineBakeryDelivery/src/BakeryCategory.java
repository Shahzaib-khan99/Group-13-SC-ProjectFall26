public class BakeryCategory {
    private final int id;
    private String name;
    private boolean active;

    public BakeryCategory(int id, String name, boolean active) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required.");
        }
        this.id = id;
        this.name = name.trim();
        this.active = active;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }

    public void rename(String newName) {
        if (newName == null || newName.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required.");
        }
        name = newName.trim();
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean matches(String value) {
        return value != null && name.equalsIgnoreCase(value.trim());
    }
}
