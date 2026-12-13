package com.thinity.event;

import com.thinity.effect.ModEffects;
import com.thinity.item.WaterArmorItem;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Water armor set bonus: fire damage is cancelled while the full set is intact.
 * Each trigger consumes a large chunk of durability from every piece, spawns water
 * particles, and reflects double the incoming fire damage to the attacker.
 *
 * <p>The 20-tick guard prevents standing in lava from deleting the whole set in
 * four consecutive ticks.
 */
public final class WaterArmorEvents {

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final long TRIGGER_COOLDOWN_TICKS = 20L;
    private static final Map<UUID, Long> LAST_TRIGGER = new HashMap<>();

    private WaterArmorEvents() {
    }

    public static void register() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (!(entity instanceof ServerPlayerEntity player)) {
                return true;
            }
            if (amount <= 0.0F || !source.isIn(DamageTypeTags.IS_FIRE)) {
                return true;
            }
            if (!WaterArmorItem.isFullSetWorn(player)) {
                return true;
            }

            long now = player.getServerWorld().getTime();
            Long last = LAST_TRIGGER.get(player.getUuid());
            if (last != null && now - last < TRIGGER_COOLDOWN_TICKS) {
                player.extinguish();
                player.setFireTicks(0);
                return false;
            }
            LAST_TRIGGER.put(player.getUuid(), now);

            for (EquipmentSlot slot : ARMOR_SLOTS) {
                ItemStack stack = player.getEquippedStack(slot);
                if (stack.getItem() instanceof WaterArmorItem) {
                    int cost = Math.max(1, stack.getMaxDamage() / 4);
                    stack.damage(cost, player, slot);
                }
            }

            ServerWorld world = player.getServerWorld();
            world.spawnParticles(ParticleTypes.SPLASH,
                    player.getX(), player.getBodyY(0.5D), player.getZ(),
                    40, 1.2D, 1.0D, 1.2D, 0.1D);
            world.spawnParticles(ParticleTypes.FALLING_WATER,
                    player.getX(), player.getBodyY(1.0D), player.getZ(),
                    20, 1.0D, 0.5D, 1.0D, 0.05D);
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXTINGUISH_FIRE,
                    SoundCategory.PLAYERS, 1.0F, 1.2F);

            Entity attacker = source.getAttacker();
            if (attacker instanceof LivingEntity living && living != player) {
                living.addStatusEffect(new StatusEffectInstance(
                        ModEffects.getDrowningEntry(), 800, 0));
                living.damage(player.getDamageSources().magic(), amount * 2.0F);
            }

            player.extinguish();
            player.setFireTicks(0);
            return false;
        });
    }
}
