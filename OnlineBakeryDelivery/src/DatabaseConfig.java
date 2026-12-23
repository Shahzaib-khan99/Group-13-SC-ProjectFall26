import java.io.File;
import java.io.FileInputStream;
import java.util.Properties;

public class DatabaseConfig {
    private final String url;
    private final String username;
    private final String password;

    private DatabaseConfig(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    public static DatabaseConfig load(File projectFolder) {
        if (Boolean.getBoolean("bakery.db.disable")) {
            return null;
        }
        Properties properties = new Properties();
        File file = projectFolder == null ? null : new File(projectFolder, "db.properties");
        if (file != null && file.isFile()) {
            try (FileInputStream input = new FileInputStream(file)) {
                properties.load(input);
            } catch (Exception e) {
                System.out.println("Database configuration could not be read: " + e.getMessage());
            }
        }
        String url = first(System.getProperty("bakery.db.url"), System.getenv("BAKERY_DB_URL"), properties.getProperty("url"));
        String username = first(System.getProperty("bakery.db.user"), System.getenv("BAKERY_DB_USER"), properties.getProperty("username"));
        String password = first(System.getProperty("bakery.db.password"), System.getenv("BAKERY_DB_PASSWORD"), properties.getProperty("password"));
        if (url == null || url.trim().isEmpty()) {
            return null;
        }
        return new DatabaseConfig(url.trim(), username == null ? "root" : username.trim(), password == null ? "" : password);
    }

    private static String first(String... values) {
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value;
            }
        }
        return null;
    }

    public String getUrl() {
        return url;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
