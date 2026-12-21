package com.thinity.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/**
 * A sculk crawler: a small swarm hunter that slows its prey and enrages nearby
 * crawlers when hurt.
 */
public class SculkCrawlerEntity extends SilverfishEntity {

    public SculkCrawlerEntity(EntityType<? extends SilverfishEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createSculkCrawlerAttributes() {
        return SilverfishEntity.createSilverfishAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 10.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 2.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0D);
    }

    @Override
    public boolean tryAttack(Entity target) {
        boolean hit = super.tryAttack(target);
        if (hit && target instanceof LivingEntity living && getWorld() instanceof ServerWorld world) {
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0));
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 40, 0));
            world.playSound(null, getBlockPos(), SoundEvents.BLOCK_SCULK_SHRIEKER_SHRIEK,
                    SoundCategory.HOSTILE, 0.5F, 1.8F);
            world.spawnParticles(ParticleTypes.SCULK_SOUL,
                    living.getX(), living.getY() + 0.5D, living.getZ(),
                    8, 0.2D, 0.2D, 0.2D, 0.02D);
        }
        return hit;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean damaged = super.damage(source, amount);
        if (damaged && getWorld() instanceof ServerWorld world) {
            for (SculkCrawlerEntity ally : world.getEntitiesByClass(SculkCrawlerEntity.class,
                    getBoundingBox().expand(8.0D), entity -> entity != this && entity.isAlive())) {
                ally.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 80, 0));
            }
        }
        return damaged;
    }
}
