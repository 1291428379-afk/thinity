package com.thinity.entity.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.SilverfishEntityRenderer;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.util.Identifier;

/** Vanilla silverfish model with a sculk texture. */
public class SculkCrawlerRenderer extends SilverfishEntityRenderer {

    private static final Identifier TEXTURE =
            Identifier.of("thinity", "textures/entity/sculk_crawler.png");

    public SculkCrawlerRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(SilverfishEntity entity) {
        return TEXTURE;
    }
}
