package com.thinity;
import com.thinity.entity.client.BlazeSerpentKingRenderer;
import com.thinity.entity.client.BoneHitboxRenderer;
import com.thinity.entity.client.BlazeSerpentHatchlingRenderer;
import com.thinity.entity.client.CrownHelmetFeatureRenderer;
import com.thinity.entity.client.KingCobraHatchlingRenderer;
import com.thinity.entity.client.SnakeRenderer;
import com.thinity.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import com.thinity.entity.client.KingCobraRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.PlayerEntityRenderer;

public class ThinityClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // 1. 注册蛇的渲染器和模型
        EntityRendererRegistry.register(ModEntities.SNAKE, SnakeRenderer::new);


        // 3. 其他蛇类用简单渲染器
        EntityRendererRegistry.register(ModEntities.BLAZE_SERPENT_KING, BlazeSerpentKingRenderer::new);
        EntityRendererRegistry.register(ModEntities.KING_COBRA, KingCobraRenderer::new);
        EntityRendererRegistry.register(ModEntities.KING_COBRA_HATCHLING, KingCobraHatchlingRenderer::new);
        EntityRendererRegistry.register(ModEntities.BLAZE_SERPENT_HATCHLING, BlazeSerpentHatchlingRenderer::new);
        EntityRendererRegistry.register(ModEntities.BONE_HITBOX, BoneHitboxRenderer::new);

        // 4. 玩家头顶皇冠（不依赖 GeckoLib 的 HumanoidArmorLayer mixin）
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer playerRenderer) {
                registrationHelper.register(new CrownHelmetFeatureRenderer(playerRenderer));
            }
        });

        // 打印日志以便调试
        System.out.println("Thinity客户端初始化完成，已注册蛇毒血条效果！");
    }
}