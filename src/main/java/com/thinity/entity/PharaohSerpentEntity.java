package com.thinity.entity;

import com.thinity.entity.goal.PharaohSerpentAttackGoal;
import com.thinity.registry.ModEntities;
import com.thinity.registry.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Pharaoh Serpent. Desert pyramid boss built around two telegraphed casts:
 * summoning tomb serpents and a weakening roar. Phase two at 50% health raises
 * the summon count and adds blindness to the roar.
 *
 * <p>The visual is a gold-and-teal cobra with a pharaoh headdress, custom
 * GeckoLib geometry/animation and a dedicated 512x512 texture.
 */
public class PharaohSerpentEntity extends HostileEntity implements GeoEntity {

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation SUMMON = RawAnimation.begin().thenPlay("summon");
    private static final RawAnimation ROAR = RawAnimation.begin().thenPlay("roar");
    private static final RawAnimation BITE = RawAnimation.begin().thenPlay("bite");

    private static final int SUMMON_CAST_TICKS = 30;
    private static final int ROAR_CAST_TICKS = 34;
    // Cooldowns are measured from the end of a cast and include a small random spread.
    private static final int PHASE_ONE_COOLDOWN = 80;
    private static final int PHASE_TWO_COOLDOWN = 55;
    private static final int POST_CAST_PAUSE_TICKS = 30;

    private static final double SUMMON_RADIUS = 4.5D;
    private static final double ROAR_RADIUS = 11.0D;
    private static final double CAST_MAX_RANGE = 26.0D;
    private static final double ROAR_MINION_RADIUS = 16.0D;

    // Effect durations are comfortably longer than the cast/cooldown pacing.
    private static final int ROAR_WEAKNESS_TICKS = 160;
    private static final int ROAR_SLOWNESS_TICKS = 160;
    private static final int ROAR_BLINDNESS_TICKS = 120;
    private static final int ROAR_MINION_BUFF_TICKS = 240;

    private final ServerBossBar bossBar = new ServerBossBar(
            Text.translatable("entity.thinity.pharaoh_serpent"),
            BossBar.Color.YELLOW,
            BossBar.Style.PROGRESS
    );
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private boolean secondPhase = false;
    private boolean casting = false;
    private boolean castIsRoar = false;
    private boolean nextCastIsRoar = false;
    private int castTicks = 0;
    private int cooldownTicks = PHASE_ONE_COOLDOWN;
    private int pauseTicks = 0;

