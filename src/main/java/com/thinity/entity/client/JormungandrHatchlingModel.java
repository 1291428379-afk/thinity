package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.entity.JormungandrHatchlingEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

/** Hatchling reuses the adult Jormungandr model at a smaller render scale. */
public class JormungandrHatchlingModel extends GeoModel<JormungandrHatchlingEntity> {

    @Override
    public Identifier getModelResource(JormungandrHatchlingEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "geo/jormungandr.geo.json");
    }

    @Override
    public Identifier getTextureResource(JormungandrHatchlingEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "textures/entity/jormungandr.png");
    }

    @Override
    public Identifier getAnimationResource(JormungandrHatchlingEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "animations/jormungandr.animation.json");
    }
}
