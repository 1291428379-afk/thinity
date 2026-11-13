package com.thinity.mixin.client;

import com.thinity.effect.SnakePoisonEffect;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(InGameHud.class)
/**
 * Swaps normal hearts for the vanilla poisoned-heart type while the custom snake
 * poison effect is active. HeartType is private in Yarn, so this relies on the
 * access widener declared in fabric.mod.json.
 */
public class InGameHudMixin {

    @ModifyVariable(
            method = "drawHeart",
            at = @At("HEAD"),
            argsOnly = true,
            index = 2
    )
    // Only normal hearts are replaced; containers, absorption, and frozen hearts stay vanilla.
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
