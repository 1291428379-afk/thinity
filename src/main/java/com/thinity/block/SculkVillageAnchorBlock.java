package com.thinity.block;

import com.mojang.serialization.MapCodec;
import com.thinity.registry.ModBlockEntities;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Hidden anchor placed once in every underground village. Its block entity
 * remembers the village's natural Sculk Iron Golem and the respawn timer.
 */
public class SculkVillageAnchorBlock extends BlockWithEntity {

    public static final MapCodec<SculkVillageAnchorBlock> CODEC = createCodec(SculkVillageAnchorBlock::new);

    public SculkVillageAnchorBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new SculkVillageAnchorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient) {
            return null;
        }
        return validateTicker(type, ModBlockEntities.SCULK_VILLAGE_ANCHOR,
                (tickWorld, pos, tickState, blockEntity) -> {
                    if (tickWorld instanceof ServerWorld serverWorld
                            && blockEntity instanceof SculkVillageAnchorBlockEntity anchor
                            && serverWorld.getTime() % 20L == 0L) {
                        SculkVillageManager.tick(serverWorld, pos, anchor);
                    }
                });
    }
}
