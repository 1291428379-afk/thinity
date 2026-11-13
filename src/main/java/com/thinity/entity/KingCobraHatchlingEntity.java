package com.thinity.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.world.World;

/** 眼镜王蛇幼蛇：沿用眼镜王蛇的模型/纹理/走路动画。 */
public class KingCobraHatchlingEntity extends BossHatchlingEntity {

    public KingCobraHatchlingEntity(EntityType<? extends KingCobraHatchlingEntity> entityType, World world) {
        super(entityType, world);
    }
}
