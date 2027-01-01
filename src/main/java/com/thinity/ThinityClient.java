package com.thinity;

import com.thinity.entity.client.BlazeSerpentHatchlingRenderer;
import com.thinity.entity.client.BlazeSerpentKingRenderer;
import com.thinity.entity.client.BoneHitboxRenderer;
import com.thinity.entity.client.CrownHelmetFeatureRenderer;
import com.thinity.entity.client.KingCobraHatchlingRenderer;
import com.thinity.entity.client.KingCobraRenderer;
import com.thinity.entity.client.PlaceholderBlockRenderer;
import com.thinity.entity.client.QuetzalcoatlRenderer;
import com.thinity.entity.client.SnakeRenderer;
import com.thinity.entity.client.SnakePhantomRenderer;
import com.thinity.entity.JormungandrEntity;
import com.thinity.entity.JormungandrHatchlingEntity;
import com.thinity.entity.PharaohSerpentEntity;
import com.thinity.entity.PharaohSerpentHatchlingEntity;
import com.thinity.entity.PharaohSerpentMinionEntity;
import com.thinity.network.SerpentSkillPayload;
import com.thinity.client.SerpentHud;
import com.thinity.client.SeaFurnaceScreen;
import com.thinity.client.SculkFurnaceScreen;
import com.thinity.client.SculkEnchantingTableScreen;
import com.thinity.client.SculkAnvilScreen;
import com.thinity.screen.SculkAnvilScreenHandler;
import com.thinity.entity.client.SculkVillagerRenderer;
import com.thinity.entity.client.SculkIronGolemRenderer;
import com.thinity.entity.client.SculkSnakeRenderer;
import com.thinity.entity.client.SculkBatRenderer;
import com.thinity.entity.client.SculkCrawlerRenderer;
import com.thinity.entity.client.SculkSpiderRenderer;
import com.thinity.entity.client.GaleSerpentRenderer;
import com.thinity.entity.client.AmethystScarabRenderer;
import com.thinity.entity.client.BlightcapSlimeRenderer;
import com.thinity.registry.ModScreenHandlers;
import com.thinity.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.block.Blocks;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.entity.ArrowEntityRenderer;

/**
 * Client-only renderer setup. Kept separate from the common initializer so a
 * dedicated server never loads client renderer classes.
 */
public class ThinityClient implements ClientModInitializer {

    private static KeyBinding skill1;
    private static KeyBinding skill2;
    private static KeyBinding skill3;
    private static boolean wasV;
    private static boolean wasB;
    private static boolean wasN;

