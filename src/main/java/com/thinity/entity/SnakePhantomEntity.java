package com.thinity.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Short-lived cosmetic snake shadow shown behind the player when a skill is cast. */
public class SnakePhantomEntity extends Entity implements GeoEntity {

    private static final TrackedData<String> ELEMENT = DataTracker.registerData(
            SnakePhantomEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<String> ANIMATION = DataTracker.registerData(
            SnakePhantomEntity.class, TrackedDataHandlerRegistry.STRING);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int lifetime = 40;

    public SnakePhantomEntity(EntityType<?> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(ELEMENT, "");
        builder.add(ANIMATION, "idle");
    }

    public String getElement() {
        return this.dataTracker.get(ELEMENT);
    }

    public void setElement(String element) {
        this.dataTracker.set(ELEMENT, element == null ? "" : element);
    }

    public void setLifetime(int lifetime) {
        this.lifetime = Math.max(1, lifetime);
    }

    public String getAnimationName() {
        String animation = this.dataTracker.get(ANIMATION);
        return animation == null || animation.isEmpty() ? "idle" : animation;
    }

    public void setAnimation(String animation) {
        this.dataTracker.set(ANIMATION, animation == null || animation.isEmpty() ? "idle" : animation);
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    // Cosmetic entity: no collision, no AI, and a fixed short lifetime.
    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient && this.age > this.lifetime) {
            this.discard();
            return;
        }
        if (!this.getWorld().isClient && this.getWorld() instanceof ServerWorld serverWorld
                && this.age <= this.lifetime) {
            // A rising green coil makes the phantom readable even at a distance.
            double progress = this.age / 40.0D;
            for (int i = 0; i < 4; i++) {
                double t = i / 3.0D;
                double radius = 0.55D * (1.0D - t * 0.45D);
                double angle = t * Math.PI * 3.0D - progress * Math.PI * 2.0D;
                double x = this.getX() + Math.cos(angle) * radius;
                double z = this.getZ() + Math.sin(angle) * radius;
                double y = this.getY() + t * 1.6D;
                serverWorld.spawnParticles("blaze".equals(getElement())
                                ? ParticleTypes.FLAME : ParticleTypes.WITCH,
                        x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "phantom", 2,
                state -> state.setAndContinue(RawAnimation.begin().thenPlay(getAnimationName()))));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}

