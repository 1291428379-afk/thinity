package com.thinity.worldgen;

import com.thinity.block.ModBlocks;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.collection.Pool;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.SpawnSettings;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.Blender;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.noise.NoiseConfig;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Chunk generator for the floating-islands dimension. Terrain uses the configured
 * noise settings; structure generation is delegated to the vanilla pipeline.
 */
public class FloatingIslandsChunkGenerator extends ChunkGenerator {

    public static final MapCodec<FloatingIslandsChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, FloatingIslandsChunkGenerator::new));

    // Islands are generated around this Y level, well above the void.
    private static final int BASE_Y = 150;

    // One large island group per 40x40 chunks.
    public static final int GROUP_SPACING_BLOCKS = 40 * 16;

    // Sparse standalone islands fill the gaps between groups.
    private static final int SCATTER_SPACING_BLOCKS = 6 * 16;
    private static final float SCATTER_CHANCE = 0.7F;

    // Order must match dimension/snake_dimension.json and SnakeIslandBiomeSource.
    public static final int BIOME_COUNT = 9;
    public static final int BIOME_WIND_MEADOW = 0;
    public static final int BIOME_AMETHYST_SKY_ISLES = 1;
    public static final int BIOME_VENOM_FUNGUS_WILDS = 2;
    public static final int BIOME_SNAKESTONE_BARRENS = 3;
    public static final int BIOME_JADECORE_QUARRY = 4;
    public static final int BIOME_SERPENTWOOD_THICKET = 5;
    public static final int BIOME_DRIFTING_DUNES = 6;
    public static final int BIOME_FROSTSCALE_EXPANSE = 7;
    public static final int BIOME_CINDER_SERPENT_WASTES = 8;

    // Every column used to recompute these layouts (and the islands inside them).
    // The values only depend on the cell coordinates, so they are safe to cache.
    private static final int CACHE_LIMIT = 2048;
    private static final Map<Long, GroupLayout> GROUP_CACHE = new ConcurrentHashMap<>();
    private static final Map<Long, Optional<Island>> SCATTER_CACHE = new ConcurrentHashMap<>();

    public FloatingIslandsChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> getCodec() {
        return CODEC;
    }

    @Override
    public int getWorldHeight() {
        return 384;
    }

    @Override
    public int getSeaLevel() {
        return 0;
    }

    @Override
    public int getMinimumY() {
        return -64;
    }

    @Override
    public int getSpawnHeight(HeightLimitView world) {
        return BASE_Y + 31;
    }

    @Override
    // Fully deterministic: the same chunk seed always produces the same island.
    public CompletableFuture<Chunk> populateNoise(Blender blender, NoiseConfig noiseConfig,
                                                  StructureAccessor structureAccessor, Chunk chunk) {
        ChunkPos chunkPos = chunk.getPos();
        int startX = chunkPos.getStartX();
        int startZ = chunkPos.getStartZ();
        Random random = Random.create(chunkPos.toLong() ^ 0x9E3779B97F4A7C15L);
        BlockPos.Mutable pos = new BlockPos.Mutable();

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                double worldX = startX + x + 0.5D;
                double worldZ = startZ + z + 0.5D;
                Island island = findIsland(worldX, worldZ);
                if (island == null) {
                    continue;
                }

                int top = island.top(worldX, worldZ);
                int bottom = island.bottom(worldX, worldZ);

                for (int y = bottom; y <= top; y++) {
                    BlockState state = island.stateAt(y, top, random);
                    pos.set(startX + x, y, startZ + z);
                    chunk.setBlockState(pos, state, false);
                }

                if (random.nextFloat() < 0.045F) {
                    pos.set(startX + x, top + 1, startZ + z);
                    if (chunk.getBlockState(pos).isAir()) {
                        if (island.type() == IslandType.MUSHROOM) {
                            BlockState mushroom = random.nextBoolean()
                                    ? Blocks.BROWN_MUSHROOM.getDefaultState()
                                    : Blocks.RED_MUSHROOM.getDefaultState();
                            chunk.setBlockState(pos, mushroom, false);
                        } else if (island.type() == IslandType.CRYSTAL) {
                            chunk.setBlockState(pos, Blocks.AMETHYST_CLUSTER.getDefaultState(), false);
                        } else if (island.type() == IslandType.JUNGLE) {
                            chunk.setBlockState(pos, Blocks.FERN.getDefaultState(), false);
                        } else if (island.type() == IslandType.DESERT) {
                            chunk.setBlockState(pos, Blocks.DEAD_BUSH.getDefaultState(), false);
                        } else if (island.type() == IslandType.FROST) {
                            chunk.setBlockState(pos, Blocks.SNOW.getDefaultState(), false);
                        }
                    }
                }
            }
        }

        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    // No surface or carver pass; every block is placed directly in populateNoise.
    public void buildSurface(ChunkRegion region, StructureAccessor structures,
                             NoiseConfig noiseConfig, Chunk chunk) {
    }

    @Override
    public void carve(ChunkRegion chunkRegion, long seed, NoiseConfig noiseConfig,
                      BiomeAccess biomeAccess, StructureAccessor structureAccessor,
                      Chunk chunk, GenerationStep.Carver carverStep) {
    }

    @Override
    public void populateEntities(ChunkRegion region) {
    }

    @Override
    public int getHeight(int x, int z, Heightmap.Type heightmap,
                         HeightLimitView world, NoiseConfig noiseConfig) {
        Island island = findIsland(x + 0.5D, z + 0.5D);
        if (island == null) {
            return world.getBottomY();
        }
        return island.top(x + 0.5D, z + 0.5D) + 1;
    }

    @Override
    public VerticalBlockSample getColumnSample(int x, int z, HeightLimitView world, NoiseConfig noiseConfig) {
        BlockState[] states = new BlockState[world.getHeight()];
        Arrays.fill(states, Blocks.AIR.getDefaultState());

        Island island = findIsland(x + 0.5D, z + 0.5D);
        if (island != null) {
            int top = island.top(x + 0.5D, z + 0.5D);
            int bottom = island.bottom(x + 0.5D, z + 0.5D);
            for (int y = bottom; y <= top; y++) {
                int index = y - world.getBottomY();
                if (index >= 0 && index < states.length) {
                    states[index] = island.stateAt(y, top, Random.create(0L));
                }
            }
        }

        return new VerticalBlockSample(world.getBottomY(), states);
    }

    @Override
    public void getDebugHudText(List<String> text, NoiseConfig noiseConfig, BlockPos pos) {
        text.add("Floating Islands");
    }

    @Override
    public Pool<SpawnSettings.SpawnEntry> getEntitySpawnList(RegistryEntry<Biome> biome, StructureAccessor accessor,
                                                             SpawnGroup group, BlockPos pos) {
        // Delegate to the fixed floating-islands biome so its snake spawner works.
        return biome.value().getSpawnSettings().getSpawnEntries(group);
    }

    public static double[] getGroupCenter(long cellX, long cellZ) {
        GroupLayout layout = layoutFor(cellX, cellZ);
        return new double[]{layout.center().centerX(), layout.center().centerZ()};
    }

    /**
     * The Snake Realm biome index for a block position. On an island this is
     * the island's type; in the void it falls back to the nearest group centre
     * island's type.
     */
    public static int getBiomeIndexAt(double x, double z) {
        Island island = findIsland(x, z);
        IslandType type;
        if (island != null) {
            type = island.type();
        } else {
            long cellX = Math.round(x / GROUP_SPACING_BLOCKS);
            long cellZ = Math.round(z / GROUP_SPACING_BLOCKS);
            type = layoutFor(cellX, cellZ).center().type();
        }
        return switch (type) {
            case GRASS -> BIOME_WIND_MEADOW;
            case CRYSTAL -> BIOME_AMETHYST_SKY_ISLES;
            case MUSHROOM -> BIOME_VENOM_FUNGUS_WILDS;
            case STONE -> BIOME_SNAKESTONE_BARRENS;
            case ORE -> BIOME_JADECORE_QUARRY;
            case JUNGLE -> BIOME_SERPENTWOOD_THICKET;
            case DESERT -> BIOME_DRIFTING_DUNES;
            case FROST -> BIOME_FROSTSCALE_EXPANSE;
            case ASHEN -> BIOME_CINDER_SERPENT_WASTES;
        };
    }

    /**
     * Whether a structure can sit at this position: the point must be on an
     * island that is at least minRadius wide and at least margin blocks from
     * the island's edge (so the template footprint does not hang over void).
     */
    public static boolean isStructureSite(double x, double z, double minRadius, double margin) {
        Island island = findIsland(x, z);
        if (island == null || island.radius() < minRadius) {
            return false;
        }
        double usable = Math.max(0.0D, island.radius() - margin);
        double dx = x - island.centerX();
        double dz = z - island.centerZ();
        return dx * dx + dz * dz <= usable * usable;
    }

    // Large groups take priority; scatter islands fill the gaps.
    private static Island findIsland(double x, double z) {
        Island groupIsland = findGroupIsland(x, z);
        if (groupIsland != null) {
            return groupIsland;
        }
        return findScatterIsland(x, z);
    }

    private static Island findGroupIsland(double x, double z) {
        long cellX = Math.round(x / GROUP_SPACING_BLOCKS);
        long cellZ = Math.round(z / GROUP_SPACING_BLOCKS);

        GroupLayout layout = layoutFor(cellX, cellZ);
        if (layout.center().contains(x, z)) {
            return layout.center();
        }
        for (Island small : layout.small()) {
            if (small.contains(x, z)) {
                return small;
            }
        }
        return null;
    }

    private static Island findScatterIsland(double x, double z) {
        long cellX = Math.round(x / SCATTER_SPACING_BLOCKS);
        long cellZ = Math.round(z / SCATTER_SPACING_BLOCKS);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Island island = scatterIsland(cellX + dx, cellZ + dz);
                if (island != null && island.contains(x, z)) {
                    return island;
                }
            }
        }
        return null;
    }

    private static Island scatterIsland(long cellX, long cellZ) {
        long key = cacheKey(cellX, cellZ);
        Optional<Island> cached = SCATTER_CACHE.get(key);
        if (cached != null) {
            return cached.orElse(null);
        }

        Island island = scatterIslandUncached(cellX, cellZ);
        if (SCATTER_CACHE.size() > CACHE_LIMIT) {
            SCATTER_CACHE.clear();
        }
        SCATTER_CACHE.put(key, Optional.ofNullable(island));
        return island;
    }

    private static Island scatterIslandUncached(long cellX, long cellZ) {
        Random random = Random.create(
                cellX * 42317861L
                        ^ cellZ * 7691L
                        ^ 0x9E3779B97F4A7C15L
        );

        if (random.nextFloat() > SCATTER_CHANCE) {
            return null;
        }

        double centerX = cellX * (double) SCATTER_SPACING_BLOCKS
                + (random.nextDouble() - 0.5D) * 60.0D;
        double centerZ = cellZ * (double) SCATTER_SPACING_BLOCKS
                + (random.nextDouble() - 0.5D) * 60.0D;
        double radius = 10.0D + random.nextDouble() * 18.0D;
        int height = 15 + random.nextInt(16);
        int dirt = 3 + random.nextInt(4);

        return new Island(
                centerX,
                centerZ,
                radius,
                dirt,
                height,
                randomIslandType(random),
                random.nextDouble() * Math.PI * 2.0D
        );
    }

    private static long cacheKey(long cellX, long cellZ) {
        return (cellX << 32) ^ (cellZ & 0xFFFFFFFFL);
    }

    // Deterministic group layout: one large center plus 6-9 satellites.
    private static GroupLayout layoutFor(long cellX, long cellZ) {
        long key = cacheKey(cellX, cellZ);
        GroupLayout cached = GROUP_CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        GroupLayout layout = layoutForUncached(cellX, cellZ);
        if (GROUP_CACHE.size() > CACHE_LIMIT) {
            GROUP_CACHE.clear();
        }
        GROUP_CACHE.put(key, layout);
        return layout;
    }

    private static GroupLayout layoutForUncached(long cellX, long cellZ) {
        Random random = Random.create(
                cellX * 341873128712L
                        ^ cellZ * 132897987541L
                        ^ 0x5DEECE66DL
        );

        double offsetX = (random.nextDouble() - 0.5D) * 160.0D;
        double offsetZ = (random.nextDouble() - 0.5D) * 160.0D;
        double groupX = cellX * (double) GROUP_SPACING_BLOCKS + offsetX;
        double groupZ = cellZ * (double) GROUP_SPACING_BLOCKS + offsetZ;

        boolean giant = random.nextFloat() < 0.12F;
        double centerRadius = giant
                ? 70.0D + random.nextDouble() * 20.0D
                : 40.0D + random.nextDouble() * 20.0D;
        int centerHeight = giant
                ? 40 + random.nextInt(11)
                : 24 + random.nextInt(13);
        int centerDirt = 6 + random.nextInt(5);

        Island center = new Island(
                groupX,
                groupZ,
                centerRadius,
                centerDirt,
                centerHeight,
                randomIslandType(random),
                random.nextDouble() * Math.PI * 2.0D
        );

        int smallCount = 6 + random.nextInt(4);
        List<Island> smallIslands = new ArrayList<>(smallCount);
        for (int i = 0; i < smallCount; i++) {
            double angle = (Math.PI * 2.0D) * i / smallCount
                    + (random.nextDouble() - 0.5D) * 0.4D;
            double distance = 80.0D + random.nextDouble() * 25.0D;
            double radius = 14.0D + random.nextDouble() * 10.0D;
            int height = 20 + random.nextInt(15);
            int dirt = 3 + random.nextInt(4);

            smallIslands.add(new Island(
                    groupX + Math.cos(angle) * distance,
                    groupZ + Math.sin(angle) * distance,
                    radius,
                    dirt,
                    height,
                    randomIslandType(random),
                    random.nextDouble() * Math.PI * 2.0D
            ));
        }

        return new GroupLayout(center, smallIslands);
    }

    private static IslandType randomIslandType(Random random) {
        int roll = random.nextInt(100);
        // ORE stays on the 65..79 roll so existing large ore islands remain in
        // the same places; the other new island types fill the freed ranges.
        if (roll < 30) return IslandType.GRASS;
        if (roll < 43) return IslandType.JUNGLE;
        if (roll < 53) return IslandType.STONE;
        if (roll < 65) return IslandType.DESERT;
        if (roll < 80) return IslandType.ORE;
        if (roll < 86) return IslandType.CRYSTAL;
        if (roll < 90) return IslandType.FROST;
        if (roll < 95) return IslandType.MUSHROOM;
        return IslandType.ASHEN;
    }

    // ORE islands have a much higher ore density than normal islands.
    private static BlockState stoneOrOre(Random random, IslandType type) {
        int roll = random.nextInt(1000);
        if (type == IslandType.CRYSTAL) {
            if (roll < 650) return Blocks.CALCITE.getDefaultState();
            if (roll < 850) return Blocks.AMETHYST_BLOCK.getDefaultState();
            if (roll < 980) return Blocks.TUFF.getDefaultState();
            return Blocks.BUDDING_AMETHYST.getDefaultState();
        }

        // Snakestone Barrens are made of snakestone rather than plain stone.
        if (type == IslandType.STONE && roll < 200) return ModBlocks.SNAKESTONE.getDefaultState();

        int oreScale = type == IslandType.ORE ? 5 : 1;
        // Snake Jade Ore is a Snake Realm mineral: only ORE islands yield it.
        // 0.6% of ORE-island stone (the old 0.8% made Jadecore Quarry too rich).
        if (type == IslandType.ORE && roll < 6) return ModBlocks.SNAKE_JADE_ORE.getDefaultState();
        if (roll < 10 * oreScale) return Blocks.COAL_ORE.getDefaultState();
        if (roll < 18 * oreScale) return Blocks.COPPER_ORE.getDefaultState();
        if (roll < 28 * oreScale) return Blocks.IRON_ORE.getDefaultState();
        if (roll < 30 * oreScale) return Blocks.GOLD_ORE.getDefaultState();
        if (roll < 33 * oreScale) return Blocks.REDSTONE_ORE.getDefaultState();
        if (roll < 35 * oreScale) return Blocks.LAPIS_ORE.getDefaultState();
        if (roll < 36 * oreScale) return Blocks.DIAMOND_ORE.getDefaultState();

        if (roll < 50) return Blocks.GRANITE.getDefaultState();
        if (roll < 60) return Blocks.DIORITE.getDefaultState();
        if (roll < 70) return Blocks.ANDESITE.getDefaultState();
        return Blocks.STONE.getDefaultState();
    }

    private record GroupLayout(Island center, List<Island> small) {
    }

    private enum IslandType {
        GRASS(Blocks.GRASS_BLOCK, Blocks.DIRT, true),
        STONE(Blocks.STONE, Blocks.STONE, false),
        ORE(Blocks.STONE, Blocks.STONE, false),
        CRYSTAL(Blocks.AMETHYST_BLOCK, Blocks.CALCITE, false),
        MUSHROOM(Blocks.MYCELIUM, Blocks.DIRT, true),
        JUNGLE(Blocks.GRASS_BLOCK, Blocks.DIRT, true),
        DESERT(Blocks.SAND, Blocks.SANDSTONE, true),
        FROST(Blocks.SNOW_BLOCK, Blocks.PACKED_ICE, true),
        ASHEN(Blocks.BASALT, Blocks.BLACKSTONE, true);

        private final BlockState topBlock;
        private final BlockState fillerBlock;
        private final boolean hasDirt;

        IslandType(net.minecraft.block.Block topBlock, net.minecraft.block.Block fillerBlock, boolean hasDirt) {
            this.topBlock = topBlock.getDefaultState();
            this.fillerBlock = fillerBlock.getDefaultState();
            this.hasDirt = hasDirt;
        }

        BlockState topBlock() {
            return topBlock;
        }

        BlockState fillerBlock() {
            return fillerBlock;
        }

        boolean hasDirt() {
            return hasDirt;
        }
    }

    private record Island(double centerX, double centerZ, double radius, int dirtDepth,
                          int height, IslandType type, double shapeSeed) {

        boolean contains(double x, double z) {
            double dx = x - centerX;
            double dz = z - centerZ;
            double effectiveRadius = effectiveRadius(x, z);
            return dx * dx + dz * dz <= effectiveRadius * effectiveRadius;
        }

        private double effectiveRadius(double x, double z) {
            double angle = Math.atan2(z - centerZ, x - centerX);
            double wobble = 1.0D
                    + 0.12D * Math.sin(angle * 3.0D + shapeSeed)
                    + 0.07D * Math.cos(angle * 5.0D + shapeSeed * 1.7D);
            return radius * wobble;
        }

        int top(double x, double z) {
            double dx = x - centerX;
            double dz = z - centerZ;
            double eff = effectiveRadius(x, z);
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > eff) {
                return Integer.MIN_VALUE;
            }
            double t = dist / eff;
            int bump = (int) (Math.sin(x * 0.15D + shapeSeed) * 1.5D
                    + Math.cos(z * 0.15D + shapeSeed * 0.7D) * 1.5D);
            return BASE_Y + height - (int) (t * t * 8.0D) + bump;
        }

        int bottom(double x, double z) {
            double dx = x - centerX;
            double dz = z - centerZ;
            double eff = effectiveRadius(x, z);
            double dist = Math.sqrt(dx * dx + dz * dz);
            double t = Math.min(dist / eff, 1.0D);
            return BASE_Y + (int) (t * t * 4.0D);
        }

        BlockState stateAt(int y, int top, Random random) {
            if (y == top) {
                if (type == IslandType.JUNGLE) return ModBlocks.SERPENT_GRASS_BLOCK.getDefaultState();
                if (type == IslandType.STONE) return ModBlocks.SNAKESTONE.getDefaultState();
                return type.topBlock();
            }
            if (type.hasDirt() && y > top - dirtDepth) {
                return type.fillerBlock();
            }
            return stoneOrOre(random, type);
        }
    }
}
