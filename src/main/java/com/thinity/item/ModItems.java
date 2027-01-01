package com.thinity.item;

import com.thinity.Thinity;
import com.thinity.block.ModBlocks;
import com.thinity.registry.ModEntities;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.*;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.component.type.WrittenBookContentComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.text.RawFilteredPair;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

/**
 * Item registry. Snake jade is both the ore drop and the armor repair material; the
 * crown is a standalone helmet with its own feature renderer.
 */
public class ModItems {

    public static Item SNAKE_JADE;
    public static Item WATER_INGOT;
    public static Item DIAMOND_INGOT;
    public static Item SCULK_INGOT;
    public static Item SCULK_EXPERIENCE;
    public static ArmorItem WATER_HELMET;
    public static ArmorItem WATER_CHESTPLATE;
    public static ArmorItem WATER_LEGGINGS;
    public static ArmorItem WATER_BOOTS;
    public static SculkArmorItem SCULK_HELMET;
    public static SculkArmorItem SCULK_CHESTPLATE;
    public static SculkArmorItem SCULK_LEGGINGS;
    public static SculkArmorItem SCULK_BOOTS;
    public static SwordItem SCULK_SWORD;
    public static SculkBoneBowItem SCULK_BONE_BOW;
    public static SculkScepterItem SCULK_SCEPTER;
    public static SculkFoodItem SCULK_BERRIES;
    public static SculkFoodItem SCULK_STEW;
    public static SculkFoodItem SCULK_PIE;
    public static SculkFoodItem SCULK_ROAST;
    public static SculkFoodItem SCULK_ECHO_BREW;
    public static PickaxeItem SCULK_PICKAXE;
    public static AxeItem SCULK_AXE;
    public static ShovelItem SCULK_SHOVEL;
    public static HoeItem SCULK_HOE;
    public static WrittenBookItem SNAKE_GUIDE;
    public static SmithingTemplateItem SNAKE_JADE_SMITHING_TEMPLATE;
    public static SmithingTemplateItem WATER_SMITHING_TEMPLATE;
    public static ArmorItem SNAKE_JADE_HELMET;
    public static ArmorItem SNAKE_JADE_CHESTPLATE;
    public static SerpentStoneItem GROWTH_STONE;
    public static SerpentStoneItem DELAY_STONE;
    public static ArmorItem SNAKE_JADE_LEGGINGS;
    public static ArmorItem SNAKE_JADE_BOOTS;
    public static CrownHelmetItem CROWN_HELMET;
    public static SpawnEggItem SNAKE_SPAWN_EGG;
    public static SnakeEggItem KING_COBRA_EGG;
    public static SnakeEggItem BLAZE_SERPENT_EGG;
    public static SnakeEggItem PHARAOH_SERPENT_EGG;
    public static SnakeEggItem JORMUNGANDR_EGG;
    public static SpawnEggItem BLAZE_SERPENT_KING_SPAWN_EGG;
    public static SpawnEggItem KING_COBRA_SPAWN_EGG;
    public static SpawnEggItem PHARAOH_SERPENT_SPAWN_EGG;
    public static SpawnEggItem JORMUNGANDR_SPAWN_EGG;
    public static SpawnEggItem KING_COBRA_HATCHLING_SPAWN_EGG;
    public static SpawnEggItem BLAZE_SERPENT_HATCHLING_SPAWN_EGG;
    public static SpawnEggItem PHARAOH_SERPENT_HATCHLING_SPAWN_EGG;
    public static SpawnEggItem JORMUNGANDR_HATCHLING_SPAWN_EGG;
    public static SpawnEggItem SCULK_VILLAGER_SPAWN_EGG;
    public static SpawnEggItem SCULK_SNAKE_SPAWN_EGG;
    public static SpawnEggItem SCULK_BAT_SPAWN_EGG;
    public static SpawnEggItem SCULK_CRAWLER_SPAWN_EGG;
    public static SpawnEggItem SCULK_SPIDER_SPAWN_EGG;
    public static SpawnEggItem GALE_SERPENT_SPAWN_EGG;
    public static SpawnEggItem AMETHYST_SCARAB_SPAWN_EGG;
    public static SpawnEggItem BLIGHTCAP_SLIME_SPAWN_EGG;
    public static WardenHeadItem WARDEN_HEAD;
    public static Item PHARAOH_GOLDEN_CROWN;
    public static Item WORLD_SERPENT_SCALE;
    public static Item KING_COBRA_VENOM_SAC;
    public static Item BLAZE_SERPENT_REVERSE_SCALE;
    public static Item QUETZALCOATL_PLUME;
    public static SpawnEggItem QUETZALCOATL_SPAWN_EGG;

