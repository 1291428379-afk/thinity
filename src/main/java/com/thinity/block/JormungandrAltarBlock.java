package com.thinity.block;

import com.mojang.serialization.MapCodec;
import com.thinity.entity.JormungandrEntity;
import com.thinity.registry.ModEntities;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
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
 * End ruin altar. Right-clicking it with a Dragon Egg consumes the egg and
 * awakens Jörmungandr; the altar remembers the activator so the egg can be
 * returned when the boss dies.
 */
public class JormungandrAltarBlock extends BlockWithEntity {

    public static final BooleanProperty ACTIVE = BooleanProperty.of("active");
    public static final MapCodec<JormungandrAltarBlock> CODEC = createCodec(JormungandrAltarBlock::new);

    public JormungandrAltarBlock(Settings settings) {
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
        return new JormungandrAltarBlockEntity(pos, state);
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos,
                                             PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!(world instanceof ServerWorld server)) {
            return ItemActionResult.SUCCESS;
        }
        if (state.get(ACTIVE)) {
            player.sendMessage(Text.translatable("message.thinity.jormungandr.already_active"), true);
            return ItemActionResult.FAIL;
        }
        if (!stack.isOf(Items.DRAGON_EGG)) {
            player.sendMessage(Text.translatable("message.thinity.jormungandr.egg_required"), true);
            return ItemActionResult.FAIL;
        }
        if (!(world.getBlockEntity(pos) instanceof JormungandrAltarBlockEntity altar)) {
            return ItemActionResult.FAIL;
        }

        JormungandrEntity boss = ModEntities.JORMUNGANDR.create(server);
        if (boss == null) {
            return ItemActionResult.FAIL;
        }
        boss.refreshPositionAndAngles(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                player.getYaw(), 0.0F);
        boss.setAnchor(pos);
        if (!server.spawnEntity(boss)) {
            return ItemActionResult.FAIL;
        }

        stack.decrement(1);
        altar.setActivator(player.getUuid());
        world.setBlockState(pos, state.with(ACTIVE, true));

        world.playSound(null, pos, SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.HOSTILE, 2.0F, 0.5F);
        server.spawnParticles(ParticleTypes.PORTAL,
                pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                60, 1.5D, 1.5D, 1.5D, 0.1D);
        player.sendMessage(Text.translatable("message.thinity.jormungandr.awakened"), true);
        return ItemActionResult.SUCCESS;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            player.sendMessage(Text.translatable(state.get(ACTIVE)
                    ? "message.thinity.jormungandr.already_active"
                    : "message.thinity.jormungandr.egg_required"), true);
        }
        return ActionResult.SUCCESS;
    }
}
