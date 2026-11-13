package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.entity.SnakeEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class SnakeModel extends GeoModel<SnakeEntity> {

    @Override
    public Identifier getModelResource(SnakeEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "geo/snake.geo.json");
    }

    @Override
    public Identifier getTextureResource(SnakeEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "textures/entity/snake.png");
    }

    @Override
    public Identifier getAnimationResource(SnakeEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "animations/snake.animation.json");
    }
}
