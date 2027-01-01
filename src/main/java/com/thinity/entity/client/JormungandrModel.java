package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.entity.JormungandrEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

/** Void-serpent geometry, texture and cast animations for Jörmungandr. */
public class JormungandrModel extends GeoModel<JormungandrEntity> {

    @Override
    public Identifier getModelResource(JormungandrEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "geo/jormungandr.geo.json");
    }

    @Override
    public Identifier getTextureResource(JormungandrEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "textures/entity/jormungandr.png");
    }

    @Override
    public Identifier getAnimationResource(JormungandrEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "animations/jormungandr.animation.json");
    }
}
