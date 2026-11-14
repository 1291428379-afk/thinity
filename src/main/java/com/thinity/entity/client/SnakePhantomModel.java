package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.entity.SnakePhantomEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class SnakePhantomModel extends GeoModel<SnakePhantomEntity> {

    @Override
    public Identifier getModelResource(SnakePhantomEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "geo/king_cobra.geo.json");
    }

    @Override
    public Identifier getTextureResource(SnakePhantomEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "textures/entity/king_cobra.png");
    }

    @Override
    public Identifier getAnimationResource(SnakePhantomEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "animations/snake_phantom.animation.json");
    }
}
