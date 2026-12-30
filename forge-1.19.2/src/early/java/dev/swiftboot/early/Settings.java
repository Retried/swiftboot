package dev.swiftboot.early;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Unlike on newer versions, there is no early menu or start timer, and code checks are only skipped if the player wants it. */
final class Settings {
    private static final String SKIP_CHECKS = "skipRepeatedCodeChecks";
    private static final String NEW_FILE = """
        # Java checks the code of every mod at each start. Set this to true to skip these checks
        # until the menu shows, when the same mods have already started once. Saves about 2 seconds.
        skipRepeatedCodeChecks=false
        """;

    private final Properties values = new Properties();

    Settings(Path file) {
        try {
            if (!Files.exists(file)) {
                AtomicFiles.write(file, NEW_FILE.getBytes(StandardCharsets.UTF_8));
            }
            values.load(new StringReader(Files.readString(file)));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("[Swiftboot] Could not read the settings, using defaults: " + e);
        }
    }

    boolean skipsRepeatedCodeChecks() {
        return values.getProperty(SKIP_CHECKS, "").trim().equalsIgnoreCase("true");
    }
}
