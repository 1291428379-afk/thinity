# Thinity

Fabric mod for Minecraft 1.21.1 with a snake-themed dimension, bosses, armor and a captured-serpent skill system.

## Version

**Alpha 0.2.43** - technical alpha. Beta work is in progress on `main`.

All five main-line bosses are implemented; this is still a technical alpha. See **Known Issues** below before playing.

## Requirements

- Minecraft **1.21.1**
- Fabric Loader **0.16+**
- Fabric API
- Java **21**
- Optional: Patchouli 1.21.1 for the in-game guide book

GeckoLib 4.7.2 is bundled as Jar-in-Jar; players do not need to install it separately.

## Installation

1. Install Fabric Loader for Minecraft 1.21.1.
2. Put Fabric API in the `mods` folder.
3. Put `thinity-0.2.43-alpha.jar` in the `mods` folder.
4. Start the game with the Fabric 1.21.1 profile.

## Current Content

- Snake Jade ore, blocks and world generation
- Snake Jade armor set with full-set poison immunity
- Smithing template and diamond-armor smithing recipes
- Snake Realm dimension and floating islands
- Snake Realm biomes and ambience: the floating islands select a biome from the island type using a custom `thinity:snake_islands` biome source. The dimension now has nine biomes. Original five: Wind-Serpent Meadow (grass: bright cyan sky, cloud wind particles, snake herds, occasional hiss, plains vegetation), Amethyst Sky Isles (crystal: violet sky/fog, end-rod sparkles, amethyst chime additions, snakes + sculk bats), Venom-Fungus Wilds (mushroom: dark teal sky/fog, soul particles, soul-sand-valley wind loop, hisses, sculk snakes/crawlers/bats/spiders), Snakestone Barrens (stone: pale grey-blue sky, drifting white ash, snakes + rare sculk spiders), and Jadecore Quarry (ore: jade-green sky/fog, glow particles, chimes, snakes + sculk bats). Four new biomes use new island types: Serpentwood Thicket (JUNGLE: grass/dirt, jungle trees, ferns, warm flowers, green firefly `glow` particles, hisses, snakes + sculk bats/crawlers), Drifting Dunes (DESERT: sand/sandstone, dead bushes, cacti, warm dune sky, white-ash dust, snakes + sculk crawlers), Frostscale Expanse (FROST: snow/packed-ice, snowy trees, snowflake particles, snakes + amethyst scarabs/sculk bats), and Cinder Serpent Wastes (ASHEN: basalt/blackstone, smoky dark sky, ash particles, soul-sand-valley loop, sculk snakes/crawlers/bats/spiders). Each biome has its own grass/foliage/water colours, ambient sound/mood/addition sounds, particle config, spawn table and vegetation features. The island-type roll keeps ORE on 65..79 so Jadecore Quarry placement is unchanged; new island types fill the freed ranges.
- Snake Jade Ore now generates inside Snake Realm ORE islands (the Jadecore Quarry biome): 0.6% of ORE-island stone, on top of the existing vanilla ores. Snake Realm is now a formal Snake Jade source.
- Snake Realm building blocks (all in the Building Blocks tab and the custom Thinity tab, with recipes, self-drop loot tables and pickaxe/iron-tool tags; no stats or progression changes):
  - Snakestone family: **Snakestone** (natural in Snakestone Barrens: island top + 20% of stone interior), **Snakestone Bricks** (2x2 snakestone -> 4), **Cracked Snakestone Bricks** (smelt bricks), **Chiseled Snakestone** (2 vertical brick slabs), **Snakestone Pillar** (2 vertical snakestone -> 2, axis block), **Snakestone Brick Stairs** (6 bricks -> 4) and **Snakestone Brick Slab** (3 bricks -> 6, double slab drops 2). Snakestone can also be crafted from 4 Stone + 1 Sculk -> 4.
  - **Serpentgrass Block** (`thinity:serpent_grass_block`): the new top block of Serpentwood Thicket islands (distinct from the older Snake Grass Block `snake_grass_block`); craft 2 Grass Blocks + 1 Snake Jade -> 2. Mineable with a shovel; added to the dirt tag.
  - **Snake Jade Block** (3x3 Snake Jade; reverses to 9) and **Snake Jade Lamp** (Snake Jade Block + Shroomlight, light level 15).
  - **Amethyst-Inlaid Snakestone** (4 Snakestone Bricks + 1 Amethyst Shard -> 4), **Frost Crystal Block** (4 Packed Ice + 1 Amethyst Shard -> 4, light level 4), **Ashen Bricks** (2x2 Blackstone -> 4).
  - New original 16x16 textures: snakestone scales, bricks, cracked bricks, chiseled serpent glyph, fluted pillar, serpent grass top/side, jade block, jade lamp, amethyst inlays, frost crystals, ember-lit ashen bricks.
