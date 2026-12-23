public class Admin extends Account {
    private final String createdAt;

    public Admin(String username, String passwordHash, String fullName, String createdAt) {
        super(username, passwordHash, fullName);
        this.createdAt = createdAt == null ? "" : createdAt;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
