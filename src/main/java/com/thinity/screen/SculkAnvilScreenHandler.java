package com.thinity.screen;

import com.thinity.block.ModBlocks;
import com.thinity.registry.ModScreenHandlers;
import net.minecraft.block.BlockState;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Anvil menu used by the Sculk Anvil.
 *
 * <p>Everything (combining, repairing, renaming, XP cost display, level cost
 * limits) is vanilla {@link AnvilScreenHandler}; the two additions are:</p>
 * <ul>
 *   <li>it accepts the custom Sculk Anvil block (which is intentionally not in
 *       {@code #minecraft:anvil}, so taking the output never damages it);</li>
 *   <li>after vanilla updates the result, any enchantment that already has
 *       level VI on either input is restored to VI. Vanilla clamps every
 *       enchantment to its max level (V), which would silently downgrade
 *       books made by the Sculk Enchanting Table. Only levels that already
 *       exist on an input are preserved: 5+5 still produces 5, never 6.</li>
 * </ul>
 */
public class SculkAnvilScreenHandler extends AnvilScreenHandler {

    public SculkAnvilScreenHandler(int syncId, PlayerInventory playerInventory) {
        super(syncId, playerInventory);
    }

    public SculkAnvilScreenHandler(int syncId, PlayerInventory playerInventory,
                                   ScreenHandlerContext context) {
        super(syncId, playerInventory, context);
    }

    @Override
    protected boolean canUse(BlockState state) {
        return state.isOf(ModBlocks.SCULK_ANVIL) || super.canUse(state);
    }

    @Override
    public void updateResult() {
        super.updateResult();

        ItemStack result = this.output.getStack(0);
        if (result.isEmpty()) {
            return;
        }
        ItemStack first = this.input.getStack(0);
        ItemStack second = this.input.getStack(1);
        if (first.isEmpty()) {
            return;
        }

        ItemEnchantmentsComponent firstEnchants = EnchantmentHelper.getEnchantments(first);
        ItemEnchantmentsComponent secondEnchants = EnchantmentHelper.getEnchantments(second);
        Set<RegistryEntry<Enchantment>> levelSix = new LinkedHashSet<>();
        collectLevelSix(firstEnchants, levelSix);
        collectLevelSix(secondEnchants, levelSix);
        if (levelSix.isEmpty()) {
            return;
        }

        ItemEnchantmentsComponent resultEnchants = EnchantmentHelper.getEnchantments(result);
        ItemEnchantmentsComponent.Builder builder = new ItemEnchantmentsComponent.Builder(resultEnchants);
        boolean changed = false;
        for (RegistryEntry<Enchantment> entry : levelSix) {
            // Only repair enchantments that vanilla actually placed in the
            // result (so unsupported or conflicting enchantments are not
            // force-added). A 5+5 combination never appears in levelSix.
            if (resultEnchants.getLevel(entry) > 0) {
                builder.set(entry, 6);
                changed = true;
            }
        }
        if (!changed) {
            return;
        }

        EnchantmentHelper.set(result, builder.build());
        this.output.setStack(0, result);
        this.sendContentUpdates();
    }

    private static void collectLevelSix(ItemEnchantmentsComponent enchants,
                                        Set<RegistryEntry<Enchantment>> out) {
        for (RegistryEntry<Enchantment> entry : enchants.getEnchantments()) {
            if (enchants.getLevel(entry) == 6) {
                out.add(entry);
            }
        }
    }
}
