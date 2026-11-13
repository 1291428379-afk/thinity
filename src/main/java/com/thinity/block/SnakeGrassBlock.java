package com.thinity.block;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
// 🔥 关键修复：1.21.1 的正确包路径，不再包含 .block
import net.minecraft.sound.BlockSoundGroup;

// 沼泽草方块类
public class SnakeGrassBlock extends Block {

    // 1. 构造函数
    public SnakeGrassBlock(AbstractBlock.Settings settings) {
        super(settings);
    }

    // 2. 静态工厂方法：标准 1.21.1 写法
    public static AbstractBlock.Settings createSettings() {
        return AbstractBlock.Settings.create()
                .mapColor(MapColor.DARK_GREEN)      // 沼泽深绿
                .hardness(0.6F)                     // 硬度
                .resistance(0.6F)                   // 抗性
                .sounds(BlockSoundGroup.GRASS)      // 草方块音效 (这里现在不红了)
                .requiresTool();                    // 需要铲子
    }
}