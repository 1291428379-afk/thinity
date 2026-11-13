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
 * 蛇玉矿：
 * - 只有钻石镐/下界合金镐 + 精准采集才掉蛇玉
 * - 其他情况什么都不掉（不调用 super，跳过原版战利品表）
 */
public class SnakeJadeOreBlock extends Block {

    public SnakeJadeOreBlock(Settings settings) {
        super(settings);
    }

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
        // 故意不调用 super：没有精准采集/镐子等级不够时，什么都不掉。
    }
}
