package com.thinity.entity;

import com.thinity.registry.ModEntities;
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
 * 眼镜王蛇 BOSS。
 * 模型/动画/纹理资源：
 * - geo/king_cobra.geo.json
 * - animations/king_cobra.animation.json（walk / attack1 / attack2）
 * - textures/entity/king_cobra.png
 */
public class KingCobraEntity extends HostileEntity implements GeoEntity {

    // ========== 动画 ==========
    /** 攻击结束后的 2 秒停顿姿势（静止 idle）。 */
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation ATTACK1 = RawAnimation.begin().thenPlay("attack1");
    private static final RawAnimation ATTACK2 = RawAnimation.begin().thenPlay("attack2");

    /** 攻击动画状态同步，客户端也要用它来切换碰撞箱。 */
    private static final TrackedData<Boolean> ATTACK_ANIM =
            DataTracker.registerData(KingCobraEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    /** 二阶段状态同步，客户端 predicate 需要知道是否要停掉 attack1 基础循环。 */
    private static final TrackedData<Boolean> SECOND_PHASE =
            DataTracker.registerData(KingCobraEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    // ========== 碰撞箱 ==========
    /** 只有一个碰撞箱：7×7×5.5。 */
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
    /** 攻击动画播完后的 2 秒停顿。 */
    private int attackPauseTicks = 0;

    // 攻击循环：一阶段每 5 秒 attack1；二阶段每 5 秒 attack2，中间补一次 attack1
    private int patternTimer = 0;
    private int gapAttackTimer = 0;
    private boolean pendingGrab = false;

    // 咬住玩家
    private UUID grabbedPlayerUuid;
    private int grabTicks = 0;
    private static final int GRAB_MAX_TICKS = 60;

    public KingCobraEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 1000;
        this.ignoreCameraFrustum = true;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 600.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 16.0D)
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

    // ========== GeckoLib ==========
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
        // 基础姿势用静止 idle；attack1/attack2 播完后回到这里停顿 2 秒
        return event.setAndContinue(IDLE);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    // ========== 攻击 ==========
    public boolean isAttackAnimating() {
        return this.dataTracker.get(ATTACK_ANIM);
    }

    private void setAttackAnimating(boolean value) {
        this.dataTracker.set(ATTACK_ANIM, value);
    }

    public void triggerAttackAnimation(String name) {
        if (this.getWorld().isClient || this.isAttackAnimating() || this.isGrabbing()) {
            return;
        }
        this.setAttackAnimating(true);
        this.attackAnimTimer = "attack2".equals(name) ? 26 : 20;
        this.attackVariant = "attack2".equals(name) ? 1 : 0;
        this.pendingGrab = "attack1".equals(name);
        this.triggerAnim("controller", name);

        // attack2 播放时出现紫色粒子特效
        if ("attack2".equals(name)) {
            this.spawnPurpleEffect();
        }
    }

    /** attack2 的紫色粒子：头部周围三层扩散光环 + 紫色粒子云。 */
    private void spawnPurpleEffect() {
        if (!(this.getWorld() instanceof ServerWorld server)) {
            return;
        }

        Vec3d center = this.getHeadPos();

        // 三层紫色光环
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

        // 头部紫色粒子云
        server.spawnParticles(ParticleTypes.PORTAL,
                center.x, center.y, center.z, 40, 1.0D, 1.0D, 1.0D, 0.1D);
        server.spawnParticles(ParticleTypes.WITCH,
                center.x, center.y, center.z, 20, 1.2D, 1.0D, 1.2D, 0.05D);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.getWorld().isClient) {
            // 有目标时平滑转向目标，避免身体/头原地乱转
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive()) {
                double dx = target.getX() - this.getX();
                double dz = target.getZ() - this.getZ();
                // 目标几乎站在脚下时不更新，避免 atan2 抖动
                if (dx * dx + dz * dz > 1.0E-4D) {
                    // 这个模型头朝 -Z（Blockbench 北），而 MC yaw 0 朝 +Z，所以要 +180°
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

            // 咬住玩家期间锁住攻击循环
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
                    // 攻击播完后停顿 2 秒
                    this.attackPauseTicks = 40;
                }
                return;
            }

            if (this.attackPauseTicks > 0) {
                this.attackPauseTicks--;
                return;
            }

            // 停顿结束，一阶段 attack1、二阶段 attack2
            this.triggerAttackAnimation(this.isSecondPhase() ? "attack2" : "attack1");
        }
    }

    // ========== 咬住 / 挣脱 ==========
    private Vec3d getForward() {
        double yaw = Math.toRadians(this.getYaw());
        return new Vec3d(-Math.sin(yaw), 0.0D, Math.cos(yaw));
    }

    private Vec3d getHeadPos() {
        Vec3d forward = this.getForward();
        // 模型头在 -Z 方向，所以取 -forward；高度按 3 倍模型头部约 4 格
        return this.getPos().add(-forward.x * 2.2D, 4.0D, -forward.z * 2.2D);
    }

    private Vec3d getGrabHoldPos() {
        Vec3d forward = this.getForward();
        return this.getPos().add(-forward.x * 3.0D, 3.2D, -forward.z * 3.0D);
    }

    public boolean isGrabbing() {
        return this.grabbedPlayerUuid != null;
    }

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

    /** 被咬住的玩家必须瞄准头部攻击才能挣脱。 */
    @Override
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

    // ========== 二阶段 ==========
    public void enterSecondPhase() {
        this.dataTracker.set(SECOND_PHASE, true);
        this.patternTimer = 0;
        this.gapAttackTimer = 0;
        this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.42D);
        this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(22.0D);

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

    // ========== 咬人：蛇毒 + 原版效果 ==========
    @Override
    public boolean tryAttack(Entity target) {
        boolean success = super.tryAttack(target);
        if (success && target instanceof LivingEntity livingTarget) {
            // 只有 attack1 命中才施加蛇毒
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

    // ========== BOSS 血条 / 音效 ==========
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
        return SoundEvents.ENTITY_SPIDER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_SPIDER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_SPIDER_DEATH;
    }
}
