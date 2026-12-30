package dev.swiftboot.early;

import static dev.swiftboot.TestUtil.check;
import static dev.swiftboot.TestUtil.deleteFolder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class SettingsTest {
    private SettingsTest() {
    }

    public static void main(String[] args) throws IOException {
        Path game = Files.createTempDirectory("settings");
        try {
            Path file = game.resolve("config/swiftboot.properties");
            check(!new Settings(file).skipsRepeatedCodeChecks(), "off without a file");
            check(!new Settings(file).skipsRepeatedCodeChecks(), "off in the written file");
            Files.writeString(file, "");
            check(!new Settings(file).skipsRepeatedCodeChecks(), "off in an empty file");
            Files.writeString(file, "# my note\r\nskipRepeatedCodeChecks = True\r\nother=1");
            check(new Settings(file).skipsRepeatedCodeChecks(), "can be turned on");
        } finally {
            deleteFolder(game);
        }
        System.out.println("OK: code checks are only skipped if turned on");
    }
}
