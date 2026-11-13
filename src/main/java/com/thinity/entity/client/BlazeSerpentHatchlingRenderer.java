package com.thinity.entity.client;

import com.thinity.entity.BlazeSerpentHatchlingEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BlazeSerpentHatchlingRenderer extends GeoEntityRenderer<BlazeSerpentHatchlingEntity> {

    /** 蜘蛛体型：模型约为 1 格宽、1 格高。 */
    private static final float SCALE = 0.7F;

    public BlazeSerpentHatchlingRenderer(EntityRendererFactory.Context context) {
        super(context, new BlazeSerpentHatchlingModel());
        this.shadowRadius = 0.35F;
    }

    @Override
    public void render(BlazeSerpentHatchlingEntity entity, float entityYaw, float partialTick,
                       MatrixStack poseStack, VertexConsumerProvider bufferSource, int packedLight) {
        poseStack.push();
        poseStack.scale(SCALE, SCALE, SCALE);
        poseStack.translate(0.0D, 0.02D, 0.0D);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.pop();
    }
}
