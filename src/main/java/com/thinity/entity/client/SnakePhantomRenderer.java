package com.thinity.entity.client;

import com.thinity.entity.SnakePhantomEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SnakePhantomRenderer extends GeoEntityRenderer<SnakePhantomEntity> {
    public SnakePhantomRenderer(EntityRendererFactory.Context context) {
        super(context, new SnakePhantomModel());
    }

    @Override
    public void render(SnakePhantomEntity entity, float entityYaw, float partialTick,
                       MatrixStack poseStack, VertexConsumerProvider bufferSource, int packedLight) {
        poseStack.scale(0.55F, 0.55F, 0.55F);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
