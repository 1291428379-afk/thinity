package com.thinity.registry;

import com.thinity.Thinity;
import com.thinity.entity.BoneHitboxEntity;
import com.thinity.entity.SnakeEntity;
import com.thinity.entity.SnakePhantomEntity;
import com.thinity.entity.BlazeSerpentKingEntity;
import com.thinity.entity.BossHatchlingEntity;
import com.thinity.entity.BlazeSerpentHatchlingEntity;
import com.thinity.entity.JormungandrEntity;
import com.thinity.entity.JormungandrHatchlingEntity;
import com.thinity.entity.KingCobraEntity;
import com.thinity.entity.KingCobraHatchlingEntity;
import com.thinity.entity.PharaohSerpentEntity;
import com.thinity.entity.QuetzalcoatlEntity;
import com.thinity.entity.PharaohSerpentHatchlingEntity;
import com.thinity.entity.PharaohSerpentMinionEntity;
import com.thinity.entity.SculkVillagerEntity;
import com.thinity.entity.SculkIronGolemEntity;
import com.thinity.entity.SculkSnakeEntity;
import com.thinity.entity.SculkBatEntity;
import com.thinity.entity.SculkCrawlerEntity;
import com.thinity.entity.SculkSpiderEntity;
import com.thinity.entity.SculkBoneArrowEntity;
import com.thinity.entity.GaleSerpentEntity;
import com.thinity.entity.AmethystScarabEntity;
import com.thinity.entity.BlightcapSlimeEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * Entity type registration and attribute wiring. Spawn eggs are registered in ModItems.
 */
public class ModEntities {

