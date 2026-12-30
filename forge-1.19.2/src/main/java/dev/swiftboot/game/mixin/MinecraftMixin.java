package dev.swiftboot.game.mixin;

import dev.swiftboot.game.StartProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Overlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "setOverlay", at = @At("HEAD"))
    private void swiftboot$menuShown(Overlay overlay, CallbackInfo info) {
        if (overlay == null) {
            StartProgress.menuShown();
        }
    }

    @Inject(method = "rollbackResourcePacks", at = @At("HEAD"))
    private void swiftboot$resourcesFailed(Throwable error, CallbackInfo info) {
        StartProgress.failed();
    }
}
