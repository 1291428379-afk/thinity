package com.thinity.event;

import com.thinity.block.SnakeBoneBlock;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

/**
 * 原版闪电击中蛇骨块时激活传送门。
 * 用 tick 检测闪电实体，避免额外 Mixin。
 */
public final class LightningEvents {

    private LightningEvents() {
    }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(LightningEvents::onWorldTick);
    }

    private static void onWorldTick(ServerWorld world) {
        for (LightningEntity lightning : world.getEntitiesByType(
                EntityType.LIGHTNING_BOLT, entity -> entity.age <= 2)) {
            // getAffectedBlockPos() 是 private，用闪电自身脚下方块位置代替
            BlockPos hit = lightning.getBlockPos();

            // 闪电可能击中骨块本身，也可能击中它上方/下方的方块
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
