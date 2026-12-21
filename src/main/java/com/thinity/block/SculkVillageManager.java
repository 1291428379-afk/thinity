package com.thinity.block;

import com.thinity.entity.SculkIronGolemEntity;
import com.thinity.entity.SculkVillagerEntity;
import com.thinity.registry.ModEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * Keeps exactly one natural Sculk Iron Golem per village:
 * <ul>
 *   <li>needs at least 7 living Sculk Villagers within 48 blocks;</li>
 *   <li>if the golem disappears for any reason, waits 10 minutes before
 *       attempting another spawn;</li>
 *   <li>adopts an already-present natural golem after a chunk reload.</li>
 * </ul>
 */
public final class SculkVillageManager {

    public static final int REQUIRED_VILLAGERS = 7;
    public static final double VILLAGE_RADIUS = 48.0D;
    public static final long RESPAWN_TICKS = 20L * 60L * 10L;
    private static final double ADOPT_RADIUS = 64.0D;

    private SculkVillageManager() {
    }

    public static void tick(ServerWorld world, BlockPos anchorPos, SculkVillageAnchorBlockEntity anchor) {
        long now = world.getTime();
        SculkIronGolemEntity golem = null;
        UUID uuid = anchor.getGolemUuid();

        if (uuid != null) {
            Entity entity = world.getEntity(uuid);
            if (entity instanceof SculkIronGolemEntity candidate
                    && candidate.isAlive() && candidate.isVillageNatural()) {
                golem = candidate;
                if (anchor.getMissingSince() != 0L) {
                    anchor.setMissingSince(0L);
                }
                if (!candidate.getBlockPos().equals(anchor.getGolemPos())) {
                    anchor.setGolemPos(candidate.getBlockPos());
                }
            } else if (entity != null) {
                markMissing(anchor, now);
                return;
            } else {
                BlockPos lastPos = anchor.getGolemPos();
                if (lastPos == null
                        || world.getChunkManager().isChunkLoaded(lastPos.getX() >> 4, lastPos.getZ() >> 4)) {
                    markMissing(anchor, now);
                    return;
                }
                // The golem is only unloaded; wait for its chunk to come back.
                return;
            }
        }

        if (golem != null) {
            return;
        }

        List<SculkIronGolemEntity> nearby = world.getEntitiesByClass(SculkIronGolemEntity.class,
                new Box(anchorPos).expand(ADOPT_RADIUS), e -> e.isAlive() && e.isVillageNatural());
        if (!nearby.isEmpty()) {
            golem = nearby.get(0);
            anchor.setGolemUuid(golem.getUuid());
            anchor.setGolemPos(golem.getBlockPos());
            anchor.setMissingSince(0L);
            return;
        }

        if (anchor.getMissingSince() != 0L && now - anchor.getMissingSince() < RESPAWN_TICKS) {
            return;
        }
        if (countVillagers(world, anchorPos) < REQUIRED_VILLAGERS) {
            return;
        }
        spawnVillageGolem(world, anchorPos, anchor);
    }

    private static void markMissing(SculkVillageAnchorBlockEntity anchor, long now) {
        boolean hadGolem = anchor.getGolemUuid() != null;
        anchor.setGolemUuid(null);
        anchor.setGolemPos(null);
        if (anchor.getMissingSince() == 0L) {
            anchor.setMissingSince(now);
        }
        if (hadGolem) {
            anchor.markDirty();
        }
    }

    private static int countVillagers(ServerWorld world, BlockPos anchorPos) {
        return world.getEntitiesByClass(SculkVillagerEntity.class,
                new Box(anchorPos).expand(VILLAGE_RADIUS), SculkVillagerEntity::isAlive).size();
    }

    private static void spawnVillageGolem(ServerWorld world, BlockPos anchorPos,
                                          SculkVillageAnchorBlockEntity anchor) {
        BlockPos spawnPos = findSpawnPos(world, anchorPos);
        SculkIronGolemEntity golem = ModEntities.SCULK_IRON_GOLEM.create(world);
        if (golem == null) {
            return;
        }
        golem.refreshPositionAndAngles(
                spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D,
                world.random.nextFloat() * 360.0F, 0.0F);
        golem.initialize(world, world.getLocalDifficulty(spawnPos), SpawnReason.EVENT, null);
        golem.setVillageNatural(true);
        golem.setPersistent();
        if (!world.spawnEntity(golem)) {
            return;
        }
        anchor.setGolemUuid(golem.getUuid());
        anchor.setGolemPos(golem.getBlockPos());
        anchor.setMissingSince(0L);
        world.playSound(null, anchorPos, SoundEvents.ENTITY_WARDEN_AMBIENT,
                SoundCategory.HOSTILE, 1.0F, 0.8F);
        world.spawnParticles(ParticleTypes.SCULK_SOUL,
                anchorPos.getX() + 0.5D, anchorPos.getY() + 1.2D, anchorPos.getZ() + 0.5D,
                32, 0.9D, 0.9D, 0.9D, 0.05D);
    }

    private static BlockPos findSpawnPos(ServerWorld world, BlockPos anchorPos) {
        BlockPos up = anchorPos.up();
        if (canStand(world, up)) {
            return up;
        }
        for (Direction direction : Direction.Type.HORIZONTAL) {
            BlockPos candidate = anchorPos.offset(direction).up();
            if (canStand(world, candidate)) {
                return candidate;
            }
        }
        return up;
    }

    private static boolean canStand(ServerWorld world, BlockPos pos) {
        return world.getBlockState(pos).isAir() && world.getBlockState(pos.up()).isAir();
    }
}
