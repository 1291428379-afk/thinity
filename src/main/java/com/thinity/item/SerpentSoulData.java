package com.thinity.item;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

/** Persistent data stored on the serpent chestplate via the vanilla custom-data component. */
public final class SerpentSoulData {

    // Keys are namespaced to avoid clashing with custom data added by other mods.
    public static final String ELEMENT = "ThinitySoulElement";
    public static final String GROWTH = "ThinitySoulGrowth";
    public static final String CONTROL = "ThinitySoulControl";
    public static final String SLOTS = "ThinitySoulSlots";

    private SerpentSoulData() {
    }

    // Returns a copy so callers cannot mutate the component accidentally.
    public static NbtCompound get(ItemStack stack) {
        NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
        return component == null ? null : component.copyNbt();
    }

    public static boolean hasSoul(ItemStack stack) {
        NbtCompound nbt = get(stack);
        return nbt != null && !nbt.getString(ELEMENT).isEmpty();
    }

    public static String element(ItemStack stack) {
        NbtCompound nbt = get(stack);
        return nbt == null ? "" : nbt.getString(ELEMENT);
    }

    public static int growth(ItemStack stack) {
        NbtCompound nbt = get(stack);
        return nbt == null ? 0 : nbt.getInt(GROWTH);
    }

    public static int control(ItemStack stack) {
        NbtCompound nbt = get(stack);
        return nbt == null ? 0 : nbt.getInt(CONTROL);
    }

    public static int slots(ItemStack stack) {
        NbtCompound nbt = get(stack);
        return nbt == null ? 0 : Math.max(1, nbt.getInt(SLOTS));
    }

    // Writes all serpent fields in one component update to keep the item atomic.
    public static void set(ItemStack stack, String element, int growth, int control, int slots) {
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> {
            nbt.putString(ELEMENT, element);
            nbt.putInt(GROWTH, growth);
            nbt.putInt(CONTROL, control);
            nbt.putInt(SLOTS, slots);
        });
    }

    public static void update(ItemStack stack, int growth, int control, int slots) {
        set(stack, element(stack), growth, control, slots);
    }

    public static void clear(ItemStack stack) {
        stack.remove(DataComponentTypes.CUSTOM_DATA);
    }
}
