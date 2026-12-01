package com.thinity.item;

import com.thinity.entity.BlazeSerpentHatchlingEntity;
import com.thinity.entity.JormungandrHatchlingEntity;
import com.thinity.entity.KingCobraHatchlingEntity;
import com.thinity.entity.PharaohSerpentHatchlingEntity;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;

/** Sneak + right-click a baby snake while wearing the chestplate to absorb it. */
public final class SerpentSoulEvents {

    private SerpentSoulEvents() {
    }

    public static void register() {
        UseEntityCallback.EVENT.register(SerpentSoulEvents::onUseEntity);
    }

    private static ActionResult onUseEntity(PlayerEntity player, World world, Hand hand,
                                            Entity entity, EntityHitResult hitResult) {
        if (world.isClient || !player.isSneaking()) return ActionResult.PASS;
        return absorb(player, entity) ? ActionResult.SUCCESS : ActionResult.PASS;
    }

    // Shared by the sneak-right-click event and the debug command so both paths behave identically.
    public static boolean absorb(PlayerEntity player, Entity entity) {
        ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof SerpentChestplateItem)) return false;
        if (SerpentSoulData.hasSoul(chest)) {
            player.sendMessage(Text.translatable("message.thinity.soul.already"), true);
            return false;
        }

        // Only the implemented boss hatchlings can be captured.
        String element = null;
        if (entity instanceof KingCobraHatchlingEntity) element = "king_cobra";
        else if (entity instanceof BlazeSerpentHatchlingEntity) element = "blaze";
        else if (entity instanceof PharaohSerpentHatchlingEntity) element = "pharaoh";
        else if (entity instanceof JormungandrHatchlingEntity) element = "jormungandr";
        if (element == null) return false;

        SerpentSoulData.set(chest, element, 0, 20, 1);
        entity.discard();
        if (player instanceof ServerPlayerEntity serverPlayer) {
            serverPlayer.sendMessage(Text.translatable("message.thinity.soul.absorbed", element), true);
        }
        return true;
    }
}
