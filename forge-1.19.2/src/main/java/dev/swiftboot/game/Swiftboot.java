package dev.swiftboot.game;

import net.minecraftforge.fml.common.Mod;

@Mod("swiftboot")
public final class Swiftboot {
    public Swiftboot() {
        // all classes the agent patches are loaded before the first mod is constructed
        StartProgress.runHook("swiftboot.detach");
    }
}
