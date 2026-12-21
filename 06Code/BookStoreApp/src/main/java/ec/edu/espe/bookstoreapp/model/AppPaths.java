package ec.edu.espe.bookstoreapp.model;

import java.nio.file.Path;


public final class AppPaths {
    private static final Path BASE = resolveBase();

    private AppPaths() {
    }

    private static Path resolveBase() {
        String custom = System.getenv("BOOKLY_HOME");
        if (custom != null && !custom.isBlank()) {
            return Path.of(custom.trim());
        }
        return Path.of(System.getProperty("user.home"), "BookStoreApp");
    }

    public static Path dir(String name) {
        return BASE.resolve(name);
    }

    public static Path base() {
        return BASE;
    }
}
