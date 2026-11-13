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

public class SnakePortalBlock extends Block {

    // 修复：改为完整方块碰撞箱（原来是平面薄板）
    protected static final VoxelShape SHAPE = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 16.0, 16.0);

    public SnakePortalBlock(Settings settings) {
        super(settings);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    // 传送门必须可穿过，否则玩家站在上面不会触发 onEntityCollision
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return net.minecraft.util.shape.VoxelShapes.empty();
    }

    // 粒子效果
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

        // 向上飘的粒子
        for (int i = 0; i < 3; i++) {
            double x = (double) pos.getX() + random.nextDouble();
            double y = (double) pos.getY() + random.nextDouble() * 0.5;
            double z = (double) pos.getZ() + random.nextDouble();
            world.addParticle(ParticleTypes.PORTAL, x, y, z, 0, 0.3, 0);
        }
    }

    // 实体碰撞时传送 - 核心修复在这里
    @Override
    public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
        if (!world.isClient
                && !entity.hasVehicle()
                && !entity.hasPassengers()
                && entity.canUsePortals(false)) {

            // 修复：放宽Y轴判断，让玩家站在方块上也能触发
            double entityY = entity.getY();
            double blockBottom = pos.getY();

            // 实体在方块范围内（放宽到2格高度，确保玩家站在上面也能触发）
            if (entityY >= blockBottom && entityY <= blockBottom + 2.0) {

                if (entity.getPortalCooldown() == 0) {
                    // 设置冷却（传送前）
                    entity.setPortalCooldown(300); // 15秒冷却

                    ServerWorld serverWorld = (ServerWorld) world;

                    // 判断目标维度
                    String currentDim = world.getRegistryKey().getValue().toString();
                    boolean isSnakeDim = currentDim.equals("thinity:snake_dimension");

                    RegistryKey<World> targetDimension = isSnakeDim
                            ? World.OVERWORLD
                            : RegistryKey.of(RegistryKeys.WORLD,
                            Identifier.of("thinity", "snake_dimension"));

                    ServerWorld targetWorld = serverWorld.getServer().getWorld(targetDimension);

                    if (targetWorld != null) {
                        BlockPos targetPos = findValidPos(targetWorld, pos);

                        // 传送前先把目标位置周围的区块生成好，避免进入维度后地形一片空白
                        preloadChunks(targetWorld, targetPos);

                        entity.teleport(
                                targetWorld,
                                targetPos.getX() + 0.5,
                                targetPos.getY() + 0.1,
                                targetPos.getZ() + 0.5,
                                java.util.Set.of(),
                                entity.getYaw(),
                                entity.getPitch()
                        );

                        // teleport 可能重置传送冷却，传送后再设一次，避免立刻被返回门弹回去
                        entity.setPortalCooldown(300);

                        createReturnPortal(targetWorld, targetPos);
                    }
                }
            }
        }
    }

    // 寻找目标世界的有效位置
    private BlockPos findValidPos(ServerWorld world, BlockPos sourcePos) {
        // 浮岛维度：落到离主世界传送门最近的那组浮岛的中央大岛顶部，避免掉进虚空
        if (world.getRegistryKey().equals(ModDimensions.SNAKE_DIMENSION_KEY)) {
            int spacing = com.thinity.worldgen.FloatingIslandsChunkGenerator.GROUP_SPACING_BLOCKS;
            long cellX = Math.round((float) sourcePos.getX() / spacing);
            long cellZ = Math.round((float) sourcePos.getZ() / spacing);

            // 组中心现在带随机偏移，必须用生成器里的实际中心
            double[] center = com.thinity.worldgen.FloatingIslandsChunkGenerator.getGroupCenter(cellX, cellZ);
            int centerX = (int) Math.floor(center[0]);
            int centerZ = (int) Math.floor(center[1]);

            // 先强制生成组中心区块，否则 getBlockState 可能读到未生成的空气
            world.getChunk(centerX >> 4, centerZ >> 4);

            BlockPos.Mutable pos = new BlockPos.Mutable(centerX, 220, centerZ);
            while (pos.getY() > world.getBottomY() && world.getBlockState(pos).isAir()) {
                pos.move(Direction.DOWN);
            }
            return pos.up();
        }

        BlockPos targetPos = new BlockPos(sourcePos.getX(), 64, sourcePos.getZ());

        // 往下找地面
        while (targetPos.getY() > 0 && world.getBlockState(targetPos).isAir()) {
            targetPos = targetPos.down();
        }

        // 往上找空位
        targetPos = targetPos.up();

        return targetPos;
    }

    /** 传送前预生成目标位置周围 17×17 区块，覆盖中央大岛和周围八座小岛。 */
    private void preloadChunks(ServerWorld world, BlockPos pos) {
        int centerX = pos.getX() >> 4;
        int centerZ = pos.getZ() >> 4;
        int radius = 8;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                // getChunk 会同步生成/加载该区块
                world.getChunk(centerX + dx, centerZ + dz);
            }
        }
    }

    // 在目标世界创建返回传送门
    private void createReturnPortal(ServerWorld world, BlockPos pos) {
        BlockPos groundPos = pos.down();

        // 确保有地面
        if (!world.getBlockState(groundPos).isSolid()) {
            world.setBlockState(groundPos, net.minecraft.block.Blocks.STONE.getDefaultState());
        }

        // 创建3x3框架
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos framePos = groundPos.add(x, 0, z);

                if (x == 0 && z == 0) {
                    // 中心放传送门，两个高
                    world.setBlockState(framePos.up(), this.getDefaultState());
                    if (world.getBlockState(framePos.up(2)).isAir()) {
                        world.setBlockState(framePos.up(2), this.getDefaultState());
                    }
                } else {
                    // 周围放骨块
                    if (world.getBlockState(framePos.up()).isAir()) {
                        world.setBlockState(framePos.up(), net.minecraft.block.Blocks.BONE_BLOCK.getDefaultState());
                    }
                }
            }
        }
    }
}
