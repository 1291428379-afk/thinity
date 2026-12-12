package com.thinity.event;

import com.thinity.entity.PharaohSerpentEntity;
import com.thinity.registry.ModEntities;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Spawns the Pharaoh Serpent from the new desert ruin's structure marker.
 *
 * <p>The old desert pyramid no longer uses a structure spawn override, so this
 * is now the only natural Pharaoh spawn. The marker is placed on the courtyard
 * floor instead of relying on the piece bounding box, which avoids spawning on
 * the ruin's walls.
 */
public final class PharaohSpawnEvents {

    public static final String MARKER_TAG = "thinity_pharaoh_spawn";

    private static final double DUPLICATE_RANGE = 64.0D;

    private PharaohSpawnEvents() {
    }

    public static void register() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity.getType() != EntityType.MARKER) {
                return;
            }
            if (!entity.getCommandTags().contains(MARKER_TAG)) {
                return;
            }

            Vec3d pos = entity.getPos();
            world.getServer().execute(() -> spawnFromMarker(entity, world, pos));
        });
    }

    private static void spawnFromMarker(Entity marker, ServerWorld world, Vec3d pos) {
        marker.discard();

        if (!world.getEntitiesByClass(PharaohSerpentEntity.class,
                new Box(pos, pos).expand(DUPLICATE_RANGE), Entity::isAlive).isEmpty()) {
            return;
        }

        PharaohSerpentEntity boss = ModEntities.PHARAOH_SERPENT.create(world);
        if (boss == null) {
            return;
        }

        boss.refreshPositionAndAngles(pos.x, pos.y, pos.z, world.getRandom().nextFloat() * 360.0F, 0.0F);
        world.spawnEntity(boss);

        world.playSound(null, boss.getBlockPos(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL,
                SoundCategory.HOSTILE, 2.0F, 0.6F);
        world.spawnParticles(ParticleTypes.PORTAL,
                pos.x, pos.y + 1.0D, pos.z,
                40, 1.5D, 1.5D, 1.5D, 0.1D);
    }
}
