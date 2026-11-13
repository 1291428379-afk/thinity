package com.thinity.entity.client;

import com.thinity.item.SnakeJadeHelmetItem;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class SnakeJadeHelmetRenderer extends GeoArmorRenderer<SnakeJadeHelmetItem> {

    public SnakeJadeHelmetRenderer() {
        super(new SnakeJadeHelmetModel());
    }

    @Override
    public void preRender(MatrixStack matrices, SnakeJadeHelmetItem animatable, BakedGeoModel model,
                          VertexConsumerProvider bufferSource, VertexConsumer buffer,
                          boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
        matrices.translate(0.0F, -0.85F, 0.0F);
        matrices.scale(0.32F, 0.32F, 0.32F);
        super.preRender(matrices, animatable, model, bufferSource, buffer, isReRender,
                partialTick, packedLight, packedOverlay, colour);
    }
}