- Snake Realm structures (newly generated chunks only; use `/locate structure thinity:snake_realm_ruin` / `thinity:serpent_hatchery`):
  - **Sky Ruin** (`thinity:snake_realm_ruin`, rebuilt with the new Snake Realm building set): a 13x9x13 broken Snakestone Brick ruin with cracked/chiseled Snakestone, four unequal Snakestone Pillar corners, Snakestone Brick Stair/Slab steps, Amethyst-Inlaid Snakestone floor inlays, a Snake Jade Block altar with a Snake Jade Lamp, and a loot chest. Can appear on large enough islands in all nine Snake Realm biomes.
  - **Serpent Hatchery** (`thinity:serpent_hatchery`): an 11x7x11 bone-ribbed nest with sniffer/turtle eggs, shroomlights and a loot chest. Appears in all Snake Realm biomes except Amethyst Sky Isles.
  - Four new biome-themed ruins built from the new block set (each has its own chest and loot table):
    - **Jade Shrine** (`thinity:jade_shrine`, 9x8x9): four Snakestone Pillar corners with Snake Jade Lamp tops, a Snake Jade Block/Lamp altar, Amethyst-Inlaid Snakestone and a chest; Jadecore Quarry, Amethyst Sky Isles, Serpentwood Thicket and Snakestone Barrens. Loot: `thinity:chests/jade_shrine`.
    - **Ashen Watchtower** (`thinity:ashen_watchtower`, 9x11x9): a broken Ashen Brick tower with Snakestone Pillar spines, doorway, windows, battlements, broken cross-beams and a Snake Jade Lamp; Cinder Serpent Wastes. Loot: `thinity:chests/ashen_watchtower`.
    - **Frost Obelisk** (`thinity:frost_obelisk`, 7x12x7): a Frost Crystal and Snakestone Pillar obelisk on a stepped Snakestone/Amethyst-Inlaid pedestal, with side crystals and Snake Jade Lamp; Frostscale Expanse. Loot: `thinity:chests/frost_obelisk`.
    - **Dune Arch** (`thinity:dune_arch`, 9x7x9): a Snakestone Brick arch on two Snakestone Pillar legs with Chiseled Snakestone keystone, Amethyst-Inlaid accents, a fallen pillar and lamp posts; Drifting Dunes. Loot: `thinity:chests/dune_arch`.
  - A custom `thinity:snake_island_spread` placement only accepts candidate chunks on islands at least 20 blocks in radius and keeps the template footprint 9 blocks clear of the edge, so structures do not start in void or hang off small islands; `WORLD_SURFACE_WG` projects them onto the island top.
  - Structure chests (4-7 rolls for jade shrine / watchtower / obelisk / dune arch; 5-8 for ruins, 5-7 for hatcheries): Snake Jade, Sculk Ingots, Echo Shards, Sculk Experience, diamonds/gold, amethyst, bone, Sculk Berries and the new building blocks; rare Snake Jade Smithing Template/Warden Head; hatcheries also carry feathers, phantom membranes, Sculk Roast and rare serpent eggs (King Cobra, Blaze Serpent, Pharaoh Serpent, Jormungandr).
  - **Quetzalcoatl Sky Temple** (`thinity:quetzalcoatl_temple`, arena for the fifth and final boss): a 19x16x19 open-air Snakestone / Amethyst-Inlaid / Snake Jade temple with four tall pillar spires, four crystal braziers, a stepped dais with the Quetzalcoatl Altar, and two loot chests (`thinity:chests/quetzalcoatl_temple`). Generates on large islands in Wind-Serpent Meadow, Amethyst Sky Isles, Snakestone Barrens and Serpentwood Thicket (spacing 20, separation 6); locate it with `/locate structure thinity:quetzalcoatl_temple`. The altar accepts the four boss trophies in any order; the fourth starts a ~3-second thunder ritual and summons Quetzalcoatl. All four trophies are returned (or dropped beside the altar) when the boss dies, so the fight can be repeated.
