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
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.gen.GenerationStep;

public class ModWorldGeneration {

    public static void register() {
        Thinity.LOGGER.info("注册世界生成 for " + Thinity.MOD_ID);

        // 浮岛维度区块生成器
        Registry.register(Registries.CHUNK_GENERATOR,
                Identifier.of(Thinity.MOD_ID, "floating_islands"),
                FloatingIslandsChunkGenerator.CODEC);

        // 蛇玉矿：主世界 -30 ~ -10 层生成
        BiomeModifications.addFeature(
                BiomeSelectors.all(),
                GenerationStep.Feature.UNDERGROUND_ORES,
                RegistryKey.of(RegistryKeys.PLACED_FEATURE,
                        Identifier.of(Thinity.MOD_ID, "snake_jade_ore"))
        );

        // 普通蛇在主世界生成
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

        // KingCobra 在主世界丛林生成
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

        // BlazeSerpentKing 不再自然生成：
        // 它由 thinity:ruins1 结构文件（ruins1.nbt）里的结构实体固定放在遗迹中央。
    }
}
