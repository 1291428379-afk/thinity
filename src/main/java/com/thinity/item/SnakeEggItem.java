package com.thinity.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Simple boss egg: using it hatches the configured baby snake immediately. */
public class SnakeEggItem extends Item {

    private final EntityType<? extends MobEntity> entityType;

    public SnakeEggItem(EntityType<? extends MobEntity> entityType, Settings settings) {
        super(settings);
        this.entityType = entityType;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) {
            return TypedActionResult.success(stack);
        }

        if (world instanceof ServerWorld server) {
            Entity entity = entityType.create(server);
            if (entity != null) {
                Vec3d look = user.getRotationVec(1.0F).normalize().multiply(2.0D);
                entity.refreshPositionAndAngles(user.getX() + look.x, user.getY(), user.getZ() + look.z,
                        user.getYaw(), 0.0F);
                server.spawnEntity(entity);
                server.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_CHICKEN_EGG,
                        SoundCategory.PLAYERS, 0.8F, 0.7F);
                if (!user.getAbilities().creativeMode) {
                    stack.decrement(1);
                }
            }
        }
        return TypedActionResult.success(stack);
    }
}
