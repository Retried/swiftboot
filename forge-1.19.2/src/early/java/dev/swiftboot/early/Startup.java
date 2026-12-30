package dev.swiftboot.early;

import dev.swiftboot.agent.Hooks;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraftforge.fml.loading.ModDirTransformerDiscoverer;

final class Startup {
    private static Startup current;

    private final Path game;
    private final Path mods;
    private final Path cache;
    private final Workers workers = new Workers();
    private final ZipPreloader zips = new ZipPreloader();
    private final ScanCache scans;

    private Startup(Path game) {
        this.game = game;
        mods = game.resolve("mods");
        cache = cacheIn(game);
        scans = new ScanCache(cache.resolve("scans.bin"));
    }

    static synchronized void begin(Path game) {
        if (current == null) {
            current = new Startup(game.toAbsolutePath().normalize());
            current.start();
        }
    }

    static Path cacheIn(Path game) {
        return game.resolve(".cache/swiftboot");
    }

    static boolean isDisabled() {
        return Boolean.getBoolean("swiftboot.disable");
    }

    private void start() {
        Settings settings = new Settings(game.resolve("config/swiftboot.properties"));
        InstalledMods installed = new InstalledMods(game);
        if (settings.skipsRepeatedCodeChecks()) {
            new BytecodeChecks(cache.resolve("checked-mods.txt"), installed).begin();
        }
        new ClassLoading(cache, installed, workers).begin();
        Hooks.register(Hooks.OPEN_ZIP, ThrowingFunction.unchecked(zips::open));
        Hooks.put(Hooks.CONSTRUCTION_ORDER, new ConstructionOrder());
        LaunchHooks.optional(Hooks.LOAD_SCAN, scans::load);
        LaunchHooks.optional(Hooks.STORE_SCAN, scans::store);
        LaunchHooks.optional(Hooks.SCAN_FINISHED, this::scanFinished);
        try {
            Hooks.put(Hooks.RESOURCE_INDEX, new ResourceIndex());
        } catch (ReflectiveOperationException | RuntimeException error) {
            System.err.println("[Swiftboot] Could not index mod resources: " + error);
        }
        try {
            PackageNames packages = new PackageNames();
            LaunchHooks.optional(Hooks.PACKAGES, packages::of);
            LaunchHooks.optional(Hooks.FOLDER_OF, packages::folderOf);
        } catch (ReflectiveOperationException | RuntimeException error) {
            System.err.println("[Swiftboot] Could not set up fast package listing: " + error);
        }
        try {
            Hooks.put(Hooks.MAY_EXIST, (Predicate<Path>) new ExistsCheck()::mayExist);
        } catch (ReflectiveOperationException | RuntimeException error) {
            System.err.println("[Swiftboot] Could not set up fast file checks: " + error);
        }
        scans.prepare(workers);
        try {
            ConcurrentFileSystems.enable();
        } catch (Throwable error) {
            System.err.println("[Swiftboot] Could not enable parallel jar opening: " + error);
        }
        AgentLoader.load();
        zips.preload(modFiles(), workers);
    }

    static synchronized void discoveryFinished() {
        if (current != null) {
            current.workers.start(current.zips::finish);
        }
    }

    private Object scanFinished(Object[] call) {
        workers.start(scans::save);
        return null;
    }

    // jars from the mods folder, in Forge's order
    private List<Path> modFiles() {
        List<Path> services = ModDirTransformerDiscoverer.allExcluded();
        // find() already has the attributes. Checking each jar again is slow on Windows.
        try (Stream<Path> files = Files.find(mods, 1, (file, attributes) -> attributes.isRegularFile(), FileVisitOption.FOLLOW_LINKS)) {
            return files.filter(file -> file.toString().toLowerCase(Locale.ROOT).endsWith(".jar"))
                .filter(file -> !services.contains(file))
                .sorted((a, b) -> a.toString().compareToIgnoreCase(b.toString()))
                .toList();
        } catch (IOException | UncheckedIOException e) {
            // Forge will report it
            return List.of();
        }
    }
}
