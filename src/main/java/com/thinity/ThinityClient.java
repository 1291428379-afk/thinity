package com.thinity;

import com.thinity.entity.client.BlazeSerpentHatchlingRenderer;
import com.thinity.entity.client.BlazeSerpentKingRenderer;
import com.thinity.entity.client.BoneHitboxRenderer;
import com.thinity.entity.client.CrownHelmetFeatureRenderer;
import com.thinity.entity.client.KingCobraHatchlingRenderer;
import com.thinity.entity.client.KingCobraRenderer;
import com.thinity.entity.client.SnakeRenderer;
import com.thinity.entity.client.SnakePhantomRenderer;
import com.thinity.network.SerpentSkillPayload;
import com.thinity.client.SerpentHud;
import com.thinity.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.render.entity.PlayerEntityRenderer;

/**
 * Client-only renderer setup. Kept separate from the common initializer so a
 * dedicated server never loads client renderer classes.
 */
public class ThinityClient implements ClientModInitializer {

    private static KeyBinding skill1;
    private static KeyBinding skill2;
    private static KeyBinding skill3;

    @Override
    public void onInitializeClient() {
        skill1 = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.thinity.skill_1", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "category.thinity"));
        skill2 = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.thinity.skill_2", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, "category.thinity"));
        skill3 = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.thinity.skill_3", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_N, "category.thinity"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (skill1.wasPressed()) ClientPlayNetworking.send(new SerpentSkillPayload(1));
            while (skill2.wasPressed()) ClientPlayNetworking.send(new SerpentSkillPayload(2));
            while (skill3.wasPressed()) ClientPlayNetworking.send(new SerpentSkillPayload(3));
        });

        HudRenderCallback.EVENT.register(new SerpentHud());

        EntityRendererRegistry.register(ModEntities.SNAKE, SnakeRenderer::new);
        EntityRendererRegistry.register(ModEntities.SNAKE_PHANTOM, SnakePhantomRenderer::new);

        EntityRendererRegistry.register(ModEntities.BLAZE_SERPENT_KING, BlazeSerpentKingRenderer::new);
        EntityRendererRegistry.register(ModEntities.KING_COBRA, KingCobraRenderer::new);
        EntityRendererRegistry.register(ModEntities.KING_COBRA_HATCHLING, KingCobraHatchlingRenderer::new);
        EntityRendererRegistry.register(ModEntities.BLAZE_SERPENT_HATCHLING, BlazeSerpentHatchlingRenderer::new);
        EntityRendererRegistry.register(ModEntities.BONE_HITBOX, BoneHitboxRenderer::new);

        // The crown is a player feature renderer, not a GeckoLib armor layer.
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer playerRenderer) {
                registrationHelper.register(new CrownHelmetFeatureRenderer(playerRenderer));
            }
        });
    }
}
