package com.thinity.item;

import com.thinity.entity.SculkBoneArrowEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

import java.util.List;

/**
 * Sculk Bone Bow. Uses vanilla bow drawing, durability, Infinity and
 * enchantment behavior, but fires a {@link SculkBoneArrowEntity} whose hits
 * poison and blind the target.
 */
public class SculkBoneBowItem extends BowItem {

    public static final int DURABILITY = 600;
    public static final int ENCHANTABILITY = 18;

    public SculkBoneBowItem(Settings settings) {
        super(settings);
    }

    @Override
    protected ProjectileEntity createArrowEntity(World world, LivingEntity shooter, ItemStack weaponStack,
                                                 ItemStack projectileStack, boolean critical) {
        SculkBoneArrowEntity arrow = new SculkBoneArrowEntity(world, shooter, projectileStack, weaponStack);
        arrow.setCritical(critical);
        return arrow;
    }

    @Override
    public int getEnchantability() {
        return ENCHANTABILITY;
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        tooltip.add(Text.translatable("item.thinity.sculk_bone_bow.tooltip").formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("item.thinity.sculk_bone_bow.tooltip2").formatted(Formatting.DARK_AQUA));
    }
}
