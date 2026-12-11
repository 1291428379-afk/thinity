package com.thinity.event;

import com.thinity.block.ModBlocks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;

/**
 * Turns the End ruin's structure anchor marker into the Jörmungandr altar.
 *
 * <p>The marker is stored in the structure NBT at the arena floor centre. The
 * altar is what actually awakens the boss: a player must right-click it with a
 * Dragon Egg. This also avoids structure spawn overrides placing the boss on the
 * ruin's roof.
 */
public final class JormungandrSpawnEvents {

    public static final String MARKER_TAG = "thinity_jormungandr_spawn";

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

            // Defer one server task: the structure is still being placed while the entity loads.
            world.getServer().execute(() -> placeAltar(entity, world));
        });
    }

    private static void placeAltar(Entity marker, ServerWorld world) {
        BlockPos pos = marker.getBlockPos();
        marker.discard();

        if (!world.getBlockState(pos).isAir()) {
            return;
        }

        world.setBlockState(pos, ModBlocks.JORMUNGANDR_ALTAR.getDefaultState());
        world.playSound(null, pos, SoundEvents.BLOCK_BEACON_ACTIVATE,
                SoundCategory.BLOCKS, 0.8F, 0.8F);
        world.spawnParticles(ParticleTypes.PORTAL,
                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                30, 1.0D, 1.0D, 1.0D, 0.05D);
    }
}
