package dev.swiftboot.game;

import net.minecraftforge.fml.ModLoader;

/** Tells the early code how far the start is. It saves its caches once everything loaded, so later launches are faster. */
public final class StartProgress {
    private static boolean failed;

    private StartProgress() {
    }

    /** Resources failed to load, or a mod did. Nothing is saved then. */
    public static void failed() {
        failed = true;
        runHook("swiftboot.failed");
    }

    /** The loading screen closed. There is no early menu here, so everything is loaded. */
    public static void menuShown() {
        runHook("swiftboot.menuShown");
        if (failed) {
            return;
        }
        if (ModLoader.isLoadingStateValid()) {
            runHook("swiftboot.loaded");
        } else {
            failed();
        }
    }

    // each one runs only once, later reloads don't find it anymore
    static void runHook(String step) {
        if (System.getProperties().remove(step) instanceof Runnable next) {
            next.run();
        }
    }
}
