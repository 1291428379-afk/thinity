package com.thinity.entity.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.IronGolemEntityRenderer;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.util.Identifier;

/** Vanilla iron golem model with a sculk-corrupted texture. */
public class SculkIronGolemRenderer extends IronGolemEntityRenderer {

    private static final Identifier TEXTURE =
            Identifier.of("thinity", "textures/entity/sculk_iron_golem.png");

    public SculkIronGolemRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(IronGolemEntity entity) {
        return TEXTURE;
    }
}
