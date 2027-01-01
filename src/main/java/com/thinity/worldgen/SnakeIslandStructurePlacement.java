package com.thinity.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.gen.chunk.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.gen.chunk.placement.SpreadType;
import net.minecraft.world.gen.chunk.placement.StructurePlacementCalculator;
import net.minecraft.world.gen.chunk.placement.StructurePlacementType;

/**
 * Random-spread placement that only accepts candidate chunks whose centre is
 * on a suitably large, centred floating island of the Snake Realm. Without
 * this check a surface structure in a void-heavy dimension could start at the
 * bottom of the world or hang off the edge of a small island.
 */
public class SnakeIslandStructurePlacement extends RandomSpreadStructurePlacement {

    public static final MapCodec<SnakeIslandStructurePlacement> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.intRange(1, 4096).fieldOf("spacing")
                            .forGetter(SnakeIslandStructurePlacement::getSpacing),
                    Codec.intRange(0, 4096).fieldOf("separation")
                            .forGetter(SnakeIslandStructurePlacement::getSeparation),
                    Codec.INT.fieldOf("salt").forGetter(SnakeIslandStructurePlacement::saltValue)
            ).apply(instance, SnakeIslandStructurePlacement::new));

    /** Registered in ModWorldGeneration under thinity:snake_island_spread. */
    public static final StructurePlacementType<SnakeIslandStructurePlacement> TYPE = () -> CODEC;

    private final int saltValue;

    public SnakeIslandStructurePlacement(int spacing, int separation, int salt) {
        super(spacing, separation, SpreadType.LINEAR, salt);
        this.saltValue = salt;
    }

    private int saltValue() {
        return this.saltValue;
    }

    @Override
    protected boolean isStartChunk(StructurePlacementCalculator calculator, int chunkX, int chunkZ) {
        ChunkPos start = this.getStartChunk(calculator.getStructureSeed(), chunkX, chunkZ);
        if (start.x != chunkX || start.z != chunkZ) {
            return false;
        }
        return FloatingIslandsChunkGenerator.isStructureSite(
                start.getStartX() + 8.0D, start.getStartZ() + 8.0D, 20.0D, 9.0D);
    }

    @Override
    public StructurePlacementType<?> getType() {
        return TYPE;
    }
}
