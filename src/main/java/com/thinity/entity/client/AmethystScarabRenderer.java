package com.thinity.entity.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.SilverfishEntityRenderer;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.util.Identifier;

/** Vanilla silverfish model with an amethyst scarab texture. */
public class AmethystScarabRenderer extends SilverfishEntityRenderer {

    private static final Identifier TEXTURE =
            Identifier.of("thinity", "textures/entity/amethyst_scarab.png");

    public AmethystScarabRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(SilverfishEntity entity) {
        return TEXTURE;
    }
}
