package com.thinity.block;

import com.thinity.entity.SculkIronGolemEntity;
import com.thinity.registry.ModEntities;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the player-made Sculk Iron Golem. The pattern mirrors the vanilla
 * iron golem: three sculk blocks across the middle, one under the centre, and
 * a Warden Head on top.
 */
public final class SculkGolemSpawner {

    private SculkGolemSpawner() {
    }

    public static boolean trySpawn(World world, BlockPos headPos, @Nullable PlayerEntity player) {
        if (!(world instanceof ServerWorld serverWorld)) {
            return false;
        }
        if (!world.getBlockState(headPos).isOf(ModBlocks.WARDEN_HEAD)) {
            return false;
        }
        BlockPos below = headPos.down();
        BlockPos bottom = below.down();
        if (!isSculk(world, below) || !isSculk(world, bottom)) {
            return false;
        }
        boolean xArms = isSculk(world, below.west()) && isSculk(world, below.east());
        boolean zArms = isSculk(world, below.north()) && isSculk(world, below.south());
        if (!xArms && !zArms) {
            return false;
        }

        SculkIronGolemEntity golem = ModEntities.SCULK_IRON_GOLEM.create(serverWorld);
        if (golem == null) {
            return false;
        }

        List<BlockPos> consumed = new ArrayList<>();
        consumed.add(below);
        consumed.add(bottom);
        if (xArms) {
            consumed.add(below.west());
            consumed.add(below.east());
        } else {
            consumed.add(below.north());
            consumed.add(below.south());
        }
        for (BlockPos pos : consumed) {
            serverWorld.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
        }
        serverWorld.setBlockState(headPos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);

        golem.refreshPositionAndAngles(
                bottom.getX() + 0.5D, bottom.getY(), bottom.getZ() + 0.5D,
                player != null ? player.getYaw() + 180.0F : 0.0F, 0.0F);
        golem.initialize(serverWorld, serverWorld.getLocalDifficulty(bottom), SpawnReason.EVENT, null);
        golem.setVillageNatural(false);
        if (player != null) {
            golem.setOwner(player);
        }
        golem.setPersistent();
        serverWorld.spawnEntity(golem);

        serverWorld.playSound(null, headPos, SoundEvents.ENTITY_IRON_GOLEM_REPAIR,
                SoundCategory.NEUTRAL, 1.0F, 0.8F);
        serverWorld.spawnParticles(ParticleTypes.SCULK_SOUL,
                bottom.getX() + 0.5D, bottom.getY() + 1.2D, bottom.getZ() + 0.5D,
                24, 0.7D, 0.7D, 0.7D, 0.04D);
        return true;
    }

    private static boolean isSculk(World world, BlockPos pos) {
        return world.getBlockState(pos).isOf(Blocks.SCULK);
    }
}
