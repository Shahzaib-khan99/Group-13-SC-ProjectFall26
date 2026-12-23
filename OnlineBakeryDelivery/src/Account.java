import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public abstract class Account {
    private final String username;
    private final String passwordHash;
    private final String fullName;

    protected Account(String username, String passwordHash, String fullName) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        this.username = username.trim().toLowerCase();
        this.passwordHash = passwordHash == null ? "" : passwordHash;
        this.fullName = fullName.trim();
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public boolean matchesPassword(String password) {
        return password != null && passwordHash.equals(hashPassword(password));
    }

    public static String hashPassword(String password) {
        if (password == null) {
            throw new IllegalArgumentException("Password is required.");
        }
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte value : bytes) {
                result.append(String.format("%02x", value & 0xff));
            }
            return result.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Password hashing is unavailable.", e);
        }
    }
}
