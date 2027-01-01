package com.thinity.entity;

import com.thinity.block.JormungandrAltarBlockEntity;
import com.thinity.entity.goal.JormungandrAttackGoal;
import com.thinity.registry.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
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
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Jörmungandr, the world serpent. End boss with two telegraphed casts:
 * devour (pulls players in, then bites) and charge (straight dash that launches
 * players). Phase two leaves lingering void zones after each charge.
 *
 * <p>The visual is a giant void-serpent with obsidian/purple scales, glowing
 * magenta cracks, crystal dorsal fins and horns, driven by custom GeckoLib
 * geometry, animation and a 512x512 texture.
 */
public class JormungandrEntity extends HostileEntity implements GeoEntity {

    private enum Cast { NONE, DEVOUR, CHARGE }

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation DEVOUR = RawAnimation.begin().thenPlay("devour");
    private static final RawAnimation CHARGE = RawAnimation.begin().thenPlay("charge");
    private static final RawAnimation BITE = RawAnimation.begin().thenPlay("bite");
    private static final RawAnimation ROAR = RawAnimation.begin().thenPlay("roar");

    private static final int DEVOUR_CAST_TICKS = 40;
    private static final int CHARGE_CAST_TICKS = 12;
    private static final int PHASE_ONE_COOLDOWN = 90;
    private static final int PHASE_TWO_COOLDOWN = 60;
    private static final int POST_CAST_PAUSE_TICKS = 30;

    private static final double DEVOUR_RANGE = 13.0D;
    private static final double DEVOUR_DAMAGE_RANGE = 5.5D;
    private static final float DEVOUR_DAMAGE = 10.0F;
    private static final double CHARGE_SPEED = 0.95D;
    private static final double CHARGE_HIT_RADIUS = 3.0D;
    private static final float CHARGE_DAMAGE = 12.0F;

    private static final int VOID_ZONE_LIFETIME = 180;
    private static final double VOID_ZONE_RADIUS = 5.0D;
    private static final int MAX_VOID_ZONES = 4;

    private final ServerBossBar bossBar = new ServerBossBar(
            Text.translatable("entity.thinity.jormungandr"),
            BossBar.Color.PURPLE,
            BossBar.Style.PROGRESS
    );
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private boolean secondPhase = false;
    private Cast cast = Cast.NONE;
    private boolean nextCastIsCharge = true;
    private int castTicks = 0;
    private int cooldownTicks = PHASE_ONE_COOLDOWN;
    private int pauseTicks = 0;
    private Vec3d chargeDirection = Vec3d.ZERO;
    private final Set<UUID> chargeHits = new HashSet<>();
    private final List<VoidZone> voidZones = new ArrayList<>();

    // Safety net for the placeholder arena: if the boss charges into the void it
    // returns to where it was first ticked instead of falling out of the world.
    private BlockPos homePos;

    // Set when the boss is awakened through the altar; used to return the Dragon Egg.
    private BlockPos altarPos;

