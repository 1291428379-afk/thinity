package com.thinity.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import com.thinity.item.ModItems;
import com.thinity.registry.ModSounds;

/**
 * Snake bone block. The skeletal decoration block used in snake ruins.
 */
public class SnakeBoneBlock extends Block {

    public SnakeBoneBlock(Settings settings) {
        super(settings);
    }


    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos,
                                             PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!stack.isOf(ModItems.SNAKE_JADE) && !stack.isOf(Items.FLINT_AND_STEEL)) {
            return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (world.isClient) {
            return ItemActionResult.SUCCESS;
        }
        if (!checkFrameStructure(world, pos)) {
            return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        activatePortal(world, pos);
        if (stack.isOf(ModItems.SNAKE_JADE) && !player.getAbilities().creativeMode) {
            stack.decrement(1);
        }
        return ItemActionResult.SUCCESS;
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

            world.playSound(null, pos, ModSounds.PORTAL_OPEN,
                    SoundCategory.BLOCKS, 1.0f, 0.7f);
        }
    }
}
