package com.thinity.entity.client;

import com.thinity.entity.JormungandrHatchlingEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class JormungandrHatchlingRenderer extends GeoEntityRenderer<JormungandrHatchlingEntity> {

    private static final float SCALE = 0.42F;

    public JormungandrHatchlingRenderer(EntityRendererFactory.Context context) {
        super(context, new JormungandrHatchlingModel());
        this.shadowRadius = 0.35F;
    }

    @Override
    public void render(JormungandrHatchlingEntity entity, float entityYaw, float partialTick,
                       MatrixStack poseStack, VertexConsumerProvider bufferSource, int packedLight) {
        poseStack.push();
        poseStack.scale(SCALE, SCALE, SCALE);
        poseStack.translate(0.0D, 0.02D, 0.0D);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.pop();
    }
}
