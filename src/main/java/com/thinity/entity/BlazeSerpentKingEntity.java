package com.thinity.entity;

import com.thinity.entity.goal.SerpentMeleeAttackGoal;
import com.thinity.entity.goal.SerpentRangedAttackGoal;
import com.thinity.network.BoneBox;
import com.thinity.registry.ModEntities;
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

public class BlazeSerpentKingEntity extends HostileEntity implements GeoEntity {

    private final AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);

    // ========== 动画定义 ==========
    private static final RawAnimation IDLE   = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("attack");

    // ========== AI 状态参数 ==========
    /** 看到玩家后开始播放 awake 的距离。 */
    private static final double AWAKEN_DETECT_RANGE = 32.0D;

    /** awake 动画 1.25s = 25 tick，这里多留 10 tick 给网络延迟和动画过渡。 */
    private static final int AWAKEN_LOCK_TICKS = 35;

    /** 玩家离开“目标范围”后，连续这么多 tick 都没有玩家才脱战、回到沉睡。 */
    private static final int DISENGAGE_DELAY_TICKS = 40;

    // ========== 火焰喷射参数 ==========
    /** 火焰锥的最大距离（格）。 */
    public static final double FLAME_RANGE = 26.0D;

    /** 火焰锥的半角（弧度），总角度约 40°。 */
    private static final double FLAME_HALF_ANGLE = Math.toRadians(20.0D);

    /** 火焰在垂直方向上的容差。 */
    private static final double FLAME_VERTICAL_RANGE = 4.0D;

    /** 火焰每次伤害的间隔：20 tick = 1 秒。 */
    private static final int FLAME_DAMAGE_INTERVAL = 20;

    /** 火焰每秒伤害。 */
    private static final float FLAME_DAMAGE_PER_SECOND = 5.0F;

    /** 每次命中附加的原版燃烧时间（秒）。 */
    private static final float FLAME_BURN_SECONDS = 4.0F;

    /** 攻击动画/火焰持续时间：40 tick = 2 秒。 */
    private static final int FLAME_DURATION_TICKS = 40;

    /** 逐骨骼判定实体开关：不需要每骨骼受击时改成 false，可省掉逐骨骼实体与同步。 */
    public static final boolean ENABLE_BONE_HITBOXES = true;

    // ========== 物理碰撞箱（覆盖 3 倍模型，防止模型穿墙） ==========
    /** 不播放起身/攻击动画时的碰撞箱半宽（8×8）。 */
    private static final double BODY_HALF_WIDTH = 4.0D;

    /** 播放 awake/attack 动画时的碰撞箱半宽（32×32），覆盖动画最大伸出。 */
    private static final double ANIMATION_HALF_WIDTH = 16.0D;

    /** 碰撞箱高度：按需求整体下移 2 格，顶部只到身体中段，避免判定箱过高。 */
    private static final double BODY_HEIGHT = 2.9D;

    /**
     * 模型相对实体位置的侧向偏移（Blockbench 模型重心偏右 1.64 格）。
     * 只有动画中心还没同步时作为兜底；正常会直接跟随骨骼动画中心。
     */
    private static final double BODY_SIDE_OFFSET = 1.64D;

    /** 模型相对实体位置的前向偏移。 */
    private static final double BODY_FORWARD_OFFSET = 2.13D;

    /** 动画中心超过这么久没更新就退回兜底位置。 */
    private static final int ANIMATION_CENTER_TIMEOUT = 10;

    // ========== 状态变量 ==========
    /** 是否已经看到玩家并进入起身流程；玩家离开目标范围后会复位。 */
    public boolean hasAwakened = false;

    /** 0 = 沉睡，1 = 起身中，2 = 已进入战斗。 */
    public int awakenPhase = 0;

    /** 起身剩余 tick，保留给外部调试/兼容旧代码。 */
    public int phaseTimer = 0;

    public boolean isRaging = false;

    /** 起身期间锁住远程 AI，避免动画还没播完就喷火。 */
    private int awakenLockTicks = 0;

    /** 玩家离开目标范围的计时，用来做脱战确认。 */
    private int disengageTicks = 0;

    /** 攻击动画状态，用 DataTracker 同步，保证客户端也能看到完整攻击动画和粒子。 */
    private static final TrackedData<Boolean> ATTACK_ANIM =
            DataTracker.registerData(BlazeSerpentKingEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    public int attackAnimTimer = 0;

    /** 攻击动画播完后的冷却：60 tick = 3 秒。 */
    private int attackCooldownTicks = 0;

    /** 上一 tick 是否处于动画碰撞箱状态，用于切换时的一次性推出。 */
    private boolean wasAnimationActive = false;

    /** 当前每根骨骼对应的碰撞实体。 */
    private final Map<String, BoneHitboxEntity> boneHitboxes = new HashMap<>();

    /** 上一次发骨骼盒子的 age，避免每帧发包。 */
    public int lastHitboxSyncAge = -1;

    /** 骨骼动画整体中心的动态位置（客户端按帧、服务端按 tick 更新）。 */
    private double animationCenterX;
    private double animationCenterY;
    private double animationCenterZ;
    private int animationCenterAge = -1000;
    private boolean hasAnimationCenter = false;

    /**
     * 用当前骨骼动画的整体中心来驱动物理碰撞箱。
     * 客户端渲染器每帧调用；服务端收到骨骼盒子时调用。
     */
    public void setAnimationBoxCenter(double x, double y, double z) {
        this.animationCenterX = x;
        this.animationCenterY = y;
        this.animationCenterZ = z;
        this.animationCenterAge = this.age;
        this.hasAnimationCenter = true;
    }

    /** 骨骼动画整体的并集包围盒（动态碰撞箱用）。 */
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

    /** 每个玩家上一次受到火焰伤害的 age，用来实现“每秒 5 点”。 */
    private final Map<UUID, Integer> lastFlameDamageAge = new HashMap<>();

    /** 服务端：根据客户端发来的逐骨骼盒子，生成/更新每根骨骼的碰撞实体。 */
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

    /** 起身动画播放中。 */
    public boolean isAwakening() {
        return awakenLockTicks > 0;
    }

    /** 起身已经播完，可以正常移动和攻击。 */
    public boolean isEngaged() {
        return this.hasAwakened && this.awakenLockTicks <= 0;
    }

    // 走路状态检测
    public boolean isWalking = false;

    // ========== 骨骼位置字段（渲染器写入，tick读取） ==========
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
        this.experiencePoints = 700;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(ATTACK_ANIM, false);
    }

    /**
     * 物理碰撞箱：
     * - 不播放起身/攻击动画：8×8×2.9；
     * - 播放 awake/attack：切换到 32×32×2.9，覆盖动画最大伸出；
     * - 底部固定在实体脚底。
     */
    @Override
    protected Box calculateBoundingBox() {
        double half = this.isAnimationActive() ? ANIMATION_HALF_WIDTH : BODY_HALF_WIDTH;
        return new Box(
                this.getX() - half, this.getY(), this.getZ() - half,
                this.getX() + half, this.getY() + BODY_HEIGHT,
                this.getZ() + half);
    }

    /** 当前是否正在播放起身或攻击动画（用于切换碰撞箱）。 */
    public boolean isAnimationActive() {
        return this.isAttackAnimating() || this.isAwakening();
    }

    /** 动态箱插进方块时，向外找最近的安全位置（4 方向 × 4 半径，只做一次）。 */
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
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 230.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 22.0D)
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

        // 火焰免疫：每 tick 强制清掉着火状态，客户端不会显示燃烧特效
        this.extinguish();

        // 服务端统一处理“沉睡 -> 起身 -> 战斗 -> 脱战”的状态流转
        if (!this.getWorld().isClient) {
            this.updateEngagement();
            this.boneHitboxes.entrySet().removeIf(entry -> !entry.getValue().isAlive());
        }

        // 结构实体刚生成/加载时，bodyYaw 可能和 yaw 不一致，先对齐一次，避免模型朝向错位
        if (this.age <= 1) {
            this.bodyYaw = this.getYaw();
            this.headYaw = this.getYaw();
        }

        // 有战斗目标才转向目标；没有目标（沉睡/已脱战）就保持当前朝向，不无目的地转
        LivingEntity target = this.getTarget();
        if (target != null && this.hasAwakened && target.isAlive()) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();

            // 目标几乎站在脚下时不更新朝向，避免 atan2 抖动导致原地乱转
            if (dx * dx + dz * dz > 1.0E-4D) {
                float targetYaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
                float newYaw = this.getYaw() + MathHelper.wrapDegrees(targetYaw - this.getYaw()) * 0.25F;
                this.setYaw(newYaw);
                this.bodyYaw = newYaw;
                this.headYaw = newYaw;
                this.getLookControl().lookAt(target, 30.0F, 30.0F);
            }
        }

        // 起身期间锁住位移，避免一边播 awake 一边滑走
        if (this.isAwakening()) {
            this.getNavigation().stop();
            Vec3d velocity = this.getVelocity();
            this.setVelocity(0.0D, velocity.y, 0.0D);
        }

        // 碰撞箱不是居中的，转向后要按新朝向重新计算
        this.setBoundingBox(this.calculateBoundingBox());

        // 切入动画碰撞箱时，如果大箱子插进方块，一次性推出，避免骨头穿墙
        if (!this.getWorld().isClient) {
            boolean animationActive = this.isAnimationActive();
            if (animationActive && !this.wasAnimationActive
                    && !this.getWorld().isSpaceEmpty(this, this.getBoundingBox())) {
                this.pushOutOfBlocks(this.getBoundingBox());
            }
            this.wasAnimationActive = animationActive;
        }

        // 检测是否在走路
        this.isWalking = !this.getNavigation().isIdle();

        // 半血狂暴
        if (!this.getWorld().isClient && this.getHealth() < this.getMaxHealth() * 0.305 && !isRaging) {
            enterRageMode();
        }

        // 攻击动画期间：服务端结算火焰伤害，客户端负责喷火粒子
        if (!this.getWorld().isClient) {
            if (this.attackCooldownTicks > 0) {
                this.attackCooldownTicks--;
            }
            if (this.isAttackAnimating()) {
                this.tickFlameDamage();
                if (--this.attackAnimTimer <= 0) {
                    this.setAttackAnimating(false);
                    this.stopTriggeredAnim("controller", "attack");
                    // 动画播完后等 3 秒才能再次攻击
                    this.attackCooldownTicks = 60;
                }
            }
        } else if (this.isAttackAnimating()) {
            spawnFireParticles();
        }
    }

    // ========== 起身 / 脱战状态机 ==========

    private void updateEngagement() {
        if (!this.isAlive() || this.isRemoved()) return;

        // 1. 沉睡：看到玩家（或被打到）才起身，只播一次 awake
        if (!this.hasAwakened) {
            PlayerEntity player = this.findVisiblePlayer(AWAKEN_DETECT_RANGE);
            if (player != null) {
                this.startAwakening(player);
            }
            return;
        }

        // 2. 起身中：锁住 AI，等 awake 播完
        if (this.awakenLockTicks > 0) {
            this.awakenLockTicks--;
            this.phaseTimer = this.awakenLockTicks;
            if (this.awakenLockTicks == 0) {
                this.finishAwakening();
            }
            return;
        }

        // 3. 战斗：玩家还在目标范围内就一直保持战斗状态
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

    /** 看到玩家后直接进入战斗（awake 动画已删除）。 */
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

    /** 直接进入战斗状态。 */
    private void finishAwakening() {
        this.awakenPhase = 2;
        this.phaseTimer = 0;
    }

    /** 玩家离开目标范围：清目标、清攻击状态，回到沉睡。 */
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

    /** “目标范围”直接取跟随范围（默认 68），玩家超出这个距离即视为离开目标范围。 */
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

    /** 火焰锥的水平朝向（按实体 yaw）。 */
    private Vec3d getFlameForward() {
        double yaw = Math.toRadians(this.getYaw());
        return new Vec3d(-Math.sin(yaw), 0.0D, Math.cos(yaw));
    }

    /** 服务端：火焰锥内每秒 5 点伤害，并附加原版燃烧。 */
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

            // 火焰不能穿墙
            if (!this.canSee(player)) continue;

            // 原版燃烧效果：点燃一次，离开火焰后还会继续烧
            // 注意不要每 tick 重置 fireTicks，否则会反复触发原版的火焰伤害判定
            if (player.getFireTicks() <= 0) {
                player.setOnFireFor(FLAME_BURN_SECONDS);
            }

            // 每秒 5 点伤害（每个玩家独立计时）
            int lastAge = this.lastFlameDamageAge.getOrDefault(player.getUuid(), -1000);
            if (this.age - lastAge >= FLAME_DAMAGE_INTERVAL) {
                this.lastFlameDamageAge.put(player.getUuid(), this.age);
                player.damage(this.getDamageSources().mobAttack(this), FLAME_DAMAGE_PER_SECOND);
            }
        }
    }

    /** 客户端：沿火焰锥喷出火粒子，起点使用 "tou"（头）骨骼的世界坐标。 */
    private void spawnFireParticles() {
        Vec3d forward = this.getFlameForward();

        // 渲染器每帧写入 tou 骨骼世界坐标；还没渲染到骨骼时退回近似喷火口
        Vec3d origin = this.touBoneWorldPos;
        if (origin.equals(Vec3d.ZERO) || origin.squaredDistanceTo(this.getPos()) > 36.0D) {
            origin = this.getPos().add(0.0D, 2.6D, 0.0D).add(forward.multiply(1.0D));
        }

        for (int i = 0; i < 16; i++) {
            // 靠近喷火口的地方更密，远端逐渐变稀，看起来像一条火舌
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

    /** 当前是否允许开始一次新的攻击。 */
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
        // 攻击动画也走触发式，保证服务端触发、客户端完整播放
        this.triggerAnim("controller", "attack");
    }

    private void enterRageMode() {
        isRaging = true;
        this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.418D);
        this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(30.0D);
        this.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).setBaseValue(11.0D);

        this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 2.5F, 0.5F);

        this.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 370, 0));
        this.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 450, 0));
    }

    @Override
    public boolean tryAttack(Entity target) {
        // 起身没播完之前不进行任何攻击
        if (!this.isEngaged()) return false;

        boolean success = super.tryAttack(target);
        if (success && target instanceof PlayerEntity player) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 145, 2));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 125, 0));
        }
        return success;
    }

    /** Boss 常驻，不因为玩家离开而自然消失；结构里生成的那只应一直留在遗迹中。 */
    @Override
    public boolean cannotDespawn() {
        return true;
    }

    /** 烈焰蛇王免疫火、岩浆、打火石等一切带 is_fire 标签的伤害。 */
    @Override
    public boolean isFireImmune() {
        return true;
    }

    /** 任何来源试图设置着火 tick 都强制为 0，彻底不显示燃烧特效。 */
    @Override
    public void setFireTicks(int fireTicks) {
        super.setFireTicks(0);
    }

    /** 渲染/动画层读取着火状态时也始终返回 0。 */
    @Override
    public int getFireTicks() {
        return 0;
    }

    /** 任何渲染层判断“是否着火”都返回 false。 */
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
        // 火 / 岩浆 / 打火石 / 火焰弹等火焰伤害直接免疫
        if (source.isIn(DamageTypeTags.IS_FIRE)) {
            return false;
        }

        boolean damaged = super.damage(source, amount);

        // 被远程/偷袭时也要起身，否则会站着挨打
        if (!this.getWorld().isClient && damaged && !this.hasAwakened
                && source.getAttacker() instanceof PlayerEntity player) {
            this.startAwakening(player);
        }

        return damaged;
    }

    // ========== GeckoLib 动画控制器 ==========
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 10, this::predicate)
                .triggerableAnim("attack", ATTACK));
    }

    private <T extends GeoAnimatable> PlayState predicate(AnimationState<T> state) {
        if (this.isDead()) return PlayState.STOP;

        var controller = state.getController();
        controller.setAnimationSpeed(this.isRaging ? 1.37F : 1.0F);

        // 静止时播 idle；attack 由触发器播放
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
}
