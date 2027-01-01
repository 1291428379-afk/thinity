# Changelog

## 0.2.43-alpha - 2027-01-01

### Added

- Replaced the two remaining placeholder boss visuals with original GeckoLib models, animations and 512x512 textures:
  - **Pharaoh Serpent** (boss, tomb-serpent minions and hatchlings): a crowned cobra with a wide pharaoh-nemes hood (gold/indigo/turquoise stripes), rearing gold uraeus, hanging lappets, gold headband, teal/gold scales, sand belly, crimson jaw and amber eyes. New geo has 11 bones and 15 cubes; animations: `idle` (loop), `summon` (1.5 s), `roar` (1.7 s), `bite` (0.45 s) and `walk` (1.0 s, reused by hatchlings).
  - **Jormungandr** (boss and hatchlings): a giant void serpent with obsidian/purple scales, glowing magenta cracks, pale lavender belly, crystal dorsal fins, curved crystal horns, a forehead void gem, magenta eyes and ivory fangs. New geo has 10 bones and 28 cubes; animations: `idle` (loop), `devour` (2.0 s), `charge` (0.7 s), `bite` (0.45 s), `roar` (1.2 s) and `walk` (1.0 s, reused by hatchlings).
- Boss animation controllers:
  - `PharaohSerpentEntity` now implements `GeoEntity`: idle loop plus triggerable `summon` / `roar` / `bite`; casts trigger `summon` or `roar` in `startCast`, successful melee calls trigger `bite`, and the phase-two transition triggers `roar` when not casting.
  - `JormungandrEntity` now implements `GeoEntity`: idle loop plus triggerable `devour` / `charge` / `bite` / `roar`; `startCast` triggers `devour` or `charge`, successful melee calls trigger `bite`, and the phase-two transition triggers `roar` when not casting.
  - `PharaohSerpentMinionEntity` now implements `GeoEntity` with an idle loop and a `bite` trigger on successful melee hits (used by the tomb-serpent minions).
- Client rendering: new `PharaohSerpentModel`/`PharaohSerpentRenderer` (scale 2.2), `JormungandrModel`/`JormungandrRenderer` (scale 2.6), plus hatchling and tomb-serpent models/renderers that reuse the adult assets at smaller scales. The former obsidian/crying-obsidian block placeholders are no longer registered; the boss bar and all combat logic are unchanged.
- README/art-source notes updated; version bumped to 0.2.43-alpha. Guide content is unchanged from 0.2.42 (7 categories / 18 entries, 17 built-in pages).

### Verified

- Build clean; 435 JSON valid.
- Server smoke: summoned `thinity:pharaoh_serpent` (200 HP), `thinity:jormungandr` (200 HP), a tomb serpent and both hatchlings; all remained alive with no server errors. Lowering each boss to 90 HP triggered phase two: Pharaoh Serpent summoned tomb serpents (and the phase-two `roar` animation trigger ran) and Jormungandr's phase-two trigger ran; killing both bosses discarded the tomb serpents and produced no errors. Gameplay values and egg/altar flows were not changed.
- Offline preview renders of both models from front/back/side were generated from the actual geo+texture to check silhouettes, faces, eyes and texture mapping.
- Not live-viewed: client-side model/texture loading, animation playback and blending (idle/cast/phase/bite), hitbox-to-model alignment, hatchling/minion visuals and melee feel. These remain a first pass and need an in-game look.

## 0.2.42-alpha - 2027-01-01

### Added

- **Quetzalcoatl**, the fifth and final main-line boss, completing the 5/5 boss line:
  - New airborne GeckoLib boss (320 HP, 6 armour, 1500 XP): custom flight/hover movement, a telegraphed dive (12 damage, knockback, Slowness II), a 12-block gale burst (5 damage, knockback, 6 s Slow Falling) and, in phase two, cosmetic lightning strikes (8 damage, Glowing; 12-tick warning sparks). At half health it calls two Gale Serpents. No vanilla melee; all damage comes from the custom attacks.
  - New model, animation and 128x128 texture: feathered serpent with added wing and crest geometry on an emerald/gold/crimson palette, plus an original 16x16 Quetzalcoatl Plume item texture and spawn egg.
