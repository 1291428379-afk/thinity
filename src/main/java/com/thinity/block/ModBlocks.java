package com.thinity.block;

import com.thinity.Thinity;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public class ModBlocks {
    // 只声明引用，不在静态初始化时创建实例
    public static Block SNAKE_BONE_BLOCK;
    public static Block SNAKE_PORTAL;
    public static Block SNAKE_GRASS_BLOCK;
    public static Block SNAKE_JADE_ORE;

    public static void registerModBlocks() {
        Thinity.LOGGER.info("注册模组方块..." + Thinity.MOD_ID);

        // 创建并注册方块
        SNAKE_BONE_BLOCK = registerBlock("snake_bone_block",
                new SnakeBoneBlock(AbstractBlock.Settings.create()
                        .mapColor(MapColor.WHITE_GRAY)
                        .requiresTool()
                        .strength(2.0f, 6.0f)
                        .sounds(BlockSoundGroup.BONE)
                )
        );

        SNAKE_PORTAL = registerBlock("snake_portal",
                new SnakePortalBlock(AbstractBlock.Settings.create()
                        .mapColor(MapColor.PURPLE)
                        .noCollision()
                        .ticksRandomly()
                        .strength(-1.0f, 3600000.0f)
                        .luminance(state -> 15)
                        .pistonBehavior(PistonBehavior.BLOCK)
                )
        );

        SNAKE_GRASS_BLOCK = registerBlock("snake_grass_block",
                new Block(AbstractBlock.Settings.create()
                        .mapColor(MapColor.DARK_GREEN)
                        .strength(0.6F, 0.6F)
                        .sounds(BlockSoundGroup.GRASS)
                        .requiresTool()
                )
        );

        // 蛇玉矿：蛇之地带中的玉石矿石，掉落蛇玉
        SNAKE_JADE_ORE = registerBlock("snake_jade_ore",
                new SnakeJadeOreBlock(AbstractBlock.Settings.create()
                        .mapColor(MapColor.GREEN)
                        .requiresTool()
                        .strength(3.0f, 3.0f)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        // 添加到创造模式物品栏
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(entries -> {
            entries.add(SNAKE_BONE_BLOCK);
            entries.add(SNAKE_GRASS_BLOCK);
            entries.add(SNAKE_JADE_ORE);
        });

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries -> {
            entries.add(SNAKE_BONE_BLOCK);
            entries.add(SNAKE_JADE_ORE);
        });

        Thinity.LOGGER.info("方块注册完成！");
    }

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(Registries.BLOCK, Identifier.of(Thinity.MOD_ID, name), block);
    }

    private static void registerBlockItem(String name, Block block) {
        Registry.register(Registries.ITEM, Identifier.of(Thinity.MOD_ID, name),
                new BlockItem(block, new Item.Settings()));
    }
}