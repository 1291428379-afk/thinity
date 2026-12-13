package com.thinity.mixin;

import com.thinity.block.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Water Ore is only smeltable with a Water Bucket as fuel, and Water Buckets are
 * not accepted as fuel for anything else. The injection is optional (require = 0)
 * so a furnace-mod conflict degrades to vanilla fuel rules instead of crashing.
 */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 0)
    private static void thinity$requireWaterFuel(World world, BlockPos pos, BlockState state,
                                                 AbstractFurnaceBlockEntity furnace, CallbackInfo ci) {
        if (world.isClient) {
            return;
        }

        ItemStack input = furnace.getStack(0);
        ItemStack fuel = furnace.getStack(1);
        boolean waterOre = input.isOf(ModBlocks.WATER_ORE.asItem());
        // A burned Water Bucket leaves an empty Bucket in the fuel slot, so the
        // remainder must count as water fuel for the rest of the burn.
        boolean waterBucket = fuel.isOf(Items.WATER_BUCKET)
                || (waterOre && fuel.isOf(Items.BUCKET));

        // Both water-matching states are valid; a mismatch is rejected and the
        // furnace's current burn/cook timers are cleared.
        if (waterOre == waterBucket) {
            return;
        }

        AbstractFurnaceBlockEntityAccessor accessor = (AbstractFurnaceBlockEntityAccessor) furnace;
        accessor.thinity$setBurnTime(0);
        accessor.thinity$setFuelTime(0);
        accessor.thinity$setCookTime(0);
        ci.cancel();
    }
}