- Snake Realm exclusive creatures (all have spawn eggs in the Spawn Eggs tab and natural biome spawns):
  - Gale Serpent (`thinity:gale_serpent`, Wind-Serpent Meadow + Amethyst Sky Isles): a hovering wind serpent with 18 HP. It circles its home island, dives at survival players within 16 blocks for 2 damage, knockback and Slowness I (2s), with cloud/white-ash particles and a phantom swoop. Drops 1-3 feathers, a 1/3 chance of a phantom membrane, and a 1/8 chance of Sculk Experience. Spawn weight 6 (1-2) in the meadow, 3 (1) in the sky isles.
  - Amethyst Scarab (`thinity:amethyst_scarab`, Amethyst Sky Isles): a crystal-armoured silverfish relative with 12 HP, 5 armour and a 2.5-damage bite that applies Slowness II for 3s with amethyst chimes and end-rod sparks. Drops 1-2 amethyst shards and a 1/8 chance of an echo shard. Spawn weight 7 (1-3).
  - Blightcap Slime (`thinity:blightcap_slime`, Venom-Fungus Wilds): a fungal slime with 16 base HP that releases a spore cloud every 6 seconds when a survival player is within 4 blocks: Poison I (4s) + Darkness (3s), soul particles and a squelching burst. Drops 1-2 Sculk Berries plus glow berries or sculk; splits like a normal slime. Spawn weight 4 (1).