    public PharaohSerpentEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 900;
        this.ignoreCameraFrustum = true;
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 200.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 12.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0D)
                .add(EntityAttributes.GENERIC_ARMOR, 4.0D)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.9D);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new PharaohSerpentAttackGoal(this, 1.1D, false));
        this.goalSelector.add(3, new WanderAroundGoal(this, 0.6D));
        this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 40.0F));
        this.goalSelector.add(5, new LookAroundGoal(this));

        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 5, this::predicate)
                .triggerableAnim("summon", SUMMON)
                .triggerableAnim("roar", ROAR)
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
    public void tick() {
        super.tick();

        if (this.getWorld().isClient) {
            return;
        }

        this.bossBar.setPercent(this.getHealth() / this.getMaxHealth());
        this.faceTarget();

        if (!this.secondPhase && this.getHealth() <= this.getMaxHealth() * 0.5F) {
            this.enterSecondPhase();
        }

        if (this.cooldownTicks > 0) {
            this.cooldownTicks--;
        }
        if (this.pauseTicks > 0) {
            this.pauseTicks--;
        }

        // The boss is rooted while its cast telegraph plays, giving the player a window to move.
        if (this.casting) {
            this.getNavigation().stop();
            Vec3d velocity = this.getVelocity();
            this.setVelocity(0.0D, velocity.y, 0.0D);
            if (--this.castTicks <= 0) {
                this.finishCast();
            }
            return;
        }

        if (this.pauseTicks > 0 || this.cooldownTicks > 0) {
            return;
        }

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || target.isSpectator()) {
            return;
        }
        if (this.squaredDistanceTo(target) > CAST_MAX_RANGE * CAST_MAX_RANGE || !this.canSee(target)) {
            return;
        }

        boolean roar = this.nextCastIsRoar;
        this.nextCastIsRoar = !roar;
        this.startCast(roar);
    }

    // Bosses face their target smoothly; the placeholder cube also uses this yaw for particles.
    private void faceTarget() {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }

        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        if (dx * dx + dz * dz < 1.0E-4D) {
            return;
        }

        float targetYaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
        float newYaw = this.getYaw() + MathHelper.wrapDegrees(targetYaw - this.getYaw()) * 0.25F;
        this.setYaw(newYaw);
        this.bodyYaw = newYaw;
        this.headYaw = newYaw;
        this.getLookControl().lookAt(target, 30.0F, 30.0F);
    }

    private void startCast(boolean roar) {
        this.casting = true;
        this.castIsRoar = roar;
        this.castTicks = roar ? ROAR_CAST_TICKS : SUMMON_CAST_TICKS;
        this.getNavigation().stop();

        this.playSound(roar ? SoundEvents.ENTITY_ENDER_DRAGON_GROWL : ModSounds.SNAKE_HISS,
                roar ? 2.0F : 1.4F, roar ? 0.55F : 1.0F);
        this.spawnCastTelegraph(roar);
        this.triggerAnim("controller", roar ? "roar" : "summon");
    }

    private void finishCast() {
        this.casting = false;
        if (this.castIsRoar) {
            this.performRoar();
        } else {
            this.performSummon();
        }
        this.pauseTicks = POST_CAST_PAUSE_TICKS;
        int base = this.secondPhase ? PHASE_TWO_COOLDOWN : PHASE_ONE_COOLDOWN;
        this.cooldownTicks = base + this.random.nextInt(21);
    }

    private void spawnCastTelegraph(boolean roar) {
        if (!(this.getWorld() instanceof ServerWorld server)) {
            return;
        }

        Vec3d center = this.getPos().add(0.0D, 2.0D, 0.0D);
        var particle = roar ? ParticleTypes.WITCH : ParticleTypes.FLAME;
        int rings = roar ? 3 : 2;

        for (int ring = 1; ring <= rings; ring++) {
            double radius = ring * 1.1D;
            int count = 18;
            for (int i = 0; i < count; i++) {
                double angle = Math.PI * 2.0D * i / count;
                server.spawnParticles(particle,
                        center.x + Math.cos(angle) * radius,
                        center.y,
                        center.z + Math.sin(angle) * radius,
                        1, 0.02D, 0.02D, 0.02D, 0.01D);
            }
        }

        server.spawnParticles(ParticleTypes.PORTAL,
                center.x, center.y, center.z, 24, 0.8D, 0.8D, 0.8D, 0.05D);
    }

    private void performSummon() {
        int count = this.secondPhase
                ? 3 + this.random.nextInt(3)   // 3-5 in phase two
                : 2 + this.random.nextInt(3);  // 2-4 in phase one
        this.summonMinions(count);

        if (this.getWorld() instanceof ServerWorld server) {
            server.spawnParticles(ParticleTypes.FLAME,
                    this.getX(), this.getY() + 1.5D, this.getZ(),
                    40, 2.5D, 1.0D, 2.5D, 0.05D);
        }
        this.playSound(ModSounds.SNAKE_HISS, 1.6F, 0.7F);
    }

    // Tomb serpents spawn in a ring around the boss and immediately target its current prey.
    private void summonMinions(int count) {
        if (!(this.getWorld() instanceof ServerWorld server)) {
            return;
        }

        LivingEntity target = this.getTarget();

        for (int i = 0; i < count; i++) {
            PharaohSerpentMinionEntity minion = ModEntities.PHARAOH_SERPENT_MINION.create(server);
            if (minion == null) {
                continue;
            }

            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double radius = 2.5D + this.random.nextDouble() * SUMMON_RADIUS;
            minion.refreshPositionAndAngles(
                    this.getX() + Math.cos(angle) * radius,
                    this.getY(),
                    this.getZ() + Math.sin(angle) * radius,
                    this.random.nextFloat() * 360.0F,
                    0.0F);

            if (target instanceof PlayerEntity player) {
                minion.setTarget(player);
            }

            server.spawnEntity(minion);
            server.spawnParticles(ParticleTypes.PORTAL,
                    minion.getX(), minion.getY() + 0.5D, minion.getZ(),
                    12, 0.3D, 0.5D, 0.3D, 0.02D);
        }
    }

    private void performRoar() {
        if (!(this.getWorld() instanceof ServerWorld server)) {
            return;
        }

        // Debuff nearby players; phase two adds blindness on top of weakness and slowness.
        for (PlayerEntity player : server.getEntitiesByClass(PlayerEntity.class,
                this.getBoundingBox().expand(ROAR_RADIUS), PlayerEntity::isAlive)) {
            if (player.isSpectator()) {
                continue;
            }
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, ROAR_WEAKNESS_TICKS, 0));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, ROAR_SLOWNESS_TICKS, 1));
            if (this.secondPhase) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, ROAR_BLINDNESS_TICKS, 0));
            }
        }

        // The roar empowers the tomb serpents instead of the boss.
        for (PharaohSerpentMinionEntity minion : server.getEntitiesByClass(PharaohSerpentMinionEntity.class,
                this.getBoundingBox().expand(ROAR_MINION_RADIUS), Entity::isAlive)) {
            minion.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, ROAR_MINION_BUFF_TICKS, 1));
            minion.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, ROAR_MINION_BUFF_TICKS, 0));
        }

        Vec3d center = this.getPos().add(0.0D, 1.5D, 0.0D);
        for (int i = 0; i < 60; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double radius = this.random.nextDouble() * ROAR_RADIUS;
            server.spawnParticles(ParticleTypes.WITCH,
                    center.x + Math.cos(angle) * radius,
                    center.y + this.random.nextDouble() * 3.0D,
                    center.z + Math.sin(angle) * radius,
                    1, 0.05D, 0.05D, 0.05D, 0.01D);
        }

        this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 2.5F, 0.5F);
    }

    // Phase two is one-way: 50% health, faster and harder-hitting, and an immediate escort.
    private void enterSecondPhase() {
        this.secondPhase = true;
        this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.36D);
        this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(17.0D);
        this.cooldownTicks = 40;

        this.summonMinions(2);
        this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 2.5F, 0.5F);
        if (!this.casting) {
            this.triggerAnim("controller", "roar");
        }

        if (this.getWorld() instanceof ServerWorld server) {
            server.spawnParticles(ParticleTypes.WITCH,
                    this.getX(), this.getY() + 2.0D, this.getZ(),
                    50, 1.5D, 1.5D, 1.5D, 0.08D);
        }
    }

    @Override
    public boolean tryAttack(Entity target) {
        if (this.casting) {
            return false;
        }
        boolean hit = super.tryAttack(target);
        if (hit) {
            this.triggerAnim("controller", "bite");
        }
        return hit;
    }

    // Tomb serpents do not outlive their summoner.
    @Override
    public void onDeath(DamageSource source) {
        if (!this.getWorld().isClient) {
            this.getWorld().getEntitiesByClass(PharaohSerpentMinionEntity.class,
                    this.getBoundingBox().expand(64.0D), Entity::isAlive).forEach(Entity::discard);
        }
        super.onDeath(source);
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

    public boolean isSecondPhase() {
        return this.secondPhase;
    }

    public boolean isCasting() {
        return this.casting;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.SNAKE_HISS;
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
