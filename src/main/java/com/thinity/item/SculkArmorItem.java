package com.thinity.item;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.registry.entry.RegistryEntry;

/** Sculk armor piece; a full set makes the wearer immune to Darkness. */
public class SculkArmorItem extends ArmorItem {

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public SculkArmorItem(ArmorMaterial material, ArmorItem.Type type, Item.Settings settings) {
        super(RegistryEntry.of(material), type, settings);
    }

    public static boolean isFullSetWorn(PlayerEntity player) {
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            if (!(player.getEquippedStack(slot).getItem() instanceof SculkArmorItem)) {
                return false;
            }
        }
        return true;
    }
}
