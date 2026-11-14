# Thinity — Alpha 0.1

**A snake-themed Fabric mod for Minecraft 1.21.1.**

Thinity adds a hostile Snake Realm, two custom bosses, a Snake Jade equipment line, and a captured-serpent chestplate that lets you absorb baby snakes and use their powers.

> **This is a technical Alpha.**  
> Only two bosses are currently implemented. The 3D Snake Helmet, Pharaoh Serpent, Jörmungandr, Quetzalcoatl and the final altar are not in this build. Please read the Known Issues section before playing.

---

## The Snake Realm

Mine **Snake Jade**, craft a **Snake Jade Smithing Template**, and upgrade diamond armor at a Smithing Table.

Build a **3×3 bone-block frame**, place a Snake Bone Block in the center, and activate it with Snake Jade or Flint and Steel. The portal leads to the Snake Realm: a dimension of floating islands and ancient ruins, inhabited by ordinary snakes.

Two bosses await:

- **King Cobra** — a two-phase swamp boss with bites, grabs and a purple venom spray.
- **Blaze Serpent King** — a Nether boss with flame breath and a close-range constriction attack.

Both bosses drop Snake Jade, boss eggs and unique loot.

---

## The Captured Serpent

Bosses drop snake eggs. Hatch a baby snake, then **sneak + right-click** it while wearing the Snake Jade Chestplate to absorb it.

Once captured, the serpent lives inside the chestplate:

- HUD showing its element, control value and unlocked skill slots
- `V` / `B` / `N` to cast its skills
- **Growth Stone** unlocks additional skill slots
- **Delay Stone** restores control
- **Serpent Domain**: a 12×12×12 green field that debuffs other creatures while empowering the caster
- A phantom snake appears behind the player when a skill is cast
- Every skill costs control. At zero control the serpent breaks free and a hostile boss is released

Current absorbed elements: **King Cobra** and **Blaze Serpent King**.

---

## Current Alpha Content

- Snake Jade ore, blocks and world generation
- Snake Jade armor with full-set poison immunity
- Snake Jade Smithing Template and four smithing recipes
- Snake Realm dimension and floating islands
- Snake portal
- King Cobra boss in the swamp temple
- Blaze Serpent King boss in the Nether ruins
- Boss loot tables
- Boss eggs and hatchlings
- Captured-serpent chestplate, HUD, skills and control system
- Growth Stone and Delay Stone
- Serpent Domain
- Phantom snake skill visual
- Berserk boss when control reaches zero
- Advancements and an in-game guide book
- English and Simplified Chinese localization

---

## Requirements

- Minecraft **1.21.1**
- Fabric Loader **0.16+**
- **Fabric API**
- Java **21**

**GeckoLib 4.7.2 is bundled as Jar-in-Jar. You do not need to install GeckoLib separately.**

---

## Progression

```text
Mine Snake Jade
→ craft a Snake Jade Smithing Template
→ upgrade diamond armor at a Smithing Table
→ craft Snake Bone Blocks
→ build the portal frame
→ enter the Snake Realm
→ defeat a boss
→ collect its egg
→ hatch and absorb the baby snake
→ unlock skills with Growth Stones
```

---

## Controls

| Key | Action |
|---|---|
| `V` | Skill 1 |
| `B` | Skill 2 |
| `N` | Skill 3 |
| `Shift` + right-click baby snake | Absorb into chestplate |
| Right-click Growth Stone | Unlock next skill slot |
| Right-click Delay Stone | Restore control |

---

## Known Issues / Alpha Limitations

- Only **two bosses** are implemented.
- The **3D Snake Helmet is unfinished**; the helmet currently uses the vanilla green armor layer.
- **Pharaoh Serpent**, **Jörmungandr**, **Quetzalcoatl** and the final altar are not implemented.
- Boss combat has not had a full survival balance pass.
- The complete survival loop still needs a full manual test.
- Sounds are synthesized placeholders.
- Some art and textures are prototype quality.
- Debug commands are available and are not yet permission-restricted.

---

## Credits

**Concept, design, art, models, textures and structures:**  
1291428379-afk

**Code implementation and synthesized placeholder sounds:**  
**DeepSeek Harness** (AI coding agent), working under the author's direction, design and testing.

**Libraries and platform:**

- GeckoLib 4.7.2 — MIT
- Fabric API — Apache-2.0
- Minecraft — Mojang/Microsoft

Thinity is not affiliated with or endorsed by Mojang, Microsoft, GeckoLib or the Fabric project.

---

## Links

- Source: https://github.com/1291428379-afk/thinity
- Issues: https://github.com/1291428379-afk/thinity/issues
- License: GPL-3.0-only for code; CC BY-SA 4.0 for original art

---

## A note on the Alpha

Thinity is a first public technical Alpha. The core loop — mining, smithing, entering the Snake Realm, fighting a boss, hatching a snake, absorbing it and using its skills — is implemented.

The remaining bosses, the final altar, the 3D helmet and the final balance pass are still in development.

Bug reports are welcome. Please include:

- Minecraft version
- Fabric Loader version
- mod version
- `latest.log`
- What you were doing when the problem happened
