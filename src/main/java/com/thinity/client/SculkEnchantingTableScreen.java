package com.thinity.client;

import com.thinity.screen.SculkEnchantingTableScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Sculk Enchanting Table screen: vanilla enchanting-table background with the
 * three vanilla option rows covered by five tier buttons (II-VI).
 */
public class SculkEnchantingTableScreen extends HandledScreen<SculkEnchantingTableScreenHandler> {

    private static final Identifier TEXTURE =
            Identifier.ofVanilla("textures/gui/container/enchanting_table.png");

    public SculkEnchantingTableScreen(SculkEnchantingTableScreenHandler handler,
                                      PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 176;
        this.backgroundHeight = 166;
        this.playerInventoryTitleX = 8;
        this.playerInventoryTitleY = 72;
    }

    @Override
    protected void init() {
        super.init();
        for (int tier = 0; tier < SculkEnchantingTableScreenHandler.TIER_COUNT; tier++) {
            int target = SculkEnchantingTableScreenHandler.targetLevel(tier);
            int xpCost = SculkEnchantingTableScreenHandler.xpCost(tier);
            int echoCost = SculkEnchantingTableScreenHandler.echoCost(tier);
            Text label = Text.translatable("screen.thinity.sculk_enchanting_table.option",
                    Text.translatable("enchantment.level." + target), xpCost, echoCost);
            final int buttonId = tier;
            this.addDrawableChild(ButtonWidget.builder(label, button -> {
                if (this.client != null && this.client.interactionManager != null) {
                    this.client.interactionManager.clickButton(this.handler.syncId, buttonId);
                }
            }).dimensions(this.x + 60, this.y + 12 + tier * 14, 108, 13).build());
        }
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int i = this.x;
        int j = this.y;
        context.drawTexture(TEXTURE, i, j, 0, 0, this.backgroundWidth, this.backgroundHeight);

        // Cover the three vanilla option rows and the lapis slot.
        context.fill(i + 57, j + 10, i + 171, j + 81, 0xFF0C1618);
        context.fill(i + 33, j + 45, i + 53, j + 66, 0xFF0C1618);

        // Echo Shard indicator (count taken from the player's inventory).
        context.drawItem(new ItemStack(Items.ECHO_SHARD), i + 35, j + 47);
        int shards = this.client != null && this.client.player != null
                ? SculkEnchantingTableScreenHandler.countEchoShards(this.client.player) : 0;
        context.drawText(this.textRenderer, Text.literal("×" + shards), i + 35, j + 34, 0xFF8FF5E2, false);

        // The vanilla background does not draw a title itself.
        context.drawText(this.textRenderer, this.title, i + 8, j + 6, 0xFFE6FFF9, false);
    }
}
