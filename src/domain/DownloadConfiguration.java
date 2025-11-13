package domain;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;

/**
 * Loads the download manager configuration from a properties file.
 */
public final class DownloadConfiguration {

    private static final String DEFAULT_CONFIG_LOCATION = "config/download-organizer.properties";

    private final File downloadsDirectory;
    private final Map<String, DownloadRule> rules;

    private DownloadConfiguration(File downloadsDirectory, Map<String, DownloadRule> rules) {
        this.downloadsDirectory = downloadsDirectory;
        this.rules = new LinkedHashMap<>(rules);
    }

    public File getDownloadsDirectory() {
        return downloadsDirectory;
    }

    public Collection<DownloadRule> getRules() {
        return Collections.unmodifiableCollection(rules.values());
    }

    public Optional<DownloadRule> getRule(String ruleName) {
        if (ruleName == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(rules.get(ruleName));
    }

    public Optional<DownloadRule> findMatchingRule(File file) {
        for (DownloadRule rule : rules.values()) {
            if (rule.matches(file)) {
                return Optional.of(rule);
            }
        }
        return Optional.empty();
    }

    public static DownloadConfiguration fromProperties(File propertiesFile) throws IOException {
        Objects.requireNonNull(propertiesFile, "propertiesFile");
        Properties properties = new Properties();
        try (FileInputStream fis = new FileInputStream(propertiesFile)) {
            properties.load(fis);
        }
        String downloadsPath = resolvePlaceholders(properties.getProperty("downloads.path"));
        if (downloadsPath == null || downloadsPath.trim().isEmpty()) {
            throw new IllegalArgumentException("El archivo de configuración debe definir 'downloads.path'");
        }
        File downloadsDirectory = new File(downloadsPath.trim());
        Map<String, DownloadRule> parsedRules = parseRules(properties);
        return new DownloadConfiguration(downloadsDirectory, parsedRules);
    }

    public static DownloadConfiguration createDefault() {
        String userHome = System.getProperty("user.home");
        Path downloadsPath = Paths.get(userHome, "Downloads");
        Map<String, DownloadRule> defaultRules = new LinkedHashMap<>();
        defaultRules.put("images", new DownloadRule(
                "images",
                Paths.get(userHome, "Pictures", "DownloadedImages").toFile(),
                setOf(".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp"),
                false));
        defaultRules.put("pdfs", new DownloadRule(
                "pdfs",
                Paths.get(userHome, "Documents", "PdfDownloaded").toFile(),
                setOf(".pdf"),
                false));
        defaultRules.put("zips", new DownloadRule(
                "zips",
                Paths.get(userHome, "Documents", "CompressedDownloads").toFile(),
                setOf(".zip", ".rar", ".7z"),
                false));
        defaultRules.put("directories", new DownloadRule(
                "directories",
                Paths.get(userHome, "Documents", "FolderDownloads").toFile(),
                Collections.emptySet(),
                true));
        return new DownloadConfiguration(downloadsPath.toFile(), defaultRules);
    }

    public static DownloadConfiguration loadDefault() throws IOException {
        File defaultFile = getDefaultConfigFile();
        if (defaultFile.exists()) {
            return fromProperties(defaultFile);
        }
        return createDefault();
    }

    public static File getDefaultConfigFile() {
        return new File(DEFAULT_CONFIG_LOCATION);
    }

    private static Map<String, DownloadRule> parseRules(Properties properties) {
        Set<String> ruleNames = new LinkedHashSet<>();
        for (String key : properties.stringPropertyNames()) {
            if (key.startsWith("rule.") && key.indexOf('.', 5) > 0) {
                String ruleName = key.substring(5, key.indexOf('.', 5));
                ruleNames.add(ruleName);
            }
        }
        List<String> orderedNames = new ArrayList<>(ruleNames);
        Collections.sort(orderedNames);
        Map<String, DownloadRule> parsedRules = new LinkedHashMap<>();
        for (String ruleName : orderedNames) {
            String destinationValue = properties.getProperty("rule." + ruleName + ".destination");
            if (destinationValue == null || destinationValue.trim().isEmpty()) {
                throw new IllegalArgumentException("La regla '" + ruleName + "' no define un destino");
            }
            File destination = new File(resolvePlaceholders(destinationValue.trim()));
            String type = properties.getProperty("rule." + ruleName + ".type", "file");
            boolean directoryRule = "directory".equalsIgnoreCase(type.trim());
            Set<String> extensions = Collections.emptySet();
            if (!directoryRule) {
                String extensionsValue = properties.getProperty("rule." + ruleName + ".extensions");
                if (extensionsValue == null || extensionsValue.trim().isEmpty()) {
                    throw new IllegalArgumentException("La regla '" + ruleName + "' no define extensiones");
                }
                extensions = parseExtensions(extensionsValue);
            }
            DownloadRule rule = new DownloadRule(ruleName, destination, extensions, directoryRule);
            parsedRules.put(ruleName, rule);
        }
        return parsedRules;
    }

    private static Set<String> parseExtensions(String value) {
        String[] parts = value.split(",");
        Set<String> result = new LinkedHashSet<>();
        for (String part : parts) {
            if (part == null) {
                continue;
            }
            String cleaned = part.trim().toLowerCase(Locale.ROOT);
            if (!cleaned.isEmpty()) {
                result.add(cleaned.startsWith(".") ? cleaned : "." + cleaned);
            }
        }
        return result;
    }

    private static Set<String> setOf(String... values) {
        Set<String> set = new LinkedHashSet<>();
        Collections.addAll(set, values);
        return set;
    }

    private static String resolvePlaceholders(String value) {
        if (value == null) {
            return null;
        }
        return value.replace("${user.home}", System.getProperty("user.home"));
    }
}
