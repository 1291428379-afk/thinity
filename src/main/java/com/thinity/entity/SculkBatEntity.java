package com.thinity.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * A sculk bat that harasses intruders with periodic sonic screeches. It is a
 * flying ambient pest, not a melee fighter.
 */
public class SculkBatEntity extends BatEntity {

    private int screechCooldown = 50;

    public SculkBatEntity(EntityType<? extends BatEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createSculkBatAttributes() {
        return BatEntity.createBatAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 8.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 2.0D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0D);
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) {
            return;
        }
        if (screechCooldown > 0) {
            screechCooldown--;
            return;
        }
        PlayerEntity nearest = findNearestPlayer(6.0D);
        if (nearest == null) {
            return;
        }
        screechCooldown = 80;
        if (!(getWorld() instanceof ServerWorld world)) {
            return;
        }
        world.playSound(null, getBlockPos(), SoundEvents.BLOCK_SCULK_SHRIEKER_SHRIEK,
                SoundCategory.HOSTILE, 0.8F, 1.6F);
        world.spawnParticles(ParticleTypes.SCULK_SOUL,
                getX(), getY() + 0.3D, getZ(), 16, 0.8D, 0.5D, 0.8D, 0.03D);
        for (PlayerEntity player : world.getEntitiesByClass(PlayerEntity.class,
                getBoundingBox().expand(5.0D),
                player -> player.isAlive() && !player.isCreative() && !player.isSpectator())) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 80, 0));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 0));
            player.damage(world.getDamageSources().sonicBoom(this), 2.0F);
        }
    }

    @Nullable
    private PlayerEntity findNearestPlayer(double radius) {
        PlayerEntity best = null;
        double bestDistance = radius * radius;
        for (PlayerEntity player : getWorld().getEntitiesByClass(PlayerEntity.class,
                getBoundingBox().expand(radius),
                player -> player.isAlive() && !player.isCreative() && !player.isSpectator())) {
            double distance = squaredDistanceTo(player);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = player;
            }
        }
        return best;
    }
}
