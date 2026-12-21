package com.thinity.screen;

import com.thinity.item.ModItems;
import com.thinity.registry.ModScreenHandlers;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.book.RecipeBookCategory;
import net.minecraft.screen.AbstractFurnaceScreenHandler;
import net.minecraft.screen.PropertyDelegate;

/** Furnace GUI for the Sculk Furnace; accepts the special sculk input and custom fuels. */
public class SculkFurnaceScreenHandler extends AbstractFurnaceScreenHandler {

    public SculkFurnaceScreenHandler(int syncId, PlayerInventory playerInventory) {
        super(ModScreenHandlers.SCULK_FURNACE, RecipeType.SMELTING, RecipeBookCategory.FURNACE,
                syncId, playerInventory);
    }

    public SculkFurnaceScreenHandler(int syncId, PlayerInventory playerInventory,
                                     Inventory inventory, PropertyDelegate propertyDelegate) {
        super(ModScreenHandlers.SCULK_FURNACE, RecipeType.SMELTING, RecipeBookCategory.FURNACE,
                syncId, playerInventory, inventory, propertyDelegate);
    }

    @Override
    protected boolean isFuel(ItemStack stack) {
        return stack.isOf(Items.SCULK) || stack.isOf(Items.ECHO_SHARD);
    }

    @Override
    protected boolean isSmeltable(ItemStack stack) {
        return stack.isOf(Items.SCULK)
                || stack.isOf(ModItems.DIAMOND_INGOT)
                || super.isSmeltable(stack);
    }
}
