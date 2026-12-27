package com.thinity.registry;

import com.thinity.Thinity;
import com.thinity.screen.SeaFurnaceScreenHandler;
import com.thinity.screen.SculkFurnaceScreenHandler;
import com.thinity.screen.SculkEnchantingTableScreenHandler;
import com.thinity.screen.SculkAnvilScreenHandler;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

/** Menu types for custom container screens. */
public final class ModScreenHandlers {

    public static final ScreenHandlerType<SeaFurnaceScreenHandler> SEA_FURNACE =
            Registry.register(Registries.SCREEN_HANDLER,
                    Identifier.of(Thinity.MOD_ID, "sea_furnace"),
                    new ScreenHandlerType<>(SeaFurnaceScreenHandler::new, FeatureFlags.VANILLA_FEATURES));

    public static final ScreenHandlerType<SculkFurnaceScreenHandler> SCULK_FURNACE =
            Registry.register(Registries.SCREEN_HANDLER,
                    Identifier.of(Thinity.MOD_ID, "sculk_furnace"),
                    new ScreenHandlerType<>(SculkFurnaceScreenHandler::new, FeatureFlags.VANILLA_FEATURES));

    public static final ScreenHandlerType<SculkEnchantingTableScreenHandler> SCULK_ENCHANTING_TABLE =
            Registry.register(Registries.SCREEN_HANDLER,
                    Identifier.of(Thinity.MOD_ID, "sculk_enchanting_table"),
                    new ScreenHandlerType<>(SculkEnchantingTableScreenHandler::new, FeatureFlags.VANILLA_FEATURES));

    public static final ScreenHandlerType<SculkAnvilScreenHandler> SCULK_ANVIL =
            Registry.register(Registries.SCREEN_HANDLER,
                    Identifier.of(Thinity.MOD_ID, "sculk_anvil"),
                    new ScreenHandlerType<>(SculkAnvilScreenHandler::new, FeatureFlags.VANILLA_FEATURES));

    private ModScreenHandlers() {
    }

    public static void register() {
    }
}
