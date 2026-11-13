package com.thinity.item;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.registry.entry.RegistryEntry;

/**
 * Crown helmet item. Armor stats live in ModArmorMaterials.CROWN; the visible crown
 * is drawn by CrownHelmetFeatureRenderer.
 */
public class CrownHelmetItem extends ArmorItem {

    public CrownHelmetItem(RegistryEntry<ArmorMaterial> material, Type type, Settings settings) {
        super(material, type, settings);
    }
}
