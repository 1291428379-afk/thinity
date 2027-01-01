package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.entity.PharaohSerpentHatchlingEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

/** Hatchling reuses the adult Pharaoh Serpent model at a smaller render scale. */
public class PharaohSerpentHatchlingModel extends GeoModel<PharaohSerpentHatchlingEntity> {

    @Override
    public Identifier getModelResource(PharaohSerpentHatchlingEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "geo/pharaoh_serpent.geo.json");
    }

    @Override
    public Identifier getTextureResource(PharaohSerpentHatchlingEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "textures/entity/pharaoh_serpent.png");
    }

    @Override
    public Identifier getAnimationResource(PharaohSerpentHatchlingEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "animations/pharaoh_serpent.animation.json");
    }
}
