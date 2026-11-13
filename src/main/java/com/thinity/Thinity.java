package com.thinity;

import com.thinity.block.ModBlocks;
import com.thinity.effect.ModEffects;
import com.thinity.event.CrownHelmetEvents;
import com.thinity.event.LightningEvents;
import com.thinity.item.ModItemGroups;
import com.thinity.item.ModItems;
import com.thinity.network.ModNetworking;
import com.thinity.registry.ModEntities;
import com.thinity.registry.ModDimensions;
import com.thinity.worldgen.ModWorldGeneration;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Thinity implements ModInitializer {
    public static final String MOD_ID = "thinity";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("====== Thinity模组初始化开始 ======");

        // 1. 首先注册实体（刷怪蛋需要实体引用）
        LOGGER.info("步骤1: 注册实体...");
        ModEntities.register();

        // 2. 然后注册方块
        LOGGER.info("步骤2: 注册方块...");
        ModBlocks.registerModBlocks();

        // 3. 再注册物品（需要方块引用）
        LOGGER.info("步骤3: 注册物品...");
        ModItems.registerAll();

        // 4. 注册物品组（需要方块和物品引用）
        LOGGER.info("步骤4: 注册物品组...");
        ModItemGroups.registerItemGroups();

        // 5. 注册其他内容
        LOGGER.info("步骤5: 注册其他内容...");
        ModEffects.register();
        ModDimensions.register();
        ModWorldGeneration.register();
        ModNetworking.registerCommon();
        LightningEvents.register();
        CrownHelmetEvents.register();

        LOGGER.info("====== Thinity模组初始化完成 ======");
    }
}