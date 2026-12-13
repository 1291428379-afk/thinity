package com.thinity.mixin;

import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractFurnaceBlockEntity.class)
public interface AbstractFurnaceBlockEntityAccessor {

    @Accessor("burnTime")
    void thinity$setBurnTime(int burnTime);

    @Accessor("fuelTime")
    void thinity$setFuelTime(int fuelTime);

    @Accessor("cookTime")
    void thinity$setCookTime(int cookTime);
}
