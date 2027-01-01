# art-source — 美术/结构资产投放目录

把源文件放这里，我负责搬到 `src/main/resources` 并做命名/路径/UV 校准。
不要直接改 `src/main/resources`，避免和代码生成的文件混在一起。

## 目录

### geo/
每个 Boss 一个 GeckoLib 模型：
```
<id>.geo.json
```
id 约定：`pharaoh_serpent` / `jormungandr` / `quetzalcoatl` / `king_cobra`（`pharaoh_serpent`、`jormungandr`、`quetzalcoatl` 的 geo/动画/贴图均已由代码生成，见 `src/main/resources/assets/thinity`；`king_cobra` 现缺纹理，模型已有）
另外 `blaze_serpent_king` 已有模型。

### animations/
```
<id>.animation.json
```
动画名约定（代码按名调用）：
- `idle`
- `walk`
- `attack`
- `skill`（通用技能；如一个 Boss 多技能，用 `skill_<name>`）
- `death`

### textures/entity/
```
<id>.png
```
需要：`king_cobra.png`（其余 Boss 贴图均已生成：`pharaoh_serpent.png`、`jormungandr.png`、`quetzalcoatl.png`）。

### textures/item/
16×16 或 32×32 PNG，建议：
```
snake_egg_king_cobra.png
snake_egg_pharaoh.png
snake_egg_blaze.png
snake_egg_jormungandr.png
snake_egg_quetzalcoatl.png
trophy_swamp.png
trophy_desert.png
trophy_nether.png
trophy_end.png
snake_chestplate.png
growth_stone.png
delay_stone.png
```

### textures/armor/
胸甲两层：
```
snake_chestplate_layer_1.png
snake_chestplate_layer_2.png
```

### structures/
从游戏里导出的结构 NBT（结构方块导出，注意原点和大小）：
```
swamp_temple.nbt
desert_pyramid.nbt
nether_ruins.nbt
end_ruins.nbt
sky_altar.nbt
```
如果还没有，先用简易平台占位；发布前替换。

### sounds/
可选，`.ogg`；没有就用原版音效。

## 交付方式

- 直接把文件放进对应目录即可；文件名按上面的约定。
- 模型/动画如果是 Blockbench 工程，也可以放 `.bbmodel`，我导出成 `.geo.json`/`.animation.json`。
- 结构 NBT 请注明：结构方块的原点、尺寸、朝向；有没有箱子/刷怪点。
- 每个 Boss 的 3 个技能名、伤害、冷却、动画名，写到 `docs/DESIGN-5-BOSSES.md` 的待确认区或直接告诉我。
