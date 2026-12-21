package com.thinity.entity.client;

import com.thinity.entity.SculkSpiderEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.SpiderEntityRenderer;
import net.minecraft.util.Identifier;

/** Vanilla spider model with a sculk texture. */
public class SculkSpiderRenderer extends SpiderEntityRenderer<SculkSpiderEntity> {

    private static final Identifier TEXTURE =
            Identifier.of("thinity", "textures/entity/sculk_spider.png");

    public SculkSpiderRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(SculkSpiderEntity entity) {
        return TEXTURE;
    }
}
