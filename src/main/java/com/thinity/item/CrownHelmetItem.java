package com.thinity.item;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.registry.entry.RegistryEntry;

/**
 * 皇冠头盔：护甲值 5。
 * 头顶的立体皇冠由客户端 CrownHelmetFeatureRenderer 渲染，
 * 这个类只负责物品/护甲本身。
 */
public class CrownHelmetItem extends ArmorItem {

    public CrownHelmetItem(RegistryEntry<ArmorMaterial> material, Type type, Settings settings) {
        super(material, type, settings);
    }
}
