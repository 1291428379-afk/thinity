package com.thinity.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;

import java.util.List;
import java.util.stream.Stream;

/**
 * Picks the Snake Realm biome from the floating-island type at the queried
 * position. The biome list in the dimension JSON is ordered as:
 * 0 wind meadow (grass), 1 amethyst sky isles (crystal), 2 venom-fungus wilds
 * (mushroom), 3 snakestone barrens (stone), 4 jadecore quarry (ore).
 *
 * <p>Positions in the void between islands use the type of the nearest group
 * centre island, so sky/fog colours stay coherent while flying between
 * islands.</p>
 */
public class SnakeIslandBiomeSource extends BiomeSource {

    public static final MapCodec<SnakeIslandBiomeSource> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Biome.REGISTRY_CODEC.listOf().fieldOf("biomes").forGetter(SnakeIslandBiomeSource::biomes)
            ).apply(instance, SnakeIslandBiomeSource::new));

    private final List<RegistryEntry<Biome>> biomes;

    public SnakeIslandBiomeSource(List<RegistryEntry<Biome>> biomes) {
        if (biomes.size() != FloatingIslandsChunkGenerator.BIOME_COUNT) {
            throw new IllegalArgumentException("Snake Realm biome source needs "
                    + FloatingIslandsChunkGenerator.BIOME_COUNT + " biomes, got " + biomes.size());
        }
        this.biomes = List.copyOf(biomes);
    }

    private List<RegistryEntry<Biome>> biomes() {
        return this.biomes;
    }

    @Override
    protected MapCodec<? extends BiomeSource> getCodec() {
        return CODEC;
    }

    @Override
    protected Stream<RegistryEntry<Biome>> biomeStream() {
        return this.biomes.stream();
    }

    @Override
    public RegistryEntry<Biome> getBiome(int x, int y, int z, MultiNoiseUtil.MultiNoiseSampler sampler) {
        return this.biomes.get(FloatingIslandsChunkGenerator.getBiomeIndexAt(x, z));
    }
}
