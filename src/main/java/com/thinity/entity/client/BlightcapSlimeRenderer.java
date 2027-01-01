package com.thinity.entity.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.SlimeEntityRenderer;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.util.Identifier;

/** Vanilla slime model with a dark fungal-blight texture. */
public class BlightcapSlimeRenderer extends SlimeEntityRenderer {

    private static final Identifier TEXTURE =
            Identifier.of("thinity", "textures/entity/blightcap_slime.png");

    public BlightcapSlimeRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(SlimeEntity entity) {
        return TEXTURE;
    }
}
