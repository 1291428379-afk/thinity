package com.thinity.event;

import com.thinity.item.SculkArmorItem;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;

/** Sculk armor set bonus: the full set grants immunity to Darkness. */
public final class SculkArmorEvents {

    private SculkArmorEvents() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (SculkArmorItem.isFullSetWorn(player)) {
                    player.removeStatusEffect(StatusEffects.DARKNESS);
                }
            }
        });
    }
}
