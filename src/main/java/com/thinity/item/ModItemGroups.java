package com.thinity.item;

import com.thinity.Thinity;
import com.thinity.block.ModBlocks;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModItemGroups {
    // 只声明引用，不初始化
    public static ItemGroup THINITY_GROUP;

    public static void registerItemGroups() {
        Thinity.LOGGER.info("注册物品组..." + Thinity.MOD_ID);

        // 在方法中创建和注册ItemGroup
        THINITY_GROUP = Registry.register(Registries.ITEM_GROUP,
                Identifier.of(Thinity.MOD_ID, "thinity_group"),
                FabricItemGroup.builder()
                        .icon(() -> new ItemStack(ModBlocks.SNAKE_BONE_BLOCK))
                        .displayName(Text.translatable("itemgroup.thinity.thinity_group"))
                        .entries((context, entries) -> {
                            // 添加所有方块
                            entries.add(ModBlocks.SNAKE_BONE_BLOCK);
                            entries.add(ModBlocks.SNAKE_PORTAL);
                            entries.add(ModBlocks.SNAKE_GRASS_BLOCK);
                            entries.add(ModBlocks.SNAKE_JADE_ORE);
                            entries.add(ModItems.SNAKE_JADE);
                            entries.add(ModItems.SNAKE_JADE_HELMET);
                            entries.add(ModItems.SNAKE_JADE_CHESTPLATE);
                            entries.add(ModItems.SNAKE_JADE_LEGGINGS);
                            entries.add(ModItems.SNAKE_JADE_BOOTS);
                        })
                        .build());

        Thinity.LOGGER.info("物品组注册完成！");
    }
}