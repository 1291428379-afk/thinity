package com.thinity.client;

import com.thinity.item.ModItems;
import com.thinity.item.SerpentChestplateItem;
import com.thinity.item.SerpentSoulData;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

/**
 * Captured-serpent skill bar. Appears above the vanilla hotbar after a baby snake
 * has been absorbed into the chestplate.
 */
public final class SerpentHud implements HudRenderCallback {

    private static final int SLOT_SIZE = 22;
    private static final int SLOT_GAP = 4;
    private static final int TOTAL_SLOTS = 3;
    private static final String[] KEY_LABELS = {"V", "B", "N"};

    @Override
    public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.player;
        if (player == null) return;

        ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof SerpentChestplateItem) || !SerpentSoulData.hasSoul(chest)) {
            return;
        }

        String element = SerpentSoulData.element(chest);
        int slots = Math.min(TOTAL_SLOTS, Math.max(1, SerpentSoulData.slots(chest)));
        int control = Math.max(0, Math.min(20, SerpentSoulData.control(chest)));
        int accent = elementColor(element);
        String elementName = elementName(element);

        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();
        int barWidth = TOTAL_SLOTS * SLOT_SIZE + (TOTAL_SLOTS - 1) * SLOT_GAP;
        int startX = (screenWidth - barWidth) / 2;
        int barY = screenHeight - 78;

        // Element title above the bar.
        int titleX = screenWidth / 2 - client.textRenderer.getWidth(elementName) / 2;
        context.drawText(client.textRenderer, elementName, titleX, barY - 11, accent, true);

        float cooldown = player.getItemCooldownManager()
                .getCooldownProgress(ModItems.SNAKE_JADE_CHESTPLATE, tickCounter.getTickDelta(false));

        for (int i = 0; i < TOTAL_SLOTS; i++) {
            int slotX = startX + i * (SLOT_SIZE + SLOT_GAP);
            boolean unlocked = i < slots;
            int border = unlocked ? accent : 0xFF555555;

            context.fill(slotX, barY, slotX + SLOT_SIZE, barY + SLOT_SIZE, 0xCC000000);
            if (unlocked) {
                context.fill(slotX + 1, barY + 1, slotX + SLOT_SIZE - 1, barY + SLOT_SIZE - 1,
                        (accent & 0xFFFFFF) | 0x55000000);
            } else {
                context.fill(slotX + 1, barY + 1, slotX + SLOT_SIZE - 1, barY + SLOT_SIZE - 1, 0x55222222);
            }

            // 1px border.
            context.fill(slotX, barY, slotX + SLOT_SIZE, barY + 1, border);
            context.fill(slotX, barY + SLOT_SIZE - 1, slotX + SLOT_SIZE, barY + SLOT_SIZE, border);
            context.fill(slotX, barY, slotX + 1, barY + SLOT_SIZE, border);
            context.fill(slotX + SLOT_SIZE - 1, barY, slotX + SLOT_SIZE, barY + SLOT_SIZE, border);

            int keyColor = unlocked ? 0xFFFFFFFF : 0xFF777777;
            context.drawText(client.textRenderer, KEY_LABELS[i], slotX + 3, barY + 2, keyColor, true);

            String icon = unlocked ? String.valueOf(i + 1) : "X";
            int iconColor = unlocked ? 0xFFFFFFFF : 0xFF888888;
            int iconWidth = client.textRenderer.getWidth(icon);
            context.drawText(client.textRenderer, icon,
                    slotX + (SLOT_SIZE - iconWidth) / 2,
                    barY + (SLOT_SIZE - 8) / 2 + 1,
                    iconColor, true);

            if (unlocked && cooldown > 0.0F) {
                int overlayHeight = (int) ((SLOT_SIZE - 2) * cooldown);
                context.fill(slotX + 1, barY + 1, slotX + SLOT_SIZE - 1, barY + 1 + overlayHeight, 0xAA000000);
            }
        }

        // Control pips under the skill slots.
        int pipWidth = 2;
        int pipGap = 1;
        int pipsWidth = 20 * pipWidth + 19 * pipGap;
        int pipsX = (screenWidth - pipsWidth) / 2;
        int pipsY = barY + SLOT_SIZE + 4;
        int fillColor = control > 10 ? 0xFF55FF55 : control > 4 ? 0xFFFFD24A : 0xFFFF5555;
        for (int i = 0; i < 20; i++) {
            int pipX = pipsX + i * (pipWidth + pipGap);
            context.fill(pipX, pipsY, pipX + pipWidth, pipsY + 4, i < control ? fillColor : 0xFF333333);
        }

        String controlText = Text.translatable("hud.thinity.control", control, 20).getString();
        int controlX = screenWidth / 2 - client.textRenderer.getWidth(controlText) / 2;
        context.drawText(client.textRenderer, controlText, controlX, pipsY + 7, 0xFFCCCCCC, true);
    }

    private static int elementColor(String element) {
        return switch (element) {
            case "king_cobra" -> 0xFFFF7AFF;
            case "pharaoh" -> 0xFFFFD76A;
            case "blaze" -> 0xFFFF7A2A;
            case "jormungandr" -> 0xFF5FE08A;
            default -> 0xFF66CCFF;
        };
    }

    private static String elementName(String element) {
        return switch (element) {
            case "king_cobra" -> Text.translatable("element.thinity.king_cobra").getString();
            case "pharaoh" -> Text.translatable("element.thinity.pharaoh").getString();
            case "blaze" -> Text.translatable("element.thinity.blaze").getString();
            case "jormungandr" -> Text.translatable("element.thinity.jormungandr").getString();
            default -> element;
        };
    }
}
