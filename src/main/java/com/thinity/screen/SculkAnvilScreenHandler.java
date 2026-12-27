package com.thinity.screen;

import com.thinity.block.ModBlocks;
import com.thinity.item.ModItems;
import com.thinity.registry.ModScreenHandlers;
import net.minecraft.block.BlockState;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Anvil menu used by the Sculk Anvil.
 *
 * <p>Everything from vanilla (combining, repairing, renaming, costs, GUI
 * layout) is reused, with these additions:</p>
 * <ul>
 *   <li>accepts the custom Sculk Anvil block (not in {@code #minecraft:anvil},
 *       so vanilla's anvil-wear check never damages it);</li>
 *   <li>no "Too Expensive" limit: the cost can exceed 39/40 levels and is paid
 *       normally (the player still needs enough experience levels);</li>
 *   <li>an extra slot for Sculk Experience; two equal level-V enchantments
 *       (5+5) become level VI only when enough Sculk Experience is in that
 *       slot, consuming one per newly created level-VI enchantment. Existing
 *       level-VI enchantments from either input are still preserved without
 *       consuming Sculk Experience, and 5+5 with no Sculk Experience stays V;</li>
 *   <li>the Sculk Experience slot is also shown in the custom screen.</li>
 * </ul>
 */
public class SculkAnvilScreenHandler extends AnvilScreenHandler {

    public static final int SCULK_SLOT_X = 8;
    public static final int SCULK_SLOT_Y = 47;

    private final SimpleInventory sculkExperienceInventory = new SimpleInventory(1);
    private int sculkSlotIndex = -1;
    private int newSixCount;
    private boolean sculkExperienceReady = true;

    public SculkAnvilScreenHandler(int syncId, PlayerInventory playerInventory) {
        super(syncId, playerInventory);
        this.initSculkSlot();
    }

    public SculkAnvilScreenHandler(int syncId, PlayerInventory playerInventory,
                                   ScreenHandlerContext context) {
        super(syncId, playerInventory, context);
        this.initSculkSlot();
    }

    /**
     * AnvilScreenHandler always passes ScreenHandlerType.ANVIL to its super
     * constructor, but the Sculk Anvil has an extra slot and its own client
     * screen, so the network/server side must see our custom handler type.
     */
    @Override
    public ScreenHandlerType<?> getType() {
        return ModScreenHandlers.SCULK_ANVIL;
    }

    private void initSculkSlot() {
        this.sculkSlotIndex = this.slots.size();
        this.addSlot(new Slot(this.sculkExperienceInventory, 0, SCULK_SLOT_X, SCULK_SLOT_Y) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return stack.isOf(ModItems.SCULK_EXPERIENCE);
            }
        });
        this.sculkExperienceInventory.addListener(inventory -> this.updateResult());
    }

    /** Number of new level-VI enchantments that would be created by this operation (0-5). */
    public int getNewSixCount() {
        return this.newSixCount;
    }

    /** Whether the Sculk Experience slot currently has enough items for all new level-VI enchantments. */
    public boolean isSculkExperienceReady() {
        return this.sculkExperienceReady;
    }

    @Override
    protected boolean canUse(BlockState state) {
        return state.isOf(ModBlocks.SCULK_ANVIL) || super.canUse(state);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        if (index == this.sculkSlotIndex) {
            Slot slot = this.slots.get(index);
            if (!slot.hasStack()) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = slot.getStack();
            ItemStack copy = stack.copy();
            if (!this.insertItem(stack, 3, this.sculkSlotIndex, true)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setStack(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }
            return copy;
        }

        // Shift-clicking a Sculk Experience from the player inventory fills the
        // special slot first instead of accidentally going into an anvil input.
        if (index >= 3 && index < this.sculkSlotIndex) {
            Slot slot = this.slots.get(index);
            if (slot.hasStack() && slot.getStack().isOf(ModItems.SCULK_EXPERIENCE)) {
                ItemStack copy = slot.getStack().copy();
                if (this.insertItem(slot.getStack(), this.sculkSlotIndex, this.sculkSlotIndex + 1, false)) {
                    if (slot.getStack().isEmpty()) {
                        slot.setStack(ItemStack.EMPTY);
                    } else {
                        slot.markDirty();
                    }
                    return copy;
                }
            }
        }
        return super.quickMove(player, index);
    }

    @Override
    public void updateResult() {
        super.updateResult();

        ItemStack first = this.input.getStack(0);
        ItemStack second = this.input.getStack(1);
        ItemStack result = this.output.getStack(0);

        // Remove vanilla's "Too Expensive" gate (cost >= 40 clears the output
        // for non-creative players). Re-run vanilla's update as temporary
        // creative only when the result was rejected solely by that gate and
        // the second item's enchantments are all normally acceptable; creative
        // mode would otherwise also loosen item-support checks.
        if (result.isEmpty() && !first.isEmpty() && this.getLevelCost() >= 40
                && !this.player.getAbilities().creativeMode
                && secondEnchantmentsAcceptable(first, second)) {
            PlayerAbilities abilities = this.player.getAbilities();
            boolean wasCreative = abilities.creativeMode;
            abilities.creativeMode = true;
            try {
                super.updateResult();
            } finally {
                abilities.creativeMode = wasCreative;
            }
            result = this.output.getStack(0);
        }

        this.newSixCount = 0;
        this.sculkExperienceReady = true;
        if (result.isEmpty() || first.isEmpty()) {
            return;
        }

        ItemEnchantmentsComponent firstEnchants = EnchantmentHelper.getEnchantments(first);
        ItemEnchantmentsComponent secondEnchants = EnchantmentHelper.getEnchantments(second);
        ItemEnchantmentsComponent resultEnchants = EnchantmentHelper.getEnchantments(result);
        ItemEnchantmentsComponent.Builder builder = new ItemEnchantmentsComponent.Builder(resultEnchants);
        boolean changed = false;

        // 1. Preserve level-VI enchantments that already exist on either input.
        // Vanilla clamps every result to getMaxLevel() (5), so restore VI.
        Set<RegistryEntry<Enchantment>> existingSix = new LinkedHashSet<>();
        collectLevelSix(firstEnchants, existingSix);
        collectLevelSix(secondEnchants, existingSix);
        for (RegistryEntry<Enchantment> entry : existingSix) {
            if (resultEnchants.getLevel(entry) > 0) {
                builder.set(entry, 6);
                changed = true;
            }
        }

        // 2. Two equal level-V enchantments (5+5) can become VI, but only if
        // the Sculk Experience slot has one item per newly created VI. Without
        // enough experience the result stays V.
        List<RegistryEntry<Enchantment>> newSixEnchants = new ArrayList<>();
        for (RegistryEntry<Enchantment> entry : resultEnchants.getEnchantments()) {
            if (resultEnchants.getLevel(entry) == 5
                    && firstEnchants.getLevel(entry) == 5
                    && secondEnchants.getLevel(entry) == 5) {
                newSixEnchants.add(entry);
            }
        }
        this.newSixCount = newSixEnchants.size();
        int availableExperience = this.sculkExperienceInventory.getStack(0).isOf(ModItems.SCULK_EXPERIENCE)
                ? this.sculkExperienceInventory.getStack(0).getCount() : 0;
        this.sculkExperienceReady = availableExperience >= this.newSixCount;
        if (!newSixEnchants.isEmpty() && this.sculkExperienceReady) {
            for (RegistryEntry<Enchantment> entry : newSixEnchants) {
                builder.set(entry, 6);
                changed = true;
            }
        }

        if (changed) {
            EnchantmentHelper.set(result, builder.build());
            this.output.setStack(0, result);
            this.sendContentUpdates();
        }
    }

    @Override
    protected void onTakeOutput(PlayerEntity player, ItemStack stack) {
        int newSix = countNewLevelSix(this.input.getStack(0), this.input.getStack(1), stack);
        super.onTakeOutput(player, stack);
        if (newSix > 0) {
            ItemStack experience = this.sculkExperienceInventory.getStack(0);
            if (experience.isOf(ModItems.SCULK_EXPERIENCE)) {
                experience.decrement(newSix);
                if (experience.isEmpty()) {
                    this.sculkExperienceInventory.setStack(0, ItemStack.EMPTY);
                }
                this.sculkExperienceInventory.markDirty();
            }
        }
        this.updateResult();
    }

    /** Whether every enchantment on the second stack is normally acceptable on the first. */
    private static boolean secondEnchantmentsAcceptable(ItemStack first, ItemStack second) {
        if (second.isEmpty() || first.isOf(Items.ENCHANTED_BOOK)) {
            return true;
        }
        for (RegistryEntry<Enchantment> entry : EnchantmentHelper.getEnchantments(second).getEnchantments()) {
            if (!entry.value().isAcceptableItem(first)) {
                return false;
            }
        }
        return true;
    }

    /** Count level-VI enchantments in the result that were newly created from 5+5 inputs. */
    private static int countNewLevelSix(ItemStack first, ItemStack second, ItemStack result) {
        ItemEnchantmentsComponent firstEnchants = EnchantmentHelper.getEnchantments(first);
        ItemEnchantmentsComponent secondEnchants = EnchantmentHelper.getEnchantments(second);
        ItemEnchantmentsComponent resultEnchants = EnchantmentHelper.getEnchantments(result);
        int count = 0;
        for (RegistryEntry<Enchantment> entry : resultEnchants.getEnchantments()) {
            if (resultEnchants.getLevel(entry) == 6
                    && firstEnchants.getLevel(entry) == 5
                    && secondEnchants.getLevel(entry) == 5) {
                count++;
            }
        }
        return count;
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
