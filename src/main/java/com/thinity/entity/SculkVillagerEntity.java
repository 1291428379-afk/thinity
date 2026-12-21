package com.thinity.entity;

import com.thinity.item.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.mob.ZombieVillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * A sculk-corrupted villager that haunts underground villages and the Deep Dark.
 * Its melee hits apply Darkness, and it periodically releases a short-range
 * sculk shriek that slows and blinds nearby players.
 *
 * <p>It also barters snake jade like a piglin: throw Snake Jade on the ground
 * (which it always prioritises over everything else) or right-click it with
 * Snake Jade, then wait for a weighted reward to be thrown back.</p>
 */
public class SculkVillagerEntity extends ZombieVillagerEntity {

    private static final int BARTER_TICKS = 100;
    private static final double SNAKE_JADE_SEARCH_RADIUS = 16.0D;

    private int shriekCooldown = 80;
    private int pendingBarters;
    private int barterCooldown;

    public SculkVillagerEntity(EntityType<? extends ZombieVillagerEntity> entityType, World world) {
        super(entityType, world);
        this.setCanPickUpLoot(false);
    }

    public static DefaultAttributeContainer.Builder createSculkVillagerAttributes() {
        // Keep the zombie attribute set (including ZOMBIE_SPAWN_REINFORCEMENTS,
        // which ZombieEntity.initialize expects) and override the values.
        return ZombieEntity.createZombieAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 24.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0D)
                .add(EntityAttributes.GENERIC_ARMOR, 3.0D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0D);
    }

    // Vanilla loot pickup is disabled: only Snake Jade is collected, through the
    // dedicated high-priority pickup logic below.
    @Override
    public boolean canPickUpLoot() {
        return false;
    }

    @Override
    public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty,
                                 SpawnReason spawnReason, @Nullable EntityData entityData) {
        EntityData data = super.initialize(world, difficulty, spawnReason, entityData);
        this.setCanPickUpLoot(false);
        return data;
    }

    // Sculk creatures do not burn in daylight.
    @Override
    protected boolean burnsInDaylight() {
        return false;
    }

    @Override
    public boolean tryAttack(Entity target) {
        boolean hit = super.tryAttack(target);
        if (hit && target instanceof LivingEntity living && getWorld() instanceof ServerWorld world) {
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 100, 0));
            world.playSound(null, getBlockPos(), SoundEvents.BLOCK_SCULK_SHRIEKER_SHRIEK,
                    SoundCategory.HOSTILE, 0.8F, 1.2F);
            world.spawnParticles(ParticleTypes.SCULK_SOUL,
                    living.getX(), living.getY() + 1.0D, living.getZ(),
                    12, 0.25D, 0.35D, 0.25D, 0.02D);
        }
        return hit;
    }

    // Sculk creatures do not turn on the village's natural Sculk Iron Golem,
    // and a nearby Snake Jade always takes priority over combat targets.
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target instanceof SculkIronGolemEntity) {
            return;
        }
        if (target != null && findNearbySnakeJade() != null) {
            return;
        }
        super.setTarget(target);
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (stack.isOf(ModItems.SNAKE_JADE)) {
            // Only one Snake Jade per barter: do not consume another while a
            // trade is still in progress.
            if (isBartering()) {
                return ActionResult.CONSUME;
            }
            if (!getWorld().isClient) {
                stack.decrement(1);
                receiveSnakeJade();
            }
            return ActionResult.SUCCESS;
        }
        return super.interactMob(player, hand);
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) {
            return;
        }
        updateSnakeJadePriority();
        updateBarter();
        tickShriek();
    }

    /** Snake Jade pickup outranks targeting, combat and all other behaviour. */
    private void updateSnakeJadePriority() {
        // Wait until the current jade has finished bartering before looking
        // for the next one.
        if (isBartering()) {
            return;
        }
        ItemEntity jade = findNearbySnakeJade();
        if (jade == null) {
            return;
        }
        setTarget(null);
        getLookControl().lookAt(jade, 30.0F, 30.0F);
        if (squaredDistanceTo(jade) <= 2.5D) {
            ItemStack stack = jade.getStack();
            stack.decrement(1);
            if (stack.isEmpty()) {
                jade.discard();
            } else {
                jade.setStack(stack);
            }
            receiveSnakeJade();
        } else {
            getNavigation().startMovingTo(jade, 1.15D);
        }
    }

    @Nullable
    private ItemEntity findNearbySnakeJade() {
        ItemEntity best = null;
        double bestDistance = SNAKE_JADE_SEARCH_RADIUS * SNAKE_JADE_SEARCH_RADIUS;
        for (ItemEntity item : getWorld().getEntitiesByClass(ItemEntity.class,
                getBoundingBox().expand(SNAKE_JADE_SEARCH_RADIUS),
                entity -> entity.isAlive() && entity.getStack().isOf(ModItems.SNAKE_JADE))) {
            double distance = squaredDistanceTo(item);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = item;
            }
        }
        return best;
    }

    private void receiveSnakeJade() {
        // Exactly one jade is carried/traded at a time; the next pickup is
        // blocked until this barter completes.
        pendingBarters = 1;
        barterCooldown = BARTER_TICKS;
        playSound(SoundEvents.ENTITY_ITEM_PICKUP, 0.8F, 1.1F);
        if (getWorld() instanceof ServerWorld world) {
            world.spawnParticles(ParticleTypes.SCULK_SOUL,
                    getX(), getEyeY(), getZ(), 12, 0.3D, 0.3D, 0.3D, 0.02D);
        }
    }

    /** True while a jade is held for bartering or its reward is still pending. */
    private boolean isBartering() {
        return pendingBarters > 0 || barterCooldown > 0;
    }

    private void updateBarter() {
        if (barterCooldown <= 0) {
            return;
        }
        barterCooldown--;
        if (barterCooldown > 0 || pendingBarters <= 0) {
            return;
        }
        pendingBarters--;
        throwBarterReward();
        if (pendingBarters > 0) {
            barterCooldown = BARTER_TICKS;
        }
    }

    private void throwBarterReward() {
        if (!(getWorld() instanceof ServerWorld world)) {
            return;
        }
        ItemStack reward = SculkBarterLoot.roll(world, getRandom());
        ItemEntity item = new ItemEntity(world, getX(), getEyeY() - 0.2D, getZ(), reward);
        PlayerEntity nearest = findNearestPlayer(16.0D);
        if (nearest != null) {
            Vec3d direction = nearest.getPos().add(0.0D, 1.0D, 0.0D).subtract(item.getPos());
            if (direction.lengthSquared() > 1.0E-6D) {
                Vec3d normalized = direction.normalize();
                item.setVelocity(normalized.x * 0.35D, 0.25D, normalized.z * 0.35D);
            }
        } else {
            item.setVelocity((getRandom().nextDouble() - 0.5D) * 0.3D, 0.25D,
                    (getRandom().nextDouble() - 0.5D) * 0.3D);
        }
        item.setPickupDelay(10);
        world.spawnEntity(item);
        world.playSound(null, getBlockPos(), SoundEvents.ENTITY_ITEM_PICKUP,
                SoundCategory.NEUTRAL, 0.8F, 0.8F);
        world.spawnParticles(ParticleTypes.SCULK_SOUL,
                getX(), getEyeY(), getZ(), 10, 0.3D, 0.3D, 0.3D, 0.02D);
    }

    @Nullable
    private PlayerEntity findNearestPlayer(double radius) {
        PlayerEntity best = null;
        double bestDistance = radius * radius;
        for (PlayerEntity player : getWorld().getEntitiesByClass(PlayerEntity.class,
                getBoundingBox().expand(radius),
                player -> player.isAlive() && !player.isSpectator())) {
            double distance = squaredDistanceTo(player);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = player;
            }
        }
        return best;
    }

    private void tickShriek() {
        if (shriekCooldown > 0) {
            shriekCooldown--;
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || squaredDistanceTo(target) > 64.0D) {
            return;
        }
        shriekCooldown = 140;
        if (getWorld() instanceof ServerWorld world) {
            world.playSound(null, getBlockPos(), SoundEvents.BLOCK_SCULK_SHRIEKER_SHRIEK,
                    SoundCategory.HOSTILE, 1.3F, 0.8F);
            world.spawnParticles(ParticleTypes.SCULK_SOUL,
                    getX(), getY() + 1.0D, getZ(), 36, 2.0D, 0.5D, 2.0D, 0.08D);
            for (PlayerEntity player : world.getEntitiesByClass(PlayerEntity.class,
                    getBoundingBox().expand(6.0D), PlayerEntity::isAlive)) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 120, 0));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0));
            }
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("PendingBarters", pendingBarters);
        nbt.putInt("BarterCooldown", barterCooldown);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        // Old saves may contain a queued count from the previous behaviour.
        // Clamp it to the new one-at-a-time model and repair inconsistent
        // timer state so a pending barter can never get stuck.
        pendingBarters = Math.min(1, Math.max(0, nbt.getInt("PendingBarters")));
        barterCooldown = Math.max(0, nbt.getInt("BarterCooldown"));
        if (pendingBarters > 0 && barterCooldown <= 0) {
            barterCooldown = BARTER_TICKS;
        } else if (pendingBarters == 0) {
            barterCooldown = 0;
        }
        setCanPickUpLoot(false);
    }
}
