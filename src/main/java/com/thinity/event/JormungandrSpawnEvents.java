package com.thinity.event;

import com.thinity.entity.JormungandrEntity;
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
 * Spawns Jörmungandr from a structure anchor marker placed at the arena floor.
 *
 * <p>The End ruin is an enclosed hall with a roof, so a regular structure spawn
 * override can put the boss on the roof. The marker is stored in the structure
 * NBT at the floor centre; it spawns exactly one boss and removes itself.
 */
public final class JormungandrSpawnEvents {

    public static final String MARKER_TAG = "thinity_jormungandr_spawn";

    // Prevents a duplicate boss if the anchor chunk is reloaded before the marker is removed.
    private static final double DUPLICATE_RANGE = 64.0D;

    private JormungandrSpawnEvents() {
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
            // Defer one server task: the structure is still being placed while the entity loads.
            world.getServer().execute(() -> spawnFromAnchor(entity, world, pos));
        });
    }

    private static void spawnFromAnchor(Entity marker, ServerWorld world, Vec3d pos) {
        marker.discard();

        if (!world.getEntitiesByClass(JormungandrEntity.class,
                new Box(pos, pos).expand(DUPLICATE_RANGE), Entity::isAlive).isEmpty()) {
            return;
        }

        JormungandrEntity boss = ModEntities.JORMUNGANDR.create(world);
        if (boss == null) {
            return;
        }

        boss.refreshPositionAndAngles(pos.x, pos.y, pos.z, world.getRandom().nextFloat() * 360.0F, 0.0F);
        world.spawnEntity(boss);

        world.playSound(null, boss.getBlockPos(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL,
                SoundCategory.HOSTILE, 2.0F, 0.5F);
        world.spawnParticles(ParticleTypes.PORTAL,
                pos.x, pos.y + 1.0D, pos.z,
                60, 2.0D, 2.0D, 2.0D, 0.1D);
    }
}
