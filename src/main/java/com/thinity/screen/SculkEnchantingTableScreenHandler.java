package com.thinity.screen;

import com.thinity.block.SculkEnchantingTableBlockEntity;
import com.thinity.registry.ModScreenHandlers;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.EnchantmentTags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.text.MutableText;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Sculk Enchanting Table menu.
 *
 * <p>Five tier buttons (ids 0-4):
 * I: 10 levels + 1 Echo Shard -> level 2 enchantment
 * II: 20 levels + 2 Echo Shards -> level 3 enchantment
 * III: 30 levels + 3 Echo Shards -> level 4 enchantment
 * IV: 40 levels + 4 Echo Shards -> level 5 enchantment
 * V: 50 levels + 5 Echo Shards -> level 6 enchantment</p>
 *
 * <p>The enchantment is picked randomly (weighted by enchantment weight) from
 * the compatible, non-treasure enchantments available for the item, plus the
 * two custom slayer enchantments. Existing enchantments and exclusive sets are
 * respected; undead/arthropod slayers cannot be stacked together.</p>
 */
public class SculkEnchantingTableScreenHandler extends ScreenHandler {

    public static final int TIER_COUNT = 5;
    private static final int BASE_XP_COST = 10;
    private static final int FIRST_TARGET_LEVEL = 2;
    /** Multi-enchantment rolls start at the third option (30 levels + 3 shards -> level 4). */
    private static final int MULTI_ENCHANT_MIN_LEVEL = 4;
    // Indexed by target level - FIRST_TARGET_LEVEL (levels 2..6).
    // Multi-enchant probability now scales with the tier; level 4 and 5 no
    // longer share the old top-tier 60% multi-roll rate.
    private static final float[] CHANCE_TWO = {0.0F, 0.0F, 0.40F, 0.50F, 0.60F};
    private static final float[] CHANCE_THREE = {0.0F, 0.0F, 0.15F, 0.30F, 0.45F};
    private static final float[] CHANCE_FOUR = {0.0F, 0.0F, 0.0F, 0.10F, 0.20F};
    private static final float[] CHANCE_FIVE = {0.0F, 0.0F, 0.0F, 0.0F, 0.05F};

    private final Inventory inventory;
    @Nullable
    private final SculkEnchantingTableBlockEntity table;