- Snake portal (3x3 bone-block frame, activated with Snake Jade or Flint and Steel)
- King Cobra boss (swamp temple, `thinity:swamp_king_cobra_temple`)
- Blaze Serpent King boss (Nether ruin, `thinity:nether_blaze_serpent_ruin`)
- Pharaoh Serpent boss (desert ruin, `thinity:desert_pharaoh_ruin`), with tomb serpent summons and a weakening roar. Since 0.2.43 the boss, its tomb-serpent minions and its hatchlings use a new GeckoLib **crowned-cobra** model (flared pharaoh-nemes hood, gold uraeus and hanging lappets, teal/gold scales, amber eyes), a 512x512 texture and `idle` / `summon` / `roar` / `bite` / `walk` animations. The two casts trigger their animations at cast start, melee hits trigger a bite, and phase two plays a roar; minions/hatchlings reuse the same assets at a smaller render scale.
- Jörmungandr boss (End ruin, `thinity:end_jormungandr_ruin`), awakened by using a Dragon Egg on the ruin altar; the egg is returned on defeat. Since 0.2.43 the boss and its hatchlings use a new GeckoLib **void-serpent** model (obsidian/purple scales, glowing magenta cracks and eyes, crystal dorsal fins, curved horns, forehead void gem and fangs), a 512x512 texture and `idle` / `devour` / `charge` / `bite` / `roar` / `walk` animations. Devour/charge trigger at cast start, melee hits trigger a bite, and phase two plays a roar.
- **Quetzalcoatl**, the fifth and final boss (Snake Realm sky temple): 320 HP flying GeckoLib feathered serpent with an original 128x128 texture plus custom wing/crest geometry and flight animation. Telegraphed attacks: a dive (12 damage, knockback, Slowness II), a 12-block gale burst (5 damage, knockback, 6s Slow Falling so the push does not drop players into the void) and, from phase two, cosmetic lightning strikes (8 damage, Glowing). At half health it calls two Gale Serpents. Drops `thinity:quetzalcoatl_plume`, 10-16 Snake Jade, 4-8 Sculk Ingots, 2-4 Sculk Experience, 50% Growth/Delay Stones and a 35% Warden Head; the four altar trophies are returned separately. Advancement: **Feathered Storm**. Spawn egg and creative-tab entries are included.
- Boss trophies, loot tables, snake eggs and hatchlings
- Water Ore (ocean-only, y <= -20), smelted into Water Ingot in a Sea Furnace (crafted from 8 prismarine) using Water Bucket fuel; Water Smithing Template and the Water armor set (smithing upgrade from diamond armor): fire hits are converted into durability loss, splash particles and double damage plus Drowning on the attacker
- Reward ruins in the End, Nether, jungle and ocean with custom loot chests, plus the desert pyramid ruin (`thinity:desert_pyramid_ruin`)
- Structure IDs are self-descriptive (`desert_pyramid_ruin`, `nether_blaze_serpent_ruin`, `swamp_king_cobra_temple`, `desert_pharaoh_ruin`, `end_jormungandr_ruin`, `underground_village`, `*_reward_ruin`)
- Underground deepslate village: six randomized variants using the original seven buildings plus seven new parts (cun100088, cun10086, quan, cun101, cun100, di, tie10), repeated 2-3 times, in irregular large caverns with 3-wide sculk-vein/glow-lichen routes, zombie villager/vindicator spawns and themed loot-filled chests
- Sculk Villager: a sculk-corrupted villager that spawns in underground villages and the Deep Dark, applies Darkness on hit and periodically releases a short-range sculk shriek that slows and blinds nearby players. It drops sculk, echo shards, emeralds and rare Snake Jade; a spawn egg is included
- Sculk Villager barter: throw Snake Jade on the ground or right-click the villager with Snake Jade. It handles exactly one jade at a time: while a barter is in progress (5 seconds) it will not pick up another ground jade and right-clicking with Snake Jade will not consume another one; after the reward is thrown it moves on to the next jade. Picking up Snake Jade is its highest priority and vanilla item pickup is disabled. Rewards: deepslate, sculk, emerald, iron/gold ingots, diamonds, netherite scrap/ingot, enchanted golden apples, Growth/Delay Stones, or Mending I / Unbreaking III / Looting II enchanted books.
- Sculk Snake: a neutral, tameable GeckoLib snake that spawns in underground villages and the Deep Dark. Wild snakes guard a 6-block territory and bite with Darkness + Poison; Sonic Hiss (1s charge, 5-block radius, 4 damage, Darkness + Slowness, 8s cooldown). Feed one Snake Jade to tame: tamed snakes follow their owner, attack hostile mobs, defend their owner, heal with Snake Jade and sit/stand on an empty-hand right-click. Drops sculk, echo shards and rare Snake Jade; spawn egg included.
- Deep Dark small mobs, forming an ecology with the snakes: Sculk Bat (flying pest; 5-block sonic screech for 2 damage + Darkness/Slowness), Sculk Crawler (swarm hunter; bite slows/darkens and hurt crawlers enrage nearby allies with Speed) and Sculk Spider (venomous ambusher; Poison + Darkness bite and a leap toward distant targets). All spawn in the Deep Dark and underground villages, have spawn eggs, and drop sculk/echo shards (spiders also drop string).
- Sculk Furnace: upgraded general furnace. Smelts every vanilla furnace recipe at 2x speed, fueled by Sculk blocks (1600 ticks) or Echo Shards (2400 ticks). Exclusive recipes: Sculk block -> Echo Shard (2.5 seconds) and Diamond Ingot -> Sculk Ingot (5 seconds). Supports hoppers (top input, side fuel, bottom output), has a glowing lit front, custom GUI and can be crafted from 7 deepslate + 1 sculk + 1 echo shard.
- Diamond Ingot: a new alloy material crafted shapelessly from 1 Iron Ingot + 1 Diamond. Smelt it in a Sculk Furnace (with Sculk block or Echo Shard fuel) to make a Sculk Ingot.
- Sculk Ingot: produced only by smelting a Diamond Ingot in a Sculk Furnace with Sculk block / Echo Shard fuel (5 seconds at 2x speed). Used for the Sculk gear set.
- Sculk gear set: Sculk Sword, Pickaxe, Axe, Shovel, Hoe and Helmet, Chestplate, Leggings, Boots. All use the vanilla diamond tool/armor recipe shapes; tools use Sculk Ingots for the head and Diamonds where vanilla uses sticks, while armor uses Sculk Ingots only. Tools: 2000 durability, 9.5 mining speed, +4 attack damage, 18 enchantability, netherite mining tier. Armor: 4/9/7/4 defense, 4 toughness, 0.15 knockback resistance, 18 enchantability. Both repair with Sculk Ingots. Full Sculk armor set grants immunity to Darkness and Blindness and refreshes Night Vision and Resistance III (60% damage reduction) while worn.
- Weighted reward-room loot tables for the custom `jiangliww` structure: `thinity:chests/jiangliww_main` (Sculk vault), `thinity:chests/jiangliww_gear` (gear/forge) and `thinity:chests/jiangliww_supplies` (rare materials). Each chest uses one weighted pool and rolls a uniform 8-12 items, with rare gear/templates/heads/books at low weights.
- Dominion Slayer (`thinity:dominion_slayer`): main-hand weapon enchantment with levels I-VI. Combines Smite and Bane of Arthropods: damage against undead and arthropods is +2.5 at I, +5 at II, +7.5 at III, +10 at IV, +15 at V and +20 at VI (first four levels +2.5 per level, levels V-VI +5 per level), plus Bane's Slowness IV on arthropods. It is mutually exclusive with Sharpness, Smite, Bane of Arthropods, Regular Slayer and the other damage enchantments, so no second damage enchantment can be added. Normal sources cap it at V; level VI comes from the Sculk Enchanting Table. A low-weight enchanted book is in the `jiangliww_main` chest.
- Regular Slayer (`thinity:regular_slayer`): main-hand weapon enchantment with levels I-VI. Deals extra damage to living mobs that are neither undead nor arthropods: +3 at I, +6 at II, +9 at III, +12 at IV, +18 at V and +24 at VI (levels I-IV add +3 per level, levels V-VI add +6 per level). Player targets are excluded, and undead/arthropods get no bonus. Mutually exclusive with Dominion Slayer, Sharpness, Smite, Bane of Arthropods and other damage enchantments. Normal sources cap it at V; level VI comes from the Sculk Enchanting Table. A low-weight enchanted book is in the `jiangliww_gear` chest.
- Sculk Ingot Block: 9 Sculk Ingots craft into a storage block (and back into 9 ingots). It replaces obsidian in the enchanting-table recipe.
- Sculk Enchanting Table: crafted with 1 book, 2 diamonds and 4 Sculk Ingot Blocks in the vanilla enchanting-table shape. It consumes experience levels and Echo Shards instead of lapis, with five choices: (10 levels + 1 shard) -> level 2, (20 + 2) -> level 3, (30 + 3) -> level 4, (40 + 4) -> level 5, (50 + 5) -> level 6. Each click picks a random compatible non-treasure enchantment (weighted by enchantment weight) at that exact level. The table deliberately ignores the normal maximum level, so every eligible enchantment can be applied at levels 2-6; level 6 (and levels above an enchantment's vanilla cap) can only be obtained here. The first two options (levels 2 and 3) always give a single enchantment. Multi-enchant rolls still start at the third option, but the chance now scales with the tier: level 4 gives 60% x1 / 25% x2 / 15% x3; level 5 gives 50% x1 / 20% x2 / 20% x3 / 10% x4; level 6 gives 40% x1 / 15% x2 / 25% x3 / 15% x4 / 5% x5. Every added enchantment uses the selected tier level and follows the same compatibility/exclusive-set rules. Existing enchantments and exclusive sets are respected. Echo Shards are consumed from the player's inventory; plain books become enchanted books. The two slayer enchantments were also added to `#minecraft:in_enchanting_table`; their normal maximum outside the table is V.
- Sculk Experience (`thinity:sculk_experience`): craft 1 from 1 Bottle o' Enchanting + 1 Echo Shard + 1 Sculk (stacks to 16). It is placed in the Sculk Anvil's extra slot to allow creating level VI enchantments.
- Sculk Anvil: crafted with 3 Sculk Ingot Blocks and 4 Sculk Ingots in the vanilla anvil shape. It has the full vanilla anvil behavior (combine, repair, rename, vanilla XP costs), but it never chips or breaks and is not part of `#minecraft:anvil`. Its custom screen adds a Sculk Experience slot to the left of the first input and removes the "Too Expensive" 40-level cap: costs above 40 levels are shown and paid normally as long as the player has enough levels. Existing level VI enchantments on either input are preserved (VI book -> VI, 6+5 -> 6, 6+6 -> 6). Two equal level V enchantments become VI only when the Sculk Experience slot holds one item per newly created VI (consumed on taking the result); without enough Sculk Experience, 5+5 stays V, so level VI still only comes from the Sculk Enchanting Table. The screen shows the current requirement and never shows "Too Expensive".
- Sculk Bone Bow (`thinity:sculk_bone_bow`): crafted from 3 Bones + 2 Sculk Ingots + 3 String in a bow shape (`BIS / B S / BIS`, B = bone, I = Sculk Ingot, S = string). It is a vanilla-style bow with 500 durability and 12 enchantability, custom four-frame pull textures/models, and full bow behavior (draw speed, arrow consumption, Power/Punch/Flame/Infinity/Unbreaking/Mending support, 6-level bow enchantments from the Sculk Enchanting Table). It fires Sculk Bone Arrows; hitting a living entity deals the normal arrow damage and applies Poison II for 4 seconds plus Darkness for 2 seconds, with soul particles. The arrows reuse vanilla arrow rendering/pickup and are also registered as `thinity:sculk_bone_arrow`.
- Sculk Scepter (`thinity:sculk_scepter`): crafted with 1 Warden Head above 2 rows of 3 Sculk Ingots (` W / III / III`, 6 ingots total). Right-click unleashes the Warden's sonic boom on the first living entity in your line of sight within 24 blocks (solid blocks stop it): 10 sonic-boom damage using the vanilla Warden damage type (bypasses armor and shields), Warden sonic-boom sound/particles, and a small knockback. Cooldown is 6 seconds (120 ticks); every successful cast costs 4 health (2 hearts) as direct health loss (not reduced by armor or Resistance), and casting requires more than 4 health. With no target or insufficient health nothing is consumed and no cooldown is started. The item has a custom Warden-head scepter texture/model, COMBAT tab entry, tooltip and actionbar feedback messages. The 4-health cost also applies in creative mode.
- Snake Jade armor set (helmet, chestplate, leggings, boots): each piece now has a maximum stack size of 1, so the set cannot be stacked in inventories.
- Sculk food series (all in the Food & Drinks creative tab, with custom textures and effect tooltips):
  - Sculk Berries (`thinity:sculk_berries`): snack, 2 hunger / 0.3 saturation, Night Vision 20s. Shapeless: 1 Sculk + 2 Glow Berries + 2 Sweet Berries -> 2.
  - Sculk Stew (`thinity:sculk_stew`): 7 hunger / 0.8 saturation, Regeneration I 6s + Night Vision 60s, returns the bowl, stacks to 1. Shapeless: Bowl + 2 Sculk Berries + Brown Mushroom + Glow Berries.
  - Sculk Pie (`thinity:sculk_pie`): 8 hunger / 1.0 saturation, Absorption I 8s + Night Vision 30s. Shapeless: 3 Sculk Berries + Sugar + Wheat + Egg.
  - Sculk Roast (`thinity:sculk_roast`): 8 hunger / 1.0 saturation, Strength I 20s + Speed I 15s. Shapeless: Cooked Beef + 2 Sculk Berries + Sculk.
  - Sculk Echo Brew (`thinity:sculk_echo_brew`): drink, 1 hunger / 0.2 saturation, always edible, Night Vision 60s + Regeneration I 6s + Glowing 20s (the echo reveals your position), returns a glass bottle, stacks to 16. Shapeless: Echo Shard + Honey Bottle + Glow Berries + Sculk Berries.
- Warden Head: dropped by the Warden at 10% base chance, +10% per Looting level (20% / 30% / 40%). It is a placeable block.
- Sculk Iron Golem: build it like a vanilla iron golem using 4 Sculk blocks and a Warden Head on top. Player-built golems remember their creator, protect them and attack hostile mobs; village-natural golems are hostile to players. Both use vanilla iron-golem melee plus the Warden's sonic boom. Each underground village keeps one natural golem; it needs at least 7 living Sculk Villagers to spawn and respawns 10 minutes after disappearing (if 7 villagers are still present). Natural villagers now spawn 7-9 Sculk Villagers per village.
- Captured-serpent chestplate:
  - sneak + right-click a baby snake to absorb it
  - three-slot skill bar with element-colored icons and V / B / N labels
  - per-serpent area skills:
    - King Cobra: Venom Fang / Poison Mist / Venom Storm
    - Pharaoh Serpent: Pharaoh's Curse / Sandstorm / Pharaoh's Judgment
    - Blaze Serpent King: Blaze Breath / Firestorm / Magma Burst
    - Jörmungandr: Abyss Bite / Serpent Domain / Final Domain
  - Growth Stone and Delay Stone
  - Phantom snake skill visual
  - control loss and berserk boss
- Advancements and an optional Patchouli guide book (`thinity:snake_guide`): **7 categories / 18 entries** covering basics, the five bosses (including Quetzalcoatl), the Water Set, serpent souls, the endgame, **Sculk** (furnace, enchanting table, slayer enchants, anvil, gear, foods) and the **Snake Realm** (nine biomes, seven structures, creatures, building blocks). Requires Patchouli 1.21.1.
- A guide book is given automatically on first join: the Patchouli book when Patchouli is installed, otherwise the built-in written book `thinity:snake_guide`, now **17 pages** covering the same topics in brief.
- The Patchouli book reads the current resource pack, so new chapters appear as soon as the mod updates. The built-in written book is copied into each item, so copies handed out before 0.2.42 keep their old page count; craft / `/give` a fresh `thinity:snake_guide` to see the new pages.
- English and Chinese localization

## Progression

```text
Mine Snake Jade
-> craft Snake Jade Smithing Template
-> upgrade diamond armor at a Smithing Table
-> craft Snake Bone Blocks
-> build the portal frame
-> enter the Snake Realm
-> defeat bosses
-> collect eggs and capture baby snakes
-> collect the four boss trophies
-> offer them at the Quetzalcoatl Altar in the sky temple
-> defeat Quetzalcoatl
```

## Controls

| Key | Action |
|---|---|
| `V` | Skill 1 |
| `B` | Skill 2 |
| `N` | Skill 3 |
| `Shift` + right-click baby snake | Absorb into chestplate |
| Right-click Growth Stone | Unlock the next skill slot |
| Right-click Delay Stone | Restore control |

## Debug Commands

These commands are for testing and may be changed later:

```text
/thinity skill 1
/thinity skill 2
/thinity skill 3
/thinity skill absorb
/thinity skill stone growth
/thinity skill stone delay
```

## Known Issues / Not Finished

- Quetzalcoatl's model, texture, flight animation, attack telegraphs and fight balance are a first pass; the altar/ritual/boss-flow was server-tested, but the fight has not been viewed or played live on a client.
- The Patchouli guide is optional and requires Patchouli 1.21.1; it was smoke-tested with `Patchouli 1.21.1-93-FABRIC`.
- JEI / REI / EMI do not display the custom Sea Furnace conversion; standard crafting and smithing recipes are visible.
- Water armor smithing consumes one template per piece, so a full set needs four Water Templates.
- Area-skill range, duration and damage values are a first pass and have not had a full balance pass.
- The new Pharaoh Serpent and Jörmungandr models (including hatchlings and tomb-serpent minions), their cast animation triggers and fight balance are a first pass: server spawning/phase transitions were smoke-tested and offline preview renders were checked, but the models and animations have not been viewed live on a client.
- The 3D Snake Helmet is unfinished and lives on the `helmet-3d` branch; the Beta mainline renders the helmet with the vanilla snake jade armor layer.
- The Quetzalcoatl sky temple is rare and only appears in newly generated Snake Realm chunks; existing worlds need unexplored areas or a new world.
- Boss combat has not had a full survival balance pass.
- Reward ruin loot tables are a first pass and have not been survival-tested.
- The complete survival loop (mining -> template -> smithing -> portal -> boss) still needs a full manual test.
- Sounds are synthesized placeholders, not final audio.
- Some art and textures are prototype quality.
- Debug commands are available and not yet permission-restricted.

## Building

```bash
./gradlew build
```

The remapped jar is written to `build/libs/`.

## Credits

- Concept, design, art, models, textures and structures: 1291428379-afk
- Code implementation and synthesized placeholder sounds: DeepSeek Harness (AI coding agent)
- GeckoLib: MIT
- Fabric API: Apache-2.0

## License

Thinity is released under the **MIT License**. See `LICENSE` for the full text.

- Original code, art, models, textures, sounds and data files are also licensed under MIT.
- You may use, modify, redistribute and build the project under the MIT terms.
- Third-party dependencies and assets remain under their own licenses; see `THIRD_PARTY.md`.
