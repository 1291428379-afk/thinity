package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.entity.QuetzalcoatlEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

/** Feathered-serpent geometry with a dedicated wing/crest texture and flight animation. */
public class QuetzalcoatlModel extends GeoModel<QuetzalcoatlEntity> {

    @Override
    public Identifier getModelResource(QuetzalcoatlEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "geo/quetzalcoatl.geo.json");
    }

    @Override
    public Identifier getTextureResource(QuetzalcoatlEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "textures/entity/quetzalcoatl.png");
    }

    @Override
    public Identifier getAnimationResource(QuetzalcoatlEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "animations/quetzalcoatl.animation.json");
    }
}
