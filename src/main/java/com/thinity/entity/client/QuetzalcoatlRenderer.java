package com.thinity.entity.client;

import com.thinity.entity.QuetzalcoatlEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class QuetzalcoatlRenderer extends GeoEntityRenderer<QuetzalcoatlEntity> {

    public QuetzalcoatlRenderer(EntityRendererFactory.Context context) {
        super(context, new QuetzalcoatlModel());
    }

    @Override
    public void render(QuetzalcoatlEntity entity, float entityYaw, float partialTick,
                       MatrixStack poseStack, VertexConsumerProvider bufferSource, int packedLight) {
        // The base snake model is small; the boss is a giant feathered serpent.
        poseStack.scale(4.0F, 4.0F, 4.0F);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
