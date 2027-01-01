package com.thinity.entity;

import com.thinity.block.QuetzalcoatlAltarBlockEntity;
import com.thinity.registry.ModEntities;
import com.thinity.registry.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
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
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Quetzalcoatl, the feathered serpent: the final 5/5 boss, summoned at the
 * Snake Realm sky temple by offering the four serpent trophies.
 *
 * <p>It is an airborne boss with three telegraphed attacks: a dive, a wind
 * burst that flings players away (with Slow Falling so they can recover) and,
 * in phase two, cosmetic lightning strikes that deal custom damage. At half
 * health it calls two Gale Serpents. The four altar trophies are returned on
 * death so the fight can be repeated.
 */
public class QuetzalcoatlEntity extends HostileEntity implements GeoEntity {

    private enum Attack { NONE, DIVE, GALE, THUNDER }

    private static final RawAnimation FLY = RawAnimation.begin().thenLoop("fly");

    private static final int PHASE_ONE_COOLDOWN = 70;
    private static final int PHASE_TWO_COOLDOWN = 45;
    private static final int DIVE_TELEGRAPH = 22;
    private static final int DIVE_TICKS = 24;
    private static final double DIVE_SPEED = 1.15D;
    private static final float DIVE_DAMAGE = 12.0F;
    private static final int GALE_TICKS = 46;
    private static final float GALE_DAMAGE = 5.0F;
    private static final double GALE_RADIUS = 12.0D;
    private static final int THUNDER_TICKS = 76;
    private static final int THUNDER_INTERVAL = 14;
    private static final int THUNDER_WARN_TICKS = 12;
    private static final float THUNDER_DAMAGE = 8.0F;
    private static final double THUNDER_RADIUS = 3.5D;

    private final ServerBossBar bossBar = new ServerBossBar(
            Text.translatable("entity.thinity.quetzalcoatl"),
            BossBar.Color.YELLOW,
            BossBar.Style.PROGRESS
    );

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Set<UUID> diveHits = new HashSet<>();
    private final List<PendingStrike> pendingStrikes = new ArrayList<>();

    private boolean secondPhase = false;
    private boolean galesSummoned = false;
    private Attack attack = Attack.NONE;
    private int attackTicks = 0;
    private int attackIndex = 0;
    private int cooldownTicks = 50;
    private Vec3d diveTarget = Vec3d.ZERO;
    private Vec3d diveVelocity = Vec3d.ZERO;
    private Vec3d homePos;

    // Set when summoned through the altar; used to return the four trophies.
    private BlockPos altarPos;

