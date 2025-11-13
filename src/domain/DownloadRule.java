package domain;

import java.io.File;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Represents a rule that moves files that match a list of extensions (or
 * directories) to a destination folder.
 */
public final class DownloadRule {

    private final String name;
    private final File destinationDirectory;
    private final Set<String> extensions;
    private final boolean directoryRule;

    public DownloadRule(String name, File destinationDirectory, Set<String> extensions, boolean directoryRule) {
        this.name = Objects.requireNonNull(name, "name");
        this.destinationDirectory = Objects.requireNonNull(destinationDirectory, "destinationDirectory");
        this.directoryRule = directoryRule;
        Set<String> normalizedExtensions = new HashSet<>();
        if (extensions != null) {
            for (String extension : extensions) {
                if (extension == null) {
                    continue;
                }
                String normalized = extension.trim().toLowerCase(Locale.ROOT);
                if (!normalized.isEmpty()) {
                    normalizedExtensions.add(normalized.startsWith(".") ? normalized : "." + normalized);
                }
            }
        }
        this.extensions = Collections.unmodifiableSet(normalizedExtensions);
    }

    public String getName() {
        return name;
    }

    public File getDestinationDirectory() {
        return destinationDirectory;
    }

    public Set<String> getExtensions() {
        return extensions;
    }

    public boolean handlesDirectories() {
        return directoryRule;
    }

    public boolean matches(File file) {
        if (file == null) {
            return false;
        }
        if (directoryRule) {
            return file.isDirectory();
        }
        if (file.isDirectory()) {
            return false;
        }
        String nameLower = file.getName().toLowerCase(Locale.ROOT);
        for (String extension : extensions) {
            if (nameLower.endsWith(extension)) {
                return true;
            }
        }
        return false;
    }
}
