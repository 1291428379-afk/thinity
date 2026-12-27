package com.thinity.block;

import com.mojang.serialization.MapCodec;
import com.thinity.screen.SculkAnvilScreenHandler;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Sculk Anvil: a vanilla-style anvil that never gets damaged (it is not in
 * {@code #minecraft:anvil}, so vanilla's anvil-wear check skips it) and whose
 * menu preserves level VI enchantments from the Sculk Enchanting Table.
 */
public class SculkAnvilBlock extends AnvilBlock {

    public static final MapCodec<SculkAnvilBlock> CODEC = createCodec(SculkAnvilBlock::new);

    public SculkAnvilBlock(Settings settings) {
        super(settings);
    }

    @SuppressWarnings("unchecked")
    @Override
    public MapCodec<AnvilBlock> getCodec() {
        return (MapCodec<AnvilBlock>) (MapCodec<?>) CODEC;
    }

    @Override
    protected NamedScreenHandlerFactory createScreenHandlerFactory(BlockState state, World world, BlockPos pos) {
        return new SimpleNamedScreenHandlerFactory((syncId, playerInventory, player) ->
                new SculkAnvilScreenHandler(syncId, playerInventory,
                        ScreenHandlerContext.create(world, pos)),
                Text.translatable("container.thinity.sculk_anvil"));
    }

    @Override
    public void onLanding(World world, BlockPos pos, BlockState state, BlockState previousState,
                          FallingBlockEntity fallingBlockEntity) {
        // Unlike vanilla anvils, a falling Sculk Anvil never turns into a
        // damaged/chipped vanilla anvil (or vanishes) on landing.
    }

    @Override
    public void onDestroyedOnLanding(World world, BlockPos pos, FallingBlockEntity fallingBlockEntity) {
    }
}
