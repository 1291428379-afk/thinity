package com.thinity;

import com.thinity.block.ModBlocks;
import com.thinity.effect.ModEffects;
import com.thinity.event.CrownHelmetEvents;
import com.thinity.event.JormungandrSpawnEvents;
import com.thinity.event.LightningEvents;
import com.thinity.event.PharaohSpawnEvents;
import com.thinity.event.WaterArmorEvents;
import com.thinity.item.ModItemGroups;
import com.thinity.item.ModItems;
import com.thinity.item.SerpentSoulEvents;
import com.thinity.item.SerpentCommand;
import com.thinity.network.ModNetworking;
import com.thinity.registry.ModBlockEntities;
import com.thinity.registry.ModDimensions;
import com.thinity.registry.ModSounds;
import com.thinity.registry.ModEntities;
import com.thinity.worldgen.ModWorldGeneration;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.item.Items;

/**
 * Common entry point. Registration is split into explicit steps so a startup
 * failure points at the subsystem that broke.
 */
public class Thinity implements ModInitializer {

    public static final String MOD_ID = "thinity";

    @Override
    public void onInitialize() {
        ModSounds.register();
        ModEntities.register();
        ModBlocks.registerModBlocks();
        ModBlockEntities.register();
        ModItems.registerAll();
        // Water Buckets are the only fuel accepted for Water Ore smelting.
        FuelRegistry.INSTANCE.add(Items.WATER_BUCKET, 200);
        SerpentSoulEvents.register();
        SerpentCommand.register();
        ModItemGroups.registerItemGroups();

        ModEffects.register();
        ModDimensions.register();
        ModWorldGeneration.register();
        ModNetworking.registerCommon();
        LightningEvents.register();
        CrownHelmetEvents.register();
        WaterArmorEvents.register();
        JormungandrSpawnEvents.register();
        PharaohSpawnEvents.register();
    }
}