    @Override
    public void onInitializeClient() {
        // V/B/N are the three captured-serpent skill slots.
        skill1 = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.thinity.skill_1", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "category.thinity"));
        skill2 = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.thinity.skill_2", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, "category.thinity"));
        skill3 = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.thinity.skill_3", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_N, "category.thinity"));

        // Polling is a fallback for environments where the normal KeyBinding callback
        // is unreliable; both paths send the same C2S payload.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) return;
            long handle = client.getWindow().getHandle();

            boolean v = InputUtil.isKeyPressed(handle, GLFW.GLFW_KEY_V);
            boolean b = InputUtil.isKeyPressed(handle, GLFW.GLFW_KEY_B);
            boolean n = InputUtil.isKeyPressed(handle, GLFW.GLFW_KEY_N);

            // Edge-detect the polled key so holding it does not cast every tick.
            if ((v && !wasV) || skill1.wasPressed()) ClientPlayNetworking.send(new SerpentSkillPayload(1));
            if ((b && !wasB) || skill2.wasPressed()) ClientPlayNetworking.send(new SerpentSkillPayload(2));
            if ((n && !wasN) || skill3.wasPressed()) ClientPlayNetworking.send(new SerpentSkillPayload(3));

            wasV = v;
            wasB = b;
            wasN = n;
        });

        // Compact HUD: element, control pips and unlocked skill slots.
        HudRenderCallback.EVENT.register(new SerpentHud());
        HandledScreens.register(ModScreenHandlers.SEA_FURNACE, SeaFurnaceScreen::new);
        HandledScreens.register(ModScreenHandlers.SCULK_FURNACE, SculkFurnaceScreen::new);
        HandledScreens.register(ModScreenHandlers.SCULK_ENCHANTING_TABLE, SculkEnchantingTableScreen::new);
        registerSculkAnvilScreen();

        EntityRendererRegistry.register(ModEntities.SNAKE, SnakeRenderer::new);
        EntityRendererRegistry.register(ModEntities.QUETZALCOATL, QuetzalcoatlRenderer::new);
        EntityRendererRegistry.register(ModEntities.SCULK_VILLAGER, SculkVillagerRenderer::new);
        EntityRendererRegistry.register(ModEntities.SCULK_IRON_GOLEM, SculkIronGolemRenderer::new);
        EntityRendererRegistry.register(ModEntities.SCULK_SNAKE, SculkSnakeRenderer::new);
        EntityRendererRegistry.register(ModEntities.SCULK_BAT, SculkBatRenderer::new);
        EntityRendererRegistry.register(ModEntities.SCULK_CRAWLER, SculkCrawlerRenderer::new);
        EntityRendererRegistry.register(ModEntities.SCULK_SPIDER, SculkSpiderRenderer::new);
        EntityRendererRegistry.register(ModEntities.SCULK_BONE_ARROW, ArrowEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.GALE_SERPENT, GaleSerpentRenderer::new);
        EntityRendererRegistry.register(ModEntities.AMETHYST_SCARAB, AmethystScarabRenderer::new);
        EntityRendererRegistry.register(ModEntities.BLIGHTCAP_SLIME, BlightcapSlimeRenderer::new);
        EntityRendererRegistry.register(ModEntities.SNAKE_PHANTOM, SnakePhantomRenderer::new);

        EntityRendererRegistry.register(ModEntities.BLAZE_SERPENT_KING, BlazeSerpentKingRenderer::new);
        EntityRendererRegistry.register(ModEntities.KING_COBRA, KingCobraRenderer::new);
        EntityRendererRegistry.register(ModEntities.KING_COBRA_HATCHLING, KingCobraHatchlingRenderer::new);
        EntityRendererRegistry.register(ModEntities.BLAZE_SERPENT_HATCHLING, BlazeSerpentHatchlingRenderer::new);
        EntityRendererRegistry.register(ModEntities.BONE_HITBOX, BoneHitboxRenderer::new);

        // Placeholder art: the Pharaoh line renders as black-purple blocks until the
        // dedicated geo/texture assets are supplied. Boss logic is unaffected.
        EntityRendererRegistry.register(ModEntities.PHARAOH_SERPENT,
                context -> new PlaceholderBlockRenderer<PharaohSerpentEntity>(
                        context, Blocks.CRYING_OBSIDIAN.getDefaultState(), 4.0F));
        EntityRendererRegistry.register(ModEntities.PHARAOH_SERPENT_MINION,
                context -> new PlaceholderBlockRenderer<PharaohSerpentMinionEntity>(
                        context, Blocks.OBSIDIAN.getDefaultState(), 1.0F));
        EntityRendererRegistry.register(ModEntities.PHARAOH_SERPENT_HATCHLING,
                context -> new PlaceholderBlockRenderer<PharaohSerpentHatchlingEntity>(
                        context, Blocks.OBSIDIAN.getDefaultState(), 0.8F));

        // Jörmungandr placeholder: plain obsidian, distinct from the Pharaoh's crying obsidian.
        EntityRendererRegistry.register(ModEntities.JORMUNGANDR,
                context -> new PlaceholderBlockRenderer<JormungandrEntity>(
                        context, Blocks.OBSIDIAN.getDefaultState(), 5.0F));
        EntityRendererRegistry.register(ModEntities.JORMUNGANDR_HATCHLING,
                context -> new PlaceholderBlockRenderer<JormungandrHatchlingEntity>(
                        context, Blocks.OBSIDIAN.getDefaultState(), 0.8F));

        // The crown is a player feature renderer, not a GeckoLib armor layer.
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer playerRenderer) {
                registrationHelper.register(new CrownHelmetFeatureRenderer(playerRenderer));
            }
        });
    }

    /**
     * AnvilScreen is generically bound to the vanilla AnvilScreenHandler, but
     * our screen only extends it to draw the extra Sculk Experience slot and
     * to suppress the Too Expensive message. Register the custom screen
     * handler type with a deliberately raw provider so the same screen can be
     * used for the SculkAnvilScreenHandler subclass at runtime.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerSculkAnvilScreen() {
        HandledScreens.register((net.minecraft.screen.ScreenHandlerType) ModScreenHandlers.SCULK_ANVIL,
                (HandledScreens.Provider) (handler, inventory, title) ->
                        new SculkAnvilScreen((SculkAnvilScreenHandler) handler,
                                (net.minecraft.entity.player.PlayerInventory) inventory,
                                (net.minecraft.text.Text) title));
    }
}
