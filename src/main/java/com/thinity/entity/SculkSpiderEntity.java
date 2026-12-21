package com.thinity.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A sculk spider: a venomous ambusher that leaps at distant prey and bites
 * with Poison and Darkness.
 */
public class SculkSpiderEntity extends SpiderEntity {

    private int leapCooldown = 40;

    public SculkSpiderEntity(EntityType<? extends SpiderEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createSculkSpiderAttributes() {
        return SpiderEntity.createSpiderAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 16.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 3.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.35D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0D);
    }

    @Override
    public boolean tryAttack(Entity target) {
        boolean hit = super.tryAttack(target);
        if (hit && target instanceof LivingEntity living && getWorld() instanceof ServerWorld world) {
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 60, 0));
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 40, 0));
            world.playSound(null, getBlockPos(), SoundEvents.BLOCK_SCULK_SHRIEKER_SHRIEK,
                    SoundCategory.HOSTILE, 0.6F, 1.5F);
            world.spawnParticles(ParticleTypes.SCULK_SOUL,
                    living.getX(), living.getY() + 0.7D, living.getZ(),
                    10, 0.25D, 0.3D, 0.25D, 0.02D);
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) {
            return;
        }
        if (leapCooldown > 0) {
            leapCooldown--;
            return;
        }
        if (!isOnGround()) {
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        double distanceSquared = squaredDistanceTo(target);
        if (distanceSquared <= 9.0D || distanceSquared > 64.0D) {
            return;
        }
        Vec3d direction = new Vec3d(target.getX() - getX(), 0.0D, target.getZ() - getZ());
        if (direction.lengthSquared() < 1.0E-4D) {
            return;
        }
        Vec3d normalized = direction.normalize();
        setVelocity(normalized.x * 0.8D, 0.35D, normalized.z * 0.8D);
        velocityDirty = true;
        leapCooldown = 100;
        if (getWorld() instanceof ServerWorld world) {
            world.playSound(null, getBlockPos(), SoundEvents.ENTITY_SPIDER_AMBIENT,
                    SoundCategory.HOSTILE, 1.0F, 0.8F);
            world.spawnParticles(ParticleTypes.SCULK_SOUL,
                    getX(), getY() + 0.2D, getZ(), 10, 0.3D, 0.2D, 0.3D, 0.02D);
        }
    }
}
