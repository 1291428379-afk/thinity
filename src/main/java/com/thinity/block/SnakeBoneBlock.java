package com.thinity.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SnakeBoneBlock extends Block {

    public SnakeBoneBlock(Settings settings) {
        super(settings);
    }

    /** 原版闪电击中蛇骨块时调用。 */
    public void tryActivateFromLightning(World world, BlockPos pos) {
        if (world.isClient) {
            return;
        }
        if (checkFrameStructure(world, pos)) {
            activatePortal(world, pos);
        }
    }

    // 检查3x3框架：中间蛇骨块，周围8个骨块
    private boolean checkFrameStructure(World world, BlockPos center) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos checkPos = center.add(x, 0, z);
                BlockState state = world.getBlockState(checkPos);

                if (x == 0 && z == 0) {
                    // 中心是蛇骨块（自己）
                    if (!state.isOf(this)) {
                        return false;
                    }
                } else {
                    // 周围是原版骨块
                    if (!state.isOf(Blocks.BONE_BLOCK)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    // 激活传送门：在中心蛇骨块上方生成 1×2 的蛇传送门
    private void activatePortal(World world, BlockPos pos) {
        if (!world.isClient) {
            BlockPos portalPos = pos.up();
            if (world.getBlockState(portalPos).isAir()) {
                world.setBlockState(portalPos, ModBlocks.SNAKE_PORTAL.getDefaultState());
            }

            BlockPos portalPos2 = portalPos.up();
            if (world.getBlockState(portalPos2).isAir()) {
                world.setBlockState(portalPos2, ModBlocks.SNAKE_PORTAL.getDefaultState());
            }

            world.playSound(null, pos, SoundEvents.BLOCK_PORTAL_TRIGGER,
                    SoundCategory.BLOCKS, 1.0f, 0.5f);
        }
    }
}
