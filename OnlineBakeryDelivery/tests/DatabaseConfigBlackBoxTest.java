import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public class DatabaseConfigBlackBoxTest {
    public static void run() {
        try {
            File folder = java.nio.file.Files.createTempDirectory("bakery-db-config-").toFile();
            File configFile = new File(folder, "db.properties");
            byte[] content = "url=jdbc:mysql://localhost:3306/test_bakery\nusername=test_user\npassword=test_password\n"
                    .getBytes(StandardCharsets.UTF_8);
            try (FileOutputStream output = new FileOutputStream(configFile)) {
                output.write(content);
            }
            DatabaseConfig config = DatabaseConfig.load(folder);
            BlackBoxTestSupport.check(config != null
                    && "jdbc:mysql://localhost:3306/test_bakery".equals(config.getUrl())
                    && "test_user".equals(config.getUsername())
                    && "test_password".equals(config.getPassword()),
                    "MySQL properties file was not loaded correctly.");
            System.setProperty("bakery.db.url", "jdbc:mysql://localhost:3306/override_bakery");
            DatabaseConfig override = DatabaseConfig.load(folder);
            BlackBoxTestSupport.check("jdbc:mysql://localhost:3306/override_bakery".equals(override.getUrl()),
                    "System properties did not override the properties file.");
            System.clearProperty("bakery.db.url");
            configFile.delete();
            folder.delete();
        } catch (Exception e) {
            throw new AssertionError("MySQL configuration black-box test failed.", e);
        }
    }
}
