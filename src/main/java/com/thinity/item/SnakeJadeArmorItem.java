package com.thinity.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.World;

public class SnakeJadeArmorItem extends ArmorItem {

    public SnakeJadeArmorItem(ArmorMaterial material, Type type, Settings settings) {
        super(RegistryEntry.of(material), type, settings);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, world, entity, slot, selected);
        if (entity.age % 10 != 0) return;
        if (!(entity instanceof LivingEntity living)) return;
        if (!isFullSetWorn(living)) return;

        // 蛇玉全套：免疫中毒
        living.removeStatusEffect(StatusEffects.POISON);
    }

    public static boolean isFullSetWorn(LivingEntity entity) {
        return entity.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof SnakeJadeArmorItem
                && entity.getEquippedStack(EquipmentSlot.CHEST).getItem() instanceof SnakeJadeArmorItem
                && entity.getEquippedStack(EquipmentSlot.LEGS).getItem() instanceof SnakeJadeArmorItem
                && entity.getEquippedStack(EquipmentSlot.FEET).getItem() instanceof SnakeJadeArmorItem;
    }
}
