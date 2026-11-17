package com.thinity.entity.client;

import com.thinity.item.SnakeJadeHelmetItem;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class SnakeJadeHelmetRenderer extends GeoArmorRenderer<SnakeJadeHelmetItem> {

    // Change these six values to tune the helmet without touching the render code.
    private static final float OFFSET_X = 0.0F;
    private static final float OFFSET_Y = -0.85F;
    private static final float OFFSET_Z = -0.5F;
    private static final float SCALE_X = 0.9F;
    private static final float SCALE_Y = 0.6F;
    private static final float SCALE_Z = 0.6F;

    public SnakeJadeHelmetRenderer() {
        super(new SnakeJadeHelmetModel());
    }

    @Override
    public void preRender(MatrixStack matrices, SnakeJadeHelmetItem animatable, BakedGeoModel model,
                          VertexConsumerProvider bufferSource, VertexConsumer buffer,
                          boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
        matrices.translate(OFFSET_X, OFFSET_Y, OFFSET_Z);
        matrices.scale(SCALE_X, SCALE_Y, SCALE_Z);
        super.preRender(matrices, animatable, model, bufferSource, buffer, isReRender,
                partialTick, packedLight, packedOverlay, colour);
    }
}
