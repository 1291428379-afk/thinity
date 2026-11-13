package com.thinity.entity.client;

import com.thinity.entity.KingCobraEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class KingCobraRenderer extends GeoEntityRenderer<KingCobraEntity> {

    private static final float RENDER_SCALE = 3.0F;

    public KingCobraRenderer(EntityRendererFactory.Context renderManager) {
        super(renderManager, new KingCobraModel());

        this.shadowRadius = 1.5F;
    }

    @Override
    public void render(KingCobraEntity entity, float entityYaw, float partialTick,
                       MatrixStack poseStack, VertexConsumerProvider bufferSource, int packedLight) {
        poseStack.push();
        poseStack.scale(RENDER_SCALE, RENDER_SCALE, RENDER_SCALE);

        poseStack.translate(0.0D, 0.18D, 0.0D);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.pop();
    }
}
