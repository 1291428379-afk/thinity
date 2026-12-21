package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.entity.SculkSnakeEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

/** Reuses the original snake geometry/animation with a sculk texture. */
public class SculkSnakeModel extends GeoModel<SculkSnakeEntity> {

    @Override
    public Identifier getModelResource(SculkSnakeEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "geo/snake.geo.json");
    }

    @Override
    public Identifier getTextureResource(SculkSnakeEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "textures/entity/sculk_snake.png");
    }

    @Override
    public Identifier getAnimationResource(SculkSnakeEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "animations/snake.animation.json");
    }
}
