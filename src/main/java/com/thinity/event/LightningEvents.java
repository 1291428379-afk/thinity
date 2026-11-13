package com.thinity.event;

import com.thinity.block.SnakeBoneBlock;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class LightningEvents {

    private LightningEvents() {
    }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(LightningEvents::onWorldTick);
    }

    private static void onWorldTick(ServerWorld world) {
        for (LightningEntity lightning : world.getEntitiesByType(
                EntityType.LIGHTNING_BOLT, entity -> entity.age <= 2)) {

            BlockPos hit = lightning.getBlockPos();

            for (BlockPos pos : new BlockPos[]{hit, hit.down(), hit.up()}) {
                BlockState state = world.getBlockState(pos);
                if (state.getBlock() instanceof SnakeBoneBlock bone) {
                    bone.tryActivateFromLightning(world, pos);
                    break;
                }
            }
        }
    }
}
