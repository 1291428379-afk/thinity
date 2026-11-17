package com.thinity.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import com.thinity.registry.ModDimensions;
import com.thinity.registry.ModSounds;

/**
 * Snake portal. Non-solid, luminous block that teleports entities to a linked portal.
 */
public class SnakePortalBlock extends Block {

    protected static final VoxelShape SHAPE = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 16.0, 16.0);

    public SnakePortalBlock(Settings settings) {
        super(settings);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return net.minecraft.util.shape.VoxelShapes.empty();
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (random.nextInt(50) == 0) {
            world.playSound(
                    (double) pos.getX() + 0.5,
                    (double) pos.getY() + 0.5,
                    (double) pos.getZ() + 0.5,
                    SoundEvents.BLOCK_PORTAL_AMBIENT,
                    SoundCategory.BLOCKS,
                    0.5f,
                    random.nextFloat() * 0.4f + 0.8f,
                    false
            );
        }

        for (int i = 0; i < 3; i++) {
            double x = (double) pos.getX() + random.nextDouble();
            double y = (double) pos.getY() + random.nextDouble() * 0.5;
            double z = (double) pos.getZ() + random.nextDouble();
            world.addParticle(ParticleTypes.PORTAL, x, y, z, 0, 0.3, 0);
        }
    }

    @Override
    // Portals are bidirectional: the snake dimension returns to the overworld.
    // The 300-tick cooldown prevents an instant bounce when the return portal is created.
    public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
        if (!world.isClient
                && !entity.hasVehicle()
                && !entity.hasPassengers()
                && entity.canUsePortals(false)) {

            double entityY = entity.getY();
            double blockBottom = pos.getY();

            if (entityY >= blockBottom && entityY <= blockBottom + 2.0) {

                if (entity.getPortalCooldown() == 0) {

                    entity.setPortalCooldown(300);

                    ServerWorld serverWorld = (ServerWorld) world;

                    String currentDim = world.getRegistryKey().getValue().toString();
                    boolean isSnakeDim = currentDim.equals("thinity:snake_dimension");

                    RegistryKey<World> targetDimension = isSnakeDim
                            ? World.OVERWORLD
                            : RegistryKey.of(RegistryKeys.WORLD,
                            Identifier.of("thinity", "snake_dimension"));

                    ServerWorld targetWorld = serverWorld.getServer().getWorld(targetDimension);

                    if (targetWorld != null) {
                        BlockPos targetPos = findValidPos(targetWorld, pos);

                        preloadChunks(targetWorld, targetPos);
                        world.playSound(null, pos, ModSounds.PORTAL_TRAVEL,
                                SoundCategory.BLOCKS, 1.0F, 1.0F);

                        entity.teleport(
                                targetWorld,
                                targetPos.getX() + 0.5,
                                targetPos.getY() + 0.1,
                                targetPos.getZ() + 0.5,
                                java.util.Set.of(),
                                entity.getYaw(),
                                entity.getPitch()
                        );

                        entity.setPortalCooldown(300);

                        createReturnPortal(targetWorld, targetPos);
                    }
                }
            }
        }
    }

    private BlockPos findValidPos(ServerWorld world, BlockPos sourcePos) {

        if (world.getRegistryKey().equals(ModDimensions.SNAKE_DIMENSION_KEY)) {
            int spacing = com.thinity.worldgen.FloatingIslandsChunkGenerator.GROUP_SPACING_BLOCKS;
            long cellX = Math.round((float) sourcePos.getX() / spacing);
            long cellZ = Math.round((float) sourcePos.getZ() / spacing);

            double[] center = com.thinity.worldgen.FloatingIslandsChunkGenerator.getGroupCenter(cellX, cellZ);
            int centerX = (int) Math.floor(center[0]);
            int centerZ = (int) Math.floor(center[1]);

            world.getChunk(centerX >> 4, centerZ >> 4);

            BlockPos.Mutable pos = new BlockPos.Mutable(centerX, 220, centerZ);
            while (pos.getY() > world.getBottomY() && world.getBlockState(pos).isAir()) {
                pos.move(Direction.DOWN);
            }
            return pos.up();
        }

        BlockPos targetPos = new BlockPos(sourcePos.getX(), 64, sourcePos.getZ());

        while (targetPos.getY() > 0 && world.getBlockState(targetPos).isAir()) {
            targetPos = targetPos.down();
        }

        targetPos = targetPos.up();

        return targetPos;
    }

    // Only warm a small area around the destination. Loading an 8-chunk radius
    // synchronously generated 289 chunks and froze the server for several seconds.
    private void preloadChunks(ServerWorld world, BlockPos pos) {
        int centerX = pos.getX() >> 4;
        int centerZ = pos.getZ() >> 4;
        int radius = 2;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {

                world.getChunk(centerX + dx, centerZ + dz);
            }
        }
    }

    private void createReturnPortal(ServerWorld world, BlockPos pos) {
        BlockPos groundPos = pos.down();

        if (!world.getBlockState(groundPos).isSolid()) {
            world.setBlockState(groundPos, net.minecraft.block.Blocks.STONE.getDefaultState());
        }

        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos framePos = groundPos.add(x, 0, z);

                if (x == 0 && z == 0) {

                    world.setBlockState(framePos.up(), this.getDefaultState());
                    if (world.getBlockState(framePos.up(2)).isAir()) {
                        world.setBlockState(framePos.up(2), this.getDefaultState());
                    }
                } else {

                    if (world.getBlockState(framePos.up()).isAir()) {
                        world.setBlockState(framePos.up(), net.minecraft.block.Blocks.BONE_BLOCK.getDefaultState());
                    }
                }
            }
        }
    }
}
