package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.entity.PharaohSerpentMinionEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

/** Tomb serpent: a mini Pharaoh cobra using the same assets as its summoner. */
public class PharaohSerpentMinionModel extends GeoModel<PharaohSerpentMinionEntity> {

    @Override
    public Identifier getModelResource(PharaohSerpentMinionEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "geo/pharaoh_serpent.geo.json");
    }

    @Override
    public Identifier getTextureResource(PharaohSerpentMinionEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "textures/entity/pharaoh_serpent.png");
    }

    @Override
    public Identifier getAnimationResource(PharaohSerpentMinionEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "animations/pharaoh_serpent.animation.json");
    }
}
