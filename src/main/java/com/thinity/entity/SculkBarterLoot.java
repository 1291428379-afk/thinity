package com.thinity.entity;

import com.thinity.item.ModItems;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.random.Random;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Weighted barter rewards for the Sculk Villager. */
public final class SculkBarterLoot {

    private record Entry(Item item, int minCount, int maxCount, int weight,
                         @Nullable RegistryKey<Enchantment> enchantment, int level) {
    }

    private static final List<Entry> ENTRIES = List.of(
            new Entry(Items.DEEPSLATE, 4, 12, 20, null, 0),
            new Entry(Items.SCULK, 2, 6, 15, null, 0),
            new Entry(Items.EMERALD, 2, 5, 12, null, 0),
            new Entry(Items.IRON_INGOT, 2, 5, 10, null, 0),
            new Entry(Items.GOLD_INGOT, 1, 3, 8, null, 0),
            new Entry(Items.DIAMOND, 1, 2, 6, null, 0),
            new Entry(Items.NETHERITE_SCRAP, 1, 1, 5, null, 0),
            new Entry(ModItems.GROWTH_STONE, 1, 1, 5, null, 0),
            new Entry(ModItems.DELAY_STONE, 1, 2, 5, null, 0),
            new Entry(Items.ENCHANTED_GOLDEN_APPLE, 1, 1, 3, null, 0),
            new Entry(Items.ENCHANTED_BOOK, 1, 1, 2, Enchantments.MENDING, 1),
            new Entry(Items.ENCHANTED_BOOK, 1, 1, 3, Enchantments.UNBREAKING, 3),
            new Entry(Items.ENCHANTED_BOOK, 1, 1, 3, Enchantments.LOOTING, 2),
            new Entry(Items.NETHERITE_INGOT, 1, 1, 2, null, 0)
    );

    private SculkBarterLoot() {
    }

    public static ItemStack roll(ServerWorld world, Random random) {
        int totalWeight = 0;
        for (Entry entry : ENTRIES) {
            totalWeight += entry.weight();
        }
        int roll = random.nextInt(totalWeight);
        for (Entry entry : ENTRIES) {
            roll -= entry.weight();
            if (roll >= 0) {
                continue;
            }
            int count = entry.minCount()
                    + random.nextInt(entry.maxCount() - entry.minCount() + 1);
            ItemStack stack = new ItemStack(entry.item(), count);
            if (entry.enchantment() != null) {
                RegistryEntry<Enchantment> enchantment = world.getRegistryManager()
                        .getWrapperOrThrow(RegistryKeys.ENCHANTMENT)
                        .getOrThrow(entry.enchantment());
                stack.addEnchantment(enchantment, entry.level());
            }
            return stack;
        }
        return new ItemStack(Items.DEEPSLATE, 4);
    }
}
