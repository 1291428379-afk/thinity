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

/**
 * Block registry. Snake jade ore uses a custom block to enforce silk-touch-only
 * drops; the snake portal is a non-collidable, luminous portal block.
 */
public class ModBlocks {

    // Snake ruins decoration.
    public static Block SNAKE_BONE_BLOCK;
    // Non-solid portal block; teleport logic lives in SnakePortalBlock.
    public static Block SNAKE_PORTAL;
    // Surface block for the snake dimension.
    public static Block SNAKE_GRASS_BLOCK;
    // Silk-touch-only ore; see SnakeJadeOreBlock.
    public static Block SNAKE_JADE_ORE;
    // Ocean-only deep ore: generates below y = -20 in ocean biomes.
    public static Block WATER_ORE;
    // Prismarine furnace that only smelts Water Ore with Water Bucket fuel.
    public static Block SEA_FURNACE;
    // End ruin activation altar; unbreakable and placed by the structure anchor.
    public static Block JORMUNGANDR_ALTAR;
    // Warden Head used to build a player-owned Sculk Iron Golem.
    public static Block WARDEN_HEAD;
    // Hidden per-village marker driving the natural Sculk Iron Golem.
    public static Block SCULK_VILLAGE_ANCHOR;
    // Upgraded general furnace with sculk fuel and 2x speed.
    public static Block SCULK_FURNACE;
    public static Block SCULK_INGOT_BLOCK;
    public static Block SCULK_ENCHANTING_TABLE;
    public static Block SCULK_ANVIL;

    public static void registerModBlocks() {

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

        SNAKE_JADE_ORE = registerBlock("snake_jade_ore",
                new SnakeJadeOreBlock(AbstractBlock.Settings.create()
                        .mapColor(MapColor.GREEN)
                        .requiresTool()
                        .strength(3.0f, 3.0f)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        WATER_ORE = registerBlock("water_ore",
                new Block(AbstractBlock.Settings.create()
                        .mapColor(MapColor.BLUE)
                        .requiresTool()
                        .strength(3.0f, 3.0f)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        SEA_FURNACE = registerBlock("sea_furnace",
                new SeaFurnaceBlock(AbstractBlock.Settings.create()
                        .mapColor(MapColor.DARK_AQUA)
                        .requiresTool()
                        .strength(3.5f, 3.5f)
                        .luminance(state -> state.get(SeaFurnaceBlock.LIT) ? 13 : 0)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        JORMUNGANDR_ALTAR = registerBlock("jormungandr_altar",
                new JormungandrAltarBlock(AbstractBlock.Settings.create()
                        .mapColor(MapColor.PURPLE)
                        .strength(-1.0F, 3600000.0F)
                        .luminance(state -> state.get(JormungandrAltarBlock.ACTIVE) ? 12 : 5)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        WARDEN_HEAD = registerBlockOnly("warden_head",
                new Block(AbstractBlock.Settings.create()
                        .mapColor(MapColor.DARK_AQUA)
                        .strength(3.0f, 6.0f)
                        .luminance(state -> 3)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        SCULK_VILLAGE_ANCHOR = registerBlockOnly("sculk_village_anchor",
                new SculkVillageAnchorBlock(AbstractBlock.Settings.create()
                        .mapColor(MapColor.DARK_AQUA)
                        .strength(3.0f, 6.0f)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        SCULK_FURNACE = registerBlock("sculk_furnace",
                new SculkFurnaceBlock(AbstractBlock.Settings.create()
                        .mapColor(MapColor.DARK_AQUA)
                        .requiresTool()
                        .strength(3.5f, 3.5f)
                        .luminance(state -> state.get(SculkFurnaceBlock.LIT) ? 13 : 0)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        SCULK_INGOT_BLOCK = registerBlock("sculk_ingot_block",
                new Block(AbstractBlock.Settings.create()
                        .mapColor(MapColor.DARK_AQUA)
                        .requiresTool()
                        .strength(5.0F, 6.0F)
                        .sounds(BlockSoundGroup.METAL)
                )
        );

        SCULK_ENCHANTING_TABLE = registerBlock("sculk_enchanting_table",
                new SculkEnchantingTableBlock(AbstractBlock.Settings.create()
                        .mapColor(MapColor.DARK_AQUA)
                        .requiresTool()
                        .strength(3.5F, 4.0F)
                        .luminance(state -> 7)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        SCULK_ANVIL = registerBlock("sculk_anvil",
                new SculkAnvilBlock(AbstractBlock.Settings.create()
                        .mapColor(MapColor.DARK_AQUA)
                        .requiresTool()
                        .strength(5.0F, 6.0F)
                        .sounds(BlockSoundGroup.ANVIL)
                )
        );

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(entries -> {
            entries.add(SNAKE_BONE_BLOCK);
            entries.add(SNAKE_GRASS_BLOCK);
            entries.add(SNAKE_JADE_ORE);
            entries.add(WATER_ORE);
            entries.add(SEA_FURNACE);
            entries.add(SCULK_FURNACE);
            entries.add(SCULK_ENCHANTING_TABLE);
            entries.add(SCULK_ANVIL);
        });

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries -> {
            entries.add(SNAKE_BONE_BLOCK);
            entries.add(SNAKE_JADE_ORE);
            entries.add(SCULK_INGOT_BLOCK);
        });

    }

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(Registries.BLOCK, Identifier.of(Thinity.MOD_ID, name), block);
    }

    private static Block registerBlockOnly(String name, Block block) {
        return Registry.register(Registries.BLOCK, Identifier.of(Thinity.MOD_ID, name), block);
    }

    private static void registerBlockItem(String name, Block block) {
        Registry.register(Registries.ITEM, Identifier.of(Thinity.MOD_ID, name),
                new BlockItem(block, new Item.Settings()));
    }
}
