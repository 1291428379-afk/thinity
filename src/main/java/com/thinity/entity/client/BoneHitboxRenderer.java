package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.entity.BoneHitboxEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/**
 * 逐骨骼碰撞实体本身不画模型，只靠 F3+B 显示包围盒。
 */
public class BoneHitboxRenderer extends EntityRenderer<BoneHitboxEntity> {

    public BoneHitboxRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public void render(BoneHitboxEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
    }

    @Override
    public Identifier getTexture(BoneHitboxEntity entity) {
        return Identifier.of(Thinity.MOD_ID, "textures/entity/blaze_serpent_king.png");
    }
}
