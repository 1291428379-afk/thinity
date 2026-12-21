package com.thinity.entity;

import com.thinity.item.ModItems;
import com.thinity.registry.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.UUID;

/**
 * A neutral, tameable sculk snake.
 *
 * <p>Wild snakes guard a small territory: they only strike players who come
 * close or attack them. Feeding one Snake Jade tames it; tamed snakes follow
 * their owner, fight hostile mobs and can be healed with Snake Jade. An empty
 * hand toggles sitting.</p>
 */
public class SculkSnakeEntity extends AnimalEntity implements GeoEntity {

    private static final int HISS_TRIGGER_RANGE_SQUARED = 10 * 10;
    private static final int HISS_COOLDOWN_TICKS = 160;
    private static final int HISS_CHARGE_TICKS = 20;
    private static final double TAMED_FOLLOW_DISTANCE = 8.0D;
    private static final double TAMED_TELEPORT_DISTANCE = 24.0D;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    @Nullable
    private UUID ownerUuid;
    private boolean sitting;
    private int meleeCooldown;
    private int hissCooldown;
    private int hissCharge;
    @Nullable
    private UUID hissTargetUuid;

    public SculkSnakeEntity(EntityType<? extends AnimalEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createSculkSnakeAttributes() {
        return AnimalEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 22.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.30D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5.0D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.8D));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.add(4, new LookAroundGoal(this));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, state -> state.setAndContinue(null)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return false;
    }

    @Nullable
    @Override
    public PassiveEntity createChild(ServerWorld world, PassiveEntity parent) {
        return null;
    }

    @Override
    public SoundEvent getAmbientSound() {
        return ModSounds.SNAKE_HISS;
    }

    public boolean isTamed() {
        return ownerUuid != null;
    }

    public boolean isSitting() {
        return sitting;
    }

    public void setSitting(boolean sitting) {
        this.sitting = sitting;
    }

    public void setOwner(PlayerEntity player) {
        this.ownerUuid = player.getUuid();
        this.setPersistent();
    }

    @Nullable
    public PlayerEntity getOwner() {
        if (ownerUuid == null || !(getWorld() instanceof ServerWorld serverWorld)) {
            return null;
        }
        return serverWorld.getServer().getPlayerManager().getPlayer(ownerUuid);
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (stack.isOf(ModItems.SNAKE_JADE)) {
            if (!isTamed()) {
                if (!getWorld().isClient) {
                    stack.decrement(1);
                    setOwner(player);
                    setSitting(false);
                    heal(4.0F);
                    playSound(SoundEvents.ENTITY_ITEM_PICKUP, 0.9F, 1.1F);
                    if (getWorld() instanceof ServerWorld world) {
                        world.spawnParticles(ParticleTypes.HEART,
                                getX(), getY() + 0.6D, getZ(), 8, 0.3D, 0.3D, 0.3D, 0.02D);
                        world.spawnParticles(ParticleTypes.SCULK_SOUL,
                                getX(), getY() + 0.5D, getZ(), 12, 0.3D, 0.3D, 0.3D, 0.02D);
                    }
                }
                return ActionResult.SUCCESS;
            }
            if (player.getUuid().equals(ownerUuid) && getHealth() < getMaxHealth()) {
                if (!getWorld().isClient) {
                    stack.decrement(1);
                    heal(6.0F);
                    playSound(SoundEvents.ENTITY_ITEM_PICKUP, 0.9F, 1.1F);
                    if (getWorld() instanceof ServerWorld world) {
                        world.spawnParticles(ParticleTypes.HEART,
                                getX(), getY() + 0.6D, getZ(), 6, 0.3D, 0.3D, 0.3D, 0.02D);
                    }
                }
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        }
        if (isTamed() && player.getUuid().equals(ownerUuid) && stack.isEmpty()) {
            if (!getWorld().isClient) {
                sitting = !sitting;
                if (sitting) {
                    setTarget(null);
                    getNavigation().stop();
                    hissCharge = 0;
                }
                playSound(ModSounds.SNAKE_HISS, 0.6F, sitting ? 0.8F : 1.2F);
            }
            return ActionResult.SUCCESS;
        }
        return super.interactMob(player, hand);
    }

    @Override
    public boolean tryAttack(Entity target) {
        boolean hit = super.tryAttack(target);
        if (hit && target instanceof LivingEntity living && getWorld() instanceof ServerWorld world) {
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 80, 0));
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 60, 0));
            world.playSound(null, getBlockPos(), ModSounds.SNAKE_HISS,
                    SoundCategory.HOSTILE, 0.9F, 0.9F);
            world.spawnParticles(ParticleTypes.SCULK_SOUL,
                    living.getX(), living.getY() + 1.0D, living.getZ(),
                    10, 0.25D, 0.35D, 0.25D, 0.02D);
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) {
            return;
        }
        if (meleeCooldown > 0) {
            meleeCooldown--;
        }
        if (sitting) {
            setTarget(null);
            getNavigation().stop();
            hissCharge = 0;
            return;
        }
        updateTarget();
        updateCombat();
        updateHiss();
    }

    private void updateTarget() {
        PlayerEntity owner = getOwner();
        LivingEntity current = getTarget();
        double maxRange = isTamed() ? 24.0D : 12.0D;
        if (current != null
                && (!current.isAlive() || squaredDistanceTo(current) > maxRange * maxRange)) {
            setTarget(null);
            current = null;
        }

        LivingEntity attacker = getAttacker();
        if (attacker != null && attacker.isAlive() && attacker != this && attacker != owner) {
            if (isTamed() || attacker instanceof PlayerEntity
                    || squaredDistanceTo(attacker) <= 12.0D * 12.0D) {
                setTarget(attacker);
                return;
            }
        }

        if (isTamed()) {
            if (owner != null && owner.isAlive()) {
                LivingEntity ownerAttacker = owner.getAttacker();
                if (ownerAttacker != null && ownerAttacker.isAlive()
                        && ownerAttacker != this && ownerAttacker != owner) {
                    setTarget(ownerAttacker);
                    return;
                }
            }
            if (current == null) {
                LivingEntity candidate = findHostileTarget(16.0D);
                if (candidate != null) {
                    setTarget(candidate);
                }
            }
        } else if (current == null) {
            LivingEntity candidate = findNearestPlayer(6.0D);
            if (candidate != null) {
                setTarget(candidate);
            }
        }
    }

    private void updateCombat() {
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            followOwner();
            return;
        }
        getLookControl().lookAt(target, 30.0F, 30.0F);
        if (squaredDistanceTo(target) <= 5.0D) {
            getNavigation().stop();
            if (meleeCooldown <= 0 && tryAttack(target)) {
                meleeCooldown = 20;
            }
        } else {
            getNavigation().startMovingTo(target, 1.25D);
        }
    }

    private void followOwner() {
        if (!isTamed()) {
            return;
        }
        PlayerEntity owner = getOwner();
        if (owner == null || !owner.isAlive() || owner.isSpectator()) {
            return;
        }
        double distance = squaredDistanceTo(owner);
        if (distance > TAMED_TELEPORT_DISTANCE * TAMED_TELEPORT_DISTANCE) {
            teleportNear(owner);
        } else if (distance > TAMED_FOLLOW_DISTANCE * TAMED_FOLLOW_DISTANCE) {
            getNavigation().startMovingTo(owner, 1.15D);
        }
    }

    private void teleportNear(PlayerEntity owner) {
        if (!(getWorld() instanceof ServerWorld world)) {
            return;
        }
        double x = owner.getX() + (getRandom().nextDouble() - 0.5D) * 2.0D;
        double z = owner.getZ() + (getRandom().nextDouble() - 0.5D) * 2.0D;
        refreshPositionAndAngles(x, owner.getY(), z, getYaw(), 0.0F);
        getNavigation().stop();
        world.spawnParticles(ParticleTypes.SCULK_SOUL,
                x, owner.getY() + 0.5D, z, 12, 0.3D, 0.3D, 0.3D, 0.02D);
    }

    private void updateHiss() {
        if (hissCharge > 0) {
            hissCharge--;
            if (getWorld() instanceof ServerWorld world && hissCharge % 4 == 0) {
                world.spawnParticles(ParticleTypes.SCULK_CHARGE_POP,
                        getX(), getY() + 0.4D, getZ(), 3, 0.25D, 0.2D, 0.25D, 0.01D);
            }
            if (hissCharge == 0) {
                fireHiss();
            }
            return;
        }
        if (hissCooldown > 0) {
            hissCooldown--;
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()
                || squaredDistanceTo(target) > HISS_TRIGGER_RANGE_SQUARED) {
            return;
        }
        hissCharge = HISS_CHARGE_TICKS;
        hissTargetUuid = target.getUuid();
        if (getWorld() instanceof ServerWorld world) {
            world.playSound(null, getBlockPos(), SoundEvents.ENTITY_WARDEN_SONIC_CHARGE,
                    SoundCategory.HOSTILE, 1.1F, 1.5F);
            world.spawnParticles(ParticleTypes.SCULK_SOUL,
                    getX(), getY() + 0.4D, getZ(), 8, 0.3D, 0.2D, 0.3D, 0.02D);
        }
    }

    private void fireHiss() {
        hissCooldown = HISS_COOLDOWN_TICKS;
        if (!(getWorld() instanceof ServerWorld world) || hissTargetUuid == null) {
            return;
        }
        Entity targetEntity = world.getEntity(hissTargetUuid);
        hissTargetUuid = null;
        if (!(targetEntity instanceof LivingEntity target) || !target.isAlive()) {
            return;
        }
        Vec3d center = target.getPos();
        world.playSound(null, getBlockPos(), SoundEvents.BLOCK_SCULK_SHRIEKER_SHRIEK,
                SoundCategory.HOSTILE, 1.2F, 1.3F);
        world.spawnParticles(ParticleTypes.SONIC_BOOM,
                center.x, center.y + 0.5D, center.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        world.spawnParticles(ParticleTypes.SCULK_SOUL,
                center.x, center.y + 0.6D, center.z, 28, 2.0D, 1.0D, 2.0D, 0.05D);

        Box area = new Box(center.x - 5.0D, center.y - 3.0D, center.z - 5.0D,
                center.x + 5.0D, center.y + 3.0D, center.z + 5.0D);
        for (LivingEntity living : world.getEntitiesByClass(LivingEntity.class, area,
                entity -> entity != this && entity.isAlive())) {
            if (isTamed()) {
                if (!isHostile(living) || living == getOwner()) {
                    continue;
                }
            } else {
                if (!(living instanceof PlayerEntity player)
                        || player.isCreative() || player.isSpectator()) {
                    continue;
                }
            }
            if (living.squaredDistanceTo(center.x, center.y, center.z) > 25.0D) {
                continue;
            }
            living.damage(world.getDamageSources().sonicBoom(this), 4.0F);
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 120, 0));
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0));
        }
    }

    @Nullable
    private LivingEntity findNearestPlayer(double radius) {
        PlayerEntity best = null;
        double bestDistance = radius * radius;
        for (PlayerEntity player : getWorld().getEntitiesByClass(PlayerEntity.class,
                getBoundingBox().expand(radius),
                player -> player.isAlive() && !player.isCreative() && !player.isSpectator())) {
            double distance = squaredDistanceTo(player);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = player;
            }
        }
        return best;
    }

    @Nullable
    private LivingEntity findHostileTarget(double radius) {
        MobEntity best = null;
        double bestDistance = radius * radius;
        for (MobEntity mob : getWorld().getEntitiesByClass(MobEntity.class,
                getBoundingBox().expand(radius),
                entity -> entity != this && entity.isAlive() && isHostile(entity)
                        && !(entity instanceof SculkSnakeEntity))) {
            double distance = squaredDistanceTo(mob);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = mob;
            }
        }
        return best;
    }

    private static boolean isHostile(LivingEntity entity) {
        return entity instanceof Monster || entity instanceof HostileEntity;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("Sitting", sitting);
        if (ownerUuid != null) {
            nbt.putString("Owner", ownerUuid.toString());
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        sitting = nbt.getBoolean("Sitting");
        ownerUuid = null;
        if (nbt.contains("Owner")) {
            try {
                ownerUuid = UUID.fromString(nbt.getString("Owner"));
            } catch (IllegalArgumentException ignored) {
                ownerUuid = null;
            }
        }
        if (isTamed()) {
            setPersistent();
        }
    }
}
