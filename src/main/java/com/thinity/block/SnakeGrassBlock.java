package com.thinity.block;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;

import net.minecraft.sound.BlockSoundGroup;

/**
 * Snake grass block. Decorative surface block for the snake dimension.
 */
public class SnakeGrassBlock extends Block {

    public SnakeGrassBlock(AbstractBlock.Settings settings) {
        super(settings);
    }

    public static AbstractBlock.Settings createSettings() {
        return AbstractBlock.Settings.create()
                .mapColor(MapColor.DARK_GREEN)
                .hardness(0.6F)
                .resistance(0.6F)
                .sounds(BlockSoundGroup.GRASS)
                .requiresTool();
    }
}
