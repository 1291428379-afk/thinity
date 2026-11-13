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
 * 玩家头顶的立体皇冠。
 * <p>
 * 用原版 ModelPart 直接搭一个 3D 皇冠（底座 + 5 个尖），贴 thinity 的皇冠纹理，
 * 这样不依赖 GeckoLib 的盔甲模型管线，位置和大小稳定可控。
 */
public class CrownHelmetFeatureRenderer extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

    private static final Identifier TEXTURE = Identifier.of(Thinity.MOD_ID, "textures/entity/crown.png");

    private final ModelPart crown;

    public CrownHelmetFeatureRenderer(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
        super(context);

        ModelPartBuilder builder = ModelPartBuilder.create();

        // 底座：头顶一圈，略大于 8x8 的头
        builder.uv(0, 0).cuboid(-4.5f, -9.0f, -4.5f, 9, 1, 9);

        // 四个角尖
        builder.uv(0, 0).cuboid(-4.5f, -12.0f, -4.5f, 1, 3, 1);
        builder.uv(0, 0).cuboid(3.5f, -12.0f, -4.5f, 1, 3, 1);
        builder.uv(0, 0).cuboid(-4.5f, -12.0f, 3.5f, 1, 3, 1);
        builder.uv(0, 0).cuboid(3.5f, -12.0f, 3.5f, 1, 3, 1);

        // 正前方中央尖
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

        // 跟随玩家头部的旋转/位置
        this.crown.copyTransform(this.getContextModel().head);

        VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
        this.crown.render(matrices, consumer, light, OverlayTexture.DEFAULT_UV, 0xFFFFFFFF);
    }
}
