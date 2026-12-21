package com.thinity.item;

import com.thinity.block.SculkGolemSpawner;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.util.ActionResult;

/**
 * Places the Warden Head and checks for the 4-sculk-block golem pattern after
 * placement, matching how a carved pumpkin builds a vanilla iron golem.
 */
public class WardenHeadItem extends BlockItem {

    public WardenHeadItem(Block block, Settings settings) {
        super(block, settings);
    }

    @Override
    public ActionResult place(ItemPlacementContext context) {
        ActionResult result = super.place(context);
        if (result.isAccepted() && !context.getWorld().isClient) {
            SculkGolemSpawner.trySpawn(context.getWorld(), context.getBlockPos(), context.getPlayer());
        }
        return result;
    }
}
