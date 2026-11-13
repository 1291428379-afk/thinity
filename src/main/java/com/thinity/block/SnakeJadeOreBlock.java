package com.thinity.block;

import com.thinity.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Snake jade ore. Drops exactly one snake jade only when mined with a diamond or
 * netherite pickaxe enchanted with silk touch. Overriding afterBreak without calling
 * super also prevents the vanilla loot table from dropping the ore itself.
 */
public class SnakeJadeOreBlock extends Block {

    public SnakeJadeOreBlock(Settings settings) {
        super(settings);
    }

    // No super call: without silk touch this block intentionally drops nothing.
    @Override
    public void afterBreak(World world, PlayerEntity player, BlockPos pos, BlockState state,
                           BlockEntity blockEntity, ItemStack tool) {
        if (world.isClient) {
            return;
        }

        boolean correctTier = tool.isOf(Items.DIAMOND_PICKAXE) || tool.isOf(Items.NETHERITE_PICKAXE);
        boolean silkTouch = tool.getEnchantments().getEnchantments().stream()
                .anyMatch(entry -> entry.getKey()
                        .map(key -> key.equals(Enchantments.SILK_TOUCH))
                        .orElse(false));

        if (correctTier && silkTouch) {
            dropStack(world, pos, new ItemStack(ModItems.SNAKE_JADE));
        }

    }
}
