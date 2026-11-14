# Thinity — Alpha 0.1

**Thinity** is a snake-themed Fabric mod for Minecraft 1.21.1.

> This is a technical alpha. Only two bosses are currently implemented.  
> The 3D Snake Helmet, Pharaoh Serpent, Jörmungandr and Quetzalcoatl are not in this build.

## What is in Alpha 0.1

- Snake Jade ore, blocks and world generation
- Snake Jade armor set with full-set poison immunity
- Snake Jade Smithing Template and diamond-armor smithing recipes
- Snake Realm dimension with floating islands
- Snake portal: build a 3×3 bone-block frame and activate the center with Snake Jade or Flint and Steel
- **King Cobra** boss in the swamp temple
- **Blaze Serpent King** boss in the Nether ruins
- Boss loot, boss eggs and hatchlings
- Captured-serpent chestplate:
  - sneak + right-click a baby snake to absorb it
  - HUD showing element, control and skill slots
  - `V` / `B` / `N` skill keys
  - Growth Stone and Delay Stone
  - Serpent Domain
  - Phantom snake skill visual
  - control loss and a hostile berserk boss
- Advancements and an in-game guide book
- English and Simplified Chinese localization

## Progression

```text
Mine Snake Jade
→ craft a Snake Jade Smithing Template
→ upgrade diamond armor at a Smithing Table
→ craft Snake Bone Blocks
→ build the portal frame
→ enter the Snake Realm
→ defeat bosses
→ collect eggs and capture baby snakes
```

## Requirements

- Minecraft 1.21.1
- Fabric Loader 0.16+
- Fabric API
- Java 21

GeckoLib 4.7.2 is bundled as Jar-in-Jar. You do **not** need to install GeckoLib separately.

## Known Issues

- Only two bosses are implemented.
- The 3D Snake Helmet is unfinished; the helmet uses the vanilla green armor layer.
- Pharaoh Serpent, Jörmungandr, Quetzalcoatl and the final altar are not implemented.
- Boss combat has not had a full survival balance pass.
- The complete survival loop still needs a full manual test.
- Sounds are synthesized placeholders.
- Some art and textures are prototype quality.
- Debug commands are available and are not yet permission-restricted.

## Controls

| Key | Action |
|---|---|
| `V` | Skill 1 |
| `B` | Skill 2 |
| `N` | Skill 3 |
| `Shift` + right-click baby snake | Absorb into chestplate |
| Right-click Growth Stone | Unlock next skill slot |
| Right-click Delay Stone | Restore control |

## Links

- Source: https://github.com/1291428379-afk/thinity
- Issues: https://github.com/1291428379-afk/thinity/issues
- License: GPL-3.0-only for code; CC BY-SA 4.0 for original art

## Credits

- Code and original art: 1291428379-afk
- GeckoLib: MIT
- Fabric API: Apache-2.0
- Minecraft: Mojang/Microsoft

This is an Alpha. Please report bugs with the Minecraft version, Fabric Loader version, and a log if possible.
