package com.thinity.entity.client;

import com.thinity.item.ModItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class SnakeJadeHelmetFeatureRenderer extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

    private final ItemRenderer itemRenderer = MinecraftClient.getInstance().getItemRenderer();

    public SnakeJadeHelmetFeatureRenderer(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       AbstractClientPlayerEntity entity, float limbAngle, float limbDistance,
                       float tickDelta, float animationProgress, float headYaw, float headPitch) {
        ItemStack stack = entity.getEquippedStack(EquipmentSlot.HEAD);
        if (stack.getItem() != ModItems.SNAKE_JADE_HELMET) {
            return;
        }

        BakedModel model = itemRenderer.getModel(stack, entity.getWorld(), entity, entity.getId());
        matrices.push();
        this.getContextModel().head.rotate(matrices);
        matrices.translate(1.0F, 0.45F, 0.0F);
        matrices.scale(1.8F, 1.8F, 1.8F);
        itemRenderer.renderItem(stack, ModelTransformationMode.NONE, false, matrices, vertexConsumers,
                light, OverlayTexture.DEFAULT_UV, model);
        matrices.pop();
    }
}
