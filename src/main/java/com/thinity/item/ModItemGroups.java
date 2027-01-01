package com.thinity.item;

import com.thinity.Thinity;
import com.thinity.block.ModBlocks;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Custom creative tab. Content is also added to the relevant vanilla tabs.
 */
public class ModItemGroups {

    public static ItemGroup THINITY_GROUP;

    public static void registerItemGroups() {

        THINITY_GROUP = Registry.register(Registries.ITEM_GROUP,
                Identifier.of(Thinity.MOD_ID, "thinity_group"),
                FabricItemGroup.builder()
                        .icon(() -> new ItemStack(ModBlocks.SNAKE_BONE_BLOCK))
                        .displayName(Text.translatable("itemgroup.thinity.thinity_group"))
                        .entries((context, entries) -> {

                            entries.add(ModBlocks.SNAKE_BONE_BLOCK);
                            entries.add(ModBlocks.SNAKE_PORTAL);
                            entries.add(ModBlocks.SNAKE_GRASS_BLOCK);
                            entries.add(ModBlocks.SNAKE_JADE_ORE);
                            entries.add(ModItems.SNAKE_JADE);
                            entries.add(ModItems.SNAKE_JADE_HELMET);
                            entries.add(ModItems.SNAKE_JADE_CHESTPLATE);
                            entries.add(ModItems.SNAKE_JADE_LEGGINGS);
                            entries.add(ModItems.SNAKE_JADE_BOOTS);
                            entries.add(ModItems.PHARAOH_SERPENT_EGG);
                            entries.add(ModItems.PHARAOH_GOLDEN_CROWN);
                            entries.add(ModItems.JORMUNGANDR_EGG);
                            entries.add(ModItems.WORLD_SERPENT_SCALE);
                            entries.add(ModBlocks.SNAKESTONE);
                            entries.add(ModBlocks.SNAKESTONE_BRICKS);
                            entries.add(ModBlocks.CRACKED_SNAKESTONE_BRICKS);
                            entries.add(ModBlocks.CHISELED_SNAKESTONE);
                            entries.add(ModBlocks.SNAKESTONE_PILLAR);
                            entries.add(ModBlocks.SNAKESTONE_BRICK_STAIRS);
                            entries.add(ModBlocks.SNAKESTONE_BRICK_SLAB);
                            entries.add(ModBlocks.SERPENT_GRASS_BLOCK);
                            entries.add(ModBlocks.SNAKE_JADE_BLOCK);
                            entries.add(ModBlocks.SNAKE_JADE_LAMP);
                            entries.add(ModBlocks.AMETHYST_INLAID_SNAKESTONE);
                            entries.add(ModBlocks.FROST_CRYSTAL_BLOCK);
                            entries.add(ModBlocks.ASHEN_BRICKS);
                            entries.add(ModBlocks.QUETZALCOATL_ALTAR);
                            entries.add(ModItems.QUETZALCOATL_PLUME);
                            entries.add(ModItems.QUETZALCOATL_SPAWN_EGG);
                        })
                        .build());

    }
}
