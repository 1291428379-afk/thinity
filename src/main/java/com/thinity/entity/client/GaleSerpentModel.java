package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.entity.GaleSerpentEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

/** Reuses the snake geometry/animation with a wind-serpent texture. */
public class GaleSerpentModel extends GeoModel<GaleSerpentEntity> {

    @Override
    public Identifier getModelResource(GaleSerpentEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "geo/snake.geo.json");
    }

    @Override
    public Identifier getTextureResource(GaleSerpentEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "textures/entity/gale_serpent.png");
    }

    @Override
    public Identifier getAnimationResource(GaleSerpentEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "animations/snake.animation.json");
    }
}
