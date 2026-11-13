package com.thinity.mixin.client;

import com.thinity.client.TerrainLoadingState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {

    @Shadow
    public Screen currentScreen;

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void thinity$keepTerrainLoadingScreen(Screen screen, CallbackInfo ci) {

        if (screen instanceof DownloadingTerrainScreen) {
            TerrainLoadingState.reset();
            return;
        }

        if (screen == null
                && this.currentScreen instanceof DownloadingTerrainScreen
                && !TerrainLoadingState.isTerrainReady()) {
            ci.cancel();
        }
    }
}
