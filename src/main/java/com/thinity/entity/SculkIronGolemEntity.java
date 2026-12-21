package com.thinity.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * A sculk-infested iron golem.
 *
 * <p>Village-natural golems are hostile to players and are spawned and
 * respawned by {@code SculkVillageManager}. Player-built golems remember their
 * creator, guard that player and target hostile mobs.</p>
 */
public class SculkIronGolemEntity extends IronGolemEntity {

    private boolean villageNatural;
    @Nullable
    private UUID ownerUuid;
    private int sonicCooldown = 80;
    private int sonicCharge;
    private int meleeCooldown;
    @Nullable
    private UUID sonicTargetUuid;

    public SculkIronGolemEntity(EntityType<? extends IronGolemEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createSculkIronGolemAttributes() {
        return IronGolemEntity.createIronGolemAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 140.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 18.0D)
                .add(EntityAttributes.GENERIC_ARMOR, 8.0D)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.7D);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        // Target selection is handled by updateTarget(): natural golems hunt
        // players, player-built golems hunt hostile mobs and defend their owner.
        targetSelector.clear(goal -> true);
    }

    @Override
    public boolean canTarget(EntityType<?> type) {
        return isVillageNatural() ? type == EntityType.PLAYER : true;
    }

    public boolean isVillageNatural() {
        return villageNatural;
    }

    public void setVillageNatural(boolean natural) {
        this.villageNatural = natural;
        if (natural) {
            this.ownerUuid = null;
        }
        this.setPlayerCreated(!natural);
    }

    public void setOwner(@Nullable PlayerEntity player) {
        this.ownerUuid = player == null ? null : player.getUuid();
        this.setPlayerCreated(true);
    }

    @Nullable
    public PlayerEntity getOwner() {
        if (ownerUuid == null || !(getWorld() instanceof ServerWorld serverWorld)) {
            return null;
        }
        return serverWorld.getServer().getPlayerManager().getPlayer(ownerUuid);
    }

    private static boolean isHostile(LivingEntity entity) {
        return entity instanceof Monster || entity instanceof HostileEntity;
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) {
            return;
        }
        updateTarget();
        updateMelee();
        updateSonicBoom();
    }

    private void updateMelee() {
        if (meleeCooldown > 0) {
            meleeCooldown--;
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || squaredDistanceTo(target) > 9.0D) {
            return;
        }
        getLookControl().lookAt(target, 30.0F, 30.0F);
        if (tryAttack(target)) {
            meleeCooldown = 20;
        }
    }

    private void updateTarget() {
        if (!isVillageNatural()) {
            PlayerEntity owner = getOwner();
            if (owner != null && owner.isAlive()) {
                LivingEntity attacker = owner.getAttacker();
                if (attacker != null && attacker.isAlive() && attacker != this && attacker != owner) {
                    setTarget(attacker);
                    return;
                }
            }
        }
        LivingEntity current = getTarget();
        if (current != null && (!current.isAlive() || squaredDistanceTo(current) > 40.0D * 40.0D)) {
            setTarget(null);
            current = null;
        }
        if (current == null) {
            LivingEntity candidate = findTarget();
            if (candidate != null) {
                setTarget(candidate);
            }
        }
    }

    @Nullable
    private LivingEntity findTarget() {
        if (isVillageNatural()) {
            PlayerEntity best = null;
            double bestDistance = Double.MAX_VALUE;
            for (PlayerEntity player : getWorld().getEntitiesByClass(PlayerEntity.class,
                    getBoundingBox().expand(32.0D),
                    p -> p.isAlive() && !p.isCreative() && !p.isSpectator())) {
                double distance = squaredDistanceTo(player);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = player;
                }
            }
            return best;
        }
        MobEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (MobEntity mob : getWorld().getEntitiesByClass(MobEntity.class,
                getBoundingBox().expand(32.0D),
                e -> e != this && e.isAlive() && isHostile(e) && !(e instanceof SculkIronGolemEntity))) {
            double distance = squaredDistanceTo(mob);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = mob;
            }
        }
        return best;
    }

    private void updateSonicBoom() {
        if (sonicCharge > 0) {
            sonicCharge--;
            if (getWorld() instanceof ServerWorld world && sonicCharge % 5 == 0) {
                world.spawnParticles(ParticleTypes.SCULK_CHARGE_POP,
                        getX(), getEyeY() - 0.15D, getZ(), 3, 0.25D, 0.25D, 0.25D, 0.01D);
            }
            if (sonicCharge == 0) {
                fireSonicBoom();
            }
            return;
        }
        if (sonicCooldown > 0) {
            sonicCooldown--;
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || squaredDistanceTo(target) > 256.0D) {
            return;
        }
        sonicCharge = 30;
        sonicTargetUuid = target.getUuid();
        if (getWorld() instanceof ServerWorld world) {
            world.playSound(null, getBlockPos(), SoundEvents.ENTITY_WARDEN_SONIC_CHARGE,
                    SoundCategory.HOSTILE, 2.0F, 1.0F);
            world.spawnParticles(ParticleTypes.SCULK_CHARGE_POP,
                    getX(), getEyeY() - 0.15D, getZ(), 12, 0.4D, 0.4D, 0.4D, 0.02D);
        }
    }

    private void fireSonicBoom() {
        sonicCooldown = 180;
        if (!(getWorld() instanceof ServerWorld world)) {
            return;
        }
        LivingEntity target = null;
        if (sonicTargetUuid != null) {
            Entity entity = world.getEntity(sonicTargetUuid);
            if (entity instanceof LivingEntity living && living.isAlive()) {
                target = living;
            }
        }
        sonicTargetUuid = null;

        Vec3d start = new Vec3d(getX(), getEyeY() - 0.15D, getZ());
        Vec3d end = target != null
                ? new Vec3d(target.getX(), target.getBodyY(0.5D), target.getZ())
                : start.add(getRotationVec(1.0F).multiply(16.0D));
        Vec3d delta = end.subtract(start);
        double distance = delta.length();
        if (distance < 1.0E-4D) {
            return;
        }
        world.playSound(null, getX(), getY(), getZ(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM,
                SoundCategory.HOSTILE, 3.0F, 1.0F);
        Vec3d direction = delta.normalize();
        for (double travelled = 0.0D; travelled <= distance; travelled += 0.5D) {
            Vec3d point = start.add(direction.multiply(travelled));
            world.spawnParticles(ParticleTypes.SONIC_BOOM,
                    point.x, point.y, point.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }

        Box search = new Box(
                Math.min(start.x, end.x), Math.min(start.y, end.y), Math.min(start.z, end.z),
                Math.max(start.x, end.x), Math.max(start.y, end.y), Math.max(start.z, end.z)
        ).expand(2.0D);
        for (LivingEntity living : world.getEntitiesByClass(LivingEntity.class, search,
                entity -> entity != this && entity.isAlive())) {
            if (living instanceof SculkIronGolemEntity) {
                continue;
            }
            if (!isVillageNatural() && living == getOwner()) {
                continue;
            }
            boolean valid = isVillageNatural()
                    ? living instanceof PlayerEntity
                    : isHostile(living);
            if (!valid) {
                continue;
            }
            if (distanceToSegment(living.getX(), living.getBodyY(0.5D), living.getZ(), start, end) > 1.5D) {
                continue;
            }
            living.damage(world.getDamageSources().sonicBoom(this), 15.0F);
            Vec3d push = living.getPos().subtract(start);
            if (push.lengthSquared() > 1.0E-6D) {
                Vec3d pushDir = push.normalize().multiply(0.5D);
                living.addVelocity(pushDir.x, 0.08D, pushDir.z);
            }
        }
    }

    private static double distanceToSegment(double px, double py, double pz, Vec3d start, Vec3d end) {
        double abx = end.x - start.x;
        double aby = end.y - start.y;
        double abz = end.z - start.z;
        double lengthSquared = abx * abx + aby * aby + abz * abz;
        if (lengthSquared < 1.0E-9D) {
            return Math.sqrt((px - start.x) * (px - start.x)
                    + (py - start.y) * (py - start.y)
                    + (pz - start.z) * (pz - start.z));
        }
        double t = ((px - start.x) * abx + (py - start.y) * aby + (pz - start.z) * abz) / lengthSquared;
        t = Math.max(0.0D, Math.min(1.0D, t));
        double cx = start.x + t * abx;
        double cy = start.y + t * aby;
        double cz = start.z + t * abz;
        return Math.sqrt((px - cx) * (px - cx) + (py - cy) * (py - cy) + (pz - cz) * (pz - cz));
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("VillageNatural", villageNatural);
        if (ownerUuid != null) {
            nbt.putString("Owner", ownerUuid.toString());
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        villageNatural = nbt.getBoolean("VillageNatural");
        ownerUuid = null;
        if (nbt.contains("Owner")) {
            try {
                ownerUuid = UUID.fromString(nbt.getString("Owner"));
            } catch (IllegalArgumentException ignored) {
                ownerUuid = null;
            }
        }
        setPlayerCreated(!villageNatural);
    }
}
