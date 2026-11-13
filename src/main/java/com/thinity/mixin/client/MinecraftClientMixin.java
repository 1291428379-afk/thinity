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

/**
 * 进入维度时，原版 DownloadingTerrainScreen 只要玩家区块到了就会关闭。
 * 这里拦截 client.setScreen(null)，等周围 5×5 区块加载完再允许关闭。
 */
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {

    @Shadow
    public Screen currentScreen;

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void thinity$keepTerrainLoadingScreen(Screen screen, CallbackInfo ci) {
        // 新的加载地形界面出现时重置计时
        if (screen instanceof DownloadingTerrainScreen) {
            TerrainLoadingState.reset();
            return;
        }

        // 原版试图关闭加载界面时，如果地形还没加载好就拦下来
        if (screen == null
                && this.currentScreen instanceof DownloadingTerrainScreen
                && !TerrainLoadingState.isTerrainReady()) {
            ci.cancel();
        }
    }
}
