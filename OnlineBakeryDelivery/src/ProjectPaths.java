import java.io.File;
import java.net.URI;

public final class ProjectPaths {
    private static File cachedRoot;

    private ProjectPaths() {
    }

    public static synchronized File root() {
        if (isProjectRoot(cachedRoot)) {
            return cachedRoot;
        }

        File fromWorkingDirectory = findRoot(new File(System.getProperty("user.dir", ".")));
        if (fromWorkingDirectory != null) {
            cachedRoot = fromWorkingDirectory;
            return cachedRoot;
        }

        try {
            URI location = ProjectPaths.class.getProtectionDomain().getCodeSource().getLocation().toURI();
            File fromClassLocation = findRoot(new File(location));
            if (fromClassLocation != null) {
                cachedRoot = fromClassLocation;
                return cachedRoot;
            }
        } catch (Exception e) {
        }

        cachedRoot = new File(System.getProperty("user.dir", ".")).getAbsoluteFile();
        return cachedRoot;
    }

    public static File file(String relativePath) {
        return new File(root(), relativePath);
    }

    public static File directory(String relativePath) {
        File directory = file(relativePath);
        return directory.isDirectory() ? directory : null;
    }

    private static File findRoot(File start) {
        File current = start;
        for (int i = 0; current != null && i < 12; i++) {
            if (isProjectRoot(current)) {
                try {
                    return current.getCanonicalFile();
                } catch (Exception e) {
                    return current.getAbsoluteFile();
                }
            }
            current = current.getParentFile();
        }
        return null;
    }

    private static boolean isProjectRoot(File directory) {
        return directory != null
                && new File(directory, "src").isDirectory()
                && new File(directory, "images").isDirectory()
                && new File(directory, "database").isDirectory();
    }
}
