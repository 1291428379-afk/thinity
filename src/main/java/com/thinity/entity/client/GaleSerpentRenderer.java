package com.thinity.entity.client;

import com.thinity.entity.GaleSerpentEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class GaleSerpentRenderer extends GeoEntityRenderer<GaleSerpentEntity> {

    public GaleSerpentRenderer(EntityRendererFactory.Context context) {
        super(context, new GaleSerpentModel());
    }

    @Override
    public void render(GaleSerpentEntity entity, float entityYaw, float partialTick,
                       MatrixStack poseStack, VertexConsumerProvider bufferSource, int packedLight) {
        poseStack.scale(0.95F, 0.95F, 0.95F);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
