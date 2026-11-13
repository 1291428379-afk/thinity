package com.thinity.mixin.client;

import com.thinity.effect.SnakePoisonEffect;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 蛇毒时把普通红心切换成原版“中毒心”材质，不新增自定义心形贴图。
 */
@Mixin(InGameHud.class)
public class InGameHudMixin {

    @ModifyVariable(
            method = "drawHeart",
            at = @At("HEAD"),
            argsOnly = true,
            index = 2
    )
    private InGameHud.HeartType thinity$usePoisonedHeart(InGameHud.HeartType type) {
        if (type != InGameHud.HeartType.NORMAL) {
            return type;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && thinity$hasSnakePoison(client.player)) {
            return InGameHud.HeartType.POISONED;
        }
        return type;
    }

    private static boolean thinity$hasSnakePoison(PlayerEntity player) {
        return player.getStatusEffects().stream().anyMatch(effect ->
                effect.getEffectType().value() instanceof SnakePoisonEffect
                        || effect.getEffectType().getKey()
                        .map(key -> key.getValue().equals(Identifier.of("thinity", "snake_poison")))
                        .orElse(false));
    }
}
