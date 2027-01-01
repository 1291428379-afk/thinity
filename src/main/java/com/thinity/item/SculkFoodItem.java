package com.thinity.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.UseAction;

import java.util.List;

/**
 * A Sculk-series food/drink item. Food stats and status effects come from
 * the vanilla FoodComponent set in the item settings; this class adds the
 * custom effect tooltip and, for the Echo Brew, the drinking animation.
 */
public class SculkFoodItem extends Item {

    private final boolean drink;
    private final List<String> tooltipKeys;

    public SculkFoodItem(Settings settings, boolean drink, String... tooltipKeys) {
        super(settings);
        this.drink = drink;
        this.tooltipKeys = List.of(tooltipKeys);
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return this.drink ? UseAction.DRINK : super.getUseAction(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        for (String key : this.tooltipKeys) {
            tooltip.add(Text.translatable(key).formatted(Formatting.GRAY));
        }
    }
}
