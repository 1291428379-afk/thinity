package com.thinity.event;

import com.thinity.entity.BlazeSerpentKingEntity;
import com.thinity.item.ModItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Crown helmet passives. The effect check runs every 10 ticks and durations are
 * longer than that interval, so buffs never flicker but the server does much less work.
 */
public final class CrownHelmetEvents {

    private static final int FIRE_RESISTANCE_DURATION = 40;
    private static final int NEAR_BOSS_DURATION = 20;
    private static final int BOSS_EFFECT_AMPLIFIER = 4;
    private static final int CHECK_INTERVAL = 10;

    private CrownHelmetEvents() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (player.age % CHECK_INTERVAL != 0) continue;

                ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);
                if (!helmet.isOf(ModItems.CROWN_HELMET)) continue;

                player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE,
                        FIRE_RESISTANCE_DURATION, 0, true, false, true));

                // 10-tick cadence keeps the query cheap while the 20-tick buff duration prevents flicker.
                boolean nearBoss = !player.getServerWorld().getEntitiesByClass(
                        BlazeSerpentKingEntity.class,
                        player.getBoundingBox().expand(BlazeSerpentKingEntity.FLAME_RANGE),
                        Entity::isAlive).isEmpty();

                if (nearBoss) {
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE,
                            NEAR_BOSS_DURATION, BOSS_EFFECT_AMPLIFIER, true, false, true));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH,
                            NEAR_BOSS_DURATION, BOSS_EFFECT_AMPLIFIER, true, false, true));
                }
            }
        });
    }
}
