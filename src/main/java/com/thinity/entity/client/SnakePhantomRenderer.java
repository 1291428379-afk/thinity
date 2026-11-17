package com.thinity.entity.client;

import com.thinity.entity.SnakePhantomEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SnakePhantomRenderer extends GeoEntityRenderer<SnakePhantomEntity> {
    public SnakePhantomRenderer(EntityRendererFactory.Context context) {
        super(context, new SnakePhantomModel());
    }

    @Override
    public RenderLayer getRenderType(SnakePhantomEntity animatable, Identifier texture,
                                     VertexConsumerProvider bufferSource, float partialTick) {
        return RenderLayer.getEntityTranslucent(texture);
    }

    @Override
    public void render(SnakePhantomEntity entity, float entityYaw, float partialTick,
                       MatrixStack poseStack, VertexConsumerProvider bufferSource, int packedLight) {
        poseStack.scale(2.4F, 2.4F, 2.4F);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