    public JormungandrEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 1000;
        this.ignoreCameraFrustum = true;
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 200.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 14.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.29D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0D)
                .add(EntityAttributes.GENERIC_ARMOR, 6.0D)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new JormungandrAttackGoal(this, 1.05D, false));
        this.goalSelector.add(3, new WanderAroundGoal(this, 0.6D));
        this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 48.0F));
        this.goalSelector.add(5, new LookAroundGoal(this));

        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 5, this::predicate)
                .triggerableAnim("devour", DEVOUR)
                .triggerableAnim("charge", CHARGE)
                .triggerableAnim("bite", BITE)
                .triggerableAnim("roar", ROAR));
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

        if (this.homePos == null) {
            this.homePos = this.getBlockPos();
        }

        this.bossBar.setPercent(this.getHealth() / this.getMaxHealth());
        this.faceTarget();
        this.tickVoidZones();
        this.checkVoidFall();

        if (!this.secondPhase && this.getHealth() <= this.getMaxHealth() * 0.5F) {
            this.enterSecondPhase();
        }

        if (this.cooldownTicks > 0) {
            this.cooldownTicks--;
        }
        if (this.pauseTicks > 0) {
            this.pauseTicks--;
        }

        if (this.cast != Cast.NONE) {
            this.tickCast();
            return;
        }

        if (this.pauseTicks > 0 || this.cooldownTicks > 0) {
            return;
        }

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || target.isSpectator()) {
            return;
        }
        if (!this.canSee(target) || this.squaredDistanceTo(target) > 48.0D * 48.0D) {
            return;
        }

        boolean charge = this.nextCastIsCharge;
        this.nextCastIsCharge = !charge;
        this.startCast(charge ? Cast.CHARGE : Cast.DEVOUR);
    }

    private void checkVoidFall() {
        if (this.getY() >= -5.0D || this.homePos == null) {
            return;
        }
        this.requestTeleport(this.homePos.getX() + 0.5D, this.homePos.getY() + 1.0D, this.homePos.getZ() + 0.5D);
        this.setVelocity(Vec3d.ZERO);
        this.velocityModified = true;
        this.playSound(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 1.2F, 0.6F);
    }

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

    private void startCast(Cast type) {
        this.cast = type;
        this.getNavigation().stop();
        this.triggerAnim("controller", type == Cast.CHARGE ? "charge" : "devour");

        if (type == Cast.CHARGE) {
            LivingEntity target = this.getTarget();
            Vec3d direction = target == null
                    ? this.getRotationVec(1.0F)
                    : target.getPos().subtract(this.getPos());
            direction = new Vec3d(direction.x, 0.0D, direction.z);
            if (direction.lengthSquared() < 1.0E-4D) {
                direction = new Vec3d(0.0D, 0.0D, 1.0D);
            }
            this.chargeDirection = direction.normalize();
            this.chargeHits.clear();
            this.castTicks = CHARGE_CAST_TICKS;

            this.setVelocity(this.chargeDirection.x * CHARGE_SPEED, 0.12D, this.chargeDirection.z * CHARGE_SPEED);
            this.velocityModified = true;

            this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 2.0F, 0.6F);
            this.spawnTelegraph(ParticleTypes.PORTAL, 2);
        } else {
            this.castTicks = DEVOUR_CAST_TICKS;
            this.getNavigation().stop();
            this.playSound(SoundEvents.ENTITY_ENDERMAN_SCREAM, 1.2F, 0.6F);
            this.playSound(ModSounds.SNAKE_HISS, 1.4F, 0.6F);
            this.spawnTelegraph(ParticleTypes.DRAGON_BREATH, 3);
        }
    }

    private void tickCast() {
        if (this.cast == Cast.CHARGE) {
            this.tickCharge();
        } else {
            this.tickDevour();
        }

        boolean hitWall = this.cast == Cast.CHARGE && this.horizontalCollision;
        if (--this.castTicks <= 0 || hitWall) {
            this.finishCast();
        }
    }

    private void tickCharge() {
        this.getNavigation().stop();
        this.setVelocity(this.chargeDirection.x * CHARGE_SPEED, this.getVelocity().y,
                this.chargeDirection.z * CHARGE_SPEED);
        this.velocityModified = true;

        if (!(this.getWorld() instanceof ServerWorld server)) {
            return;
        }

        Box hitBox = this.getBoundingBox().expand(CHARGE_HIT_RADIUS);
        for (PlayerEntity player : server.getEntitiesByClass(PlayerEntity.class, hitBox, PlayerEntity::isAlive)) {
            if (player.isSpectator() || !this.chargeHits.add(player.getUuid())) {
                continue;
            }

            player.damage(this.getDamageSources().mobAttack(this), CHARGE_DAMAGE);
            Vec3d push = player.getPos().subtract(this.getPos());
            push = new Vec3d(push.x, 0.0D, push.z).normalize();
            player.setVelocity(push.x * 1.1D, 0.75D, push.z * 1.1D);
            player.velocityModified = true;
            this.playSound(SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 1.0F, 1.2F);
        }

        server.spawnParticles(ParticleTypes.DRAGON_BREATH,
                this.getX(), this.getY() + 1.5D, this.getZ(),
                8, 1.0D, 1.0D, 1.0D, 0.02D);
    }

    private void tickDevour() {
        if (!(this.getWorld() instanceof ServerWorld server)) {
            return;
        }

        double range = this.secondPhase ? DEVOUR_RANGE + 2.0D : DEVOUR_RANGE;
        Box pullBox = this.getBoundingBox().expand(range);
        Vec3d center = this.getPos().add(0.0D, this.getHeight() * 0.5D, 0.0D);

        // A gentle repeated pull, not a single launch, so players can fight the current.
        if (this.castTicks % 4 == 0) {
            for (PlayerEntity player : server.getEntitiesByClass(PlayerEntity.class, pullBox, PlayerEntity::isAlive)) {
                if (player.isSpectator() || !this.canSee(player)) {
                    continue;
                }
                Vec3d toBoss = center.subtract(player.getPos());
                if (toBoss.lengthSquared() < 0.25D || toBoss.length() > range) {
                    continue;
                }
                Vec3d pull = new Vec3d(toBoss.x, 0.0D, toBoss.z).normalize().multiply(0.18D);
                player.addVelocity(pull.x, 0.06D, pull.z);
                player.velocityModified = true;
            }
        }

        for (int i = 0; i < 6; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double radius = 1.0D + this.random.nextDouble() * range * 0.7D;
            server.spawnParticles(ParticleTypes.PORTAL,
                    this.getX() + Math.cos(angle) * radius,
                    this.getY() + 0.5D + this.random.nextDouble() * 2.5D,
                    this.getZ() + Math.sin(angle) * radius,
                    1, 0.0D, 0.02D, 0.0D, 0.01D);
        }
    }

    private void finishCast() {
        Cast finished = this.cast;
        this.cast = Cast.NONE;
        this.getNavigation().stop();
        this.setVelocity(0.0D, this.getVelocity().y, 0.0D);

        if (finished == Cast.DEVOUR) {
            this.devourBite();
        } else if (finished == Cast.CHARGE && this.secondPhase) {
            this.addVoidZone(this.getPos());
        }

        this.pauseTicks = POST_CAST_PAUSE_TICKS;
        int base = this.secondPhase ? PHASE_TWO_COOLDOWN : PHASE_ONE_COOLDOWN;
        this.cooldownTicks = base + this.random.nextInt(21);
    }

    private void devourBite() {
        if (!(this.getWorld() instanceof ServerWorld server)) {
            return;
        }

        Box biteBox = this.getBoundingBox().expand(DEVOUR_DAMAGE_RANGE);
        for (PlayerEntity player : server.getEntitiesByClass(PlayerEntity.class, biteBox, PlayerEntity::isAlive)) {
            if (player.isSpectator()) {
                continue;
            }
            player.damage(this.getDamageSources().mobAttack(this), DEVOUR_DAMAGE);
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 1));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 80, 0));
        }

        this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_HURT, 1.5F, 0.6F);
        server.spawnParticles(ParticleTypes.DRAGON_BREATH,
                this.getX(), this.getY() + 2.0D, this.getZ(),
                40, 2.0D, 1.5D, 2.0D, 0.08D);
    }

    private void addVoidZone(Vec3d center) {
        if (this.voidZones.size() >= MAX_VOID_ZONES) {
            this.voidZones.remove(0);
        }
        this.voidZones.add(new VoidZone(center));
    }

    private void tickVoidZones() {
        if (!(this.getWorld() instanceof ServerWorld server) || this.voidZones.isEmpty()) {
            return;
        }

        Iterator<VoidZone> iterator = this.voidZones.iterator();
        while (iterator.hasNext()) {
            VoidZone zone = iterator.next();
            if (++zone.age > VOID_ZONE_LIFETIME) {
                iterator.remove();
                continue;
            }

            Box zoneBox = new Box(zone.center, zone.center).expand(VOID_ZONE_RADIUS, 3.0D, VOID_ZONE_RADIUS);

            if (zone.age % 20 == 0) {
                for (PlayerEntity player : server.getEntitiesByClass(PlayerEntity.class, zoneBox, PlayerEntity::isAlive)) {
                    if (player.isSpectator()) {
                        continue;
                    }
                    player.damage(this.getDamageSources().mobAttack(this), 2.0F);
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 60, 0));
                }
            }

            if (zone.age % 5 == 0) {
                for (int i = 0; i < 8; i++) {
                    double angle = this.random.nextDouble() * Math.PI * 2.0D;
                    double radius = this.random.nextDouble() * VOID_ZONE_RADIUS;
                    server.spawnParticles(ParticleTypes.PORTAL,
                            zone.center.x + Math.cos(angle) * radius,
                            zone.center.y + 0.2D + this.random.nextDouble() * 2.5D,
                            zone.center.z + Math.sin(angle) * radius,
                            1, 0.0D, 0.02D, 0.0D, 0.01D);
                }
            }
        }
    }

    private void spawnTelegraph(net.minecraft.particle.ParticleEffect particle, int rings) {
        if (!(this.getWorld() instanceof ServerWorld server)) {
            return;
        }

        Vec3d center = this.getPos().add(0.0D, 2.0D, 0.0D);
        for (int ring = 1; ring <= rings; ring++) {
            double radius = ring * 1.3D;
            int count = 20;
            for (int i = 0; i < count; i++) {
                double angle = Math.PI * 2.0D * i / count;
                server.spawnParticles(particle,
                        center.x + Math.cos(angle) * radius,
                        center.y,
                        center.z + Math.sin(angle) * radius,
                        1, 0.02D, 0.02D, 0.02D, 0.01D);
            }
        }
    }

    private void enterSecondPhase() {
        this.secondPhase = true;
        if (this.cast == Cast.NONE) {
            this.triggerAnim("controller", "roar");
        }
        this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.35D);
        this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(18.0D);
        this.cooldownTicks = 40;

        this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 2.5F, 0.5F);

        if (this.getWorld() instanceof ServerWorld server) {
            server.spawnParticles(ParticleTypes.PORTAL,
                    this.getX(), this.getY() + 2.5D, this.getZ(),
                    60, 2.0D, 2.0D, 2.0D, 0.1D);
        }
    }

    @Override
    public boolean tryAttack(Entity target) {
        if (this.cast != Cast.NONE) {
            return false;
        }
        boolean hit = super.tryAttack(target);
        if (hit) {
            this.triggerAnim("controller", "bite");
        }
        return hit;
    }

    public void setAnchor(BlockPos pos) {
        this.altarPos = pos == null ? null : pos.toImmutable();
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (this.altarPos != null) {
            nbt.putLong("AltarPos", this.altarPos.asLong());
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("AltarPos")) {
            this.altarPos = BlockPos.fromLong(nbt.getLong("AltarPos"));
        }
    }

    @Override
    public void onDeath(DamageSource source) {
        this.voidZones.clear();

        // Bosses awakened through the altar return the consumed Dragon Egg.
        if (!this.getWorld().isClient && this.altarPos != null) {
            if (this.getWorld() instanceof ServerWorld server
                    && server.getBlockEntity(this.altarPos) instanceof JormungandrAltarBlockEntity altar) {
                altar.onBossDefeated(server);
            } else if (this.getWorld() instanceof ServerWorld server) {
                ItemEntity egg = new ItemEntity(server, this.getX(), this.getY(), this.getZ(),
                        new ItemStack(Items.DRAGON_EGG));
                egg.setNeverDespawn();
                server.spawnEntity(egg);
            }
            this.altarPos = null;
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
        return this.cast != Cast.NONE;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_ENDERMAN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_ENDERMAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BOSS_DEATH;
    }

    private static final class VoidZone {
        private final Vec3d center;
        private int age;

        private VoidZone(Vec3d center) {
            this.center = center;
        }
    }
}
