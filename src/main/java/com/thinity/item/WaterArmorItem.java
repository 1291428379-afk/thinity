package com.thinity.item;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.registry.entry.RegistryEntry;

/**
 * Water armor. The full-set fire reaction is handled by WaterArmorEvents.
 */
public class WaterArmorItem extends ArmorItem {

    public WaterArmorItem(ArmorMaterial material, Type type, Settings settings) {
        super(RegistryEntry.of(material), type, settings);
    }

    public static boolean isFullSetWorn(LivingEntity entity) {
        return entity.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof WaterArmorItem
                && entity.getEquippedStack(EquipmentSlot.CHEST).getItem() instanceof WaterArmorItem
                && entity.getEquippedStack(EquipmentSlot.LEGS).getItem() instanceof WaterArmorItem
                && entity.getEquippedStack(EquipmentSlot.FEET).getItem() instanceof WaterArmorItem;
    }
}
