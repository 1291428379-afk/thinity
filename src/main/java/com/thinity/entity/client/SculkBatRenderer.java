package com.thinity.entity.client;

import net.minecraft.client.render.entity.BatEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.util.Identifier;

/** Vanilla bat model with a sculk texture. */
public class SculkBatRenderer extends BatEntityRenderer {

    private static final Identifier TEXTURE =
            Identifier.of("thinity", "textures/entity/sculk_bat.png");

    public SculkBatRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(BatEntity entity) {
        return TEXTURE;
    }
}
