package com.thinity.block;

import com.thinity.Thinity;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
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
    // Snake Realm sky-temple altar for the Quetzalcoatl ritual.
    public static Block QUETZALCOATL_ALTAR;
    // Warden Head used to build a player-owned Sculk Iron Golem.
    public static Block WARDEN_HEAD;
    // Hidden per-village marker driving the natural Sculk Iron Golem.
    public static Block SCULK_VILLAGE_ANCHOR;
    // Upgraded general furnace with sculk fuel and 2x speed.
    public static Block SCULK_FURNACE;
    public static Block SCULK_INGOT_BLOCK;
    public static Block SCULK_ENCHANTING_TABLE;
    public static Block SCULK_ANVIL;
    // Snake Realm building set.
    public static Block SNAKESTONE;
    public static Block SNAKESTONE_BRICKS;
    public static Block CRACKED_SNAKESTONE_BRICKS;
    public static Block CHISELED_SNAKESTONE;
    public static Block SNAKESTONE_PILLAR;
    public static Block SNAKESTONE_BRICK_STAIRS;
    public static Block SNAKESTONE_BRICK_SLAB;
    public static Block SERPENT_GRASS_BLOCK;
    public static Block SNAKE_JADE_BLOCK;
    public static Block SNAKE_JADE_LAMP;
    public static Block AMETHYST_INLAID_SNAKESTONE;
    public static Block FROST_CRYSTAL_BLOCK;
    public static Block ASHEN_BRICKS;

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

        QUETZALCOATL_ALTAR = registerBlock("quetzalcoatl_altar",
                new QuetzalcoatlAltarBlock(AbstractBlock.Settings.create()
                        .mapColor(MapColor.YELLOW)
                        .strength(-1.0F, 3600000.0F)
                        .luminance(state -> state.get(QuetzalcoatlAltarBlock.ACTIVE) ? 14 : 6)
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

        // Snake Realm building blocks: snakestone family, serpent grass, snake
        // jade, crystal/frost and ashen accents. Purely decorative/building;
        // no stat or progression changes.
        SNAKESTONE = registerBlock("snakestone",
                new Block(AbstractBlock.Settings.create()
                        .mapColor(MapColor.STONE_GRAY)
                        .requiresTool()
                        .strength(1.5F, 6.0F)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        SNAKESTONE_BRICKS = registerBlock("snakestone_bricks",
                new Block(AbstractBlock.Settings.create()
                        .mapColor(MapColor.STONE_GRAY)
                        .requiresTool()
                        .strength(1.5F, 6.0F)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        CRACKED_SNAKESTONE_BRICKS = registerBlock("cracked_snakestone_bricks",
                new Block(AbstractBlock.Settings.create()
                        .mapColor(MapColor.STONE_GRAY)
                        .requiresTool()
                        .strength(1.5F, 6.0F)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        CHISELED_SNAKESTONE = registerBlock("chiseled_snakestone",
                new Block(AbstractBlock.Settings.create()
                        .mapColor(MapColor.STONE_GRAY)
                        .requiresTool()
                        .strength(1.5F, 6.0F)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        SNAKESTONE_PILLAR = registerBlock("snakestone_pillar",
                new PillarBlock(AbstractBlock.Settings.create()
                        .mapColor(MapColor.STONE_GRAY)
                        .requiresTool()
                        .strength(1.5F, 6.0F)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        SNAKESTONE_BRICK_STAIRS = registerBlock("snakestone_brick_stairs",
                new StairsBlock(SNAKESTONE_BRICKS.getDefaultState(), AbstractBlock.Settings.create()
                        .mapColor(MapColor.STONE_GRAY)
                        .requiresTool()
                        .strength(1.5F, 6.0F)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        SNAKESTONE_BRICK_SLAB = registerBlock("snakestone_brick_slab",
                new SlabBlock(AbstractBlock.Settings.create()
                        .mapColor(MapColor.STONE_GRAY)
                        .requiresTool()
                        .strength(1.5F, 6.0F)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        SERPENT_GRASS_BLOCK = registerBlock("serpent_grass_block",
                new Block(AbstractBlock.Settings.create()
                        .mapColor(MapColor.GREEN)
                        .strength(0.6F)
                        .sounds(BlockSoundGroup.GRASS)
                )
        );

        SNAKE_JADE_BLOCK = registerBlock("snake_jade_block",
                new Block(AbstractBlock.Settings.create()
                        .mapColor(MapColor.DARK_AQUA)
                        .requiresTool()
                        .strength(4.0F, 6.0F)
                        .sounds(BlockSoundGroup.METAL)
                )
        );

        SNAKE_JADE_LAMP = registerBlock("snake_jade_lamp",
                new Block(AbstractBlock.Settings.create()
                        .mapColor(MapColor.DARK_AQUA)
                        .requiresTool()
                        .strength(3.0F, 6.0F)
                        .luminance(state -> 15)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        AMETHYST_INLAID_SNAKESTONE = registerBlock("amethyst_inlaid_snakestone",
                new Block(AbstractBlock.Settings.create()
                        .mapColor(MapColor.PURPLE)
                        .requiresTool()
                        .strength(1.8F, 6.0F)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        FROST_CRYSTAL_BLOCK = registerBlock("frost_crystal_block",
                new Block(AbstractBlock.Settings.create()
                        .mapColor(MapColor.LIGHT_BLUE)
                        .requiresTool()
                        .strength(1.5F, 6.0F)
                        .luminance(state -> 4)
                        .sounds(BlockSoundGroup.STONE)
                )
        );

        ASHEN_BRICKS = registerBlock("ashen_bricks",
                new Block(AbstractBlock.Settings.create()
                        .mapColor(MapColor.BLACK)
                        .requiresTool()
                        .strength(2.0F, 6.0F)
                        .sounds(BlockSoundGroup.STONE)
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
            entries.add(SERPENT_GRASS_BLOCK);
            entries.add(SNAKESTONE);
        });

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries -> {
            entries.add(SNAKE_BONE_BLOCK);
            entries.add(SNAKE_JADE_ORE);
            entries.add(SCULK_INGOT_BLOCK);
            entries.add(SNAKESTONE);
            entries.add(SNAKESTONE_BRICKS);
            entries.add(CRACKED_SNAKESTONE_BRICKS);
            entries.add(CHISELED_SNAKESTONE);
            entries.add(SNAKESTONE_PILLAR);
            entries.add(SNAKESTONE_BRICK_STAIRS);
            entries.add(SNAKESTONE_BRICK_SLAB);
            entries.add(SERPENT_GRASS_BLOCK);
            entries.add(SNAKE_JADE_BLOCK);
            entries.add(SNAKE_JADE_LAMP);
            entries.add(AMETHYST_INLAID_SNAKESTONE);
            entries.add(FROST_CRYSTAL_BLOCK);
            entries.add(ASHEN_BRICKS);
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
