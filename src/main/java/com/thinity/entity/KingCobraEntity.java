package com.thinity.entity;

import com.thinity.registry.ModEntities;
import com.thinity.registry.ModSounds;
import com.thinity.effect.ModEffects;
import com.thinity.entity.goal.KingCobraAttackGoal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.UUID;

/**
 * King Cobra. Two-phase boss with bite, grab/throw, and a synchronized second-phase
 * state. The boss bar is server-side only.
 */
public class KingCobraEntity extends HostileEntity implements GeoEntity {

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation ATTACK1 = RawAnimation.begin().thenPlay("attack1");
    private static final RawAnimation ATTACK2 = RawAnimation.begin().thenPlay("attack2");

    private static final TrackedData<Boolean> ATTACK_ANIM =
            DataTracker.registerData(KingCobraEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    // Synced to clients so the model and animations can react to phase two.
    private static final TrackedData<Boolean> SECOND_PHASE =
            DataTracker.registerData(KingCobraEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private static final double NORMAL_HALF_WIDTH = 3.5D;
    private static final double BODY_HEIGHT = 5.5D;

    private final ServerBossBar bossBar = new ServerBossBar(
            Text.translatable("entity.thinity.king_cobra"),
            BossBar.Color.PURPLE,
            BossBar.Style.PROGRESS
    );
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private boolean isSecondPhase = false;
    private int attackAnimTimer = 0;
    private int attackCooldownTicks = 0;
    private int attackVariant = 0;

    private int attackPauseTicks = 0;

    private int patternTimer = 0;
    private int gapAttackTimer = 0;
    private boolean pendingGrab = false;

    private UUID grabbedPlayerUuid;
    private int grabTicks = 0;
    private static final int GRAB_MAX_TICKS = 60;

    public KingCobraEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 1000;
        this.ignoreCameraFrustum = true;
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 200.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 12.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.33D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 30.0D)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.9D);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(ATTACK_ANIM, false);
        builder.add(SECOND_PHASE, false);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new KingCobraAttackGoal(this, 1.25D, false));
        this.goalSelector.add(3, new WanderAroundGoal(this, 0.7D));
        this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 30.0F));
        this.goalSelector.add(5, new LookAroundGoal(this));

        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        registrar.add(new AnimationController<>(this, "controller", 6, this::predicate)
                .triggerableAnim("attack1", ATTACK1)
                .triggerableAnim("attack2", ATTACK2));
    }

    private <E extends GeoEntity> PlayState predicate(AnimationState<E> event) {
        if (this.isDead()) {
            return PlayState.STOP;
        }

        return event.setAndContinue(IDLE);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public boolean isAttackAnimating() {
        return this.dataTracker.get(ATTACK_ANIM);
    }

    private void setAttackAnimating(boolean value) {
        this.dataTracker.set(ATTACK_ANIM, value);
    }

    // attack1 is a bite that starts a grab; attack2 is the phase-two variant with its own VFX.
    public void triggerAttackAnimation(String name) {
        if (this.getWorld().isClient || this.isAttackAnimating() || this.isGrabbing()) {
            return;
        }
        this.setAttackAnimating(true);
        this.attackAnimTimer = "attack2".equals(name) ? 26 : 20;
        this.attackVariant = "attack2".equals(name) ? 1 : 0;
        this.pendingGrab = "attack1".equals(name);
        this.triggerAnim("controller", name);

        if ("attack2".equals(name)) {
            this.spawnPurpleEffect();
        }
    }

    // Phase-two telegraph: expanding dragon-breath rings around the head.
    private void spawnPurpleEffect() {
        if (!(this.getWorld() instanceof ServerWorld server)) {
            return;
        }

        Vec3d center = this.getHeadPos();

        for (int ring = 1; ring <= 3; ring++) {
            double radius = ring * 1.2D;
            int count = 16;
            for (int i = 0; i < count; i++) {
                double angle = Math.PI * 2.0D * i / count;
                Vec3d p = center.add(Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius);
                server.spawnParticles(ParticleTypes.DRAGON_BREATH,
                        p.x, p.y, p.z, 1, 0.05D, 0.05D, 0.05D, 0.01D);
            }
        }

        server.spawnParticles(ParticleTypes.PORTAL,
                center.x, center.y, center.z, 40, 1.0D, 1.0D, 1.0D, 0.1D);
        server.spawnParticles(ParticleTypes.WITCH,
                center.x, center.y, center.z, 20, 1.2D, 1.0D, 1.2D, 0.05D);

        Box poisonBox = new Box(center.add(-5.0D, -3.0D, -5.0D), center.add(5.0D, 3.0D, 5.0D));
        for (PlayerEntity player : server.getEntitiesByClass(PlayerEntity.class, poisonBox, PlayerEntity::isAlive)) {
            player.addStatusEffect(new StatusEffectInstance(ModEffects.getSnakePoisonEntry(), 100, 0));
        }
    }

    @Override
    // Phase two starts at 50% health. Attacks lock movement until the animation timer ends,
    // then a short pause gives the player a window to counterattack.
    public void tick() {
        super.tick();

        if (!this.getWorld().isClient) {

            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive()) {
                double dx = target.getX() - this.getX();
                double dz = target.getZ() - this.getZ();

                if (dx * dx + dz * dz > 1.0E-4D) {

                    float targetYaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F + 180.0F;
                    float newYaw = this.getYaw() + MathHelper.wrapDegrees(targetYaw - this.getYaw()) * 0.25F;
                    this.setYaw(newYaw);
                    this.bodyYaw = newYaw;
                    this.headYaw = newYaw;
                    this.getLookControl().lookAt(target, 30.0F, 30.0F);
                }
            }

            this.bossBar.setPercent(this.getHealth() / this.getMaxHealth());

            if (!this.isSecondPhase() && this.getHealth() <= this.getMaxHealth() * 0.5F) {
                this.enterSecondPhase();
            }

            if (this.isGrabbing()) {
                this.tickGrab();
                return;
            }

            if (this.isAttackAnimating()) {
                if (--this.attackAnimTimer <= 0) {
                    this.setAttackAnimating(false);
                    this.stopTriggeredAnim("controller", this.attackVariant == 1 ? "attack2" : "attack1");
                    if (this.pendingGrab) {
                        this.pendingGrab = false;
                        this.tryGrab();
                    }

                    this.attackPauseTicks = 40;
                }
                return;
            }

            if (this.attackPauseTicks > 0) {
                this.attackPauseTicks--;
                return;
            }

            this.triggerAttackAnimation(this.isSecondPhase() ? "attack2" : "attack1");
        }
    }

    private Vec3d getForward() {
        double yaw = Math.toRadians(this.getYaw());
        return new Vec3d(-Math.sin(yaw), 0.0D, Math.cos(yaw));
    }

    private Vec3d getHeadPos() {
        Vec3d forward = this.getForward();

        return this.getPos().add(-forward.x * 2.2D, 4.0D, -forward.z * 2.2D);
    }

    private Vec3d getGrabHoldPos() {
        Vec3d forward = this.getForward();
        return this.getPos().add(-forward.x * 3.0D, 3.2D, -forward.z * 3.0D);
    }

    public boolean isGrabbing() {
        return this.grabbedPlayerUuid != null;
    }

    // attack1 starts a grab; attack2 is the phase-two alternative.
    private void tryGrab() {
        if (this.getWorld().isClient || this.isGrabbing()) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (!(target instanceof PlayerEntity player) || !player.isAlive()
                || player.isSpectator() || this.squaredDistanceTo(player) > 64.0D) {
            return;
        }
        this.startGrab(player);
    }

    private void startGrab(PlayerEntity player) {
        this.grabbedPlayerUuid = player.getUuid();
        this.grabTicks = 0;
        this.getNavigation().stop();
        this.setTarget(player);
        this.setAttackAnimating(false);
        this.stopTriggeredAnim("controller", this.attackVariant == 1 ? "attack2" : "attack1");

        player.setVelocity(0.0D, 0.0D, 0.0D);
        player.velocityModified = true;
        player.setNoGravity(true);
        this.holdPlayer(player);

        player.damage(this.getDamageSources().mobAttack(this), 6.0F);
        this.playSound(SoundEvents.ENTITY_SPIDER_HURT, 1.0F, 0.6F);
    }

    private void holdPlayer(PlayerEntity player) {
        Vec3d hold = this.getGrabHoldPos();
        player.requestTeleport(hold.x, hold.y, hold.z);
        player.setVelocity(0.0D, 0.0D, 0.0D);
        player.velocityModified = true;
    }

    // The grabbed player is held in front of the boss for up to 3 seconds.
    private void tickGrab() {
        if (this.getServer() == null) {
            return;
        }
        ServerPlayerEntity player = this.getServer().getPlayerManager().getPlayer(this.grabbedPlayerUuid);
        if (player == null || !player.isAlive() || player.isSpectator()) {
            this.releaseGrab();
            return;
        }

        this.getNavigation().stop();
        this.getLookControl().lookAt(player, 30.0F, 30.0F);
        this.holdPlayer(player);

        if (++this.grabTicks > GRAB_MAX_TICKS) {
            this.releaseGrab();
        }
    }

    private void releaseGrab() {
        ServerPlayerEntity player = this.getServer() == null
                ? null
                : this.getServer().getPlayerManager().getPlayer(this.grabbedPlayerUuid);
        if (player != null) {
            Vec3d forward = this.getForward();
            player.setNoGravity(false);
            player.setVelocity(-forward.x * 0.5D, 0.35D, -forward.z * 0.5D);
            player.velocityModified = true;
        }

        this.grabbedPlayerUuid = null;
        this.grabTicks = 0;
        this.attackPauseTicks = 40;
        this.gapAttackTimer = 0;
    }

    @Override
    // A grabbed player can break free by looking at the cobra's head and hitting it.
    public boolean damage(DamageSource source, float amount) {
        if (!this.getWorld().isClient && this.isGrabbing()
                && source.getAttacker() instanceof PlayerEntity player
                && player.getUuid().equals(this.grabbedPlayerUuid)) {
            Vec3d look = player.getRotationVec(1.0F).normalize();
            Vec3d toHead = this.getHeadPos().subtract(player.getEyePos()).normalize();
            if (look.dotProduct(toHead) > 0.8D) {
                this.releaseGrab();
            }
        }
        return super.damage(source, amount);
    }

    @Override
    protected Box calculateBoundingBox() {
        return new Box(
                this.getX() - NORMAL_HALF_WIDTH, this.getY(), this.getZ() - NORMAL_HALF_WIDTH,
                this.getX() + NORMAL_HALF_WIDTH, this.getY() + BODY_HEIGHT,
                this.getZ() + NORMAL_HALF_WIDTH);
    }

    public void enterSecondPhase() {
        this.dataTracker.set(SECOND_PHASE, true);
        this.patternTimer = 0;
        this.gapAttackTimer = 0;
        this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.42D);
        this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(16.0D);

        if (this.getWorld() instanceof net.minecraft.server.world.ServerWorld serverWorld) {
            for (int i = 0; i < this.random.nextInt(3) + 3; i++) {
                EntityType<?> snakeType = ModEntities.SNAKE;
                if (snakeType != null) {
                    Entity entity = snakeType.create(serverWorld);
                    if (entity != null) {
                        entity.refreshPositionAndAngles(
                                this.getX() + this.random.nextDouble() - 1,
                                this.getY(),
                                this.getZ() + this.random.nextDouble() - 1,
                                this.random.nextFloat() * 360.0F,
                                0.0F
                        );
                        serverWorld.spawnEntity(entity);
                    }
                }
            }
        }
    }

    public boolean isSecondPhase() {
        return this.dataTracker.get(SECOND_PHASE);
    }

    @Override
    public boolean tryAttack(Entity target) {
        boolean success = super.tryAttack(target);
        if (success && target instanceof LivingEntity livingTarget) {

            boolean fromAttack1 = this.isAttackAnimating() && this.attackVariant == 0;

            if (fromAttack1) {
                var optionalEntry = Registries.STATUS_EFFECT.getEntry(Identifier.of("thinity", "snake_poison"));
                if (optionalEntry.isPresent()) {
                    livingTarget.addStatusEffect(new StatusEffectInstance(
                            optionalEntry.get(),
                            200,
                            0,
                            false,
                            true,
                            true
                    ), this);
                }

                livingTarget.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.POISON, 160, 1, false, true, true), this);

                livingTarget.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.SLOWNESS, 100, 0, false, true, true), this);
            }

            if (this.isSecondPhase()) {
                livingTarget.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.WEAKNESS, 100, 0, false, true, true), this);
                livingTarget.damage(this.getDamageSources().mobAttack(this), 8.0F);
            }

            this.playSound(SoundEvents.ENTITY_SPIDER_HURT, 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
        }
        return success;
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        this.bossBar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.KING_COBRA_ROAR;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_SPIDER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BOSS_DEATH;
    }

}
