package com.thinity.entity.client;

import com.thinity.item.SnakeJadeHelmetItem;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class SnakeJadeHelmetRenderer extends GeoArmorRenderer<SnakeJadeHelmetItem> {

    // Uniform scale only. Position and rotation are handled by the armor head bone.
    private static final float HELMET_SCALE = 0.6F;

    public SnakeJadeHelmetRenderer() {
        super(new SnakeJadeHelmetModel());
    }

    @Override
    public void preRender(MatrixStack matrices, SnakeJadeHelmetItem animatable, BakedGeoModel model,
                          VertexConsumerProvider bufferSource, VertexConsumer buffer,
                          boolean isReRender, float partialTick, int packedLight,
                          int packedOverlay, int colour) {
        matrices.scale(HELMET_SCALE, HELMET_SCALE, HELMET_SCALE);
        super.preRender(matrices, animatable, model, bufferSource, buffer,
                isReRender, partialTick, packedLight, packedOverlay, colour);
    }
}
