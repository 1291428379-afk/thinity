package com.thinity.registry;

import com.thinity.Thinity;
import com.thinity.block.JormungandrAltarBlockEntity;
import com.thinity.block.QuetzalcoatlAltarBlockEntity;
import com.thinity.block.ModBlocks;
import com.thinity.block.SeaFurnaceBlockEntity;
import com.thinity.block.SculkVillageAnchorBlockEntity;
import com.thinity.block.SculkFurnaceBlockEntity;
import com.thinity.block.SculkEnchantingTableBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/** Block entity types. Must be registered after the blocks they belong to. */
public final class ModBlockEntities {

    public static final BlockEntityType<JormungandrAltarBlockEntity> JORMUNGANDR_ALTAR =
            Registry.register(Registries.BLOCK_ENTITY_TYPE,
                    Identifier.of(Thinity.MOD_ID, "jormungandr_altar"),
                    BlockEntityType.Builder.create(JormungandrAltarBlockEntity::new,
                            ModBlocks.JORMUNGANDR_ALTAR).build());

    public static final BlockEntityType<QuetzalcoatlAltarBlockEntity> QUETZALCOATL_ALTAR =
            Registry.register(Registries.BLOCK_ENTITY_TYPE,
                    Identifier.of(Thinity.MOD_ID, "quetzalcoatl_altar"),
                    BlockEntityType.Builder.create(QuetzalcoatlAltarBlockEntity::new,
                            ModBlocks.QUETZALCOATL_ALTAR).build());

    public static final BlockEntityType<SeaFurnaceBlockEntity> SEA_FURNACE =
            Registry.register(Registries.BLOCK_ENTITY_TYPE,
                    Identifier.of(Thinity.MOD_ID, "sea_furnace"),
                    BlockEntityType.Builder.create(SeaFurnaceBlockEntity::new,
                            ModBlocks.SEA_FURNACE).build());

    public static final BlockEntityType<SculkVillageAnchorBlockEntity> SCULK_VILLAGE_ANCHOR =
            Registry.register(Registries.BLOCK_ENTITY_TYPE,
                    Identifier.of(Thinity.MOD_ID, "sculk_village_anchor"),
                    BlockEntityType.Builder.create(SculkVillageAnchorBlockEntity::new,
                            ModBlocks.SCULK_VILLAGE_ANCHOR).build());

    public static final BlockEntityType<SculkFurnaceBlockEntity> SCULK_FURNACE =
            Registry.register(Registries.BLOCK_ENTITY_TYPE,
                    Identifier.of(Thinity.MOD_ID, "sculk_furnace"),
                    BlockEntityType.Builder.create(SculkFurnaceBlockEntity::new,
                            ModBlocks.SCULK_FURNACE).build());

    public static final BlockEntityType<SculkEnchantingTableBlockEntity> SCULK_ENCHANTING_TABLE =
            Registry.register(Registries.BLOCK_ENTITY_TYPE,
                    Identifier.of(Thinity.MOD_ID, "sculk_enchanting_table"),
                    BlockEntityType.Builder.create(SculkEnchantingTableBlockEntity::new,
                            ModBlocks.SCULK_ENCHANTING_TABLE).build());

    private ModBlockEntities() {
    }

    public static void register() {
    }
}
