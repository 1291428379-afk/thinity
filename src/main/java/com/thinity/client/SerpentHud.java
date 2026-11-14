package com.thinity.client;

import com.thinity.item.SerpentChestplateItem;
import com.thinity.item.SerpentSoulData;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

/** Small HUD showing the captured snake, control value, and skill slots. */
public final class SerpentHud implements HudRenderCallback {

    // Only rendered when a chestplate currently contains a captured serpent.
    @Override
    public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.player;
        if (player == null) return;

        ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof SerpentChestplateItem) || !SerpentSoulData.hasSoul(chest)) {
            return;
        }

        int control = SerpentSoulData.control(chest);
        int slots = SerpentSoulData.slots(chest);
        String element = SerpentSoulData.element(chest);

        int x = 10;
        int y = 10;
        context.drawText(client.textRenderer, "Serpent: " + element, x, y, 0x55FF55, true);
        context.drawText(client.textRenderer, "Control: " + control + "/20", x, y + 12, 0xFFFFFF, true);
        context.drawText(client.textRenderer, "Skills: " + slots + "/3", x, y + 24, 0xAAAAFF, true);

        for (int i = 0; i < 20; i++) {
            int color = i < control ? 0x55FF55 : 0x333333;
            context.fill(x + i * 5, y + 36, x + i * 5 + 4, y + 40, 0xFF000000 | color);
        }
    }
}
