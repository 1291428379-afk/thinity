package com.thinity.block;

import com.mojang.serialization.MapCodec;
import com.thinity.registry.ModBlockEntities;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Sky-temple altar. Right-click with the four serpent trophies (in any order)
 * to offer them; the fourth starts a short thunder ritual and summons
 * Quetzalcoatl. The trophies are returned when the boss dies.
 */
public class QuetzalcoatlAltarBlock extends BlockWithEntity {

    public static final BooleanProperty ACTIVE = BooleanProperty.of("active");
    public static final MapCodec<QuetzalcoatlAltarBlock> CODEC = createCodec(QuetzalcoatlAltarBlock::new);

    public QuetzalcoatlAltarBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(ACTIVE, false));
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new QuetzalcoatlAltarBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state,
                                                                  BlockEntityType<T> type) {
        return world.isClient ? null : validateTicker(type, ModBlockEntities.QUETZALCOATL_ALTAR,
                (tickWorld, tickPos, tickState, altar) -> altar.tick((ServerWorld) tickWorld));
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos,
                                             PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!(world instanceof ServerWorld server)) {
            return ItemActionResult.SUCCESS;
        }
        if (!(world.getBlockEntity(pos) instanceof QuetzalcoatlAltarBlockEntity altar)) {
            return ItemActionResult.FAIL;
        }
        if (state.get(ACTIVE)) {
            player.sendMessage(Text.translatable(altar.isRitualRunning()
                    ? "message.thinity.quetzalcoatl.ritual_running"
                    : "message.thinity.quetzalcoatl.already_active"), true);
            return ItemActionResult.FAIL;
        }

        int bit = QuetzalcoatlAltarBlockEntity.trophyBit(stack);
        if (bit < 0) {
            player.sendMessage(Text.translatable("message.thinity.quetzalcoatl.trophy_required"), true);
            return ItemActionResult.FAIL;
        }
        if (altar.hasTrophy(bit)) {
            player.sendMessage(Text.translatable("message.thinity.quetzalcoatl.already_offered"), true);
            return ItemActionResult.FAIL;
        }

        Item offered = stack.getItem();
        altar.addTrophy(bit);
        if (!player.getAbilities().creativeMode) {
            stack.decrement(1);
        }
        int count = altar.getOfferedCount();

        server.spawnParticles(ParticleTypes.ELECTRIC_SPARK,
                pos.getX() + 0.5D, pos.getY() + 1.1D, pos.getZ() + 0.5D,
                24, 0.8D, 0.6D, 0.8D, 0.08D);
        server.playSound(null, pos, SoundEvents.BLOCK_BEACON_ACTIVATE,
                SoundCategory.BLOCKS, 1.0F, 1.3F);
        player.sendMessage(Text.translatable("message.thinity.quetzalcoatl.inserted",
                offered.getName(), count), true);

        if (count >= QuetzalcoatlAltarBlockEntity.trophyCount()) {
            altar.startRitual(player.getUuid());
            world.setBlockState(pos, state.with(ACTIVE, true));
            server.playSound(null, pos, SoundEvents.ENTITY_ENDER_DRAGON_GROWL,
                    SoundCategory.HOSTILE, 2.2F, 0.7F);
            server.spawnParticles(ParticleTypes.END_ROD,
                    pos.getX() + 0.5D, pos.getY() + 1.5D, pos.getZ() + 0.5D,
                    60, 1.5D, 1.5D, 1.5D, 0.1D);
            player.sendMessage(Text.translatable("message.thinity.quetzalcoatl.ritual_started"), true);
        }
        return ItemActionResult.SUCCESS;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                                 BlockHitResult hit) {
        if (!world.isClient) {
            if (state.get(ACTIVE)) {
                boolean ritual = world.getBlockEntity(pos) instanceof QuetzalcoatlAltarBlockEntity altar
                        && altar.isRitualRunning();
                player.sendMessage(Text.translatable(ritual
                        ? "message.thinity.quetzalcoatl.ritual_running"
                        : "message.thinity.quetzalcoatl.already_active"), true);
            } else {
                player.sendMessage(Text.translatable("message.thinity.quetzalcoatl.trophy_required"), true);
            }
        }
        return ActionResult.SUCCESS;
    }
}
