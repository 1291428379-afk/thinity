package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.entity.KingCobraEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class KingCobraModel extends GeoModel<KingCobraEntity> {

    public KingCobraModel() {
    }

    @Override
    public Identifier getModelResource(KingCobraEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "geo/king_cobra.geo.json");
    }

    @Override
    public Identifier getTextureResource(KingCobraEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "textures/entity/king_cobra.png");
    }

    @Override
    public Identifier getAnimationResource(KingCobraEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "animations/king_cobra.animation.json");
    }
}
