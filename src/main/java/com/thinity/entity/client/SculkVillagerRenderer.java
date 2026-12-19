package com.thinity.entity.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.ZombieVillagerEntityRenderer;
import net.minecraft.entity.mob.ZombieVillagerEntity;
import net.minecraft.util.Identifier;

/** Zombie villager model with a sculk-corrupted texture. */
public class SculkVillagerRenderer extends ZombieVillagerEntityRenderer {

    private static final Identifier TEXTURE =
            Identifier.of("thinity", "textures/entity/sculk_villager.png");

    public SculkVillagerRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(ZombieVillagerEntity entity) {
        return TEXTURE;
    }
}
