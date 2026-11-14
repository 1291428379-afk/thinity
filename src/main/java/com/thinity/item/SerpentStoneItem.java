package com.thinity.item;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Growth Stone raises skill slots; Delay Stone restores control. */
public class SerpentStoneItem extends Item {

    public enum Kind { GROWTH, DELAY }

    private final Kind kind;

    public SerpentStoneItem(Kind kind, Settings settings) {
        super(settings);
        this.kind = kind;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stone = user.getStackInHand(hand);
        ItemStack chest = user.getEquippedStack(EquipmentSlot.CHEST);

        // Stones only work on a chestplate that already contains a captured snake.
        if (!(chest.getItem() instanceof SerpentChestplateItem) || !SerpentSoulData.hasSoul(chest)) {
            return TypedActionResult.pass(stone);
        }
        if (world.isClient) {
            return TypedActionResult.success(stone);
        }

        NbtCompound nbt = SerpentSoulData.get(chest);
        int growth = nbt == null ? 0 : nbt.getInt(SerpentSoulData.GROWTH);
        int control = nbt == null ? 0 : nbt.getInt(SerpentSoulData.CONTROL);
        int slots = nbt == null ? 1 : Math.max(1, nbt.getInt(SerpentSoulData.SLOTS));

        if (kind == Kind.GROWTH) {
            // Growth 0 -> 1 -> 2; growth 2 is the final form.
            if (growth >= 2) {
                user.sendMessage(net.minecraft.text.Text.translatable("message.thinity.growth.max"), true);
                return TypedActionResult.fail(stone);
            }
            growth++;
            slots = Math.min(3, slots + 1);
        } else {
            // Delay Stone restores five control, capped at the initial maximum of 20.
            if (control >= 20) {
                user.sendMessage(net.minecraft.text.Text.translatable("message.thinity.delay.full"), true);
                return TypedActionResult.fail(stone);
            }
            control = Math.min(20, control + 5);
        }

        SerpentSoulData.update(chest, growth, control, slots);
        world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE,
                SoundCategory.PLAYERS, 0.8F, 1.2F);
        if (!user.getAbilities().creativeMode) {
            stone.decrement(1);
        }
        return TypedActionResult.success(stone);
    }
}
