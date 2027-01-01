package com.thinity.worldgen;

import com.thinity.Thinity;
import com.thinity.registry.ModEntities;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.gen.GenerationStep;

/**
 * World generation hooks: the floating-islands chunk generator, snake jade ore in the
 * overworld, and natural snake/king cobra spawns.
 */
public class ModWorldGeneration {

    public static void register() {
        Registry.register(Registries.STRUCTURE_PLACEMENT,
                Identifier.of(Thinity.MOD_ID, "snake_island_spread"),
                SnakeIslandStructurePlacement.TYPE);

        Registry.register(Registries.BIOME_SOURCE,
                Identifier.of(Thinity.MOD_ID, "snake_islands"),
                SnakeIslandBiomeSource.CODEC);

        Registry.register(Registries.CHUNK_GENERATOR,
                Identifier.of(Thinity.MOD_ID, "floating_islands"),
                FloatingIslandsChunkGenerator.CODEC);

        // Snake jade ore: Y -30..-10 in the overworld.
        BiomeModifications.addFeature(
                BiomeSelectors.all(),
                GenerationStep.Feature.UNDERGROUND_ORES,
                RegistryKey.of(RegistryKeys.PLACED_FEATURE,
                        Identifier.of(Thinity.MOD_ID, "snake_jade_ore"))
        );

        // Water ore: rare, ocean biomes only, below y = -20.
        BiomeModifications.addFeature(
                BiomeSelectors.tag(BiomeTags.IS_OCEAN),
                GenerationStep.Feature.UNDERGROUND_ORES,
                RegistryKey.of(RegistryKeys.PLACED_FEATURE,
                        Identifier.of(Thinity.MOD_ID, "water_ore"))
        );

        // Natural snake spawns.
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(
                        BiomeKeys.PLAINS,
                        BiomeKeys.SAVANNA,
                        BiomeKeys.SAVANNA_PLATEAU,
                        BiomeKeys.DESERT,
                        BiomeKeys.JUNGLE,
                        BiomeKeys.SPARSE_JUNGLE,
                        BiomeKeys.BAMBOO_JUNGLE
                ),
                SpawnGroup.CREATURE,
                ModEntities.SNAKE,
                30,
                1,
                3
        );

        // King Cobra spawns in jungle biomes.
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(
                        BiomeKeys.JUNGLE,
                        BiomeKeys.SPARSE_JUNGLE,
                        BiomeKeys.BAMBOO_JUNGLE
                ),
                SpawnGroup.CREATURE,
                ModEntities.KING_COBRA,
                10,
                1,
                1
        );

        // Sculk villagers roam the Deep Dark in addition to the underground villages.
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(BiomeKeys.DEEP_DARK),
                SpawnGroup.MONSTER,
                ModEntities.SCULK_VILLAGER,
                8,
                1,
                2
        );

        // Sculk snakes ambush intruders in the Deep Dark.
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(BiomeKeys.DEEP_DARK),
                SpawnGroup.MONSTER,
                ModEntities.SCULK_SNAKE,
                8,
                1,
                2
        );

        // Small sculk mobs round out the Deep Dark ecology around the snakes.
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(BiomeKeys.DEEP_DARK),
                SpawnGroup.MONSTER,
                ModEntities.SCULK_BAT,
                8,
                2,
                4
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(BiomeKeys.DEEP_DARK),
                SpawnGroup.MONSTER,
                ModEntities.SCULK_CRAWLER,
                9,
                2,
                4
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(BiomeKeys.DEEP_DARK),
                SpawnGroup.MONSTER,
                ModEntities.SCULK_SPIDER,
                5,
                1,
                2
        );
    }
}