    /** Client-side constructor required by ScreenHandlerType. */
    public SculkEnchantingTableScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, new SimpleInventory(1), null);
    }

    /** Server-side constructor used by the block entity. */
    public SculkEnchantingTableScreenHandler(int syncId, PlayerInventory playerInventory,
                                             SculkEnchantingTableBlockEntity table) {
        this(syncId, playerInventory, table, table);
    }

    private SculkEnchantingTableScreenHandler(int syncId, PlayerInventory playerInventory,
                                              Inventory inventory,
                                              @Nullable SculkEnchantingTableBlockEntity table) {
        super(ModScreenHandlers.SCULK_ENCHANTING_TABLE, syncId);
        this.inventory = inventory;
        this.table = table;

        this.addSlot(new Slot(inventory, 0, 15, 47) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return SculkEnchantingTableBlockEntity.isValidItem(stack);
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, 9 + row * 9 + col,
                        8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    /** Total experience levels needed for a tier button (0-4). */
    public static int xpCost(int tierIndex) {
        return BASE_XP_COST * (tierIndex + 1);
    }

    /** Echo Shards needed for a tier button (0-4). */
    public static int echoCost(int tierIndex) {
        return tierIndex + 1;
    }

    /** Resulting enchantment level for a tier button (0-4 -> 2-6). */
    public static int targetLevel(int tierIndex) {
        return FIRST_TARGET_LEVEL + tierIndex;
    }

    public static int countEchoShards(PlayerEntity player) {
        int count = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(Items.ECHO_SHARD)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static void consumeEchoShards(PlayerEntity player, int amount) {
        int remaining = amount;
        for (int i = 0; i < player.getInventory().size() && remaining > 0; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(Items.ECHO_SHARD)) {
                int take = Math.min(remaining, stack.getCount());
                stack.decrement(take);
                remaining -= take;
                if (stack.isEmpty()) {
                    player.getInventory().setStack(i, ItemStack.EMPTY);
                }
            }
        }
        player.getInventory().markDirty();
    }

    @Override
    public boolean onButtonClick(PlayerEntity player, int id) {
        if (id < 0 || id >= TIER_COUNT) {
            return false;
        }
        if (!(player.getWorld() instanceof ServerWorld world)) {
            return false;
        }

        ItemStack stack = this.inventory.getStack(0);
        if (stack.isEmpty()) {
            notify(player, Text.translatable("message.thinity.sculk_enchanting_table.no_item"));
            return false;
        }
        if (!SculkEnchantingTableBlockEntity.isValidItem(stack)) {
            notify(player, Text.translatable("message.thinity.sculk_enchanting_table.invalid_item"));
            return false;
        }

        int xpCost = xpCost(id);
        int echoCost = echoCost(id);
        int target = targetLevel(id);

        if (player.experienceLevel < xpCost) {
            notify(player, Text.translatable("message.thinity.sculk_enchanting_table.not_enough_levels", xpCost));
            return false;
        }
        if (countEchoShards(player) < echoCost) {
            notify(player, Text.translatable("message.thinity.sculk_enchanting_table.not_enough_shards", echoCost));
            return false;
        }

        List<RegistryEntry.Reference<Enchantment>> candidates = findCandidates(world, stack, target);
        if (candidates.isEmpty()) {
            notify(player, Text.translatable("message.thinity.sculk_enchanting_table.no_compatible", target));
            return false;
        }
        int enchantCount = rollEnchantCount(world, target);

        player.addExperienceLevels(-xpCost);
        consumeEchoShards(player, echoCost);

        ItemStack work = stack;
        if (work.isOf(Items.BOOK)) {
            ItemStack enchantedBook = new ItemStack(Items.ENCHANTED_BOOK, work.getCount());
            this.inventory.setStack(0, enchantedBook);
            work = enchantedBook;
        }

        List<RegistryEntry.Reference<Enchantment>> applied = new ArrayList<>();
        for (int i = 0; i < enchantCount; i++) {
            if (i > 0) {
                candidates = findCandidates(world, work, target);
            }
            if (candidates.isEmpty()) {
                break;
            }
            RegistryEntry.Reference<Enchantment> chosen = pickWeighted(world, candidates);
            work.addEnchantment(chosen, target);
            applied.add(chosen);
        }
        this.inventory.markDirty();
        this.sendContentUpdates();

        BlockPos pos = this.table != null ? this.table.getPos() : player.getBlockPos();
        world.playSound(null, pos, SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE,
                SoundCategory.BLOCKS, 1.0F, 0.85F + world.getRandom().nextFloat() * 0.3F);
        world.spawnParticles(ParticleTypes.SCULK_SOUL,
                pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                24, 0.45D, 0.35D, 0.45D, 0.03D);
        world.spawnParticles(ParticleTypes.ENCHANT,
                pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D,
                24, 0.6D, 0.5D, 0.6D, 0.4D);

        MutableText names = Text.empty();
        for (int i = 0; i < applied.size(); i++) {
            if (i > 0) {
                names.append(Text.literal(" + "));
            }
            names.append(Enchantment.getName(applied.get(i), target));
        }
        notify(player, Text.translatable("message.thinity.sculk_enchanting_table.success",
                names, xpCost, echoCost));
        return true;
    }

    /**
     * First two options (levels 2-3) roll a single enchantment. Multi-enchant
     * rolls still start at the third option (level 4), but the chance scales
     * with the chosen tier:
     * <ul>
     *   <li>level 4: 60% x1, 25% x2, 15% x3</li>
     *   <li>level 5: 50% x1, 20% x2, 20% x3, 10% x4</li>
     *   <li>level 6: 40% x1, 15% x2, 25% x3, 15% x4, 5% x5</li>
     * </ul>
     */
    private static int rollEnchantCount(ServerWorld world, int targetLevel) {
        if (targetLevel < MULTI_ENCHANT_MIN_LEVEL || targetLevel > 6) {
            return 1;
        }
        int index = targetLevel - FIRST_TARGET_LEVEL;
        float roll = world.getRandom().nextFloat();
        if (roll < CHANCE_FIVE[index]) {
            return 5;
        }
        if (roll < CHANCE_FOUR[index]) {
            return 4;
        }
        if (roll < CHANCE_THREE[index]) {
            return 3;
        }
        if (roll < CHANCE_TWO[index]) {
            return 2;
        }
        return 1;
    }

    private static List<RegistryEntry.Reference<Enchantment>> findCandidates(ServerWorld world,
                                                                            ItemStack stack, int targetLevel) {
        Registry<Enchantment> registry = world.getRegistryManager().get(RegistryKeys.ENCHANTMENT);
        boolean book = stack.isOf(Items.BOOK) || stack.isOf(Items.ENCHANTED_BOOK);
        ItemEnchantmentsComponent existing = EnchantmentHelper.getEnchantments(stack);
        List<RegistryEntry.Reference<Enchantment>> candidates = new ArrayList<>();

        registry.streamEntries().forEach(entry -> {
            Enchantment enchantment = entry.value();
            // Same scope as the vanilla enchanting table (non-treasure), plus
            // the two Thinity slayer enchantments added to the tag.
            if (!entry.isIn(EnchantmentTags.IN_ENCHANTING_TABLE)) {
                return;
            }
            // The Sculk Enchanting Table intentionally ignores the vanilla
            // maximum level: every eligible enchantment can be applied at the
            // chosen tier (2-6). Other sources still enforce getMaxLevel(), so
            // a level above the vanilla cap (especially level 6) can only be
            // obtained here.
            if (!book && !enchantment.isSupportedItem(stack)) {
                return;
            }
            for (RegistryEntry<Enchantment> current : existing.getEnchantments()) {
                if (current.equals(entry) || !Enchantment.canBeCombined(entry, current)) {
                    return;
                }
            }
            candidates.add(entry);
        });
        return candidates;
    }

    private static RegistryEntry.Reference<Enchantment> pickWeighted(
            ServerWorld world, List<RegistryEntry.Reference<Enchantment>> candidates) {
        int totalWeight = 0;
        for (RegistryEntry.Reference<Enchantment> entry : candidates) {
            totalWeight += Math.max(1, entry.value().getWeight());
        }
        int roll = world.getRandom().nextInt(Math.max(1, totalWeight));
        for (RegistryEntry.Reference<Enchantment> entry : candidates) {
            roll -= Math.max(1, entry.value().getWeight());
            if (roll < 0) {
                return entry;
            }
        }
        return candidates.get(0);
    }

    private static void notify(PlayerEntity player, Text text) {
        player.sendMessage(text, false);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasStack()) {
            return result;
        }
        ItemStack stack = slot.getStack();
        result = stack.copy();

        if (index == 0) {
            if (!this.insertItem(stack, 1, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (SculkEnchantingTableBlockEntity.isValidItem(stack)) {
            if (!this.insertItem(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.setStack(ItemStack.EMPTY);
        } else {
            slot.markDirty();
        }
        return result;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return this.table == null || this.table.canPlayerUse(player);
    }
}
