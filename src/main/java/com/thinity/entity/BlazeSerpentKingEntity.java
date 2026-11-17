package com.thinity.entity;

import com.thinity.entity.goal.SerpentMeleeAttackGoal;
import com.thinity.entity.goal.SerpentRangedAttackGoal;
import com.thinity.network.BoneBox;
import com.thinity.registry.ModEntities;
import com.thinity.registry.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.animation.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Blaze Serpent King. Handles awakening, directional flame breath, client-driven
 * bone hitboxes, and the final rage phase. The server collision box is deliberately
 * smaller than the visual GeckoLib model.
 */
public class BlazeSerpentKingEntity extends HostileEntity implements GeoEntity {

    private final AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);

    private static final RawAnimation IDLE   = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("attack");

    private static final double AWAKEN_DETECT_RANGE = 32.0D;

    private static final int AWAKEN_LOCK_TICKS = 35;

    private static final int DISENGAGE_DELAY_TICKS = 40;

    // Maximum reach of the flame cone; the crown proximity check uses the same value.
    public static final double FLAME_RANGE = 26.0D;

    private static final double FLAME_HALF_ANGLE = Math.toRadians(20.0D);

    private static final double FLAME_VERTICAL_RANGE = 4.0D;

    private static final int FLAME_DAMAGE_INTERVAL = 20;

    private static final float FLAME_DAMAGE_PER_SECOND = 4.0F;

    private static final float FLAME_BURN_SECONDS = 4.0F;

    private static final int FLAME_DURATION_TICKS = 40;

    // Disable this if the extra bone hitbox entities hurt performance.
    public static final boolean ENABLE_BONE_HITBOXES = true;

    // The server-side collision box is deliberately smaller than the animated model.
    private static final double BODY_HALF_WIDTH = 4.0D;

    private static final double ANIMATION_HALF_WIDTH = 16.0D;

    private static final double BODY_HEIGHT = 2.9D;

    private static final double BODY_SIDE_OFFSET = 1.64D;

    private static final double BODY_FORWARD_OFFSET = 2.13D;

    private static final int ANIMATION_CENTER_TIMEOUT = 10;

    public boolean hasAwakened = false;

    public int awakenPhase = 0;

    public int phaseTimer = 0;

    public boolean isRaging = false;

    private int awakenLockTicks = 0;

    private int disengageTicks = 0;

    private static final TrackedData<Boolean> ATTACK_ANIM =
            DataTracker.registerData(BlazeSerpentKingEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    public int attackAnimTimer = 0;

    private int attackCooldownTicks = 0;

    private int constrictCooldown = 0;

    private boolean wasAnimationActive = false;

    private final Map<String, BoneHitboxEntity> boneHitboxes = new HashMap<>();

    public int lastHitboxSyncAge = -1;

    private double animationCenterX;
    private double animationCenterY;
    private double animationCenterZ;
    private int animationCenterAge = -1000;
    private boolean hasAnimationCenter = false;

    public void setAnimationBoxCenter(double x, double y, double z) {
        this.animationCenterX = x;
        this.animationCenterY = y;
        this.animationCenterZ = z;
        this.animationCenterAge = this.age;
        this.hasAnimationCenter = true;
    }

    private double animationMinX, animationMinZ, animationMaxX, animationMaxZ;
    private int animationBoundsAge = -1000;
    private boolean hasAnimationBounds = false;

    public void setAnimationBounds(double minX, double minY, double minZ,
                                   double maxX, double maxY, double maxZ) {
        this.animationMinX = minX;
        this.animationMinZ = minZ;
        this.animationMaxX = maxX;
        this.animationMaxZ = maxZ;
        this.animationBoundsAge = this.age;
        this.hasAnimationBounds = true;
    }

    private final Map<UUID, Integer> lastFlameDamageAge = new HashMap<>();

    // Bone boxes are produced from client animation bounds; reuse one invisible hitbox per bone
    // and discard bones that disappeared from the current animation.
    public void updateBoneHitboxes(List<BoneBox> boxes) {
        if (this.getWorld().isClient || !ENABLE_BONE_HITBOXES) return;

        Set<String> seen = new HashSet<>();

        for (BoneBox boneBox : boxes) {
            if (!seen.add(boneBox.bone())) continue;

            Box box = boneBox.toBox();
            BoneHitboxEntity part = this.boneHitboxes.get(boneBox.bone());

            if (part == null || !part.isAlive() || part.getWorld() != this.getWorld()) {
                part = new BoneHitboxEntity(ModEntities.BONE_HITBOX, this.getWorld());
                part.setOwner(this);
                part.setBoneName(boneBox.bone());
                part.setPartBox(box);
                this.getWorld().spawnEntity(part);
                this.boneHitboxes.put(boneBox.bone(), part);
            } else {
                part.setPartBox(box);
            }

            part.markUpdated();
        }

        this.boneHitboxes.entrySet().removeIf(entry -> {
            if (seen.contains(entry.getKey())) {
                return false;
            }
            entry.getValue().discard();
            return true;
        });
    }

    private void clearBoneHitboxes() {
        for (BoneHitboxEntity part : this.boneHitboxes.values()) {
            part.discard();
        }
        this.boneHitboxes.clear();
    }

    public boolean isAwakening() {
        return awakenLockTicks > 0;
    }

    public boolean isEngaged() {
        return this.hasAwakened && this.awakenLockTicks <= 0;
    }

    public boolean isWalking = false;

    public Vec3d touBoneWorldPos = Vec3d.ZERO;
    public Vec3d shentiBoneWorldPos = Vec3d.ZERO;
    public Vec3d bone2BoneWorldPos = Vec3d.ZERO;
    public Vec3d bone3BoneWorldPos = Vec3d.ZERO;
    public Vec3d bone4BoneWorldPos = Vec3d.ZERO;
    public Vec3d bone5BoneWorldPos = Vec3d.ZERO;
    public Vec3d bone6BoneWorldPos = Vec3d.ZERO;
    public Vec3d bone7BoneWorldPos = Vec3d.ZERO;
    public Vec3d bone8BoneWorldPos = Vec3d.ZERO;
    public Vec3d bone9BoneWorldPos = Vec3d.ZERO;
    public Vec3d bone10BoneWorldPos = Vec3d.ZERO;
    public Vec3d bone11BoneWorldPos = Vec3d.ZERO;
    public Vec3d bone12BoneWorldPos = Vec3d.ZERO;
    public Vec3d bone13BoneWorldPos = Vec3d.ZERO;
    public Vec3d bone14BoneWorldPos = Vec3d.ZERO;
    public Vec3d bone15BoneWorldPos = Vec3d.ZERO;
    public Vec3d bone17BoneWorldPos = Vec3d.ZERO;
    public Vec3d lianjiaBoneWorldPos = Vec3d.ZERO;
    public Vec3d shangeBoneWorldPos = Vec3d.ZERO;
    public Vec3d xiaeBoneWorldPos = Vec3d.ZERO;
    public Vec3d shetouBoneWorldPos = Vec3d.ZERO;
    public Vec3d quanbuBoneWorldPos = Vec3d.ZERO;
    public Vec3d boneBoneWorldPos = Vec3d.ZERO;

    public BlazeSerpentKingEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.ignoreCameraFrustum = true;
        this.setPersistent();
        this.experiencePoints = 700;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(ATTACK_ANIM, false);
    }

    @Override
    // The animation can extend far beyond the idle body, so the collision box grows while attacking.
    protected Box calculateBoundingBox() {
        double half = this.isAnimationActive() ? ANIMATION_HALF_WIDTH : BODY_HALF_WIDTH;
        return new Box(
                this.getX() - half, this.getY(), this.getZ() - half,
                this.getX() + half, this.getY() + BODY_HEIGHT,
                this.getZ() + half);
    }

    public boolean isAnimationActive() {
        return this.isAttackAnimating() || this.isAwakening();
    }

    // The model is much wider than a normal mob; try progressively farther positions to unstick it.
    private void pushOutOfBlocks(Box box) {
        double[] radii = {1.0D, 2.0D, 4.0D, 8.0D};
        int[] dx = {1, -1, 0, 0};
        int[] dz = {0, 0, 1, -1};
        for (double radius : radii) {
            for (int i = 0; i < 4; i++) {
                double nx = this.getX() + dx[i] * radius;
                double nz = this.getZ() + dz[i] * radius;
                Box test = box.offset(nx - this.getX(), 0.0D, nz - this.getZ());
                if (this.getWorld().isSpaceEmpty(this, test)) {
                    this.setPosition(nx, this.getY(), nz);
                    this.setBoundingBox(this.calculateBoundingBox());
                    return;
                }
            }
        }
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 200.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 14.0D)
                .add(EntityAttributes.GENERIC_ATTACK_SPEED, 1.6D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.165D)
                .add(EntityAttributes.GENERIC_ARMOR, 8.0D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 68.0D)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.84D);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new SwimGoal(this));
        this.goalSelector.add(3, new SerpentRangedAttackGoal(this));
        this.goalSelector.add(4, new SerpentMeleeAttackGoal(this, 1.0D, true));

        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.add(2, new RevengeGoal(this));
    }

    @Override
    public void tick() {
        super.tick();

        this.extinguish();

        if (!this.getWorld().isClient) {
            this.updateEngagement();
            this.boneHitboxes.entrySet().removeIf(entry -> !entry.getValue().isAlive());
            if (this.constrictCooldown > 0) {
                this.constrictCooldown--;
            }
            this.tryConstrict();
        }

        if (this.age <= 1) {
            this.bodyYaw = this.getYaw();
            this.headYaw = this.getYaw();
        }

        LivingEntity target = this.getTarget();
        if (target != null && this.hasAwakened && target.isAlive()) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();

            if (dx * dx + dz * dz > 1.0E-4D) {
                float targetYaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
                float newYaw = this.getYaw() + MathHelper.wrapDegrees(targetYaw - this.getYaw()) * 0.25F;
                this.setYaw(newYaw);
                this.bodyYaw = newYaw;
                this.headYaw = newYaw;
                this.getLookControl().lookAt(target, 30.0F, 30.0F);
            }
        }

        if (this.isAwakening()) {
            this.getNavigation().stop();
            Vec3d velocity = this.getVelocity();
            this.setVelocity(0.0D, velocity.y, 0.0D);
        }

        this.setBoundingBox(this.calculateBoundingBox());

        if (!this.getWorld().isClient) {
            boolean animationActive = this.isAnimationActive();
            if (animationActive && !this.wasAnimationActive
                    && !this.getWorld().isSpaceEmpty(this, this.getBoundingBox())) {
                this.pushOutOfBlocks(this.getBoundingBox());
            }
            this.wasAnimationActive = animationActive;
        }

        this.isWalking = !this.getNavigation().isIdle();

        if (!this.getWorld().isClient && this.getHealth() < this.getMaxHealth() * 0.305 && !isRaging) {
            enterRageMode();
        }

        if (!this.getWorld().isClient) {
            if (this.attackCooldownTicks > 0) {
                this.attackCooldownTicks--;
            }
            if (this.isAttackAnimating()) {
                this.tickFlameDamage();
                if (--this.attackAnimTimer <= 0) {
                    this.setAttackAnimating(false);
                    this.stopTriggeredAnim("controller", "attack");

                    this.attackCooldownTicks = 60;
                }
            }
        } else if (this.isAttackAnimating()) {
            spawnFireParticles();
        }
    }

    private void updateEngagement() {
        if (!this.isAlive() || this.isRemoved()) return;

        if (!this.hasAwakened) {
            PlayerEntity player = this.findVisiblePlayer(AWAKEN_DETECT_RANGE);
            if (player != null) {
                this.startAwakening(player);
            }
            return;
        }

        if (this.awakenLockTicks > 0) {
            this.awakenLockTicks--;
            this.phaseTimer = this.awakenLockTicks;
            if (this.awakenLockTicks == 0) {
                this.finishAwakening();
            }
            return;
        }

        PlayerEntity player = this.findNearestPlayer(this.getEngageLoseRange());
        if (player == null) {
            if (++this.disengageTicks >= DISENGAGE_DELAY_TICKS) {
                this.disengage();
            }
            return;
        }

        this.disengageTicks = 0;

        LivingEntity currentTarget = this.getTarget();
        if (currentTarget == null
                || !currentTarget.isAlive()
                || (currentTarget instanceof PlayerEntity currentPlayer && currentPlayer.isSpectator())
                || this.squaredDistanceTo(currentTarget) > this.getEngageLoseRange() * this.getEngageLoseRange()) {
            this.setTarget(player);
        }
    }

    public void startAwakening(PlayerEntity player) {
        if (this.getWorld().isClient || this.hasAwakened || player == null) return;

        this.hasAwakened = true;
        this.awakenPhase = 2;
        this.awakenLockTicks = 0;
        this.phaseTimer = 0;
        this.disengageTicks = 0;

        this.setTarget(player);
        this.getNavigation().stop();
        this.getLookControl().lookAt(player, 30.0F, 30.0F);

        this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 3.0F, 0.5F);
    }

    private void finishAwakening() {
        this.awakenPhase = 2;
        this.phaseTimer = 0;
    }

    private void disengage() {
        this.hasAwakened = false;
        this.awakenPhase = 0;
        this.awakenLockTicks = 0;
        this.phaseTimer = 0;
        this.disengageTicks = 0;

        this.setAttackAnimating(false);
        this.attackAnimTimer = 0;
        this.lastFlameDamageAge.clear();

        this.setTarget(null);
        this.getNavigation().stop();
    }

    private double getEngageLoseRange() {
        return this.getAttributeValue(EntityAttributes.GENERIC_FOLLOW_RANGE);
    }

    private PlayerEntity findVisiblePlayer(double range) {
        PlayerEntity best = null;
        double bestSquared = range * range;

        for (PlayerEntity player : this.getWorld().getPlayers()) {
            if (!isValidPlayer(player)) continue;

            double squaredDistance = player.squaredDistanceTo(this);
            if (squaredDistance > bestSquared || !this.canSee(player)) continue;

            bestSquared = squaredDistance;
            best = player;
        }

        return best;
    }

    private PlayerEntity findNearestPlayer(double range) {
        PlayerEntity best = null;
        double bestSquared = range * range;

        for (PlayerEntity player : this.getWorld().getPlayers()) {
            if (!isValidPlayer(player)) continue;

            double squaredDistance = player.squaredDistanceTo(this);
            if (squaredDistance > bestSquared) continue;

            bestSquared = squaredDistance;
            best = player;
        }

        return best;
    }

    private static boolean isValidPlayer(PlayerEntity player) {
        return player.isAlive() && !player.isSpectator();
    }

    // Minecraft yaw: 0 faces +Z, so the horizontal forward vector is (-sin(yaw), 0, cos(yaw)).
    private Vec3d getFlameForward() {
        double yaw = Math.toRadians(this.getYaw());
        return new Vec3d(-Math.sin(yaw), 0.0D, Math.cos(yaw));
    }

    // Applies cone damage at most once per second per player.
    private void tickFlameDamage() {
        Vec3d forward = this.getFlameForward();
        double rangeSquared = FLAME_RANGE * FLAME_RANGE;
        double minDot = Math.cos(FLAME_HALF_ANGLE);

        for (PlayerEntity player : this.getWorld().getPlayers()) {
            if (!isValidPlayer(player)) continue;

            double dx = player.getX() - this.getX();
            double dz = player.getZ() - this.getZ();
            double horizontalSquared = dx * dx + dz * dz;
            if (horizontalSquared > rangeSquared) continue;

            double vertical = Math.abs(player.getBodyY(0.5D) - (this.getY() + 1.5D));
            if (vertical > FLAME_VERTICAL_RANGE) continue;

            double horizontal = Math.sqrt(horizontalSquared);
            if (horizontal > 1.0E-3D) {
                double dot = (dx * forward.x + dz * forward.z) / horizontal;
                if (dot < minDot) continue;
            }

            if (!this.canSee(player)) continue;

            if (player.getFireTicks() <= 0) {
                player.setOnFireFor(FLAME_BURN_SECONDS);
            }

            int lastAge = this.lastFlameDamageAge.getOrDefault(player.getUuid(), -1000);
            if (this.age - lastAge >= FLAME_DAMAGE_INTERVAL) {
                this.lastFlameDamageAge.put(player.getUuid(), this.age);
                player.damage(this.getDamageSources().mobAttack(this), FLAME_DAMAGE_PER_SECOND);
            }
        }
    }

    // Client-only fire cone; origin follows the animated 'tou' bone when available.
    private void spawnFireParticles() {
        Vec3d forward = this.getFlameForward();

        Vec3d origin = this.touBoneWorldPos;
        if (origin.equals(Vec3d.ZERO) || origin.squaredDistanceTo(this.getPos()) > 36.0D) {
            origin = this.getPos().add(0.0D, 2.6D, 0.0D).add(forward.multiply(1.0D));
        }

        for (int i = 0; i < 16; i++) {

            double distance = Math.pow(this.getRandom().nextDouble(), 1.2D) * FLAME_RANGE;
            double angle = (this.getRandom().nextDouble() - 0.5D) * 2.0D * FLAME_HALF_ANGLE;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);

            double dirX = forward.x * cos - forward.z * sin;
            double dirZ = forward.x * sin + forward.z * cos;

            double spread = 0.25D + distance * 0.035D;
            double x = origin.x + dirX * distance + (this.getRandom().nextDouble() - 0.5D) * spread;
            double y = origin.y - distance * 0.05D + (this.getRandom().nextDouble() - 0.5D) * spread * 0.8D;
            double z = origin.z + dirZ * distance + (this.getRandom().nextDouble() - 0.5D) * spread;

            this.getWorld().addParticle(
                    this.getRandom().nextInt(4) == 0 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME,
                    x, y, z,
                    dirX * 0.06D + (this.getRandom().nextDouble() - 0.5D) * 0.02D,
                    0.02D + (this.getRandom().nextDouble() - 0.5D) * 0.02D,
                    dirZ * 0.06D + (this.getRandom().nextDouble() - 0.5D) * 0.02D);
        }

        if (this.age % 3 == 0) {
            this.getWorld().addParticle(
                    ParticleTypes.LARGE_SMOKE,
                    origin.x, origin.y, origin.z,
                    0.0D, 0.03D, 0.0D);
        }
    }

    public boolean isAttackAnimating() {
        return this.dataTracker.get(ATTACK_ANIM);
    }

    public boolean canTriggerAttack() {
        return !this.isAttackAnimating() && this.attackCooldownTicks <= 0;
    }

    private void setAttackAnimating(boolean attacking) {
        this.dataTracker.set(ATTACK_ANIM, attacking);
    }

    public void triggerAttackAnimation() {
        if (!this.canTriggerAttack()) {
            return;
        }
        this.setAttackAnimating(true);
        this.attackAnimTimer = FLAME_DURATION_TICKS;
        this.swingHand(Hand.MAIN_HAND);
        this.playSound(SoundEvents.ENTITY_BLAZE_SHOOT, 1.0F, 1.0F);

        this.triggerAnim("controller", "attack");
    }

    // Close-range constriction: roots the player with heavy slowness and weakens them.
    private void tryConstrict() {
        if (this.constrictCooldown > 0) {
            return;
        }
        if (!(this.getTarget() instanceof PlayerEntity player) || !player.isAlive()) {
            return;
        }
        if (this.squaredDistanceTo(player) > 36.0D || !this.canSee(player)) {
            return;
        }

        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 4));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 60, 1));
        this.constrictCooldown = 160;
        this.playSound(ModSounds.BLAZE_SERPENT_ROAR, 1.0F, 0.8F);

        if (this.getWorld() instanceof ServerWorld server) {
            Vec3d p = player.getPos();
            for (int i = 0; i < 36; i++) {
                double angle = this.random.nextDouble() * Math.PI * 2.0D;
                double radius = 1.0D + this.random.nextDouble() * 1.5D;
                server.spawnParticles(ParticleTypes.FLAME,
                        p.x + Math.cos(angle) * radius,
                        p.y + 0.2D + this.random.nextDouble() * 1.5D,
                        p.z + Math.sin(angle) * radius,
                        1, 0.02D, 0.02D, 0.02D, 0.01D);
            }
        }
    }

    // Rage is one-way and triggers below 30% health.
    private void enterRageMode() {
        isRaging = true;
        this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.418D);
        this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(20.0D);
        this.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).setBaseValue(11.0D);

        this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 2.5F, 0.5F);

        this.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 370, 0));
        this.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 450, 0));
    }

    @Override
    public boolean tryAttack(Entity target) {

        if (!this.isEngaged()) return false;

        boolean success = super.tryAttack(target);
        if (success && target instanceof PlayerEntity player) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 145, 2));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 125, 0));
        }
        return success;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean isFireImmune() {
        return true;
    }

    @Override
    public void setFireTicks(int fireTicks) {
        super.setFireTicks(0);
    }

    @Override
    public int getFireTicks() {
        return 0;
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.getWorld().isClient) {
            this.clearBoneHitboxes();
        }
        super.remove(reason);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {

        if (source.isIn(DamageTypeTags.IS_FIRE)) {
            return false;
        }

        boolean damaged = super.damage(source, amount);

        if (!this.getWorld().isClient && damaged && !this.hasAwakened
                && source.getAttacker() instanceof PlayerEntity player) {
            this.startAwakening(player);
        }

        return damaged;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 10, this::predicate)
                .triggerableAnim("attack", ATTACK));
    }

    private <T extends GeoAnimatable> PlayState predicate(AnimationState<T> state) {
        if (this.isDead()) return PlayState.STOP;

        var controller = state.getController();
        controller.setAnimationSpeed(this.isRaging ? 1.37F : 1.0F);

        return state.setAndContinue(IDLE);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object object) {
        return age;
    }

    @Override
    public net.minecraft.sound.SoundEvent getAmbientSound() {
        return ModSounds.BLAZE_SERPENT_ROAR;
    }

    @Override
    protected net.minecraft.sound.SoundEvent getDeathSound() {
        return ModSounds.BOSS_DEATH;
    }
}
