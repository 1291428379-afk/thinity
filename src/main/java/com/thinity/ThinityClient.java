package com.thinity;

import com.thinity.entity.client.BlazeSerpentHatchlingRenderer;
import com.thinity.entity.client.BlazeSerpentKingRenderer;
import com.thinity.entity.client.BoneHitboxRenderer;
import com.thinity.entity.client.CrownHelmetFeatureRenderer;
import com.thinity.entity.client.KingCobraHatchlingRenderer;
import com.thinity.entity.client.KingCobraRenderer;
import com.thinity.entity.client.SnakeJadeHelmetFeatureRenderer;
import com.thinity.entity.client.SnakeRenderer;
import com.thinity.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.PlayerEntityRenderer;

/**
 * Client-only renderer setup. Kept separate from the common initializer so a
 * dedicated server never loads client renderer classes.
 */
public class ThinityClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.SNAKE, SnakeRenderer::new);

        EntityRendererRegistry.register(ModEntities.BLAZE_SERPENT_KING, BlazeSerpentKingRenderer::new);
        EntityRendererRegistry.register(ModEntities.KING_COBRA, KingCobraRenderer::new);
        EntityRendererRegistry.register(ModEntities.KING_COBRA_HATCHLING, KingCobraHatchlingRenderer::new);
        EntityRendererRegistry.register(ModEntities.BLAZE_SERPENT_HATCHLING, BlazeSerpentHatchlingRenderer::new);
        EntityRendererRegistry.register(ModEntities.BONE_HITBOX, BoneHitboxRenderer::new);

        // The crown is a player feature renderer, not a GeckoLib armor layer.
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer playerRenderer) {
                registrationHelper.register(new CrownHelmetFeatureRenderer(playerRenderer));
                registrationHelper.register(new SnakeJadeHelmetFeatureRenderer(playerRenderer));
            }
        });
    }
}
