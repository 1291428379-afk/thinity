package com.thinity.entity.client;

import com.thinity.entity.JormungandrEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class JormungandrRenderer extends GeoEntityRenderer<JormungandrEntity> {

    private static final float RENDER_SCALE = 2.6F;

    public JormungandrRenderer(EntityRendererFactory.Context renderManager) {
        super(renderManager, new JormungandrModel());
        this.shadowRadius = 2.2F;
    }

    @Override
    public void render(JormungandrEntity entity, float entityYaw, float partialTick,
                       MatrixStack poseStack, VertexConsumerProvider bufferSource, int packedLight) {
        poseStack.push();
        poseStack.scale(RENDER_SCALE, RENDER_SCALE, RENDER_SCALE);
        poseStack.translate(0.0D, 0.05D, 0.0D);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.pop();
    }
}
