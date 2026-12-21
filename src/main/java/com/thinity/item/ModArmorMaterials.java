package com.thinity.item;

import com.thinity.Thinity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import java.util.EnumMap;

/**
 * Armor material definitions. Snake jade keeps the old fossil set stats:
 * 4/8/6/4 defense, 10 durability multiplier, and 2 toughness.
 */
public final class ModArmorMaterials {

    public static final ArmorMaterial SNAKE_JADE = new ArmorMaterial(
            new EnumMap<>(ArmorItem.Type.class) {{
                put(ArmorItem.Type.HELMET, 4);
                put(ArmorItem.Type.CHESTPLATE, 8);
                put(ArmorItem.Type.LEGGINGS, 6);
                put(ArmorItem.Type.BOOTS, 4);
            }},
            10,
            SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND,
            () -> Ingredient.ofItems(ModItems.SNAKE_JADE),
            java.util.List.of(new ArmorMaterial.Layer(Identifier.of(Thinity.MOD_ID, "snake_jade"))),
            2.0F,
            0.0F
    );


    /** Water set: diamond-level defense and toughness, with its own fire reaction. */
    public static final ArmorMaterial WATER = new ArmorMaterial(
            new EnumMap<>(ArmorItem.Type.class) {{
                put(ArmorItem.Type.HELMET, 3);
                put(ArmorItem.Type.CHESTPLATE, 8);
                put(ArmorItem.Type.LEGGINGS, 6);
                put(ArmorItem.Type.BOOTS, 3);
            }},
            25,
            SoundEvents.ITEM_ARMOR_EQUIP_TURTLE,
            () -> Ingredient.ofItems(ModItems.WATER_INGOT),
            java.util.List.of(new ArmorMaterial.Layer(Identifier.of(Thinity.MOD_ID, "water"))),
            2.0F,
            0.0F
    );

    /** Helmet-only material: no vanilla armor layer, because the head model is rendered from the item model. */
    public static final ArmorMaterial SNAKE_JADE_HELMET = new ArmorMaterial(
            new EnumMap<>(ArmorItem.Type.class) {{
                put(ArmorItem.Type.HELMET, 4);
                put(ArmorItem.Type.CHESTPLATE, 0);
                put(ArmorItem.Type.LEGGINGS, 0);
                put(ArmorItem.Type.BOOTS, 0);
            }},
            10,
            SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND,
            () -> Ingredient.ofItems(ModItems.SNAKE_JADE),
            java.util.List.of(),
            2.0F,
            0.0F
    );

    // Helmet-only material; the crown uses its own armor layer.
    public static final ArmorMaterial CROWN = new ArmorMaterial(
            new EnumMap<>(ArmorItem.Type.class) {{
                put(ArmorItem.Type.HELMET, 5);
                put(ArmorItem.Type.CHESTPLATE, 0);
                put(ArmorItem.Type.LEGGINGS, 0);
                put(ArmorItem.Type.BOOTS, 0);
            }},
            15,
            SoundEvents.ITEM_ARMOR_EQUIP_GOLD,
            () -> Ingredient.ofItems(Items.GOLD_INGOT),
            java.util.List.of(new ArmorMaterial.Layer(Identifier.of(Thinity.MOD_ID, "crown"))),
            0.0F,
            0.0F
    );

    /** Sculk set: netherite+ stats and Darkness immunity when the full set is worn. */
    public static final ArmorMaterial SCULK = new ArmorMaterial(
            new EnumMap<>(ArmorItem.Type.class) {{
                put(ArmorItem.Type.HELMET, 4);
                put(ArmorItem.Type.CHESTPLATE, 9);
                put(ArmorItem.Type.LEGGINGS, 7);
                put(ArmorItem.Type.BOOTS, 4);
            }},
            18,
            SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE,
            () -> Ingredient.ofItems(ModItems.SCULK_INGOT),
            java.util.List.of(new ArmorMaterial.Layer(Identifier.of(Thinity.MOD_ID, "sculk"))),
            4.0F,
            0.15F
    );
}
