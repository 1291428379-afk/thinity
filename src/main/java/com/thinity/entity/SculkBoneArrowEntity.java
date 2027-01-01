package com.thinity.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

/**
 * Projectile fired by the Sculk Bone Bow. Reuses vanilla arrow physics,
 * rendering and pickup; on hitting a living entity it applies Poison II for
 * 5 seconds and Darkness for 3 seconds.
 */
public class SculkBoneArrowEntity extends ArrowEntity {

    public static final int POISON_TICKS = 100;
    public static final int POISON_AMPLIFIER = 1;
    public static final int DARKNESS_TICKS = 60;

    public SculkBoneArrowEntity(EntityType<? extends SculkBoneArrowEntity> entityType, World world) {
        super(entityType, world);
    }

    public SculkBoneArrowEntity(World world, LivingEntity owner, ItemStack stack, ItemStack shotFrom) {
        super(world, owner, stack, shotFrom);
    }

    @Override
    protected void onHit(LivingEntity target) {
        super.onHit(target);
        if (target.getWorld() instanceof ServerWorld serverWorld) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, POISON_TICKS, POISON_AMPLIFIER));
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, DARKNESS_TICKS, 0));
            serverWorld.spawnParticles(ParticleTypes.SCULK_SOUL, target.getX(), target.getBodyY(0.5), target.getZ(),
                    12, 0.35, 0.35, 0.35, 0.02);
        }
    }
}
