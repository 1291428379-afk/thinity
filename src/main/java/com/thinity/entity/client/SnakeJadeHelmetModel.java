package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.item.SnakeJadeHelmetItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class SnakeJadeHelmetModel extends GeoModel<SnakeJadeHelmetItem> {

    @Override
    public Identifier getModelResource(SnakeJadeHelmetItem animatable) {
        return Identifier.of(Thinity.MOD_ID, "geo/snake_helmet.geo.json");
    }

    @Override
    public Identifier getTextureResource(SnakeJadeHelmetItem animatable) {
        return Identifier.of(Thinity.MOD_ID, "textures/entity/snake_helmet.png");
    }

    @Override
    public Identifier getAnimationResource(SnakeJadeHelmetItem animatable) {
        return Identifier.of(Thinity.MOD_ID, "animations/snake_helmet.animation.json");
    }
}