- **Quetzalcoatl Sky Temple** (`thinity:quetzalcoatl_temple`): a 19x16x19 open-air Snakestone / Amethyst-Inlaid / Snake Jade temple with four pillar spires, four crystal braziers, a stepped dais, entrance stairs, a Quetzalcoatl Altar at the centre and two chests. Template + structure JSON + template pool + structure set (`thinity:snake_island_spread`, spacing 20, separation 6, salt 247810165) + biome tag (Wind-Serpent Meadow, Amethyst Sky Isles, Snakestone Barrens, Serpentwood Thicket); locate with `/locate structure thinity:quetzalcoatl_temple`.
- **Quetzalcoatl Altar** (`thinity:quetzalcoatl_altar` + block entity): accepts the four boss trophies (King Cobra Venom Sac, Blaze Serpent Reverse Scale, Pharaoh's Golden Serpent Crown, World Serpent Scale) in any order via right-click; each consumes one in survival and shows progress. The fourth starts a 3-second cosmetic thunder ritual with a block-entity ticker, then summons Quetzalcoatl above the altar. On defeat the four trophies are returned to the activator (or dropped beside the altar if the player is offline/full) and the altar resets, so the fight is repeatable. New altar side/top/bottom/active textures, blockstate and active model.
- New items and creative-tab entries: `thinity:quetzalcoatl_plume` (final-boss trophy, also the advancement icon), `thinity:quetzalcoatl_spawn_egg`, and the Quetzalcoatl Altar.
- New loot: `thinity:chests/quetzalcoatl_temple` (4-7 rolls: Snake Jade, Sculk Ingots, Amethyst Shards, Sculk Experience, Snake Jade Blocks, Frost Crystal Blocks, Growth/Delay Stones and a rare Warden Head) and `thinity:entities/quetzalcoatl` (Quetzalcoatl Plume, 10-16 Snake Jade, 4-8 Sculk Ingots, 2-4 Sculk Experience, 50% Growth Stone, 50% Delay Stone, 35% Warden Head).
- Advancement **Feathered Storm** (`thinity:quetzalcoatl`), parent `thinity:end`.
- Guide updates: new Patchouli entry `quetzalcoatl` (3 pages) under a renamed "Serpent Kings and Quetzalcoatl" bosses category; progression now describes the 5/5 main line; book version 2 -> 3; built-in book grew from 15 to **17 pages** (`page16` temple/ritual, `page17` fight/rewards) with an updated `page15` and landing text; Patchouli is now 7 categories / 18 entries per language.

### Verified

- Build clean; 431 JSON valid; server smoke with Patchouli 1.21.1-93-FABRIC present: zero error lines.
- `/place template thinity:quetzalcoatl_temple` placed the altar at the expected position and both chests bound to `thinity:chests/quetzalcoatl_temple`; `/loot spawn` works for the chest loot (4 items) and the boss loot (6 items).
- Ritual ticker/spawn path exercised by injecting `Trophies=15, RitualTicks=20` into the placed altar block entity: Quetzalcoatl spawned above the altar with 320 HP and remained alive; a boss bar and no-target hover ran without errors. Lowering its health to 100 triggered phase two and summoned 2 Gale Serpents. `/kill` dropped `thinity:quetzalcoatl_plume` and the other loot, returned all four trophies as item entities near the altar, and reset the block entity (`Trophies: 0, BossSpawned: 0b`).
- `/locate structure thinity:quetzalcoatl_temple` works in `thinity:snake_dimension`; an actual forceloaded generated temple was found and contained 1 Quetzalcoatl Altar (Y 160-169 slice at the located site).
- Not live-viewed: the client-side model/texture/wings/animation, flight and attack feel, boss bar rendering, and the player right-click trophy insertion were not clicked in a live client (the countdown/spawn/death path was exercised through block-entity state injection). Balance is a first pass.

## 0.2.41-alpha - 2027-01-01

### Added

- Expanded the in-game guide book to cover the 0.2.38-0.2.40 content:
  - Two new Patchouli categories: **Sculk** and **Snake Realm**.
  - Ten new Patchouli entries per language (17 total): `sculk_furnace`, `sculk_enchanting`, `sculk_slayer`, `sculk_anvil`, `sculk_gear`, `sculk_foods`, `snake_realm_biomes`, `snake_realm_structures`, `snake_realm_mobs`, `snake_realm_blocks`.
  - A new final page in the `progression` entry ("0.2.40 New Content: Snake Realm & Sculk") and a refreshed landing text.
  - Sculk entries cover the furnace recipe/fuel/2x smelting/special recipes and XP item; the enchanting table's 10-50 level and 1-5 Echo Shard costs with the level 4-6 multi-enchant odds; Dominion vs Regular Slayer (levels, penalties, exclusivity, VI-only-from-table); the Sculk Anvil's no-Too-Expensive, VI preservation and 5+5->VI rules; the armour/tools/bow/scepter recipes and stats; and the five foods.
  - Snake Realm entries cover the nine biomes, the six structures with `/locate` ids and loot themes, the three new creatures, and the 13 new building blocks with their recipes.
- Rebuilt the built-in written guide (fallback when Patchouli is not installed) from 4 to **15 pages** (`book.thinity.snake_guide.page5`..`page15`, English and Chinese), covering the same topics in brief, plus an updated landing text.
- Patchouli `book.json` version 1 -> 2.

### Verified

- Build clean; 414 JSON valid; server smoke with Patchouli 1.21.1-93-FABRIC present: zero error lines, guide resources loaded. Structural check: 7 categories and 17 entries in both `en_us` and `zh_cn`; all 10 new entries use valid `patchouli:text` pages; built-in pages 1-15 present in both lang files. Patchouli UI was not opened live, and the client-side rendering of the new pages has not been viewed.

## 0.2.40-alpha - 2027-01-01

### Added

- Rebuilt the Sky Ruin (`snake_realm_ruin`, 13x9x13) using the new block set: Snakestone Bricks/cracked/chiseled, Snakestone Pillar corners, Brick Stair/Slab steps, Amethyst-Inlaid floor inlays, Snake Jade Block/Lamp altar and chest; same loot table.
- Four new biome-themed ruins (NBT templates, structure JSON, template pools, structure sets, custom island placement, biome tags and chest loot tables):
  - Jade Shrine (`jade_shrine`, 9x8x9; Jadecore Quarry / Amethyst Sky Isles / Serpentwood Thicket / Snakestone Barrens): pillar-ringed jade altar, Snake Jade Lamps, Amethyst-Inlaid accents, chest `thinity:chests/jade_shrine`.
  - Ashen Watchtower (`ashen_watchtower`, 9x11x9; Cinder Serpent Wastes): broken Ashen Brick tower with doorway, windows, battlements, Snakestone Pillar spines, cross-beams and lamp; chest `thinity:chests/ashen_watchtower`.
  - Frost Obelisk (`frost_obelisk`, 7x12x7; Frostscale Expanse): stepped Snakestone/Amethyst-Inlaid pedestal with a Frost Crystal + Snakestone Pillar obelisk, side crystals and Snake Jade Lamp; chest `thinity:chests/frost_obelisk`.
  - Dune Arch (`dune_arch`, 9x7x9; Drifting Dunes): Snakestone arch with pillar legs, Chiseled Snakestone keystone, Amethyst-Inlaid accents, fallen pillar and lamp posts; chest `thinity:chests/dune_arch`.
- New chest loot tables (4-7 uniform rolls) reusing existing Snake Realm materials, rare templates/Warden Head, and new building blocks (Jade Shrine: jade block/template; Ashen Watchtower: ashen bricks; Frost Obelisk: frost crystal blocks; Dune Arch: inlaid snakestone).

### Verified

- Build clean; 390 JSON valid; zero server errors. `/place template` confirmed all five ruin chests bind the right LootTables; `/loot spawn` works for all four new tables (4-5 items); `/locate structure` finds all four new ruins in `thinity:snake_dimension`; actual forceload generation produced one chest from each new ruin (broader Y scan); rebuilt Sky Ruin template chest also confirmed. Client-side visuals/rotation overlap not viewed.

## 0.2.39-alpha - 2027-01-01

### Added

- Snake Realm building block set (13 blocks; 16x16 original textures, blockstates/models/item models, loot tables, recipes, bilingual names, Building Blocks + Thinity tabs):
  - Snakestone, Snakestone Bricks, Cracked Snakestone Bricks, Chiseled Snakestone, Snakestone Pillar (axis), Snakestone Brick Stairs, Snakestone Brick Slab (vanilla-style double-slab drop).
  - Serpentgrass Block (`serpent_grass_block`) distinct from the existing Snake Grass Block; now the top block of Serpentwood Thicket (JUNGLE) islands.
  - Snake Jade Block (9 jade <-> block), Snake Jade Lamp (light 15; jade block + shroomlight).
  - Amethyst-Inlaid Snakestone, Frost Crystal Block (light 4), Ashen Bricks.
- Worldgen hookup: Snakestone Barrens (STONE) island tops become Snakestone and 20% of their stone interior becomes Snakestone (ores unchanged); Serpentwood (JUNGLE) island tops become Serpentgrass Block. Both are natural sources for the new building set.
- Recipes (Snakestone from 4 Stone + 1 Sculk; brick/stairs/slab variants; cracked by smelting; chiseled from two slabs; pillar; serpent grass from 2 Grass + 1 Snake Jade; jade block/lamp; inlaid/frost/ashen blocks), mineable/pickaxe + needs_iron_tool tags for the 12 stone-like blocks, shovel/dirt tags for Serpentgrass, and creative-tab entries.

### Verified

- Build clean; 370 JSON valid; zero server errors. Placed and state-checked Snakestone, stairs, slab, pillar (axis=x), Jade Lamp, Serpentgrass, inlaid, frost and ashen blocks; stairs/slab loot dropped correctly; generation sample found 321 Serpentgrass blocks on the JUNGLE satellite at (-116, 12) and 2336 Snakestone blocks on the STONE group centre at (-80, -73); no errors. Client-side textures/models and crafting UI not live-viewed.

## 0.2.38-alpha - 2027-01-01

### Added

- Four new Snake Realm biomes with matching new floating-island types (`BIOME_COUNT` 5 -> 9; order in dimension JSON: wind meadow, amethyst sky isles, venom-fungus wilds, snakestone barrens, jadecore quarry, serpentwood thicket, drifting dunes, frostscale expanse, cinder serpent wastes):
  - Serpentwood Thicket (`serpentwood_thicket`, JUNGLE): grass/dirt islands, jungle trees + warm flowers + ferns as features, green glow firefly particles, basalt-deltas wind loop, snake hisses, snakes (14, 2-4) + sculk bats/crawlers; random ferns on top.
  - Drifting Dunes (`drifting_dunes`, DESERT): sand/sandstone islands, dead bushes and cacti features, warm dune sky/fog, white-ash dust, hisses, snakes (9, 1-3) + sculk crawlers; random dead bushes on top.
  - Frostscale Expanse (`frostscale_expanse`, FROST): snow/packed-ice islands, snowy trees/flowers, snowflake particles, hisses, snakes (7, 1-3) + amethyst scarabs/sculk bats; random thin snow layers on top.
  - Cinder Serpent Wastes (`cinder_serpent_wastes`, ASHEN): basalt/blackstone islands, smoky dark sky/fog, ash particles, soul-sand-valley loop, hisses, sculk snakes/crawlers/bats/spiders (no passive snakes); no vegetation.
- Island-type roll rebalanced to 9 types while keeping ORE exactly on the old 65..79 range (existing Jadecore Quarry large islands and 0.6% Snake Jade Ore stay in place): GRASS 0-29, JUNGLE 30-42, STONE 43-52, DESERT 53-64, ORE 65-79, CRYSTAL 80-85, FROST 86-89, MUSHROOM 90-94, ASHEN 95-99.
- Sky Ruin now allowed in all nine biomes; Serpent Hatchery allowed in all except Amethyst Sky Isles.
- Bilingual names for the four new biomes.

### Verified

- Build clean; 298 JSON valid; zero server errors. `/locate biome` finds all nine Snake Realm biomes in `thinity:snake_dimension`; Snake Jade Ore still generates on the Jadecore Quarry sample (254 replaced blocks in the 32x32x100 sample). Client-side sky/fog/particles/sounds, tree/fern/cactus growth and natural spawn tables not yet viewed live.

## 0.2.37-alpha - 2027-01-01

### Added

- Snake Realm structure generation:
  - Sky Ruin (`thinity:snake_realm_ruin`, 13x9x13 NBT template): broken stone-brick/quartz ruin, four unequal pillars, shroomlight braziers, sculk-altar with jade crown and a chest; all five Snake Realm biomes.
  - Serpent Hatchery (`thinity:serpent_hatchery`, 11x7x11 NBT template): bone-ribbed nest, sniffer egg + turtle eggs, shroomlights and a chest; Wind-Serpent Meadow, Venom-Fungus Wilds, Snakestone Barrens and Jadecore Quarry.
  - Custom `thinity:snake_island_spread` structure placement: random-spread candidates are rejected unless the chunk centre lies on an island of radius >= 20 with at least 9 blocks of clearance from the edge; uses `WORLD_SURFACE_WG` projection onto the island top. Registered via `Registries.STRUCTURE_PLACEMENT`.
  - Structure JSON, template pools, structure sets, biome tags and two chest loot tables (`thinity:chests/snake_realm_ruin`, `thinity:chests/serpent_hatchery`). Loot uses existing materials (Snake Jade, Sculk Ingots, Echo Shards, Sculk Experience, amethyst, bone, food) plus rare templates/Warden Head and rare serpent eggs; no new gear.

### Verified

- Build clean; 294 JSON valid; zero server errors. `/locate structure` finds both structures in `thinity:snake_dimension`; actual forceload generation produced both chests; `/place template` confirms the ruin chest binds `thinity:chests/snake_realm_ruin`; `/loot spawn` works for both tables (5-8 / 5-7 items). Client-side look, random rotation/overlap and live chest opening not yet viewed.

## 0.2.36-alpha - 2027-01-01

### Balance pass (recent content)

- Sculk Enchanting Table: multi-enchant chance now scales with the tier instead of the old flat 60% multi rate from level 4 onward. Level 4: 60% x1 / 25% x2 / 15% x3 (was 40/15/25/15/5). Level 5: 50% x1 / 20% x2 / 20% x3 / 10% x4 (was 40/15/25/15/5). Level 6 keeps the exciting 40% x1 / 15% x2 / 25% x3 / 15% x4 / 5% x5 distribution. Costs, 6-level exclusivity and multi-enchant start at the third option are unchanged.
- Sculk Experience recipe: 1 Bottle o' Enchanting + 1 Echo Shard + 1 Sculk now yields 1 (was 2), making 5+5 -> VI promotions and extra VI levels a real choice.
- Sculk Bone Bow: durability 600 -> 500, enchantability 18 -> 12; arrows now apply Poison II for 4s + Darkness for 2s (was 5s + 3s). Poison-arrow identity is unchanged.
- Sculk Scepter: targeting range 32 -> 24 blocks. The explicit 10 sonic damage / 6s cooldown / 4-health cost are unchanged.
- Sculk Pie: Absorption I 10s -> 8s (Night Vision 30s unchanged).
- Sculk Roast: 9 hunger / 1.2 saturation -> 8 hunger / 1.0 saturation; Strength I 30s -> 20s, Speed I 20s -> 15s.
- Sculk Echo Brew: Night Vision 90s -> 60s, Regeneration I 8s -> 6s; Glowing 20s (the drawback) unchanged.
- Snake Realm mobs: Amethyst Scarab armour 6 -> 5, spawn weight 8 -> 7 and group size 2-4 -> 1-3, echo shard chance 1/6 -> 1/8; it also no longer inherits the silverfish burrow-and-vanish goal (it keeps melee, targeting and wandering instead of disappearing into stone). Blightcap Slime spore cooldown 5s -> 6s and radius 4.5 -> 4.0 blocks, spawn weight 5 -> 4; Gale Serpent Sculk Experience chance 1/6 -> 1/8.
- Snake Jade Ore in ORE islands: 0.8% -> 0.6% of ore-island stone (still a real Snake Realm source).
- Deliberately unchanged: Sculk Anvil has no "Too Expensive" cap and the same 5+5->VI / existing-VI rules; Sculk Scepter's 10 damage, 6s cooldown and 4-health cost; level 6 still comes only from the Sculk Enchanting Table / VI books; no changes to older bosses, Snake Jade set or enchantments.

### Verified

- Build clean; JSON validation passes. No live combat/table roll test was performed; the above are data/constant changes.

## 0.2.35-alpha - 2027-01-01

### Added

- Three Snake Realm exclusive creatures, each with a spawn egg in the Spawn Eggs tab, custom texture, renderer, loot table and biome spawner entry:
  - Gale Serpent (`gale_serpent`; Wind-Serpent Meadow + Amethyst Sky Isles): 18 HP hovering wind serpent. Custom flight AI circles its home island, dives at survival players within 16 blocks for 2 melee damage, 0.8 knockback and Slowness I for 2s; cloud/white-ash particles and phantom swoop sound. Drops 1-3 feathers, 1/3 phantom membrane and 1/6 Sculk Experience.
  - Amethyst Scarab (`amethyst_scarab`; Amethyst Sky Isles): 12 HP, 6 armour silverfish relative; 2.5-damage bite applies Slowness II for 3s, with amethyst chime and end-rod sparks. Drops 1-2 amethyst shards and 1/6 echo shard.
  - Blightcap Slime (`blightcap_slime`; Venom-Fungus Wilds): 16 base HP fungal slime; every 5s (when a survival player is within 4.5 blocks) it releases a spore cloud applying Poison I for 4s + Darkness for 3s, with soul particles and slime-jump sound. Drops 1-2 Sculk Berries plus glow berries or sculk; splits like a vanilla slime.
- Custom textures: pale wind serpent, amethyst scarab, dark teal blightcap slime; Gale Serpent reuses the snake GeoModel/animation with a new model class and renderer.
- Biomes updated: gale serpents added to Wind-Serpent Meadow and Amethyst Sky Isles, amethyst scarabs to Amethyst Sky Isles, blightcap slimes to Venom-Fungus Wilds.

### Verified

- Server smoke: all three entity types register, attributes load, spawn eggs register, summoned mobs tick without errors; Gale Serpent hovered/moved from its spawn point and health values read 18 (gale serpent), 12 (amethyst scarab) and 4 (size-1 blightcap slime); zero server errors. Client rendering, dive/bite/spore combat, natural biome spawn rates and loot drops still need a live player test.

## 0.2.34-alpha - 2027-01-01

### Added

- Five Snake Realm biomes driven by a new custom `thinity:snake_islands` biome source (per-island-type selection; void falls back to the nearest group-centre island type):
  - Wind-Serpent Meadow (`wind_serpent_meadow`): grass islands, bright cyan sky, cloud wind particles, snake herds (2-5), occasional snake hiss, plains vegetation.
  - Amethyst Sky Isles (`amethyst_sky_isles`): crystal islands, violet sky/fog, end-rod sparkles, amethyst chime additions, snakes + sculk bats.
  - Venom-Fungus Wilds (`venom_fungus_wilds`): mushroom islands, dark teal sky/fog, sculk-soul particles, soul-sand-valley wind loop, hisses, sculk snakes/crawlers/bats/spiders.
  - Snakestone Barrens (`snakestone_barrens`): stone islands, pale grey-blue sky, drifting white ash, snakes + rare sculk spiders.
  - Jadecore Quarry (`jadecore_quarry`): ore islands, jade-green sky/fog, glow particles, chimes, snakes + sculk bats.
- Each biome has its own sky/fog/water/grass/foliage colours, ambient loop + mood/additions sounds and particle config. Existing Snake Realm portal/dimension type are unchanged.
- Snake Jade Ore now generates in Snake Realm ORE islands (0.8% of ORE-island stone, replacing some plain stone before the vanilla ore rolls; existing vanilla ores remain).
- Bilingual biome names.

### Verified

- Server smoke: custom biome source loads cleanly; all five biomes can be located in `thinity:snake_dimension`; a 32x32x100 sample of the ORE group-centre island replaced 346 Snake Jade Ore blocks; zero server errors. Client-side sky/fog colours, particles, ambient sounds and natural spawn tables still need an in-game look.

## 0.2.33-alpha - 2027-01-01

### Added

- Sculk food series, five custom food/drink items with 16x16 textures, models, effect tooltips and Food & Drinks tab entries:
  - Sculk Berries (snack, 2 hunger, Night Vision 20s)
  - Sculk Stew (7 hunger, Regeneration I 6s + Night Vision 60s, bowl returned, stacks to 1)
  - Sculk Pie (8 hunger, Absorption I 10s + Night Vision 30s)
  - Sculk Roast (9 hunger, Strength I 30s + Speed I 20s)
  - Sculk Echo Brew (drink, always edible, Night Vision 90s + Regeneration I 8s + Glowing 20s, glass bottle returned, stacks to 16)
- Five shapeless recipes using Sculk, sculpt berries, vanilla berries, mushroom, sugar/wheat/egg, cooked beef, honey bottle and echo shard.

### Verified

- Server smoke: all five foods register and load cleanly; recipes resources validate. Actual eating, effects, container return and drinking animation need a live player to verify.

## 0.2.32-alpha - 2027-01-01

### Changed

- Snake Jade armor set (helmet, chestplate, leggings, boots): each piece now has max stack size 1.

## 0.2.31-alpha - 2027-01-01

### Added

- Sculk Scepter (`thinity:sculk_scepter`): 1 Warden Head above 2x3 Sculk Ingots; custom 16x16 Warden-head scepter texture and handheld model, COMBAT creative tab entry, tooltip and bilingual messages.
- Right-click sonic boom: targets the first living entity in line of sight within 32 blocks (solid blocks block it); deals 10 sonic-boom damage with the vanilla Warden damage source (bypasses armor/shields), plays the Warden sonic boom sound, draws the sonic boom particle beam, and applies a small knockback.
- 6-second (120-tick) item cooldown and a 4-health (2 hearts) direct health cost per successful cast; requires more than 4 health. No target or insufficient health means no health cost and no cooldown. Health cost ignores armor/Resistance and also applies in creative.

### Verified

- Server smoke: scepter, Warden Head and 6 Sculk Ingot items register correctly; clean server start. The actual right-click/beam/cooldown/health-cost path needs a live player to verify.

## 0.2.30-alpha - 2027-01-01

### Added

- Sculk Bone Bow (`thinity:sculk_bone_bow`): 3 Bones + 2 Sculk Ingots + 3 String in a bow shape; 600 durability, 18 enchantability, custom pull-state textures/models, COMBAT creative tab entry, bow-enchantment and durability tags so it works with the Sculk Enchanting Table, Sculk Anvil and vanilla bow enchantments.
- Sculk Bone Arrow (`thinity:sculk_bone_arrow`): projectile fired by the bow; on hitting a living entity applies Poison II for 5 seconds and Darkness for 3 seconds, with soul particles. Reuses vanilla arrow physics, renderer and pickup.
- Bilingual item/entity names and item tooltip (Poison II 5s + Darkness 3s).

### Verified

- Server test: arrow hit a cow and applied poison (amplifier 1) and darkness; cow took arrow damage; item registration and server start clean.

## 0.2.29-alpha - 2026-12-27

### Added

- Sculk Experience (`thinity:sculk_experience`, stacks to 16): shapeless recipe of 1 Bottle o' Enchanting + 1 Echo Shard + 1 Sculk -> 2. Original glowing-orb item texture.

### Changed

- Sculk Anvil now has a third, Sculk Experience-only slot (left of the first input) on a custom screen and no longer has the vanilla "Too Expensive" 40-level limit: costs can exceed 40 and are paid normally when the player has enough levels; the screen shows the real cost and never displays "Too Expensive".
- Two equal level-V enchantments (5+5) now become VI when the extra slot has one Sculk Experience per newly created VI enchantment; the items are consumed when the result is taken. Without enough Sculk Experience the result stays V. Existing VI from inputs is still preserved (VI book -> VI, 6+5 -> VI, 6+6 -> VI). The screen shows a live "Need Sculk Experience: N" indicator when 5+5 could create VI.

## 0.2.28-alpha - 2026-12-27

### Added

- Sculk Anvil (`thinity:sculk_anvil`): crafted with 3 Sculk Ingot Blocks + 4 Sculk Ingots using the vanilla anvil pattern. Keeps vanilla anvil combining/repair/rename, XP costs and GUI, but never chips or breaks.
- Sculk Anvil menu preserves pre-existing level VI enchantments from inputs (level VI book onto gear, 6+5, 6+6 -> VI) while 5+5 remains capped at V, so level VI still only originates from the Sculk Enchanting Table. Includes custom anvil block/texture/model, loot table, recipe and bilingual names.

## 0.2.27-alpha - 2026-12-26

### Changed

- Multi-enchantment rolls now start at the third option (30 levels + 3 Echo Shards -> level 4 enchantment) instead of enchantment level 3. The first two options (level 2 and level 3) always give a single enchantment; options 3-5 use the 60%/45%/20%/5% multi-enchantment chances.

## 0.2.26-alpha - 2026-12-26

### Changed

- Sculk Enchanting Table multi-enchantment rolls: starting at target enchantment level 3 (the 20 levels + 2 Echo Shards tier), one activation adds 1-5 enchantments with 60% chance of at least 2, 45% at least 3, 20% at least 4 and 5% at least 5 (effective distribution: 40% / 15% / 25% / 15% / 5% for 1-5 enchantments). All added enchantments use the selected tier level and remain subject to item support, existing enchantments, duplicates and exclusive sets; unavailable slots simply stop at the number of compatible enchantments.

## 0.2.25-alpha - 2026-12-26

### Changed

- Sculk Enchanting Table now ignores the vanilla maximum level for all eligible non-treasure enchantments, allowing every enchantment in its pool to be applied at levels 2-6. Level 6 (and any level above an enchantment's normal cap) can only come from this table.
- Dominion Slayer and Regular Slayer now have a normal maximum of V, so the vanilla enchanting table, anvil, loot and `/enchant` stay capped at V like every other enchantment. Their level VI effects are still available through the Sculk Enchanting Table.

## 0.2.24-alpha - 2026-12-26

### Added

- Sculk Ingot Block (`thinity:sculk_ingot_block`): 3x3 Sculk Ingots -> block, plus a shapeless reverse recipe back to 9 ingots.
- Sculk Enchanting Table (`thinity:sculk_enchanting_table`): custom station shaped like the vanilla enchanting table recipe, with 4 Sculk Ingot Blocks replacing obsidian, 2 diamonds and 1 book.
- Sculk Enchanting Table GUI with five tier buttons: 10 levels + 1 Echo Shard -> level 2; 20 + 2 -> level 3; 30 + 3 -> level 4; 40 + 4 -> level 5; 50 + 5 -> level 6. Echo Shards are consumed from the player's inventory. Each tier picks a random compatible non-treasure enchantment at that exact level (weighted by enchantment weight), respecting existing enchantments, max levels and exclusive sets; plain books become enchanted books. The screen shows the player's Echo Shard count and the table has its own block entity, block model, textures, loot tables and recipes.
- Both custom slayer enchantments added to `#minecraft:in_enchanting_table` so they are part of the enchanting pool.

## 0.2.23-alpha - 2026-12-26

### Added

- Regular Slayer (`thinity:regular_slayer`): weapon enchantment with levels I-VI. Deals +3 / +6 / +9 / +12 / +18 / +24 damage to living targets that are neither undead nor arthropods (levels I-IV add +3 each, levels V-VI add +6 each); players are excluded and undead/arthropods receive no bonus.
- Regular Slayer and Dominion Slayer now share `#thinity:exclusive_set/slayer`, which also contains Sharpness, Smite, Bane of Arthropods, Impaling, Density and Breach, so the two slayer enchants cannot stack with each other or with vanilla damage enchantments.
- Low-weight Regular Slayer enchanted book added to the `jiangliww_gear` reward chest.

## 0.2.22-alpha - 2026-12-25

### Changed

- Dominion Slayer now uses a per-level lookup curve: +2.5 / +5 / +7.5 / +10 / +15 / +20 damage at levels I-VI (levels I-IV add +2.5 each; levels V-VI add +5 each). Slowness IV and the damage-enchantment exclusivity remain unchanged.

## 0.2.21-alpha - 2026-12-25

### Changed

- Dominion Slayer damage is now +1.0 at level I and rises by +0.8 per level, reaching +5.0 at level VI (instead of +15). The Slowness IV component remains.
- Dominion Slayer uses its own `#thinity:exclusive_set/dominion_slayer` set containing Sharpness, Smite, Bane of Arthropods and the other vanilla damage enchantments, so it cannot be combined with any of them. Removed the vanilla exclusive-set tag override.

## 0.2.20-alpha - 2026-12-25

### Added

- Dominion Slayer (`thinity:dominion_slayer`): new weapon enchantment with levels I-VI. Combines Smite and Bane of Arthropods: +2.5 damage per level to undead and arthropods, plus Slowness IV on arthropods (1.5s, +0.5s per level above I).
- Supported on `#minecraft:enchantable/weapon` in the main hand, available from the enchanting table and combinable in an anvil up to level VI; joins `#minecraft:exclusive_set/damage` so it conflicts with Sharpness/Smite/Bane and other damage enchantments.
- Low-weight Dominion Slayer enchanted book added to the `jiangliww_main` reward chest.

## 0.2.19-alpha - 2026-12-25

### Added

- Three weighted reward-room loot tables for the custom `jiangliww` structure: `thinity:chests/jiangliww_main`, `thinity:chests/jiangliww_gear` and `thinity:chests/jiangliww_supplies`. Each table has a single weighted pool rolling 8-12 items; rare Sculk gear, smithing templates, Warden Head, enchanted golden apples and enchanted books have low weights, while materials are common.

## 0.2.18-alpha - 2026-12-21

### Changed

- Full Sculk armor set bonus now grants immunity to both Darkness and Blindness, and refreshes Night Vision plus Resistance III (amplifier 2, 60% damage reduction) while the full set is worn.

## 0.2.17-alpha - 2026-12-21

### Changed

- Sculk Villager now picks up / accepts exactly one Snake Jade per barter. While the 5-second trade is pending it ignores other ground Snake Jade and right-clicking with Snake Jade no longer consumes the item. After the reward is thrown it moves on to the next jade. Old saves with queued barters are clamped to one; inconsistent timer state is repaired on load.

## 0.2.16-alpha - 2026-12-21

### Changed

- All five Sculk tool recipes (sword, pickaxe, axe, shovel, hoe) now use Diamonds in place of sticks. The Sculk Ingot positions and the armor recipes are unchanged.

## 0.2.15-alpha - 2026-12-21

### Added

- Sculk gear set crafted from Sculk Ingots using the vanilla diamond tool/armor recipe shapes: Sculk Sword, Pickaxe, Axe, Shovel, Hoe, Helmet, Chestplate, Leggings and Boots.
- Sculk tools: 2000 durability, 9.5 mining speed, 4 attack damage, 18 enchantability and netherite mining tier; repaired with Sculk Ingots.
- Sculk armor: 4/9/7/4 defense, 4 toughness, 0.15 knockback resistance and 18 enchantability; repaired with Sculk Ingots. Wearing the full set grants immunity to Darkness.
- Original sculk tool icons, recolored (from the project's own Water armor art) armor icons and armor layers.

## 0.2.14-alpha - 2026-12-21

### Added

- Sculk Ingot (`thinity:sculk_ingot`): exclusive Sculk Furnace recipe Diamond Ingot -> Sculk Ingot (100 ticks / 5 seconds at 2x speed). Only Sculk block or Echo Shard fuel works; vanilla furnaces cannot smelt it and other fuels do nothing.
- Sculk Ingot item texture and English/Chinese names.

### Changed

- The Sculk Furnace input slot and GUI now accept Diamond Ingot for the exclusive conversion.

## 0.2.13-alpha - 2026-12-21

### Added

- Diamond Ingot (`thinity:diamond_ingot`): shapeless crafting recipe of 1 Iron Ingot + 1 Diamond -> 1 Diamond Ingot, with an original item texture and English/Chinese names. Currently a crafting material for future diamond-tier recipes.

## 0.2.12-alpha - 2026-12-21

### Added

- Sculk Furnace: upgraded general furnace that smelts all vanilla furnace recipes at 2x speed, plus the exclusive Sculk block -> Echo Shard recipe (2.5 seconds). Fueled by Sculk blocks (1600 ticks) or Echo Shards (2400 ticks).
- Sculk Furnace block model with glowing lit front, custom GUI (vanilla furnace layout, recipe book support), hopper support (top input, sides fuel, bottom output), inventory drops on break, and a crafting recipe (7 deepslate + 1 sculk + 1 echo shard).

## 0.2.11-alpha - 2026-12-21

### Added

- Sculk Bat (`thinity:sculk_bat`): 8 HP flying pest that screeches at players within 6 blocks, hitting a 5-block radius for 2 damage + Darkness 4s + Slowness 2s (8-second cooldown). Spawns in the Deep Dark and underground villages; has a spawn egg.
- Sculk Crawler (`thinity:sculk_crawler`): 10 HP silverfish-like swarm hunter; bites apply Slowness 3s + Darkness 2s and damaging one gives nearby crawlers Speed. Spawns in Deep Dark/villages with a spawn egg.
- Sculk Spider (`thinity:sculk_spider`): 16 HP venomous ambusher; bites apply Poison 3s + Darkness 2s and it leaps toward targets 3-8 blocks away. Spawns in Deep Dark/villages with a spawn egg.
- Loot tables for all three small mobs (sculk, echo shards, spider string).

### Changed

- Added the small mobs to Deep Dark biome spawns and underground village monster spawns.

## 0.2.10-alpha - 2026-12-21

### Added

- Sculk Snake (`thinity:sculk_snake`): neutral, tameable GeckoLib snake spawning in underground villages and the Deep Dark, with a dedicated spawn egg and texture.
- Wild Sculk Snakes guard a 6-block territory and bite for Darkness 4s + Poison 3s. Sonic Hiss charges for 1 second and hits a 5-block radius around the target for 4 damage, Darkness 6s and Slowness 3s (8-second cooldown).
- Right-click a wild Sculk Snake with Snake Jade to tame it. Tamed snakes follow their owner, attack hostile mobs, defend their owner, heal with Snake Jade and toggle sitting with an empty hand. Drops sculk, echo shards and rare Snake Jade.

### Changed

- Added Sculk Snakes to the underground village monster spawns and Deep Dark biome spawns.

## 0.2.9-alpha - 2026-12-21

### Added

- Sculk Villager barter system: throw Snake Jade on the ground or right-click the villager with Snake Jade (one jade per trade). After 5 seconds it throws a weighted barter reward toward the nearest player.
- Barter rewards: Deepslate (20), Sculk (15), Emerald (12), Iron Ingot (10), Gold Ingot (8), Diamond (6), Netherite Scrap (5), Growth Stone (5), Delay Stone (5), Enchanted Golden Apple (3), Mending I book (2), Unbreaking III book (3), Looting II book (3), Netherite Ingot (2) - total weight 99.

### Changed

- Sculk Villagers now prioritise picking up Snake Jade over combat and every other behaviour; vanilla item pickup is disabled so only Snake Jade is collected.
- Pending barter count and cooldown persist in entity NBT.

## 0.2.8-alpha - 2026-12-21

### Changed

- Increased Sculk Iron Golem damage: melee attack damage 12 -> 18 and sonic boom damage 10 -> 15.

## 0.2.7-alpha - 2026-12-21

### Added

- Sculk Iron Golem: built with 4 Sculk blocks in the vanilla iron-golem T pattern plus a Warden Head on top. Player-built golems are bound to the placer, protect them and attack hostile mobs; naturally spawned village golems attack players. Both inherit vanilla iron-golem melee and gain the Warden's sonic boom (charge, sound, particle ray and 10 damage).
- Warden Head block/item, dropped by the Warden at 10% base chance, +10% per Looting level (20% / 30% / 40%).
- Per-village Sculk anchor: naturally spawns one Sculk Iron Golem when at least 7 Sculk Villagers are within 48 blocks; if the golem disappears for any reason it waits 10 minutes before respawning, and the timer persists in the anchor block entity.

### Changed

- Underground villages now spawn 7-9 Sculk Villagers so the natural golem condition is achievable.
- Sculk Villagers no longer target Sculk Iron Golems.

## 0.2.6-alpha - 2026-12-21

### Changed

- Renamed structures to self-descriptive IDs so their purpose is clear at a glance:
  - `thinity:ruins` -> `thinity:desert_pyramid_ruin`
  - `thinity:ruins1` -> `thinity:nether_blaze_serpent_ruin`
  - `thinity:ruins3` -> `thinity:swamp_king_cobra_temple`
  - `thinity:pharaoh_ruin` -> `thinity:desert_pharaoh_ruin`
  - `thinity:end_ruins` -> `thinity:end_jormungandr_ruin`
  - Matching template pools, structure sets, biome tags, NBT templates and README references were renamed as well. Reward ruins and `underground_village` keep their existing clear IDs. Existing worlds keep already-placed blocks; new generation uses the new IDs.

## 0.2.5-alpha - 2026-12-19

### Added

- Added the Sculk Villager, a hostile sculk-corrupted villager that spawns in underground villages and the Deep Dark. Melee hits apply Darkness; it periodically releases a sculk shriek that slows and blinds nearby players. It does not burn in daylight, drops sculk/echo shards/emeralds and rare Snake Jade, and has a spawn egg.

## 0.2.4-alpha - 2026-12-19

### Added

- Filled every village chest with themed random loot (tools, food, library supplies, brewing ingredients, forge materials, sculk treasure). Rare rolls can include Growth Stones, Delay Stones, Snake Jade and diamonds.

## 0.2.3-alpha - 2026-12-19

### Added

- Expanded the underground village with seven new parts: cun100088, cun10086, quan, cun101, cun100, di and tie10. The new houses are integrated into the randomized wings; quan, di and jing serve as no-door lava-shrine, garden and bell-pavilion landmarks.

## 0.2.2-alpha - 2026-12-14

### Changed

- Reworked the skill visuals with layered coloured dust rings, spirals, centre bursts and element-specific particles for all four serpents.
- Added an underground deepslate village structure with six randomized variants, repeated buildings, irregular cavern layouts, 3-wide sculk-vein/glow-lichen walkways, and zombie villager/vindicator structure spawns.

### Fixed

- The Sea Furnace GUI now accepts Water Buckets in its fuel slot through a custom menu handler, without registering Water Buckets as a global vanilla fuel.

## 0.2.1-alpha - 2026-12-14

### Added

- Every player now receives a guide book on first join. Patchouli users get `patchouli:guide_book` pointing at `thinity:snake_guide`; players without Patchouli get the built-in guide book.
- Expanded the Patchouli manual with per-serpent skill pages for King Cobra, Pharaoh Serpent, Blaze Serpent King and Jörmungandr.

### Fixed

- Patchouli category IDs now use the required `thinity:` namespace.
- The guide gift is tracked with a persistent player tag so relogging does not duplicate it.

## 0.2.0-alpha - 2026-12-14

### Added

- Sea Furnace: a prismarine furnace for Water Ore, with a front-facing furnace mouth and a lit state.
- Ocean reward ruins and ocean-only Water Ore generation.
- Water Ingot, Water Smithing Template and the Water armor set with fire retaliation and Drowning.
- Boss trophies and expanded boss loot tables.
- Captured-serpent skill bar with element-colored icons, V/B/N labels and cooldown overlays.
- Per-serpent area skills:
  - King Cobra: Poison Mist / Venom Storm
  - Pharaoh Serpent: Sandstorm / Pharaoh's Judgment
  - Blaze Serpent King: Firestorm / Magma Burst
  - Jörmungandr: Serpent Domain / Final Domain
- Optional Patchouli guide book with Chinese and English categories, entries and a progression chapter.

### Changed

- Relicensed the project, including original assets, under the MIT License.
- Water armor defense now matches diamond armor.
- Water armor is obtained through a Smithing Template instead of shaped crafting.
- Water Ore can only be smelted in the Sea Furnace; vanilla furnaces no longer process it.
- The old common furnace mixin and the Water Bucket fuel registry entry were removed.
- Redrew the Water Ore, Water Ingot, Water armor, Water armor layer and Water Template textures.
- Restored the King Cobra neck and hood geometry on both the boss and hatchling models.

### Fixed

- Water armor now has proper durability.
- Drowning now drains air at the intended net rate.
- Water Bucket fuel correctly leaves an empty bucket after smelting.
- Patchouli book data now follows the 1.21.1 assets layout and uses a vanilla crafting recipe.
- King Cobra no longer appears to be missing a body/hood section.

### Known Issues

- 4 of 5 bosses are implemented; Quetzalcoatl and its lightning ritual are not in this build.
- The Pharaoh Serpent and Jörmungandr still use placeholder block renderers.
- JEI / REI / EMI cannot display the custom Sea Furnace conversion.
- The Patchouli guide is optional and was not tested across all Patchouli versions.
- Boss combat, skill values, reward loot and the full survival loop have not had a complete balance pass.
- The 3D Snake Helmet remains on the `helmet-3d` branch and is not part of this alpha.
