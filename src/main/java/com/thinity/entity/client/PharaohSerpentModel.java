package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.entity.PharaohSerpentEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

/** Crowned cobra geometry, texture and cast animations for the Pharaoh Serpent. */
public class PharaohSerpentModel extends GeoModel<PharaohSerpentEntity> {

    @Override
    public Identifier getModelResource(PharaohSerpentEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "geo/pharaoh_serpent.geo.json");
    }

    @Override
    public Identifier getTextureResource(PharaohSerpentEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "textures/entity/pharaoh_serpent.png");
    }

    @Override
    public Identifier getAnimationResource(PharaohSerpentEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "animations/pharaoh_serpent.animation.json");
    }
}
