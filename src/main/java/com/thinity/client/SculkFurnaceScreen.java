package com.thinity.client;

import com.thinity.screen.SculkFurnaceScreenHandler;
import net.minecraft.client.gui.screen.ingame.AbstractFurnaceScreen;
import net.minecraft.client.gui.screen.recipebook.FurnaceRecipeBookScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Reuses the vanilla furnace art for the Sculk Furnace GUI. */
public class SculkFurnaceScreen extends AbstractFurnaceScreen<SculkFurnaceScreenHandler> {

    private static final Identifier TEXTURE = Identifier.ofVanilla("textures/gui/container/furnace.png");
    private static final Identifier LIT_PROGRESS = Identifier.ofVanilla("container/furnace/lit_progress");
    private static final Identifier BURN_PROGRESS = Identifier.ofVanilla("container/furnace/burn_progress");

    public SculkFurnaceScreen(SculkFurnaceScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, new FurnaceRecipeBookScreen(), inventory, title,
                TEXTURE, LIT_PROGRESS, BURN_PROGRESS);
    }
}
