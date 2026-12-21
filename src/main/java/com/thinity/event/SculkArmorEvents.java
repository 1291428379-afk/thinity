package com.thinity.event;

import com.thinity.item.SculkArmorItem;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Sculk armor set bonus: the full set grants immunity to Darkness and
 * Blindness, plus refreshed Night Vision and Resistance III.
 */
public final class SculkArmorEvents {

    private static final int EFFECT_REFRESH_TICKS = 40;
    private static final int RESISTANCE_AMPLIFIER = 2; // Resistance III

    private SculkArmorEvents() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (SculkArmorItem.isFullSetWorn(player)) {
                    player.removeStatusEffect(StatusEffects.DARKNESS);
                    player.removeStatusEffect(StatusEffects.BLINDNESS);
                    player.addStatusEffect(new StatusEffectInstance(
                            StatusEffects.NIGHT_VISION, EFFECT_REFRESH_TICKS, 0,
                            false, false, true));
                    player.addStatusEffect(new StatusEffectInstance(
                            StatusEffects.RESISTANCE, EFFECT_REFRESH_TICKS, RESISTANCE_AMPLIFIER,
                            false, false, true));
                }
            }
        });
    }
}
