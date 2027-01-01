package com.thinity.entity.client;

import com.thinity.entity.PharaohSerpentMinionEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class PharaohSerpentMinionRenderer extends GeoEntityRenderer<PharaohSerpentMinionEntity> {

    private static final float SCALE = 0.5F;

    public PharaohSerpentMinionRenderer(EntityRendererFactory.Context context) {
        super(context, new PharaohSerpentMinionModel());
        this.shadowRadius = 0.4F;
    }

    @Override
    public void render(PharaohSerpentMinionEntity entity, float entityYaw, float partialTick,
                       MatrixStack poseStack, VertexConsumerProvider bufferSource, int packedLight) {
        poseStack.push();
        poseStack.scale(SCALE, SCALE, SCALE);
        poseStack.translate(0.0D, 0.02D, 0.0D);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.pop();
    }
}
