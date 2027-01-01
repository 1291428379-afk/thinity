package com.thinity.entity;

import com.thinity.registry.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Tomb serpent summoned by {@link PharaohSerpentEntity}. Fast, fragile and
 * short-lived: it expires after one minute so repeated summons cannot pile up
 * into an unkillable mob.
 */
public class PharaohSerpentMinionEntity extends HostileEntity implements GeoEntity {

    private static final int LIFETIME_TICKS = 1200;
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation BITE = RawAnimation.begin().thenPlay("bite");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public PharaohSerpentMinionEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 5;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 24.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.35D, false));
        this.goalSelector.add(3, new WanderAroundGoal(this, 0.7D));
        this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 16.0F));
        this.goalSelector.add(5, new LookAroundGoal(this));

        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 4, this::predicate)
                .triggerableAnim("bite", BITE));
    }

    private <E extends GeoEntity> PlayState predicate(AnimationState<E> event) {
        if (this.isDead()) {
            return PlayState.STOP;
        }
        return event.setAndContinue(IDLE);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public boolean tryAttack(net.minecraft.entity.Entity target) {
        boolean hit = super.tryAttack(target);
        if (hit) {
            this.triggerAnim("controller", "bite");
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.getWorld().isClient) {
            return;
        }

        if (this.age > LIFETIME_TICKS) {
            if (this.getWorld() instanceof ServerWorld server) {
                server.spawnParticles(ParticleTypes.WITCH,
                        this.getX(), this.getY() + 0.5D, this.getZ(),
                        10, 0.3D, 0.5D, 0.3D, 0.02D);
            }
            this.discard();
            return;
        }

        // A faint purple trail makes the placeholder cube readable at a distance.
        if (this.age % 10 == 0 && this.getWorld() instanceof ServerWorld server) {
            server.spawnParticles(ParticleTypes.PORTAL,
                    this.getX(), this.getY() + 0.4D, this.getZ(),
                    2, 0.2D, 0.2D, 0.2D, 0.01D);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.SNAKE_HISS;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_SPIDER_HURT;
    }
}
