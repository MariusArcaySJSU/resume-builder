package App;

import java.nio.file.Files;
import java.nio.file.Path;

/** Resolves project files (resume/, tools/, .env) no matter which folder the app was launched from. */
public final class AppPaths {

    public static final Path ROOT = findRoot();

    private AppPaths() {
    }

    public static Path resolve(String relativePath) {
        return ROOT.resolve(relativePath);
    }

    // Walks up from the working directory, then from the compiled code's location, looking for resume/resources
    private static Path findRoot() {
        Path workingDirectory = Path.of("").toAbsolutePath();

        Path found = searchUpward(workingDirectory);
        if (found != null) return found;

        try {
            Path codeLocation = Path.of(AppPaths.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            found = searchUpward(codeLocation);
            if (found != null) return found;
        } catch (Exception ignored) {
        }

        return workingDirectory;
    }

    private static Path searchUpward(Path start) {
        for (Path path = start; path != null; path = path.getParent()) {
            if (Files.isDirectory(path.resolve("resume").resolve("resources"))) return path;
        }
        return null;
    }
}
