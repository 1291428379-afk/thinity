package com.thinity.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Snake bone block. The skeletal decoration block used in snake ruins.
 */
public class SnakeBoneBlock extends Block {

    public SnakeBoneBlock(Settings settings) {
        super(settings);
    }

    public void tryActivateFromLightning(World world, BlockPos pos) {
        if (world.isClient) {
            return;
        }
        if (checkFrameStructure(world, pos)) {
            activatePortal(world, pos);
        }
    }

    private boolean checkFrameStructure(World world, BlockPos center) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos checkPos = center.add(x, 0, z);
                BlockState state = world.getBlockState(checkPos);

                if (x == 0 && z == 0) {

                    if (!state.isOf(this)) {
                        return false;
                    }
                } else {

                    if (!state.isOf(Blocks.BONE_BLOCK)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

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
