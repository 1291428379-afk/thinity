package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.entity.KingCobraHatchlingEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class KingCobraHatchlingModel extends GeoModel<KingCobraHatchlingEntity> {

    @Override
    public Identifier getModelResource(KingCobraHatchlingEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "geo/king_cobra_hatchling.geo.json");
    }

    @Override
    public Identifier getTextureResource(KingCobraHatchlingEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "textures/entity/king_cobra.png");
    }

    @Override
    public Identifier getAnimationResource(KingCobraHatchlingEntity animatable) {
        return Identifier.of(Thinity.MOD_ID, "animations/king_cobra_hatchling.animation.json");
    }
}
