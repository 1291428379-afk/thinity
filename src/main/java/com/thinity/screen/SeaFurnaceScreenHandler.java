package com.thinity.screen;

import com.thinity.block.ModBlocks;
import com.thinity.registry.ModScreenHandlers;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.book.RecipeBookCategory;
import net.minecraft.screen.AbstractFurnaceScreenHandler;
import net.minecraft.screen.PropertyDelegate;

/**
 * Furnace GUI for the Sea Furnace. The vanilla furnace fuel slot delegates its
 * validation to {@link #isFuel(ItemStack)}, so overriding it lets Water Buckets
 * enter the fuel slot without registering them as a global vanilla fuel.
 */
public class SeaFurnaceScreenHandler extends AbstractFurnaceScreenHandler {

    public SeaFurnaceScreenHandler(int syncId, PlayerInventory playerInventory) {
        super(ModScreenHandlers.SEA_FURNACE, RecipeType.SMELTING, RecipeBookCategory.FURNACE,
                syncId, playerInventory);
    }

    public SeaFurnaceScreenHandler(int syncId, PlayerInventory playerInventory,
                                   Inventory inventory, PropertyDelegate propertyDelegate) {
        super(ModScreenHandlers.SEA_FURNACE, RecipeType.SMELTING, RecipeBookCategory.FURNACE,
                syncId, playerInventory, inventory, propertyDelegate);
    }

    @Override
    protected boolean isFuel(ItemStack stack) {
        return stack.isOf(Items.WATER_BUCKET);
    }

    @Override
    protected boolean isSmeltable(ItemStack stack) {
        return stack.isOf(ModBlocks.WATER_ORE.asItem());
    }
}
