package com.thinity.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.world.World;

/** 烈焰蛇王幼蛇：沿用烈焰蛇王的模型/纹理/走路动画。 */
public class BlazeSerpentHatchlingEntity extends BossHatchlingEntity {

    public BlazeSerpentHatchlingEntity(EntityType<? extends BlazeSerpentHatchlingEntity> entityType, World world) {
        super(entityType, world);
    }
}
