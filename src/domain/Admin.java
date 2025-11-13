package domain;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

/**
 * Utility methods for organizing the downloads folder.
 */
public final class Admin {

    private Admin() {
    }

    /**
     * Applies every rule defined in the provided configuration.
     *
     * @param configuration configuration containing the downloads folder and
     * rules
     * @return number of moved entries
     */
    public static int organizeDownloads(DownloadConfiguration configuration) {
        Objects.requireNonNull(configuration, "configuration");
        File downloadsFolder = configuration.getDownloadsDirectory();
        if (!downloadsFolder.exists()) {
            throw new IllegalArgumentException("La carpeta de descargas no existe: " + downloadsFolder.getAbsolutePath());
        }
        int moved = 0;
        for (DownloadRule rule : configuration.getRules()) {
            moved += applyRule(downloadsFolder, rule);
        }
        return moved;
    }

    /**
     * Applies a single rule to the provided folder.
     *
     * @param folder folder to scan recursively
     * @param rule rule to apply
     * @return number of moved entries
     */
    public static int applyRule(File folder, DownloadRule rule) {
        Objects.requireNonNull(folder, "folder");
        Objects.requireNonNull(rule, "rule");
        if (!folder.exists()) {
            throw new IllegalArgumentException("El directorio indicado no existe: " + folder.getAbsolutePath());
        }
        return moveEntries(folder, rule);
    }

    private static int moveEntries(File folder, DownloadRule rule) {
        File[] children = folder.listFiles();
        if (children == null) {
            return 0;
        }
        int moved = 0;
        for (File child : children) {
            if (isInsideDestination(child, rule.getDestinationDirectory())) {
                continue;
            }
            if (child.isDirectory()) {
                if (rule.matches(child)) {
                    moved += move(child, rule);
                    continue;
                }
                moved += moveEntries(child, rule);
            } else if (rule.matches(child)) {
                moved += move(child, rule);
            }
        }
        return moved;
    }

    private static int move(File source, DownloadRule rule) {
        Path destinationDirectory = rule.getDestinationDirectory().toPath();
        try {
            Files.createDirectories(destinationDirectory);
            Path target = destinationDirectory.resolve(source.getName());
            target = ensureUniqueTarget(target);
            Files.move(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            System.out.printf("Movido '%s' a '%s'%n", source.getAbsolutePath(), target.toAbsolutePath());
            return 1;
        } catch (IOException ex) {
            System.err.printf("No se pudo mover '%s': %s%n", source.getAbsolutePath(), ex.getMessage());
            return 0;
        }
    }

    private static Path ensureUniqueTarget(Path target) throws IOException {
        if (!Files.exists(target)) {
            return target;
        }
        String fileName = target.getFileName().toString();
        String baseName = fileName;
        String extension = "";
        int index = fileName.lastIndexOf('.');
        if (index > 0) {
            baseName = fileName.substring(0, index);
            extension = fileName.substring(index);
        }
        int counter = 1;
        Path parent = target.getParent();
        Path candidate;
        do {
            candidate = parent.resolve(baseName + "(" + counter++ + ")" + extension);
        } while (Files.exists(candidate));
        return candidate;
    }

    private static boolean isInsideDestination(File file, File destination) {
        Path filePath = normalize(file);
        Path destinationPath = normalize(destination);
        return filePath.startsWith(destinationPath);
    }

    private static Path normalize(File file) {
        return file.toPath().toAbsolutePath().normalize();
    }
}
