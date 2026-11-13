package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.item.CrownHelmetItem;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

import java.util.Map;

/**
 * Renders the crown on players wearing the crown helmet. The crown is a vanilla
 * ModelPart attached as a feature renderer, so it stays separate from armor layers.
 */
public class CrownHelmetFeatureRenderer extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

    private static final Identifier TEXTURE = Identifier.of(Thinity.MOD_ID, "textures/entity/crown.png");

    private final ModelPart crown;

        // Kept as a plain ModelPart: a GeckoLib armor renderer would require a client
        // renderer provider and extra synchronization for a single cosmetic helmet.
    public CrownHelmetFeatureRenderer(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
        super(context);

        ModelPartBuilder builder = ModelPartBuilder.create();

        builder.uv(0, 0).cuboid(-4.5f, -9.0f, -4.5f, 9, 1, 9);

        builder.uv(0, 0).cuboid(-4.5f, -12.0f, -4.5f, 1, 3, 1);
        builder.uv(0, 0).cuboid(3.5f, -12.0f, -4.5f, 1, 3, 1);
        builder.uv(0, 0).cuboid(-4.5f, -12.0f, 3.5f, 1, 3, 1);
        builder.uv(0, 0).cuboid(3.5f, -12.0f, 3.5f, 1, 3, 1);

        builder.uv(0, 0).cuboid(-0.5f, -13.0f, -4.5f, 1, 4, 1);

        this.crown = new ModelPart(builder.build().stream()
                .map(data -> data.createCuboid(32, 32))
                .toList(), Map.of());
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       AbstractClientPlayerEntity entity, float limbAngle, float limbDistance,
                       float tickDelta, float animationProgress, float headYaw, float headPitch) {
        ItemStack stack = entity.getEquippedStack(EquipmentSlot.HEAD);

        if (!(stack.getItem() instanceof CrownHelmetItem)) {
            return;
        }

        this.crown.copyTransform(this.getContextModel().head);

        VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
        this.crown.render(matrices, consumer, light, OverlayTexture.DEFAULT_UV, 0xFFFFFFFF);
    }
}
