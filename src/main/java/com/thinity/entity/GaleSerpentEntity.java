package com.thinity.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Gale Serpent: a Snake Realm sky serpent. It hovers around the island where
 * it spawned and dives at survival players that come close, knocking them
 * back and briefly slowing them with wind shear. It drops feathers, phantom
 * membranes and rarely Sculk Experience.
 */
public class GaleSerpentEntity extends SnakeEntity {

    private int attackCooldown;
    private Vec3d homePos;

    public GaleSerpentEntity(EntityType<? extends AnimalEntity> entityType, World world) {
        super(entityType, world);
        this.setNoGravity(true);
    }

    public static DefaultAttributeContainer.Builder createGaleSerpentAttributes() {
        return SnakeEntity.createSnakeAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 18.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 2.0D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 20.0D);
    }

    @Override
    protected void initGoals() {
        // All movement is custom in tick(): there is no ground pathfinding for
        // this flying serpent.
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            return;
        }
        if (this.homePos == null) {
            this.homePos = this.getPos();
        }
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }

        PlayerEntity target = this.findTarget(16.0D);
        Vec3d desired;
        if (target != null) {
            desired = target.getPos().add(0.0D, Math.max(1.0D, target.getHeight() * 0.75D), 0.0D);
        } else {
            double angle = this.age * 0.025D;
            desired = this.homePos.add(Math.cos(angle) * 5.0D,
                    2.2D + Math.sin(this.age * 0.06D) * 1.0D, Math.sin(angle) * 5.0D);
        }

        Vec3d centre = this.getPos().add(0.0D, 0.8D, 0.0D);
        Vec3d delta = desired.subtract(centre);
        double distance = delta.length();
        if (distance > 0.05D) {
            Vec3d desiredVelocity = delta.multiply(1.0D / distance)
                    .multiply(target != null ? 0.26D : 0.11D);
            this.setVelocity(this.getVelocity().multiply(0.78D).add(desiredVelocity));
        } else {
            this.setVelocity(this.getVelocity().multiply(0.7D));
        }

        if (delta.horizontalLengthSquared() > 0.01D) {
            float yaw = MathHelper.wrapDegrees((float) Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0F);
            this.setYaw(yaw);
            this.bodyYaw = yaw;
            this.headYaw = yaw;
        }

        if (target != null && this.squaredDistanceTo(target) < 7.5D && this.attackCooldown <= 0) {
            this.diveAttack(target);
        }

        // Never drift endlessly away from the island when there is no target.
        if (target == null && this.homePos.squaredDistanceTo(this.getPos()) > 1600.0D) {
            Vec3d pull = this.homePos.subtract(this.getPos()).normalize().multiply(0.05D);
            this.setVelocity(this.getVelocity().add(pull));
        }
    }

    private PlayerEntity findTarget(double range) {
        PlayerEntity best = null;
        double bestDistance = range * range;
        for (PlayerEntity player : this.getWorld().getEntitiesByClass(PlayerEntity.class,
                this.getBoundingBox().expand(range),
                player -> player.isAlive() && !player.isCreative() && !player.isSpectator())) {
            double distance = this.squaredDistanceTo(player);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = player;
            }
        }
        return best;
    }

    private void diveAttack(PlayerEntity target) {
        this.attackCooldown = 50;
        boolean hit = target.damage(this.getWorld().getDamageSources().mobAttack(this), 2.0F);
        Vec3d push = target.getPos().subtract(this.getPos());
        if (push.lengthSquared() > 1.0E-4D) {
            target.takeKnockback(0.8D, push.x, push.z);
        }
        if (hit) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 0));
        }
        this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.ENTITY_PHANTOM_SWOOP, SoundCategory.HOSTILE, 1.0F, 1.35F);
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(ParticleTypes.CLOUD,
                    target.getX(), target.getBodyY(0.5D), target.getZ(), 16, 0.45D, 0.35D, 0.45D, 0.04D);
            serverWorld.spawnParticles(ParticleTypes.WHITE_ASH,
                    target.getX(), target.getBodyY(0.7D), target.getZ(), 8, 0.35D, 0.35D, 0.35D, 0.02D);
        }
    }
}
