package com.thinity.registry;

import com.thinity.Thinity;
import com.thinity.screen.SeaFurnaceScreenHandler;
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

    private ModScreenHandlers() {
    }

    public static void register() {
    }
}
