package com.thinity.entity.client;

import com.thinity.entity.SculkSnakeEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SculkSnakeRenderer extends GeoEntityRenderer<SculkSnakeEntity> {

    public SculkSnakeRenderer(EntityRendererFactory.Context renderManager) {
        super(renderManager, new SculkSnakeModel());
    }

    @Override
    public void render(SculkSnakeEntity entity, float entityYaw, float partialTick,
                       MatrixStack poseStack, VertexConsumerProvider bufferSource,
                       int packedLight) {
        poseStack.scale(1.15F, 1.15F, 1.15F);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
