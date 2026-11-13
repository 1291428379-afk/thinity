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
 * 皇冠头盔效果：
 * - 戴着就获得抗火；
 * - 在烈焰蛇王攻击范围（FLAME_RANGE）内获得抗性提升 V + 力量 V；
 * - 离开攻击范围后，近距离 buff 的短持续时间结束，效果失效。
 */
public final class CrownHelmetEvents {

    private static final int FIRE_RESISTANCE_DURATION = 40;
    private static final int NEAR_BOSS_DURATION = 20;
    private static final int BOSS_EFFECT_AMPLIFIER = 4; // 等级 V
    private static final int CHECK_INTERVAL = 10; // 每 0.5 秒检查一次

    private CrownHelmetEvents() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (player.age % CHECK_INTERVAL != 0) continue;

                ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);
                if (!helmet.isOf(ModItems.CROWN_HELMET)) continue;

                // 戴着皇冠：抗火
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE,
                        FIRE_RESISTANCE_DURATION, 0, true, false, true));

                // 在烈焰蛇王攻击范围内：抗性提升 V + 力量 V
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