    public QuetzalcoatlEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 1500;
        this.ignoreCameraFrustum = true;
        this.setNoGravity(true);
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 320.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 16.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64.0D)
                .add(EntityAttributes.GENERIC_ARMOR, 6.0D)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void initGoals() {
        // Flight and attacks are fully custom in tick(); there is no ground AI.
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.add(2, new RevengeGoal(this));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 4, state -> state.setAndContinue(FLY)));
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
            this.homePos = this.getPos();
        }

        this.bossBar.setPercent(this.getHealth() / this.getMaxHealth());
        this.tickPendingStrikes();

        if (!this.secondPhase && this.getHealth() <= this.getMaxHealth() * 0.5F) {
            this.enterSecondPhase();
        }
        if (this.cooldownTicks > 0) {
            this.cooldownTicks--;
        }

        if (this.attack != Attack.NONE) {
            this.tickAttack();
        } else {
            this.hover();
            if (this.cooldownTicks <= 0) {
                this.chooseAttack();
            }
        }

        this.keepInBounds();
    }

    // ---------------------------------------------------------------- movement

    private void hover() {
        LivingEntity target = this.getTarget();
        Vec3d desired;
        if (target != null && target.isAlive() && !target.isSpectator()) {
            double angle = this.age * 0.035D;
            double radius = this.secondPhase ? 7.0D : 8.5D;
            desired = target.getPos().add(
                    Math.cos(angle) * radius,
                    6.0D + Math.sin(this.age * 0.05D) * 1.2D,
                    Math.sin(angle) * radius
            );
        } else {
            Vec3d anchor = this.homePos != null ? this.homePos : this.getPos();
            double angle = this.age * 0.03D;
            desired = anchor.add(
                    Math.cos(angle) * 6.0D,
                    6.0D + Math.sin(this.age * 0.06D) * 1.0D,
                    Math.sin(angle) * 6.0D
            );
        }
        this.moveToward(desired, 0.42D);
        this.faceTarget(target);
    }

    private void moveToward(Vec3d desired, double maxSpeed) {
        Vec3d delta = desired.subtract(this.getPos());
        double distance = delta.length();
        if (distance > 0.05D) {
            double speed = Math.min(maxSpeed, distance * 0.07D);
            Vec3d desiredVelocity = delta.multiply(speed / distance);
            this.setVelocity(this.getVelocity().multiply(0.78D).add(desiredVelocity));
        } else {
            this.setVelocity(this.getVelocity().multiply(0.7D));
        }
        this.velocityModified = true;
    }

    private void faceTarget(LivingEntity target) {
        if (target != null && target.isAlive()) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            if (dx * dx + dz * dz > 1.0E-4D) {
                float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
                float newYaw = this.getYaw() + MathHelper.wrapDegrees(yaw - this.getYaw()) * 0.22F;
                this.setYaw(newYaw);
                this.bodyYaw = newYaw;
                this.headYaw = newYaw;
            }
            this.getLookControl().lookAt(target, 30.0F, 30.0F);
        } else {
            Vec3d velocity = this.getVelocity();
            if (velocity.horizontalLengthSquared() > 0.01D) {
                float yaw = (float) Math.toDegrees(Math.atan2(velocity.z, velocity.x)) - 90.0F;
                float newYaw = this.getYaw() + MathHelper.wrapDegrees(yaw - this.getYaw()) * 0.15F;
                this.setYaw(newYaw);
                this.bodyYaw = newYaw;
                this.headYaw = newYaw;
            }
        }
    }

    private void keepInBounds() {
        if (this.homePos == null) {
            return;
        }
        if (this.getPos().squaredDistanceTo(this.homePos) > 64.0D * 64.0D
                || this.getY() < this.homePos.y - 16.0D) {
            this.requestTeleport(this.homePos.x, this.homePos.y + 7.0D, this.homePos.z);
            this.setVelocity(Vec3d.ZERO);
            this.velocityModified = true;
            this.playSound(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.2F);
        }
    }

    // ---------------------------------------------------------------- attacks

    private void chooseAttack() {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || target.isSpectator()) {
            return;
        }
        if (this.squaredDistanceTo(target) > 52.0D * 52.0D) {
            return;
        }

        Attack next;
        if (!this.secondPhase) {
            next = (this.attackIndex++ % 2 == 0) ? Attack.DIVE : Attack.GALE;
        } else {
            next = switch (this.attackIndex++ % 3) {
                case 0 -> Attack.THUNDER;
                case 1 -> Attack.DIVE;
                default -> Attack.GALE;
            };
        }
        this.startAttack(next);
    }

    private void startAttack(Attack type) {
        this.attack = type;
        this.attackTicks = switch (type) {
            case DIVE -> DIVE_TELEGRAPH + DIVE_TICKS;
            case GALE -> GALE_TICKS;
            case THUNDER -> THUNDER_TICKS;
            default -> 0;
        };
        this.diveHits.clear();

        if (type == Attack.DIVE) {
            LivingEntity target = this.getTarget();
            this.diveTarget = target != null && target.isAlive()
                    ? target.getPos()
                    : this.getPos().add(this.getRotationVec(1.0F).multiply(8.0D));
            this.playSound(SoundEvents.ENTITY_PHANTOM_SWOOP, 2.2F, 0.7F);
            this.spawnRing(ParticleTypes.ELECTRIC_SPARK, 2.0D);
        } else if (type == Attack.GALE) {
            this.playSound(SoundEvents.ENTITY_PHANTOM_FLAP, 2.2F, 0.7F);
        } else if (type == Attack.THUNDER) {
            this.playSound(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 1.4F, 1.1F);
        }
    }

    private void tickAttack() {
        LivingEntity target = this.getTarget();
        switch (this.attack) {
            case DIVE -> this.tickDive();
            case GALE -> this.tickGale();
            case THUNDER -> this.tickThunder(target);
            default -> this.finishAttack();
        }
    }

    private void tickDive() {
        if (this.attackTicks > DIVE_TICKS) {
            // Telegraphed wind-up: keep orbiting while the sparks build up.
            this.hover();
            if (this.age % 2 == 0) {
                this.spawnRing(ParticleTypes.ELECTRIC_SPARK,
                        1.5D + (DIVE_TELEGRAPH + DIVE_TICKS - this.attackTicks) * 0.12D);
            }
            this.attackTicks--;
            if (this.attackTicks == DIVE_TICKS) {
                Vec3d aim = this.diveTarget.add(0.0D, 1.0D, 0.0D).subtract(this.getPos());
                if (aim.lengthSquared() < 1.0E-4D) {
                    aim = this.getRotationVec(1.0F).multiply(6.0D);
                }
                this.diveVelocity = aim.normalize().multiply(DIVE_SPEED);
                this.setVelocity(this.diveVelocity);
                this.velocityModified = true;
                this.playSound(SoundEvents.ENTITY_PHANTOM_SWOOP, 2.4F, 1.0F);
            }
            return;
        }

        this.setVelocity(this.diveVelocity);
        this.velocityModified = true;
        this.checkDiveHits();
        if (this.getWorld() instanceof ServerWorld server) {
            server.spawnParticles(ParticleTypes.END_ROD,
                    this.getX(), this.getY() + 1.0D, this.getZ(),
                    3, 0.45D, 0.45D, 0.45D, 0.02D);
        }
        this.attackTicks--;
        if (this.attackTicks <= 0) {
            this.finishAttack();
        }
    }

    private void checkDiveHits() {
        if (!(this.getWorld() instanceof ServerWorld server)) {
            return;
        }
        Box hitBox = this.getBoundingBox().expand(2.2D);
        for (PlayerEntity player : server.getEntitiesByClass(PlayerEntity.class, hitBox, PlayerEntity::isAlive)) {
            if (player.isSpectator() || player.isCreative() || !this.diveHits.add(player.getUuid())) {
                continue;
            }
            if (player.damage(this.getDamageSources().mobAttack(this), DIVE_DAMAGE)) {
                Vec3d push = player.getPos().subtract(this.getPos());
                if (push.lengthSquared() < 1.0E-4D) {
                    push = this.diveVelocity;
                }
                player.takeKnockback(1.0D, push.x, push.z);
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1));
                this.playSound(SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 1.0F, 1.3F);
                server.spawnParticles(ParticleTypes.CRIT,
                        player.getX(), player.getBodyY(0.5D), player.getZ(),
                        14, 0.4D, 0.4D, 0.4D, 0.08D);
            }
        }
    }

    private void tickGale() {
        this.hover();
        if (this.age % 3 == 0) {
            this.spawnRing(ParticleTypes.CLOUD, 4.0D + ((GALE_TICKS - this.attackTicks) % 15) * 0.35D);
        }
        this.attackTicks--;
        if (this.attackTicks <= 0) {
            this.releaseGale();
            this.finishAttack();
        }
    }

    private void releaseGale() {
        if (!(this.getWorld() instanceof ServerWorld server)) {
            return;
        }
        Vec3d center = this.getPos();
        Box box = new Box(center, center).expand(GALE_RADIUS, 8.0D, GALE_RADIUS);
        for (PlayerEntity player : server.getEntitiesByClass(PlayerEntity.class, box, PlayerEntity::isAlive)) {
            if (player.isSpectator() || player.isCreative()) {
                continue;
            }
            if (player.getPos().distanceTo(center) > GALE_RADIUS) {
                continue;
            }
            player.damage(this.getDamageSources().mobAttack(this), GALE_DAMAGE);
            Vec3d push = new Vec3d(player.getX() - center.x, 0.0D, player.getZ() - center.z);
            if (push.lengthSquared() < 1.0E-4D) {
                push = new Vec3d(1.0D, 0.0D, 0.0D);
            }
            push = push.normalize().multiply(1.15D);
            player.setVelocity(push.x, 0.62D, push.z);
            player.velocityModified = true;
            // Slow Falling keeps the wind burst dramatic without automatically
            // dropping players off the floating island.
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 120, 0));
        }

        this.playSound(SoundEvents.ENTITY_PHANTOM_FLAP, 2.6F, 0.55F);
        server.spawnParticles(ParticleTypes.GUST, center.x, center.y, center.z,
                30, 4.0D, 2.0D, 4.0D, 0.08D);
        server.spawnParticles(ParticleTypes.CLOUD, center.x, center.y, center.z,
                40, 5.0D, 2.0D, 5.0D, 0.1D);
    }

    private void tickThunder(LivingEntity target) {
        this.hover();
        if (this.attackTicks % THUNDER_INTERVAL == 0) {
            Vec3d strikePos = target != null && target.isAlive()
                    ? target.getPos()
                    : this.getPos().add(0.0D, -6.0D, 0.0D);
            strikePos = strikePos.add(
                    (this.random.nextDouble() - 0.5D) * 2.0D,
                    0.0D,
                    (this.random.nextDouble() - 0.5D) * 2.0D
            );
            this.pendingStrikes.add(new PendingStrike(strikePos, THUNDER_WARN_TICKS));
            this.playSound(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 0.8F, 1.3F);
        }
        this.attackTicks--;
        if (this.attackTicks <= 0) {
            this.finishAttack();
        }
    }

    private void tickPendingStrikes() {
        if (this.pendingStrikes.isEmpty() || !(this.getWorld() instanceof ServerWorld server)) {
            return;
        }
        Iterator<PendingStrike> iterator = this.pendingStrikes.iterator();
        while (iterator.hasNext()) {
            PendingStrike strike = iterator.next();
            if (--strike.ticks > 0) {
                if (strike.ticks % 3 == 0) {
                    server.spawnParticles(ParticleTypes.ELECTRIC_SPARK,
                            strike.pos.x, strike.pos.y + 0.2D, strike.pos.z,
                            6, 1.2D, 0.3D, 1.2D, 0.05D);
                }
                continue;
            }
            iterator.remove();
            this.strikeLightning(server, strike.pos);
        }
    }

    private void strikeLightning(ServerWorld server, Vec3d pos) {
        LightningEntity lightning = EntityType.LIGHTNING_BOLT.create(server);
        if (lightning != null) {
            lightning.refreshPositionAndAngles(pos.x, pos.y, pos.z, 0.0F, 0.0F);
            lightning.setCosmetic(true);
            server.spawnEntity(lightning);
        }

        Box box = new Box(pos, pos).expand(THUNDER_RADIUS, 3.0D, THUNDER_RADIUS);
        for (PlayerEntity player : server.getEntitiesByClass(PlayerEntity.class, box, PlayerEntity::isAlive)) {
            if (player.isSpectator() || player.isCreative()) {
                continue;
            }
            if (player.getPos().distanceTo(pos) > THUNDER_RADIUS) {
                continue;
            }
            if (player.damage(this.getDamageSources().mobAttack(this), THUNDER_DAMAGE)) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 100, 0));
            }
        }

        server.spawnParticles(ParticleTypes.ELECTRIC_SPARK,
                pos.x, pos.y + 1.0D, pos.z, 24, 1.0D, 1.0D, 1.0D, 0.2D);
        server.spawnParticles(ParticleTypes.FLASH, pos.x, pos.y + 1.0D, pos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        server.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT,
                SoundCategory.HOSTILE, 1.2F, 1.1F);
    }

    private void finishAttack() {
        this.attack = Attack.NONE;
        this.attackTicks = 0;
        this.diveVelocity = Vec3d.ZERO;
        this.cooldownTicks = (this.secondPhase ? PHASE_TWO_COOLDOWN : PHASE_ONE_COOLDOWN)
                + this.random.nextInt(16);
        // Small lift so a finished dive never leaves the boss skimming the ground.
        this.setVelocity(this.getVelocity().x * 0.5D, 0.35D, this.getVelocity().z * 0.5D);
        this.velocityModified = true;
    }

    private void enterSecondPhase() {
        this.secondPhase = true;
        this.cooldownTicks = 30;
        this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 2.6F, 0.8F);

        if (!(this.getWorld() instanceof ServerWorld server)) {
            return;
        }
        server.spawnParticles(ParticleTypes.ELECTRIC_SPARK,
                this.getX(), this.getY() + 2.0D, this.getZ(),
                80, 2.5D, 2.0D, 2.5D, 0.15D);
        server.spawnParticles(ParticleTypes.END_ROD,
                this.getX(), this.getY() + 1.0D, this.getZ(),
                40, 2.0D, 1.5D, 2.0D, 0.08D);

        if (!this.galesSummoned) {
            this.galesSummoned = true;
            this.summonGales(server);
        }
        for (ServerPlayerEntity player : server.getPlayers()) {
            if (player.squaredDistanceTo(this) < 64.0D * 64.0D) {
                player.sendMessage(Text.translatable("message.thinity.quetzalcoatl.phase_two"), true);
            }
        }
    }

    private void summonGales(ServerWorld server) {
        Vec3d home = this.homePos != null ? this.homePos : this.getPos();
        for (int i = 0; i < 2; i++) {
            GaleSerpentEntity gale = ModEntities.GALE_SERPENT.create(server);
            if (gale == null) {
                continue;
            }
            double angle = i == 0 ? 0.0D : Math.PI;
            double x = home.x + Math.cos(angle) * 5.0D;
            double z = home.z + Math.sin(angle) * 5.0D;
            gale.refreshPositionAndAngles(x, home.y + 3.0D, z, this.random.nextFloat() * 360.0F, 0.0F);
            server.spawnEntity(gale);
            server.spawnParticles(ParticleTypes.GUST, x, home.y + 3.5D, z,
                    12, 0.6D, 0.6D, 0.6D, 0.05D);
        }
    }

    private void spawnRing(ParticleEffect particle, double radius) {
        if (!(this.getWorld() instanceof ServerWorld server)) {
            return;
        }
        Vec3d center = this.getPos().add(0.0D, 1.5D, 0.0D);
        int count = 24;
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0D * i / count;
            server.spawnParticles(particle,
                    center.x + Math.cos(angle) * radius,
                    center.y,
                    center.z + Math.sin(angle) * radius,
                    1, 0.02D, 0.02D, 0.02D, 0.01D);
        }
    }

    // ---------------------------------------------------------------- altar link

    public void setAnchor(BlockPos pos) {
        this.altarPos = pos == null ? null : pos.toImmutable();
        if (pos != null) {
            this.homePos = new Vec3d(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        }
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
            this.setAnchor(BlockPos.fromLong(nbt.getLong("AltarPos")));
        }
    }

    @Override
    public void onDeath(DamageSource source) {
        this.pendingStrikes.clear();

        if (!this.getWorld().isClient && this.getWorld() instanceof ServerWorld server
                && this.altarPos != null) {
            if (server.getBlockEntity(this.altarPos) instanceof QuetzalcoatlAltarBlockEntity altar) {
                altar.onBossDefeated(server);
            } else {
                QuetzalcoatlAltarBlockEntity.dropTrophies(server, this.getPos());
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
        return this.attack != Attack.NONE;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_PHANTOM_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_PHANTOM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BOSS_DEATH;
    }

    @Override
    public boolean tryAttack(Entity target) {
        // All damage is dealt by the custom dive/gale/thunder code, never by
        // vanilla melee.
        return false;
    }

    private static final class PendingStrike {
        private final Vec3d pos;
        private int ticks;

        private PendingStrike(Vec3d pos, int ticks) {
            this.pos = pos;
            this.ticks = ticks;
        }
    }
}
