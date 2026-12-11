package com.thinity.registry;

import com.thinity.Thinity;
import com.thinity.block.JormungandrAltarBlockEntity;
import com.thinity.block.ModBlocks;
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

    private ModBlockEntities() {
    }

    public static void register() {
    }
}
