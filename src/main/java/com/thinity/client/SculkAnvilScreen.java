package com.thinity.client;

import com.thinity.screen.SculkAnvilScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.AnvilScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;

/**
 * Vanilla anvil screen plus:
 * - the extra Sculk Experience slot (left of the first input),
 * - a cost display that never shows "Too Expensive!",
 * - a small Sculk Experience requirement label.
 */
public class SculkAnvilScreen extends AnvilScreen {

    public SculkAnvilScreen(SculkAnvilScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        super.drawBackground(context, delta, mouseX, mouseY);
        int i = this.x;
        int j = this.y;

        // Frame for the extra Sculk Experience slot at (8, 47).
        context.fill(i + 7, j + 46, i + 25, j + 64, 0xFF373737);
        context.fill(i + 8, j + 47, i + 24, j + 63, 0xFF8B8B8B);
        context.fill(i + 9, j + 48, i + 23, j + 62, 0xFF1E1E1E);

        SculkAnvilScreenHandler handler = (SculkAnvilScreenHandler) this.handler;
        Text label;
        int color;
        int need = handler.getNewSixCount();
        if (need > 0) {
            label = Text.translatable("screen.thinity.sculk_anvil.need_experience", need);
            color = handler.isSculkExperienceReady() ? 0xFF80FF80 : 0xFFFF5555;
        } else {
            label = Text.translatable("screen.thinity.sculk_anvil.sculk_experience");
            color = 0xFF8FF5E2;
        }
        context.drawText(this.textRenderer, label, i + 8, j + 36, color, false);
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        // Same titles as HandledScreen would draw, without the Too Expensive text.
        context.drawText(this.textRenderer, this.title, this.titleX, this.titleY, 4210752, false);
        context.drawText(this.textRenderer, this.playerInventoryTitle,
                this.playerInventoryTitleX, this.playerInventoryTitleY, 4210752, false);

        int cost = this.handler.getLevelCost();
        if (cost > 0) {
            boolean canAfford = this.client == null || this.client.player == null
                    || this.client.player.getAbilities().creativeMode
                    || this.client.player.experienceLevel >= cost;
            int color = canAfford ? 8453920 : 0xFF5555;
            Text costText = Text.translatable("container.repair.cost", cost);
            int right = this.x + this.backgroundWidth - 8;
            int left = right - this.textRenderer.getWidth(costText) - 2;
            context.fill(left - 2, this.y + 67, right, this.y + 79, 1325400064);
            context.drawTextWithShadow(this.textRenderer, costText, left, this.y + 69, color);
        }
    }
}