    public static void registerAll() {

        // Ore drop and repair material for the snake jade armor.
        SNAKE_JADE = register("snake_jade",
                new Item(new Item.Settings()));

        WATER_INGOT = register("water_ingot",
                new Item(new Item.Settings()));

        DIAMOND_INGOT = register("diamond_ingot",
                new Item(new Item.Settings()));

        SCULK_INGOT = register("sculk_ingot",
                new Item(new Item.Settings()));

        SCULK_EXPERIENCE = register("sculk_experience",
                new Item(new Item.Settings().maxCount(16)));

        WrittenBookContentComponent guideContent = new WrittenBookContentComponent(
                RawFilteredPair.of("Snake Realm Guide"),
                "Thinity",
                0,
                List.of(
                        RawFilteredPair.of(Text.translatable("book.thinity.snake_guide.page1")),
                        RawFilteredPair.of(Text.translatable("book.thinity.snake_guide.page2")),
                        RawFilteredPair.of(Text.translatable("book.thinity.snake_guide.page3")),
                        RawFilteredPair.of(Text.translatable("book.thinity.snake_guide.page4")),
                        RawFilteredPair.of(Text.translatable("book.thinity.snake_guide.page5")),
                        RawFilteredPair.of(Text.translatable("book.thinity.snake_guide.page6")),
                        RawFilteredPair.of(Text.translatable("book.thinity.snake_guide.page7")),
                        RawFilteredPair.of(Text.translatable("book.thinity.snake_guide.page8")),
                        RawFilteredPair.of(Text.translatable("book.thinity.snake_guide.page9")),
                        RawFilteredPair.of(Text.translatable("book.thinity.snake_guide.page10")),
                        RawFilteredPair.of(Text.translatable("book.thinity.snake_guide.page11")),
                        RawFilteredPair.of(Text.translatable("book.thinity.snake_guide.page12")),
                        RawFilteredPair.of(Text.translatable("book.thinity.snake_guide.page13")),
                        RawFilteredPair.of(Text.translatable("book.thinity.snake_guide.page14")),
                        RawFilteredPair.of(Text.translatable("book.thinity.snake_guide.page15")),
                        RawFilteredPair.of(Text.translatable("book.thinity.snake_guide.page16")),
                        RawFilteredPair.of(Text.translatable("book.thinity.snake_guide.page17"))
                ),
                true
        );
        SNAKE_GUIDE = register("snake_guide",
                new WrittenBookItem(new Item.Settings()
                        .component(DataComponentTypes.WRITTEN_BOOK_CONTENT, guideContent)));

        SNAKE_JADE_SMITHING_TEMPLATE = register("snake_jade_smithing_template",
                new SmithingTemplateItem(
                        Text.translatable("item.thinity.snake_jade_smithing_template.applies_to"),
                        Text.translatable("item.thinity.snake_jade_smithing_template.ingredients"),
                        Text.translatable("item.thinity.snake_jade_smithing_template"),
                        Text.translatable("item.thinity.snake_jade_smithing_template.base_slot_description"),
                        Text.translatable("item.thinity.snake_jade_smithing_template.additions_slot_description"),
                        List.of(
                                Identifier.of("minecraft", "item/empty_armor_slot_helmet"),
                                Identifier.of("minecraft", "item/empty_armor_slot_chestplate"),
                                Identifier.of("minecraft", "item/empty_armor_slot_leggings"),
                                Identifier.of("minecraft", "item/empty_armor_slot_boots")
                        ),
                        List.of(
                                Identifier.of("minecraft", "item/empty_slot_diamond"),
                                Identifier.of("minecraft", "item/empty_slot_emerald")
                        )
                ));

        WATER_SMITHING_TEMPLATE = register("water_smithing_template",
                new SmithingTemplateItem(
                        Text.translatable("item.thinity.water_smithing_template.applies_to"),
                        Text.translatable("item.thinity.water_smithing_template.ingredients"),
                        Text.translatable("item.thinity.water_smithing_template"),
                        Text.translatable("item.thinity.water_smithing_template.base_slot_description"),
                        Text.translatable("item.thinity.water_smithing_template.additions_slot_description"),
                        List.of(
                                Identifier.of("minecraft", "item/empty_armor_slot_helmet"),
                                Identifier.of("minecraft", "item/empty_armor_slot_chestplate"),
                                Identifier.of("minecraft", "item/empty_armor_slot_leggings"),
                                Identifier.of("minecraft", "item/empty_armor_slot_boots")
                        ),
                        List.of(
                                Identifier.of("minecraft", "item/empty_slot_ingot")
                        )
                ));

        // Four-piece set; a full set removes poison. The helmet uses the plain
        // snake jade armor layer; the 3D helmet renderer lives on the helmet-3d branch.
        SNAKE_JADE_HELMET = register("snake_jade_helmet",
                new SnakeJadeArmorItem(ModArmorMaterials.SNAKE_JADE,
                        ArmorItem.Type.HELMET, new Item.Settings().maxCount(1)));

        SNAKE_JADE_CHESTPLATE = register("snake_jade_chestplate",
                new SerpentChestplateItem(ModArmorMaterials.SNAKE_JADE,
                        ArmorItem.Type.CHESTPLATE, new Item.Settings().maxCount(1)));

        SNAKE_JADE_LEGGINGS = register("snake_jade_leggings",
                new SnakeJadeArmorItem(ModArmorMaterials.SNAKE_JADE,
                        ArmorItem.Type.LEGGINGS, new Item.Settings().maxCount(1)));

        SNAKE_JADE_BOOTS = register("snake_jade_boots",
                new SnakeJadeArmorItem(ModArmorMaterials.SNAKE_JADE,
                        ArmorItem.Type.BOOTS, new Item.Settings().maxCount(1)));

        WATER_HELMET = register("water_helmet",
                new WaterArmorItem(ModArmorMaterials.WATER,
                        ArmorItem.Type.HELMET,
                        new Item.Settings().maxDamage(ArmorItem.Type.HELMET.getMaxDamage(25))));
        WATER_CHESTPLATE = register("water_chestplate",
                new WaterArmorItem(ModArmorMaterials.WATER,
                        ArmorItem.Type.CHESTPLATE,
                        new Item.Settings().maxDamage(ArmorItem.Type.CHESTPLATE.getMaxDamage(25))));
        WATER_LEGGINGS = register("water_leggings",
                new WaterArmorItem(ModArmorMaterials.WATER,
                        ArmorItem.Type.LEGGINGS,
                        new Item.Settings().maxDamage(ArmorItem.Type.LEGGINGS.getMaxDamage(25))));
        WATER_BOOTS = register("water_boots",
                new WaterArmorItem(ModArmorMaterials.WATER,
                        ArmorItem.Type.BOOTS,
                        new Item.Settings().maxDamage(ArmorItem.Type.BOOTS.getMaxDamage(25))));

        SCULK_HELMET = register("sculk_helmet",
                new SculkArmorItem(ModArmorMaterials.SCULK, ArmorItem.Type.HELMET,
                        new Item.Settings().maxDamage(ArmorItem.Type.HELMET.getMaxDamage(40))));
        SCULK_CHESTPLATE = register("sculk_chestplate",
                new SculkArmorItem(ModArmorMaterials.SCULK, ArmorItem.Type.CHESTPLATE,
                        new Item.Settings().maxDamage(ArmorItem.Type.CHESTPLATE.getMaxDamage(40))));
        SCULK_LEGGINGS = register("sculk_leggings",
                new SculkArmorItem(ModArmorMaterials.SCULK, ArmorItem.Type.LEGGINGS,
                        new Item.Settings().maxDamage(ArmorItem.Type.LEGGINGS.getMaxDamage(40))));
        SCULK_BOOTS = register("sculk_boots",
                new SculkArmorItem(ModArmorMaterials.SCULK, ArmorItem.Type.BOOTS,
                        new Item.Settings().maxDamage(ArmorItem.Type.BOOTS.getMaxDamage(40))));

        SCULK_SWORD = register("sculk_sword",
                new SwordItem(ModToolMaterials.SCULK, new Item.Settings()));
        SCULK_BONE_BOW = register("sculk_bone_bow",
                new SculkBoneBowItem(new Item.Settings()
                        .maxDamage(SculkBoneBowItem.DURABILITY)
                        .maxCount(1)));
        SCULK_SCEPTER = register("sculk_scepter",
                new SculkScepterItem(new Item.Settings().maxCount(1)));

        // Sculk food series. Effects are applied by the vanilla FoodComponent
        // when consumed; the tooltips below mirror the same durations.
        FoodComponent berriesFood = new FoodComponent.Builder()
                .nutrition(2)
                .saturationModifier(0.3F)
                .snack()
                .statusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400), 1.0F)
                .build();
        SCULK_BERRIES = register("sculk_berries",
                new SculkFoodItem(new Item.Settings().food(berriesFood), false,
                        "item.thinity.sculk_berries.tooltip"));

        FoodComponent stewFood = new FoodComponent.Builder()
                .nutrition(7)
                .saturationModifier(0.8F)
                .statusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 120), 1.0F)
                .statusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1200), 1.0F)
                .usingConvertsTo(Items.BOWL)
                .build();
        SCULK_STEW = register("sculk_stew",
                new SculkFoodItem(new Item.Settings().food(stewFood).maxCount(1)
                        .recipeRemainder(Items.BOWL), false,
                        "item.thinity.sculk_stew.tooltip"));

        FoodComponent pieFood = new FoodComponent.Builder()
                .nutrition(8)
                .saturationModifier(1.0F)
                .statusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 160), 1.0F)
                .statusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 600), 1.0F)
                .build();
        SCULK_PIE = register("sculk_pie",
                new SculkFoodItem(new Item.Settings().food(pieFood), false,
                        "item.thinity.sculk_pie.tooltip"));

        FoodComponent roastFood = new FoodComponent.Builder()
                .nutrition(8)
                .saturationModifier(1.0F)
                .statusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 400), 1.0F)
                .statusEffect(new StatusEffectInstance(StatusEffects.SPEED, 300), 1.0F)
                .build();
        SCULK_ROAST = register("sculk_roast",
                new SculkFoodItem(new Item.Settings().food(roastFood), false,
                        "item.thinity.sculk_roast.tooltip"));

        FoodComponent echoBrewFood = new FoodComponent.Builder()
                .nutrition(1)
                .saturationModifier(0.2F)
                .alwaysEdible()
                .statusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1200), 1.0F)
                .statusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 120), 1.0F)
                .statusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 400), 1.0F)
                .usingConvertsTo(Items.GLASS_BOTTLE)
                .build();
        SCULK_ECHO_BREW = register("sculk_echo_brew",
                new SculkFoodItem(new Item.Settings().food(echoBrewFood).maxCount(16)
                        .recipeRemainder(Items.GLASS_BOTTLE), true,
                        "item.thinity.sculk_echo_brew.tooltip",
                        "item.thinity.sculk_echo_brew.tooltip2"));
        SCULK_PICKAXE = register("sculk_pickaxe",
                new PickaxeItem(ModToolMaterials.SCULK, new Item.Settings()));
        SCULK_AXE = register("sculk_axe",
                new AxeItem(ModToolMaterials.SCULK, new Item.Settings()));
        SCULK_SHOVEL = register("sculk_shovel",
                new ShovelItem(ModToolMaterials.SCULK, new Item.Settings()));
        SCULK_HOE = register("sculk_hoe",
                new HoeItem(ModToolMaterials.SCULK, new Item.Settings()));

        // Standalone helmet; the visible crown is rendered as a player feature.
        CROWN_HELMET = register("crown_helmet",
                new CrownHelmetItem(net.minecraft.registry.entry.RegistryEntry.of(ModArmorMaterials.CROWN),
                        ArmorItem.Type.HELMET, new Item.Settings().maxDamage(500)));

        KING_COBRA_EGG = register("king_cobra_egg",
                new SnakeEggItem(ModEntities.KING_COBRA_HATCHLING, new Item.Settings()));

        BLAZE_SERPENT_EGG = register("blaze_serpent_egg",
                new SnakeEggItem(ModEntities.BLAZE_SERPENT_HATCHLING, new Item.Settings()));

        PHARAOH_SERPENT_EGG = register("pharaoh_serpent_egg",
                new SnakeEggItem(ModEntities.PHARAOH_SERPENT_HATCHLING, new Item.Settings()));

        JORMUNGANDR_EGG = register("jormungandr_egg",
                new SnakeEggItem(ModEntities.JORMUNGANDR_HATCHLING, new Item.Settings()));

        // Altar trophies; the four boss trophies unlock the Quetzalcoatl ritual
        // at the Snake Realm sky temple.
        PHARAOH_GOLDEN_CROWN = register("pharaoh_golden_crown",
                new Item(new Item.Settings()));

        WORLD_SERPENT_SCALE = register("world_serpent_scale",
                new Item(new Item.Settings()));

        KING_COBRA_VENOM_SAC = register("king_cobra_venom_sac",
                new Item(new Item.Settings()));

        BLAZE_SERPENT_REVERSE_SCALE = register("blaze_serpent_reverse_scale",
                new Item(new Item.Settings()));

        // Final boss trophy; also the memento of the completed 5-boss main line.
        QUETZALCOATL_PLUME = register("quetzalcoatl_plume",
                new Item(new Item.Settings()));

        GROWTH_STONE = register("growth_stone",
                new SerpentStoneItem(SerpentStoneItem.Kind.GROWTH, new Item.Settings()));

        DELAY_STONE = register("delay_stone",
                new SerpentStoneItem(SerpentStoneItem.Kind.DELAY, new Item.Settings()));

        // Spawn eggs mirror the entity registry.
        SNAKE_SPAWN_EGG = register("snake_spawn_egg",
                new SpawnEggItem(ModEntities.SNAKE, 0xFFFFFFFF, 0xFFFFFFFF,
                        new Item.Settings()));

        BLAZE_SERPENT_KING_SPAWN_EGG = register("blaze_serpent_king_spawn_egg",
                new SpawnEggItem(ModEntities.BLAZE_SERPENT_KING, 0xFFFFFFFF, 0xFFFFFFFF,
                        new Item.Settings()));

        KING_COBRA_SPAWN_EGG = register("king_cobra_spawn_egg",
                new SpawnEggItem(ModEntities.KING_COBRA, 0xFFFFFFFF, 0xFFFFFFFF,
                        new Item.Settings()));

        PHARAOH_SERPENT_SPAWN_EGG = register("pharaoh_serpent_spawn_egg",
                new SpawnEggItem(ModEntities.PHARAOH_SERPENT, 0xFF2A1A4A, 0xFFD4AF37,
                        new Item.Settings()));

        PHARAOH_SERPENT_HATCHLING_SPAWN_EGG = register("pharaoh_serpent_hatchling_spawn_egg",
                new SpawnEggItem(ModEntities.PHARAOH_SERPENT_HATCHLING, 0xFF2A1A4A, 0xFFB8860B,
                        new Item.Settings()));

        JORMUNGANDR_SPAWN_EGG = register("jormungandr_spawn_egg",
                new SpawnEggItem(ModEntities.JORMUNGANDR, 0xFF120A1E, 0xFF5B2C8C,
                        new Item.Settings()));

        QUETZALCOATL_SPAWN_EGG = register("quetzalcoatl_spawn_egg",
                new SpawnEggItem(ModEntities.QUETZALCOATL, 0xFFF2E6B0, 0xFF2FAF8F,
                        new Item.Settings()));

        JORMUNGANDR_HATCHLING_SPAWN_EGG = register("jormungandr_hatchling_spawn_egg",
                new SpawnEggItem(ModEntities.JORMUNGANDR_HATCHLING, 0xFF120A1E, 0xFF7A4BB5,
                        new Item.Settings()));

        KING_COBRA_HATCHLING_SPAWN_EGG = register("king_cobra_hatchling_spawn_egg",
                new SpawnEggItem(ModEntities.KING_COBRA_HATCHLING, 0xFFFFFFFF, 0xFFFFFFFF,
                        new Item.Settings()));

        BLAZE_SERPENT_HATCHLING_SPAWN_EGG = register("blaze_serpent_hatchling_spawn_egg",
                new SpawnEggItem(ModEntities.BLAZE_SERPENT_HATCHLING, 0xFFFFFFFF, 0xFFFFFFFF,
                        new Item.Settings()));

        SCULK_VILLAGER_SPAWN_EGG = register("sculk_villager_spawn_egg",
                new SpawnEggItem(ModEntities.SCULK_VILLAGER, 0xFF0B2428, 0xFF4DE0C8,
                        new Item.Settings()));

        SCULK_SNAKE_SPAWN_EGG = register("sculk_snake_spawn_egg",
                new SpawnEggItem(ModEntities.SCULK_SNAKE, 0xFF0B2428, 0xFF6DF2D8,
                        new Item.Settings()));

        SCULK_BAT_SPAWN_EGG = register("sculk_bat_spawn_egg",
                new SpawnEggItem(ModEntities.SCULK_BAT, 0xFF0B2428, 0xFF8CF5E6,
                        new Item.Settings()));

        SCULK_CRAWLER_SPAWN_EGG = register("sculk_crawler_spawn_egg",
                new SpawnEggItem(ModEntities.SCULK_CRAWLER, 0xFF0B2428, 0xFF5AD9C9,
                        new Item.Settings()));

        SCULK_SPIDER_SPAWN_EGG = register("sculk_spider_spawn_egg",
                new SpawnEggItem(ModEntities.SCULK_SPIDER, 0xFF0B2428, 0xFF3FC9BE,
                        new Item.Settings()));

        GALE_SERPENT_SPAWN_EGG = register("gale_serpent_spawn_egg",
                new SpawnEggItem(ModEntities.GALE_SERPENT, 0xFFE8FAF3, 0xFF7BE0D2,
                        new Item.Settings()));

        AMETHYST_SCARAB_SPAWN_EGG = register("amethyst_scarab_spawn_egg",
                new SpawnEggItem(ModEntities.AMETHYST_SCARAB, 0xFF2A1840, 0xFFE1AEFF,
                        new Item.Settings()));

        BLIGHTCAP_SLIME_SPAWN_EGG = register("blightcap_slime_spawn_egg",
                new SpawnEggItem(ModEntities.BLIGHTCAP_SLIME, 0xFF0E2E2A, 0xFF89E8C8,
                        new Item.Settings()));

        WARDEN_HEAD = register("warden_head",
                new WardenHeadItem(ModBlocks.WARDEN_HEAD, new Item.Settings()));

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            entries.add(SNAKE_JADE);
            entries.add(WATER_INGOT);
            entries.add(DIAMOND_INGOT);
            entries.add(SCULK_INGOT);
            entries.add(SCULK_EXPERIENCE);
            entries.add(SNAKE_JADE_SMITHING_TEMPLATE);
            entries.add(WATER_SMITHING_TEMPLATE);
            entries.add(GROWTH_STONE);
            entries.add(DELAY_STONE);
            entries.add(PHARAOH_GOLDEN_CROWN);
            entries.add(WORLD_SERPENT_SCALE);
            entries.add(KING_COBRA_VENOM_SAC);
            entries.add(BLAZE_SERPENT_REVERSE_SCALE);
            entries.add(QUETZALCOATL_PLUME);
        });

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(SNAKE_GUIDE);
            entries.add(SCULK_PICKAXE);
            entries.add(SCULK_AXE);
            entries.add(SCULK_SHOVEL);
            entries.add(SCULK_HOE);
        });

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.add(SNAKE_JADE_HELMET);
            entries.add(SNAKE_JADE_CHESTPLATE);
            entries.add(SNAKE_JADE_LEGGINGS);
            entries.add(SNAKE_JADE_BOOTS);
            entries.add(WATER_HELMET);
            entries.add(WATER_CHESTPLATE);
            entries.add(WATER_LEGGINGS);
            entries.add(WATER_BOOTS);
            entries.add(CROWN_HELMET);
            entries.add(SCULK_SWORD);
            entries.add(SCULK_BONE_BOW);
            entries.add(SCULK_SCEPTER);
            entries.add(SCULK_HELMET);
            entries.add(SCULK_CHESTPLATE);
            entries.add(SCULK_LEGGINGS);
            entries.add(SCULK_BOOTS);
        });

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(entries -> {
            entries.add(SCULK_BERRIES);
            entries.add(SCULK_STEW);
            entries.add(SCULK_PIE);
            entries.add(SCULK_ROAST);
            entries.add(SCULK_ECHO_BREW);
        });

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> {
            entries.add(KING_COBRA_EGG);
            entries.add(BLAZE_SERPENT_EGG);
            entries.add(PHARAOH_SERPENT_EGG);
            entries.add(JORMUNGANDR_EGG);
            entries.add(SNAKE_SPAWN_EGG);
            entries.add(BLAZE_SERPENT_KING_SPAWN_EGG);
            entries.add(KING_COBRA_SPAWN_EGG);
            entries.add(PHARAOH_SERPENT_SPAWN_EGG);
            entries.add(JORMUNGANDR_SPAWN_EGG);
            entries.add(QUETZALCOATL_SPAWN_EGG);
            entries.add(KING_COBRA_HATCHLING_SPAWN_EGG);
            entries.add(BLAZE_SERPENT_HATCHLING_SPAWN_EGG);
            entries.add(PHARAOH_SERPENT_HATCHLING_SPAWN_EGG);
            entries.add(JORMUNGANDR_HATCHLING_SPAWN_EGG);
            entries.add(SCULK_VILLAGER_SPAWN_EGG);
            entries.add(SCULK_SNAKE_SPAWN_EGG);
            entries.add(SCULK_BAT_SPAWN_EGG);
            entries.add(SCULK_CRAWLER_SPAWN_EGG);
            entries.add(SCULK_SPIDER_SPAWN_EGG);
            entries.add(GALE_SERPENT_SPAWN_EGG);
            entries.add(AMETHYST_SCARAB_SPAWN_EGG);
            entries.add(BLIGHTCAP_SLIME_SPAWN_EGG);
        });

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries -> {
            entries.add(WARDEN_HEAD);
        });

    }

    private static <T extends Item> T register(String name, T item) {
        return Registry.register(Registries.ITEM,
                Identifier.of(Thinity.MOD_ID, name), item);
    }
}
