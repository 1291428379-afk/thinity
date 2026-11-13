package com.thinity.registry;

import com.thinity.Thinity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class ModDimensions {
    // 蛇维度
    public static final RegistryKey<World> SNAKE_DIMENSION_KEY = RegistryKey.of(
            RegistryKeys.WORLD,
            Identifier.of(Thinity.MOD_ID, "snake_dimension")
    );

    public static void register() {
        Thinity.LOGGER.info("注册维度 for " + Thinity.MOD_ID);
    }
}