package com.thinity.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.mob.ZombieVillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * A sculk-corrupted villager that haunts underground villages and the Deep Dark.
 * Its melee hits apply Darkness, and it periodically releases a short-range
 * sculk shriek that slows and blinds nearby players.
 */
public class SculkVillagerEntity extends ZombieVillagerEntity {

    private int shriekCooldown = 80;

    public SculkVillagerEntity(EntityType<? extends ZombieVillagerEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createSculkVillagerAttributes() {
        // Keep the zombie attribute set (including ZOMBIE_SPAWN_REINFORCEMENTS,
        // which ZombieEntity.initialize expects) and override the values.
        return ZombieEntity.createZombieAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 24.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0D)
                .add(EntityAttributes.GENERIC_ARMOR, 3.0D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0D);
    }

    // Sculk creatures do not burn in daylight.
    @Override
    protected boolean burnsInDaylight() {
        return false;
    }

    @Override
    public boolean tryAttack(Entity target) {
        boolean hit = super.tryAttack(target);
        if (hit && target instanceof LivingEntity living && getWorld() instanceof ServerWorld world) {
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 100, 0));
            world.playSound(null, getBlockPos(), SoundEvents.BLOCK_SCULK_SHRIEKER_SHRIEK,
                    SoundCategory.HOSTILE, 0.8F, 1.2F);
            world.spawnParticles(ParticleTypes.SCULK_SOUL,
                    living.getX(), living.getY() + 1.0D, living.getZ(),
                    12, 0.25D, 0.35D, 0.25D, 0.02D);
        }
        return hit;
    }

    // Sculk creatures do not turn on the village's natural Sculk Iron Golem.
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target instanceof SculkIronGolemEntity) {
            return;
        }
        super.setTarget(target);
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) {
            return;
        }
        if (shriekCooldown > 0) {
            shriekCooldown--;
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || squaredDistanceTo(target) > 64.0D) {
            return;
        }
        shriekCooldown = 140;
        if (getWorld() instanceof ServerWorld world) {
            world.playSound(null, getBlockPos(), SoundEvents.BLOCK_SCULK_SHRIEKER_SHRIEK,
                    SoundCategory.HOSTILE, 1.3F, 0.8F);
            world.spawnParticles(ParticleTypes.SCULK_SOUL,
                    getX(), getY() + 1.0D, getZ(), 36, 2.0D, 0.5D, 2.0D, 0.08D);
            for (PlayerEntity player : world.getEntitiesByClass(PlayerEntity.class,
                    getBoundingBox().expand(6.0D), PlayerEntity::isAlive)) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 120, 0));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0));
            }
        }
    }
}
