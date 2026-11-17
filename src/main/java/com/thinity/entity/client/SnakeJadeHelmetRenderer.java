package com.thinity.entity.client;

import com.thinity.item.SnakeJadeHelmetItem;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class SnakeJadeHelmetRenderer extends GeoArmorRenderer<SnakeJadeHelmetItem> {

    // Change these six values to tune the helmet without touching the render code.
    private static final float OFFSET_X = -0.25F;
    private static final float OFFSET_Y = -1.10F;
    private static final float OFFSET_Z = 0.0F;
    private static final float SCALE_X = 1.125F;
    private static final float SCALE_Y = 0.75F;
    private static final float SCALE_Z = 0.75F;
    // Positive yaw turns the helmet toward the player's right in model space.
    private static final float YAW_DEGREES = 36F;

    public SnakeJadeHelmetRenderer() {
        super(new SnakeJadeHelmetModel());
    }

    // GeckoLib expects the armor head bone to be called "armorHead"; this model uses "head".
    @Override
    public GeoBone getHeadBone(GeoModel<SnakeJadeHelmetItem> model) {
        return model.getBone("head").orElse(null);
    }

    @Override
    public void preRender(MatrixStack matrices, SnakeJadeHelmetItem animatable, BakedGeoModel model,
                          VertexConsumerProvider bufferSource, VertexConsumer buffer,
                          boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
        matrices.translate(OFFSET_X, OFFSET_Y, OFFSET_Z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(YAW_DEGREES));
        matrices.scale(SCALE_X, SCALE_Y, SCALE_Z);
        super.preRender(matrices, animatable, model, bufferSource, buffer, isReRender,
                partialTick, packedLight, packedOverlay, colour);
    }
}
