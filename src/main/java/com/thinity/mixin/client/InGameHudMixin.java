package com.thinity.mixin.client;

import com.thinity.effect.SnakePoisonEffect;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.effect.StatusEffectInstance;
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

    private static final Identifier SNAKE_POISON_ID = Identifier.of("thinity", "snake_poison");

    // drawHeart is called once per heart per frame; cache the effect scan per tick.
    private static PlayerEntity cachedPlayer;
    private static int cachedAge = -1;
    private static boolean cachedPoison;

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
        if (player == cachedPlayer && player.age == cachedAge) {
            return cachedPoison;
        }

        boolean found = false;
        for (StatusEffectInstance effect : player.getStatusEffects()) {
            if (effect.getEffectType().value() instanceof SnakePoisonEffect
                    || effect.getEffectType().getKey()
                    .map(key -> key.getValue().equals(SNAKE_POISON_ID))
                    .orElse(false)) {
                found = true;
                break;
            }
        }

        cachedPlayer = player;
        cachedAge = player.age;
        cachedPoison = found;
        return found;
    }
}