    public static final EntityType<SnakeEntity> SNAKE = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "snake"),
            EntityType.Builder.create(SnakeEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.8F, 0.4F)
                    .build()
    );

    public static final EntityType<BlazeSerpentKingEntity> BLAZE_SERPENT_KING = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "blaze_serpent_king"),
            EntityType.Builder.create(BlazeSerpentKingEntity::new, SpawnGroup.MONSTER)
                    .dimensions(8.0F, 4.7F)
                    .build()
    );

    public static final EntityType<KingCobraEntity> KING_COBRA = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "king_cobra"),
            EntityType.Builder.create(KingCobraEntity::new, SpawnGroup.MONSTER)
                    .dimensions(7.0F, 5.5F)
                    .build()
    );

    public static final EntityType<KingCobraHatchlingEntity> KING_COBRA_HATCHLING = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "king_cobra_hatchling"),
            EntityType.Builder.create(KingCobraHatchlingEntity::new, SpawnGroup.CREATURE)
                    .dimensions(1.4F, 0.9F)
                    .build()
    );

    public static final EntityType<PharaohSerpentEntity> PHARAOH_SERPENT = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "pharaoh_serpent"),
            EntityType.Builder.create(PharaohSerpentEntity::new, SpawnGroup.MONSTER)
                    .dimensions(3.0F, 4.0F)
                    .build()
    );

    public static final EntityType<PharaohSerpentMinionEntity> PHARAOH_SERPENT_MINION = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "pharaoh_serpent_minion"),
            EntityType.Builder.create(PharaohSerpentMinionEntity::new, SpawnGroup.MONSTER)
                    .dimensions(1.0F, 1.0F)
                    .build()
    );

    public static final EntityType<PharaohSerpentHatchlingEntity> PHARAOH_SERPENT_HATCHLING = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "pharaoh_serpent_hatchling"),
            EntityType.Builder.create(PharaohSerpentHatchlingEntity::new, SpawnGroup.CREATURE)
                    .dimensions(1.0F, 0.9F)
                    .build()
    );

    public static final EntityType<BlazeSerpentHatchlingEntity> BLAZE_SERPENT_HATCHLING = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "blaze_serpent_hatchling"),
            EntityType.Builder.create(BlazeSerpentHatchlingEntity::new, SpawnGroup.CREATURE)
                    .dimensions(1.4F, 0.9F)
                    .build()
    );

    public static final EntityType<JormungandrEntity> JORMUNGANDR = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "jormungandr"),
            EntityType.Builder.create(JormungandrEntity::new, SpawnGroup.MONSTER)
                    .dimensions(4.0F, 5.0F)
                    .build()
    );

    public static final EntityType<QuetzalcoatlEntity> QUETZALCOATL = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "quetzalcoatl"),
            EntityType.Builder.create(QuetzalcoatlEntity::new, SpawnGroup.MONSTER)
                    .dimensions(5.0F, 4.0F)
                    .build()
    );

    public static final EntityType<JormungandrHatchlingEntity> JORMUNGANDR_HATCHLING = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "jormungandr_hatchling"),
            EntityType.Builder.create(JormungandrHatchlingEntity::new, SpawnGroup.CREATURE)
                    .dimensions(1.0F, 0.9F)
                    .build()
    );

    public static final EntityType<SnakePhantomEntity> SNAKE_PHANTOM = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "snake_phantom"),
            EntityType.Builder.create(SnakePhantomEntity::new, SpawnGroup.MISC)
                    .dimensions(1.0F, 1.0F)
                    .build()
    );

    public static final EntityType<BoneHitboxEntity> BONE_HITBOX = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "bone_hitbox"),
            EntityType.Builder.create(BoneHitboxEntity::new, SpawnGroup.MISC)
                    .dimensions(1.0F, 1.0F)
                    .build()
    );

    public static final EntityType<SculkVillagerEntity> SCULK_VILLAGER = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "sculk_villager"),
            EntityType.Builder.create(SculkVillagerEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.6F, 1.95F)
                    .build()
    );

    public static final EntityType<SculkIronGolemEntity> SCULK_IRON_GOLEM = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "sculk_iron_golem"),
            EntityType.Builder.create(SculkIronGolemEntity::new, SpawnGroup.MISC)
                    .dimensions(1.4F, 2.7F)
                    .build()
    );

    public static final EntityType<SculkSnakeEntity> SCULK_SNAKE = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "sculk_snake"),
            EntityType.Builder.create(SculkSnakeEntity::new, SpawnGroup.MONSTER)
                    .dimensions(1.0F, 0.5F)
                    .build()
    );

    public static final EntityType<SculkBatEntity> SCULK_BAT = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "sculk_bat"),
            EntityType.Builder.create(SculkBatEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.5F, 0.9F)
                    .build()
    );

    public static final EntityType<SculkCrawlerEntity> SCULK_CRAWLER = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "sculk_crawler"),
            EntityType.Builder.create(SculkCrawlerEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.4F, 0.3F)
                    .build()
    );

    public static final EntityType<SculkSpiderEntity> SCULK_SPIDER = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "sculk_spider"),
            EntityType.Builder.create(SculkSpiderEntity::new, SpawnGroup.MONSTER)
                    .dimensions(1.4F, 0.9F)
                    .build()
    );

    /** Snake Realm exclusive: wind serpent of the meadows and sky isles. */
    public static final EntityType<GaleSerpentEntity> GALE_SERPENT = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "gale_serpent"),
            EntityType.Builder.<GaleSerpentEntity>create(GaleSerpentEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.9F, 0.6F)
                    .build()
    );

    /** Snake Realm exclusive: crystal-armoured bug of the Amethyst Sky Isles. */
    public static final EntityType<AmethystScarabEntity> AMETHYST_SCARAB = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "amethyst_scarab"),
            EntityType.Builder.<AmethystScarabEntity>create(AmethystScarabEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.4F, 0.3F)
                    .build()
    );

    /** Snake Realm exclusive: spore-cloud slime of the Venom-Fungus Wilds. */
    public static final EntityType<BlightcapSlimeEntity> BLIGHTCAP_SLIME = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "blightcap_slime"),
            EntityType.Builder.<BlightcapSlimeEntity>create(BlightcapSlimeEntity::new, SpawnGroup.MONSTER)
                    .dimensions(2.04F, 2.04F)
                    .build()
    );

    /** Projectile fired by the Sculk Bone Bow. */
    public static final EntityType<SculkBoneArrowEntity> SCULK_BONE_ARROW = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Thinity.MOD_ID, "sculk_bone_arrow"),
            EntityType.Builder.<SculkBoneArrowEntity>create(SculkBoneArrowEntity::new, SpawnGroup.MISC)
                    .dimensions(0.5F, 0.5F)
                    .build()
    );

    public static void register() {

        FabricDefaultAttributeRegistry.register(SNAKE, SnakeEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(BLAZE_SERPENT_KING, BlazeSerpentKingEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(KING_COBRA, KingCobraEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(KING_COBRA_HATCHLING, BossHatchlingEntity.createHatchlingAttributes());
        FabricDefaultAttributeRegistry.register(BLAZE_SERPENT_HATCHLING, BossHatchlingEntity.createHatchlingAttributes());
        FabricDefaultAttributeRegistry.register(PHARAOH_SERPENT, PharaohSerpentEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(PHARAOH_SERPENT_MINION, PharaohSerpentMinionEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(PHARAOH_SERPENT_HATCHLING, BossHatchlingEntity.createHatchlingAttributes());
        FabricDefaultAttributeRegistry.register(JORMUNGANDR, JormungandrEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(QUETZALCOATL, QuetzalcoatlEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(JORMUNGANDR_HATCHLING, BossHatchlingEntity.createHatchlingAttributes());
        FabricDefaultAttributeRegistry.register(SCULK_VILLAGER, SculkVillagerEntity.createSculkVillagerAttributes());
        FabricDefaultAttributeRegistry.register(SCULK_IRON_GOLEM, SculkIronGolemEntity.createSculkIronGolemAttributes());
        FabricDefaultAttributeRegistry.register(SCULK_SNAKE, SculkSnakeEntity.createSculkSnakeAttributes());
        FabricDefaultAttributeRegistry.register(SCULK_BAT, SculkBatEntity.createSculkBatAttributes());
        FabricDefaultAttributeRegistry.register(SCULK_CRAWLER, SculkCrawlerEntity.createSculkCrawlerAttributes());
        FabricDefaultAttributeRegistry.register(SCULK_SPIDER, SculkSpiderEntity.createSculkSpiderAttributes());
        FabricDefaultAttributeRegistry.register(GALE_SERPENT, GaleSerpentEntity.createGaleSerpentAttributes());
        FabricDefaultAttributeRegistry.register(AMETHYST_SCARAB, AmethystScarabEntity.createAmethystScarabAttributes());
        FabricDefaultAttributeRegistry.register(BLIGHTCAP_SLIME, BlightcapSlimeEntity.createBlightcapSlimeAttributes());
    }
}
