package com.thinity.item;

import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;

import java.util.List;

/** Snake jade chestplate that can contain one captured baby snake. */
public class SerpentChestplateItem extends SnakeJadeArmorItem {

    public SerpentChestplateItem(ArmorMaterial material, Type type, Settings settings) {
        super(material, type, settings);
    }

    // Tooltip is the only UI hint on the item itself; the HUD shows live combat state.
    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
        NbtCompound nbt = SerpentSoulData.get(stack);
        if (nbt == null || nbt.getString(SerpentSoulData.ELEMENT).isEmpty()) {
            tooltip.add(Text.translatable("tooltip.thinity.serpent_chestplate.empty"));
            return;
        }
        tooltip.add(Text.translatable("tooltip.thinity.serpent_chestplate.element", nbt.getString(SerpentSoulData.ELEMENT)));
        tooltip.add(Text.translatable("tooltip.thinity.serpent_chestplate.control",
                nbt.getInt(SerpentSoulData.CONTROL), 20));
        tooltip.add(Text.translatable("tooltip.thinity.serpent_chestplate.slots",
                nbt.getInt(SerpentSoulData.SLOTS), 3));
    }
}
