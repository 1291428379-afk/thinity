package com.thinity.entity.client;

import com.thinity.entity.PharaohSerpentEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class PharaohSerpentRenderer extends GeoEntityRenderer<PharaohSerpentEntity> {

    private static final float RENDER_SCALE = 2.2F;

    public PharaohSerpentRenderer(EntityRendererFactory.Context renderManager) {
        super(renderManager, new PharaohSerpentModel());
        this.shadowRadius = 1.6F;
    }

    @Override
    public void render(PharaohSerpentEntity entity, float entityYaw, float partialTick,
                       MatrixStack poseStack, VertexConsumerProvider bufferSource, int packedLight) {
        poseStack.push();
        poseStack.scale(RENDER_SCALE, RENDER_SCALE, RENDER_SCALE);
        poseStack.translate(0.0D, 0.05D, 0.0D);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.pop();
    }
}
