package com.thinity.registry;

import com.thinity.Thinity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/**
 * Dimension and dimension-type registration for the snake realm.
 */
public class ModDimensions {

    public static final RegistryKey<World> SNAKE_DIMENSION_KEY = RegistryKey.of(
            RegistryKeys.WORLD,
            Identifier.of(Thinity.MOD_ID, "snake_dimension")
    );

    public static void register() {
    }
}
