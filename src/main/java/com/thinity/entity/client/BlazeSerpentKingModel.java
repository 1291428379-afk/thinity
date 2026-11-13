package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.entity.BlazeSerpentKingEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class BlazeSerpentKingModel extends GeoModel<BlazeSerpentKingEntity> {

    public BlazeSerpentKingModel() {
    }

    @Override
    public Identifier getModelResource(BlazeSerpentKingEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "geo/blaze_serpent_king.geo.json");
    }

    @Override
    public Identifier getTextureResource(BlazeSerpentKingEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "textures/entity/blaze_serpent_king.png");
    }

    @Override
    public Identifier getAnimationResource(BlazeSerpentKingEntity animatable) {

        return Identifier.of(Thinity.MOD_ID, "animations/blaze_serpent_king.animation.json");
    }
}
