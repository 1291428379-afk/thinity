package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.entity.SnakePhantomEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class SnakePhantomModel extends GeoModel<SnakePhantomEntity> {

    private boolean isBlaze(SnakePhantomEntity animatable) {
        return "blaze".equals(animatable.getElement());
    }

    @Override
    public Identifier getModelResource(SnakePhantomEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, isBlaze(animatable)
                ? "geo/blaze_serpent_king.geo.json" : "geo/king_cobra.geo.json");
    }

    @Override
    public Identifier getTextureResource(SnakePhantomEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, isBlaze(animatable)
                ? "textures/entity/blaze_serpent_king_phantom.png" : "textures/entity/king_cobra_phantom.png");
    }

    @Override
    public Identifier getAnimationResource(SnakePhantomEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, isBlaze(animatable)
                ? "animations/blaze_serpent_king.animation.json" : "animations/king_cobra.animation.json");
    }
}
