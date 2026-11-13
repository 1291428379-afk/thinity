package com.thinity.item;

import com.thinity.Thinity;
import com.thinity.registry.ModEntities;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {
    // 所有物品都只声明引用，不进行静态初始化
    public static Item SNAKE_JADE;
    public static ArmorItem SNAKE_JADE_HELMET;
    public static ArmorItem SNAKE_JADE_CHESTPLATE;
    public static ArmorItem SNAKE_JADE_LEGGINGS;
    public static ArmorItem SNAKE_JADE_BOOTS;
    public static CrownHelmetItem CROWN_HELMET;
    public static SpawnEggItem SNAKE_SPAWN_EGG;
    public static SpawnEggItem BLAZE_SERPENT_KING_SPAWN_EGG;
    public static SpawnEggItem KING_COBRA_SPAWN_EGG;
    public static SpawnEggItem KING_COBRA_HATCHLING_SPAWN_EGG;
    public static SpawnEggItem BLAZE_SERPENT_HATCHLING_SPAWN_EGG;

    public static void registerAll() {
        Thinity.LOGGER.info("注册模组物品...");

        // 蛇玉：蛇玉矿的掉落物，也是蛇玉护甲的修复材料
        SNAKE_JADE = register("snake_jade",
                new Item(new Item.Settings()));

        // 蛇玉护甲
        SNAKE_JADE_HELMET = register("snake_jade_helmet",
                new SnakeJadeArmorItem(ModArmorMaterials.SNAKE_JADE,
                        ArmorItem.Type.HELMET, new Item.Settings()));

        SNAKE_JADE_CHESTPLATE = register("snake_jade_chestplate",
                new SnakeJadeArmorItem(ModArmorMaterials.SNAKE_JADE,
                        ArmorItem.Type.CHESTPLATE, new Item.Settings()));

        SNAKE_JADE_LEGGINGS = register("snake_jade_leggings",
                new SnakeJadeArmorItem(ModArmorMaterials.SNAKE_JADE,
                        ArmorItem.Type.LEGGINGS, new Item.Settings()));

        SNAKE_JADE_BOOTS = register("snake_jade_boots",
                new SnakeJadeArmorItem(ModArmorMaterials.SNAKE_JADE,
                        ArmorItem.Type.BOOTS, new Item.Settings()));

        // 皇冠头盔：5 点护甲，戴在头上
        CROWN_HELMET = register("crown_helmet",
                new CrownHelmetItem(net.minecraft.registry.entry.RegistryEntry.of(ModArmorMaterials.CROWN),
                        ArmorItem.Type.HELMET, new Item.Settings().maxDamage(500)));

        // 注册刷怪蛋
        SNAKE_SPAWN_EGG = register("snake_spawn_egg",
                new SpawnEggItem(ModEntities.SNAKE, 0xFFFFFFFF, 0xFFFFFFFF,
                        new Item.Settings()));

        BLAZE_SERPENT_KING_SPAWN_EGG = register("blaze_serpent_king_spawn_egg",
                new SpawnEggItem(ModEntities.BLAZE_SERPENT_KING, 0xFFFFFFFF, 0xFFFFFFFF,
                        new Item.Settings()));

        KING_COBRA_SPAWN_EGG = register("king_cobra_spawn_egg",
                new SpawnEggItem(ModEntities.KING_COBRA, 0xFFFFFFFF, 0xFFFFFFFF,
                        new Item.Settings()));

        KING_COBRA_HATCHLING_SPAWN_EGG = register("king_cobra_hatchling_spawn_egg",
                new SpawnEggItem(ModEntities.KING_COBRA_HATCHLING, 0xFFFFFFFF, 0xFFFFFFFF,
                        new Item.Settings()));

        BLAZE_SERPENT_HATCHLING_SPAWN_EGG = register("blaze_serpent_hatchling_spawn_egg",
                new SpawnEggItem(ModEntities.BLAZE_SERPENT_HATCHLING, 0xFFFFFFFF, 0xFFFFFFFF,
                        new Item.Settings()));

        // 添加到创造模式物品栏
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            entries.add(SNAKE_JADE);
        });

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.add(SNAKE_JADE_HELMET);
            entries.add(SNAKE_JADE_CHESTPLATE);
            entries.add(SNAKE_JADE_LEGGINGS);
            entries.add(SNAKE_JADE_BOOTS);
            entries.add(CROWN_HELMET);
        });

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> {
            entries.add(SNAKE_SPAWN_EGG);
            entries.add(BLAZE_SERPENT_KING_SPAWN_EGG);
            entries.add(KING_COBRA_SPAWN_EGG);
            entries.add(KING_COBRA_HATCHLING_SPAWN_EGG);
            entries.add(BLAZE_SERPENT_HATCHLING_SPAWN_EGG);
        });

        Thinity.LOGGER.info("物品注册完成！");
    }

    private static <T extends Item> T register(String name, T item) {
        return Registry.register(Registries.ITEM,
                Identifier.of(Thinity.MOD_ID, name), item);
    }
}