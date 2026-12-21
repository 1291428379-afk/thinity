package com.thinity.item;

import net.minecraft.block.Block;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.ToolMaterials;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.tag.TagKey;

/** Tool materials. Sculk is a netherite-tier material repaired with Sculk Ingots. */
public final class ModToolMaterials {

    public static final ToolMaterial SCULK = new ToolMaterial() {
        @Override
        public int getDurability() {
            return 2000;
        }

        @Override
        public float getMiningSpeedMultiplier() {
            return 9.5F;
        }

        @Override
        public float getAttackDamage() {
            return 4.0F;
        }

        @Override
        public TagKey<Block> getInverseTag() {
            return ToolMaterials.NETHERITE.getInverseTag();
        }

        @Override
        public int getEnchantability() {
            return 18;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.ofItems(ModItems.SCULK_INGOT);
        }
    };

    private ModToolMaterials() {
    }
}
