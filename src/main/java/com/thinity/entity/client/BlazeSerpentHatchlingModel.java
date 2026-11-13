package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.entity.BlazeSerpentHatchlingEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class BlazeSerpentHatchlingModel extends GeoModel<BlazeSerpentHatchlingEntity> {

    @Override
    public Identifier getModelResource(BlazeSerpentHatchlingEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "geo/blaze_serpent_king.geo.json");
    }

    @Override
    public Identifier getTextureResource(BlazeSerpentHatchlingEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "textures/entity/blaze_serpent_king.png");
    }

    @Override
    public Identifier getAnimationResource(BlazeSerpentHatchlingEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "animations/blaze_serpent_hatchling.animation.json");
    }
}
