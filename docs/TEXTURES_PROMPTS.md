# Prompts textures — New Reactors (ChatGPT / générateur d'images)

Toutes les textures du mod : **155 fichiers** (13 minerais, 4 blocs matériaux, 27 machines, 16 blocs réacteur/énergie,
20 textures de fluides, 73 items dont 10 seaux, 2 couches d'armure). Les GUI ne sont pas concernés : ils sont générés
par `tools/gui_layouts.py` (charte `docs/GUI_STYLE.md`).

## 0. Mode d'emploi

1. **Nouvelle conversation ChatGPT**, colle d'abord le *prompt de style* (§0.1) une seule fois.
2. Puis un prompt de texture à la fois (ou 3–4 de la même famille pour garder un style cohérent).
3. Télécharge l'image (ChatGPT sort du 1024×1024, pas du vrai 16×16 : c'est normal).
4. Convertis-la en vraie texture, au bon endroit :
   ```bash
   python3 tools/import_texture.py ~/Téléchargements/image.png items/steel_ingot
   ```
   Windows (PowerShell, depuis le dossier du repo) : `py tools/import_texture.py $HOME/Downloads/image.png items/steel_ingot`.
   Dépendances une fois : `pip install pillow numpy`.
   Le script retire le fond (items), recadre, réduit en 16×16 **sans flou** (couleur majoritaire par case),
   limite la palette (`--colors 24`) et écrit un aperçu ×16 dans `build/texture_preview/`.
5. Vérifie en jeu (F3+T recharge les textures). Si c'est flou ou décalé : redemande à ChatGPT
   « same image, but stricter 16×16 pixel grid, bigger flat pixels ».
6. `gen_content.py` **n'écrase jamais** une texture existante : tes textures restent en place.

Conseils :
- Familles à faire d'un coup pour la cohérence : 13 minerais (même pierre), 9 machines d'un même palier, lingots, poudres.
- Minerais : demande de **réutiliser exactement la même pierre** pour tous (garde la 1re image et dis « same stone background as before »).
- Machines : toutes les faces du bloc utilisent la même texture (modèle `cube_all`) → panneau lisible de tous côtés.
- Si ChatGPT refuse la transparence : fond magenta `#FF00FF` uni, le script le retire.

### 0.1 Prompt de style (à coller en premier)

```text
You are a Minecraft texture artist. Make a single **Minecraft Java Edition 1.10 style pixel art** texture.

STRICT RULES:
- The final texture is **16×16 pixels**. Draw it on a visible 16×16 grid: render the image at 1024×1024 with every texture pixel as a perfectly square block of one flat colour (64×64 screen pixels per texture pixel).
- Hard pixel edges only: no anti-aliasing, no gradients inside a pixel, no blur, no text, no watermark, no border outside the texture.
- Vanilla Minecraft look: limited palette (8 to 16 colours), light from the TOP-LEFT, darker bottom-right shading, 1-pixel highlights.
- Readable at 16×16: one clear subject, strong silhouette, no tiny details that disappear.

Acknowledge these rules and wait for my texture requests. Each request gives the subject, the main colour and whether it is a block (opaque, tileable) or an item (transparent background).
```

## 1. Minerais (13) — `textures/blocks/`

Base commune : pierre vanilla (gris #7F7F7F, taches gris foncé/clair), 4 à 6 amas de minerai de 2–4 pixels.

#### `textures/blocks/uranium_ore.png` — Minerai d'uraninite

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/uranium_ore`

```text
Minecraft ore block: vanilla-style grey stone background (like vanilla stone, #7F7F7F with light/dark speckles) with 4-6 small clusters of pitchblende (uraninite) inclusions: dense black-brown blobs with a faint sickly green-yellow rim and 2-3 tiny bright green specks (radioactive hint), NO glow. Main colour around #3C6E28. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/zircon_ore.png` — Minerai de zircon

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/zircon_ore`

```text
Minecraft ore block: vanilla-style grey stone background (like vanilla stone, #7F7F7F with light/dark speckles) with 4-6 small clusters of small translucent zircon crystals, pale grey-violet with tiny white highlights, angular shards. Main colour around #9696AA. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluorite_ore.png` — Minerai de fluorite

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluorite_ore`

```text
Minecraft ore block: vanilla-style grey stone background (like vanilla stone, #7F7F7F with light/dark speckles) with 4-6 small clusters of cubic fluorite crystals, cyan-blue to light violet, little cubes with lighter top faces. Main colour around #50A0C8. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/sulfur_ore.png` — Minerai de soufre

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/sulfur_ore`

```text
Minecraft ore block: vanilla-style grey stone background (like vanilla stone, #7F7F7F with light/dark speckles) with 4-6 small clusters of bright lemon-yellow sulfur crusts and grains, slightly powdery, with darker ochre edges. Main colour around #DCC828. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/nickel_ore.png` — Minerai de nickel

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/nickel_ore`

```text
Minecraft ore block: vanilla-style grey stone background (like vanilla stone, #7F7F7F with light/dark speckles) with 4-6 small clusters of pentlandite veins: brassy pale bronze-grey metallic grains with darker grey outlines. Main colour around #8C8C78. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/tin_ore.png` — Minerai d'étain

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/tin_ore`

```text
Minecraft ore block: vanilla-style grey stone background (like vanilla stone, #7F7F7F with light/dark speckles) with 4-6 small clusters of cassiterite: pale silvery-white grains with light grey shadows, like vanilla iron ore pattern but cooler white. Main colour around #BEBEC8. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/chromium_ore.png` — Minerai de chrome

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/chromium_ore`

```text
Minecraft ore block: vanilla-style grey stone background (like vanilla stone, #7F7F7F with light/dark speckles) with 4-6 small clusters of chromite: dark steel-blue grains with small bright blue-grey metallic highlights. Main colour around #7896AA. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/silver_ore.png` — Minerai d'argent

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/silver_ore`

```text
Minecraft ore block: vanilla-style grey stone background (like vanilla stone, #7F7F7F with light/dark speckles) with 4-6 small clusters of native silver flecks: very bright white-silver metallic grains with 1-pixel pure white highlights. Main colour around #C8CDD7. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/titanium_ore.png` — Minerai d'ilménite (titane)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/titanium_ore`

```text
Minecraft ore block: vanilla-style grey stone background (like vanilla stone, #7F7F7F with light/dark speckles) with 4-6 small clusters of ilmenite: dark purple-black metallic grains with subtle violet-grey highlights. Main colour around #463C46. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/baryte_ore.png` — Minerai de baryte

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/baryte_ore`

```text
Minecraft ore block: vanilla-style grey stone background (like vanilla stone, #7F7F7F with light/dark speckles) with 4-6 small clusters of baryte: chunky cream-white tabular crystals with light beige shading. Main colour around #E1D7C8. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/copper_ore.png` — Minerai de cuivre

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/copper_ore`

```text
Minecraft ore block: vanilla-style grey stone background (like vanilla stone, #7F7F7F with light/dark speckles) with 4-6 small clusters of copper ore: orange-brown copper grains with a few teal-green (malachite) pixels. Main colour around #C86E3C. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/boron_ore.png` — Minerai de bore (borax)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/boron_ore`

```text
Minecraft ore block: vanilla-style grey stone background (like vanilla stone, #7F7F7F with light/dark speckles) with 4-6 small clusters of borax: white chalky crystal clusters with very light blue-grey shading. Main colour around #E6E6F0. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/lead_ore.png` — Minerai de plomb

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/lead_ore`

```text
Minecraft ore block: vanilla-style grey stone background (like vanilla stone, #7F7F7F with light/dark speckles) with 4-6 small clusters of galena: dark blue-grey cubic metallic grains with lighter grey highlights. Main colour around #5A5064. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

## 2. Blocs matériaux (4) — `textures/blocks/`

#### `textures/blocks/lead_block.png` — Bloc de plomb

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/lead_block`

```text
solid block of lead: dull blue-grey metal, 4 large bevelled plates (2x2), soft scratches, darker 1-pixel seams; like vanilla iron block but darker, bluish and matte. Main colour around #505460. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/shielding_block.png` — Bloc blindé au plomb

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/shielding_block`

```text
radiation shielding block: thick lead-lined steel panel, darker blue-grey frame 2 pixels wide with corner rivets, center plate with a small yellow-black radiation trefoil (5x5 pixels). Main colour around #787C8C. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/baryte_concrete.png` — Béton baryté

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/baryte_concrete`

```text
heavy baryte concrete: warm grey-beige concrete with scattered white and cream aggregate pebbles (1-2 px), subtle noise, NO frame. Main colour around #968C78. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/graphite_block.png` — Bloc de graphite

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/graphite_block`

```text
nuclear graphite moderator block: very dark matte charcoal-grey stacked bricks (2 rows) with a small round channel hole in the middle, faint lighter edges. Main colour around #28282A. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

## 3. Machines du cycle combustible (9 types × 3 paliers = 27) — `textures/blocks/`

Même cadre par palier, motif central propre au type. Fais les 9 MK1 d'affilée, puis MK2, puis MK3.

| Palier | Style du boîtier |
|---|---|
| MK1 (basic, experimental) | rough rusty brown-orange steel casing, visible rivets, scratched paint, warm palette (#785A3C base) |
| MK2 (industrial) | clean dark blue-grey steel casing, bolted panels, one yellow-black hazard stripe at the bottom, cool palette (#6E6E82 base) |
| MK3 (advanced, high-tech) | bright silver-white polished casing, thin cyan glowing accent lines, rounded corners, clean palette (#9696AA base) |

### 3.1 Concasseur

#### `textures/blocks/crusher_mk1.png` — Concasseur MK1

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/crusher_mk1`

```text
Industrial machine block face, tier MK1 (basic, experimental). Casing: rough rusty brown-orange steel casing, visible rivets, scratched paint, warm palette (#785A3C base). 2-pixel frame around the edge, center shows a heavy jaw crusher: two interlocking toothed steel rollers seen from the front behind a dark opening, a few green-grey rock fragments. Main colour around #785A3C. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/crusher_mk2.png` — Concasseur MK2

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/crusher_mk2`

```text
Industrial machine block face, tier MK2 (industrial). Casing: clean dark blue-grey steel casing, bolted panels, one yellow-black hazard stripe at the bottom, cool palette (#6E6E82 base). 2-pixel frame around the edge, center shows a heavy jaw crusher: two interlocking toothed steel rollers seen from the front behind a dark opening, a few green-grey rock fragments. Main colour around #6E6E82. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/crusher_mk3.png` — Concasseur MK3

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/crusher_mk3`

```text
Industrial machine block face, tier MK3 (advanced, high-tech). Casing: bright silver-white polished casing, thin cyan glowing accent lines, rounded corners, clean palette (#9696AA base). 2-pixel frame around the edge, center shows a heavy jaw crusher: two interlocking toothed steel rollers seen from the front behind a dark opening, a few green-grey rock fragments. Main colour around #9696AA. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

### 3.2 Unité de lixiviation

#### `textures/blocks/leacher_mk1.png` — Unité de lixiviation MK1

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/leacher_mk1`

```text
Industrial machine block face, tier MK1 (basic, experimental). Casing: rough rusty brown-orange steel casing, visible rivets, scratched paint, warm palette (#785A3C base). 2-pixel frame around the edge, center shows a leaching vat: round tank window showing bubbling yellow-green acid solution, small pipe on top. Main colour around #785A3C. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/leacher_mk2.png` — Unité de lixiviation MK2

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/leacher_mk2`

```text
Industrial machine block face, tier MK2 (industrial). Casing: clean dark blue-grey steel casing, bolted panels, one yellow-black hazard stripe at the bottom, cool palette (#6E6E82 base). 2-pixel frame around the edge, center shows a leaching vat: round tank window showing bubbling yellow-green acid solution, small pipe on top. Main colour around #6E6E82. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/leacher_mk3.png` — Unité de lixiviation MK3

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/leacher_mk3`

```text
Industrial machine block face, tier MK3 (advanced, high-tech). Casing: bright silver-white polished casing, thin cyan glowing accent lines, rounded corners, clean palette (#9696AA base). 2-pixel frame around the edge, center shows a leaching vat: round tank window showing bubbling yellow-green acid solution, small pipe on top. Main colour around #9696AA. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

### 3.3 Unité de conversion UF6

#### `textures/blocks/converter_mk1.png` — Unité de conversion UF6 MK1

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/converter_mk1`

```text
Industrial machine block face, tier MK1 (basic, experimental). Casing: rough rusty brown-orange steel casing, visible rivets, scratched paint, warm palette (#785A3C base). 2-pixel frame around the edge, center shows a fluorination column: vertical nickel-coloured pipe column with a small window showing pale green UF6 gas, two small valves. Main colour around #785A3C. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/converter_mk2.png` — Unité de conversion UF6 MK2

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/converter_mk2`

```text
Industrial machine block face, tier MK2 (industrial). Casing: clean dark blue-grey steel casing, bolted panels, one yellow-black hazard stripe at the bottom, cool palette (#6E6E82 base). 2-pixel frame around the edge, center shows a fluorination column: vertical nickel-coloured pipe column with a small window showing pale green UF6 gas, two small valves. Main colour around #6E6E82. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/converter_mk3.png` — Unité de conversion UF6 MK3

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/converter_mk3`

```text
Industrial machine block face, tier MK3 (advanced, high-tech). Casing: bright silver-white polished casing, thin cyan glowing accent lines, rounded corners, clean palette (#9696AA base). 2-pixel frame around the edge, center shows a fluorination column: vertical nickel-coloured pipe column with a small window showing pale green UF6 gas, two small valves. Main colour around #9696AA. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

### 3.4 Centrifugeuse

#### `textures/blocks/centrifuge_mk1.png` — Centrifugeuse MK1

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/centrifuge_mk1`

```text
Industrial machine block face, tier MK1 (basic, experimental). Casing: rough rusty brown-orange steel casing, visible rivets, scratched paint, warm palette (#785A3C base). 2-pixel frame around the edge, center shows a gas centrifuge cascade: three tall thin vertical cylinders side by side with small blue status lights at the top. Main colour around #785A3C. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/centrifuge_mk2.png` — Centrifugeuse MK2

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/centrifuge_mk2`

```text
Industrial machine block face, tier MK2 (industrial). Casing: clean dark blue-grey steel casing, bolted panels, one yellow-black hazard stripe at the bottom, cool palette (#6E6E82 base). 2-pixel frame around the edge, center shows a gas centrifuge cascade: three tall thin vertical cylinders side by side with small blue status lights at the top. Main colour around #6E6E82. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/centrifuge_mk3.png` — Centrifugeuse MK3

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/centrifuge_mk3`

```text
Industrial machine block face, tier MK3 (advanced, high-tech). Casing: bright silver-white polished casing, thin cyan glowing accent lines, rounded corners, clean palette (#9696AA base). 2-pixel frame around the edge, center shows a gas centrifuge cascade: three tall thin vertical cylinders side by side with small blue status lights at the top. Main colour around #9696AA. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

### 3.5 Four de frittage

#### `textures/blocks/sinter_mk1.png` — Four de frittage MK1

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/sinter_mk1`

```text
Industrial machine block face, tier MK1 (basic, experimental). Casing: rough rusty brown-orange steel casing, visible rivets, scratched paint, warm palette (#785A3C base). 2-pixel frame around the edge, center shows a sintering furnace: arched furnace mouth glowing orange-yellow with dark pellets on a tray, heat-darkened frame. Main colour around #785A3C. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/sinter_mk2.png` — Four de frittage MK2

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/sinter_mk2`

```text
Industrial machine block face, tier MK2 (industrial). Casing: clean dark blue-grey steel casing, bolted panels, one yellow-black hazard stripe at the bottom, cool palette (#6E6E82 base). 2-pixel frame around the edge, center shows a sintering furnace: arched furnace mouth glowing orange-yellow with dark pellets on a tray, heat-darkened frame. Main colour around #6E6E82. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/sinter_mk3.png` — Four de frittage MK3

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/sinter_mk3`

```text
Industrial machine block face, tier MK3 (advanced, high-tech). Casing: bright silver-white polished casing, thin cyan glowing accent lines, rounded corners, clean palette (#9696AA base). 2-pixel frame around the edge, center shows a sintering furnace: arched furnace mouth glowing orange-yellow with dark pellets on a tray, heat-darkened frame. Main colour around #9696AA. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

### 3.6 Piscine de refroidissement

#### `textures/blocks/pool_mk1.png` — Piscine de refroidissement MK1

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/pool_mk1`

```text
Industrial machine block face, tier MK1 (basic, experimental). Casing: rough rusty brown-orange steel casing, visible rivets, scratched paint, warm palette (#785A3C base). 2-pixel frame around the edge, center shows a spent-fuel pool: deep blue water window with a soft cyan Cherenkov glow and dark fuel rack grid inside. Main colour around #785A3C. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/pool_mk2.png` — Piscine de refroidissement MK2

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/pool_mk2`

```text
Industrial machine block face, tier MK2 (industrial). Casing: clean dark blue-grey steel casing, bolted panels, one yellow-black hazard stripe at the bottom, cool palette (#6E6E82 base). 2-pixel frame around the edge, center shows a spent-fuel pool: deep blue water window with a soft cyan Cherenkov glow and dark fuel rack grid inside. Main colour around #6E6E82. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/pool_mk3.png` — Piscine de refroidissement MK3

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/pool_mk3`

```text
Industrial machine block face, tier MK3 (advanced, high-tech). Casing: bright silver-white polished casing, thin cyan glowing accent lines, rounded corners, clean palette (#9696AA base). 2-pixel frame around the edge, center shows a spent-fuel pool: deep blue water window with a soft cyan Cherenkov glow and dark fuel rack grid inside. Main colour around #9696AA. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

### 3.7 Usine PUREX

#### `textures/blocks/purex_mk1.png` — Usine PUREX MK1

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/purex_mk1`

```text
Industrial machine block face, tier MK1 (basic, experimental). Casing: rough rusty brown-orange steel casing, visible rivets, scratched paint, warm palette (#785A3C base). 2-pixel frame around the edge, center shows a PUREX reprocessing unit: glass extraction column with three stacked liquid layers (pale yellow, green, purple), small pipes. Main colour around #785A3C. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/purex_mk2.png` — Usine PUREX MK2

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/purex_mk2`

```text
Industrial machine block face, tier MK2 (industrial). Casing: clean dark blue-grey steel casing, bolted panels, one yellow-black hazard stripe at the bottom, cool palette (#6E6E82 base). 2-pixel frame around the edge, center shows a PUREX reprocessing unit: glass extraction column with three stacked liquid layers (pale yellow, green, purple), small pipes. Main colour around #6E6E82. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/purex_mk3.png` — Usine PUREX MK3

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/purex_mk3`

```text
Industrial machine block face, tier MK3 (advanced, high-tech). Casing: bright silver-white polished casing, thin cyan glowing accent lines, rounded corners, clean palette (#9696AA base). 2-pixel frame around the edge, center shows a PUREX reprocessing unit: glass extraction column with three stacked liquid layers (pale yellow, green, purple), small pipes. Main colour around #9696AA. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

### 3.8 Distillateur

#### `textures/blocks/distiller_mk1.png` — Distillateur MK1

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/distiller_mk1`

```text
Industrial machine block face, tier MK1 (basic, experimental). Casing: rough rusty brown-orange steel casing, visible rivets, scratched paint, warm palette (#785A3C base). 2-pixel frame around the edge, center shows a distiller: copper alembic flask with a coiled condensing tube going sideways, small drops. Main colour around #785A3C. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/distiller_mk2.png` — Distillateur MK2

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/distiller_mk2`

```text
Industrial machine block face, tier MK2 (industrial). Casing: clean dark blue-grey steel casing, bolted panels, one yellow-black hazard stripe at the bottom, cool palette (#6E6E82 base). 2-pixel frame around the edge, center shows a distiller: copper alembic flask with a coiled condensing tube going sideways, small drops. Main colour around #6E6E82. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/distiller_mk3.png` — Distillateur MK3

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/distiller_mk3`

```text
Industrial machine block face, tier MK3 (advanced, high-tech). Casing: bright silver-white polished casing, thin cyan glowing accent lines, rounded corners, clean palette (#9696AA base). 2-pixel frame around the edge, center shows a distiller: copper alembic flask with a coiled condensing tube going sideways, small drops. Main colour around #9696AA. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

### 3.9 Mélangeur chimique

#### `textures/blocks/mixer_mk1.png` — Mélangeur chimique MK1

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/mixer_mk1`

```text
Industrial machine block face, tier MK1 (basic, experimental). Casing: rough rusty brown-orange steel casing, visible rivets, scratched paint, warm palette (#785A3C base). 2-pixel frame around the edge, center shows a chemical mixer: cylindrical tank window with a stirring paddle and swirling bluish liquid. Main colour around #785A3C. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/mixer_mk2.png` — Mélangeur chimique MK2

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/mixer_mk2`

```text
Industrial machine block face, tier MK2 (industrial). Casing: clean dark blue-grey steel casing, bolted panels, one yellow-black hazard stripe at the bottom, cool palette (#6E6E82 base). 2-pixel frame around the edge, center shows a chemical mixer: cylindrical tank window with a stirring paddle and swirling bluish liquid. Main colour around #6E6E82. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

#### `textures/blocks/mixer_mk3.png` — Mélangeur chimique MK3

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/mixer_mk3`

```text
Industrial machine block face, tier MK3 (advanced, high-tech). Casing: bright silver-white polished casing, thin cyan glowing accent lines, rounded corners, clean palette (#9696AA base). 2-pixel frame around the edge, center shows a chemical mixer: cylindrical tank window with a stirring paddle and swirling bluish liquid. Main colour around #9696AA. It is a BLOCK face: fill the whole square, no transparency. Same frame on all machines of this tier.
```

## 4. Réacteur, vapeur et électricité (16) — `textures/blocks/`

#### `textures/blocks/reactor_casing.png` — Casing de réacteur

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/reactor_casing`

```text
reactor casing: thick dark grey steel armour plate, 1-pixel darker border, 4 corner bolts, subtle vertical brushed lines; must tile seamlessly when many are placed side by side (walls of a big multiblock). Main colour around #5A5A64. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/reactor_controller_mk1.png` — Contrôleur de réacteur MK1

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/reactor_controller_mk1`

```text
reactor controller MK1: rusty steel control panel with an old green CRT screen (small graph), 2 analog gauges and a big red SCRAM button, warm brown-grey palette. Main colour around #464655. It is a BLOCK face: fill the whole square, no transparency.
```

#### `textures/blocks/reactor_controller_mk2.png` — Contrôleur de réacteur MK2

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/reactor_controller_mk2`

```text
reactor controller MK2: industrial blue-grey control panel with an amber screen, row of small indicator lights (green/yellow/red), red SCRAM button with yellow guard. Main colour around #505064. It is a BLOCK face: fill the whole square, no transparency.
```

#### `textures/blocks/reactor_controller_mk3.png` — Contrôleur de réacteur MK3

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/reactor_controller_mk3`

```text
reactor controller MK3: modern silver-white control desk with a cyan touchscreen showing a core diagram, small status LEDs, red SCRAM button. Main colour around #5A5A78. It is a BLOCK face: fill the whole square, no transparency.
```

#### `textures/blocks/turbine_mk1.png` — Turbine MK1

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/turbine_mk1`

```text
steam turbine MK1: steel housing with a circular grille showing a fan of turbine blades, rusty-grey palette. Main colour around #9696AA. It is a BLOCK face: fill the whole square, no transparency.
```

#### `textures/blocks/turbine_mk2.png` — Turbine MK2

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/turbine_mk2`

```text
steam turbine MK2: blue-grey steel housing with circular opening showing many curved blades, a small pressure gauge. Main colour around #AAAABE. It is a BLOCK face: fill the whole square, no transparency.
```

#### `textures/blocks/turbine_mk3.png` — Turbine MK3

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/turbine_mk3`

```text
steam turbine MK3: polished silver multi-stage turbine housing, circular window with dense titanium blades, thin cyan accents. Main colour around #BEBED2. It is a BLOCK face: fill the whole square, no transparency.
```

#### `textures/blocks/core_catcher.png` — Récupérateur de corium

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/core_catcher`

```text
core catcher: very thick refractory floor block, dark grey ceramic bricks with orange-brown heat stains, heavy steel frame. Main colour around #3C3C46. It is a BLOCK face: fill the whole square, no transparency.
```

#### `textures/blocks/steam_separator.png` — Séparateur de vapeur (MK2)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/steam_separator`

```text
steam separator/dryer: steel vessel panel with chevron-shaped vanes (horizontal V lines) and white steam wisps, blue-grey steel. Main colour around #6482A0. It is a BLOCK face: fill the whole square, no transparency.
```

#### `textures/blocks/pressurizer.png` — Pressuriseur (MK3)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/pressurizer`

```text
pressurizer: vertical high-pressure vessel seen from the side, purple-grey steel with a round pressure gauge and red heater band. Main colour around #6E648C. It is a BLOCK face: fill the whole square, no transparency.
```

#### `textures/blocks/condenser.png` — Condenseur

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/condenser`

```text
condenser: heat exchanger panel with a grid of horizontal tube ends (small circles) and blue cooling water behind, teal-grey steel. Main colour around #5A8C96. It is a BLOCK face: fill the whole square, no transparency.
```

#### `textures/blocks/cooling_tower.png` — Tour aéroréfrigérante

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/cooling_tower`

```text
cooling tower wall: light grey weathered concrete with subtle vertical rain stains and faint horizontal formwork lines; must tile seamlessly (built as big walls). Main colour around #AFAFA8. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/alternator_copper.png` — Alternateur (bobine cuivre)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/alternator_copper`

```text
electric alternator with copper coil: steel housing with exposed orange copper windings (horizontal stripes) in the center. Main colour around #C86E3C. It is a BLOCK face: fill the whole square, no transparency.
```

#### `textures/blocks/alternator_electrum.png` — Alternateur (bobine électrum)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/alternator_electrum`

```text
electric alternator with electrum coil: steel housing with exposed pale gold electrum windings, slight shine. Main colour around #E6C86E. It is a BLOCK face: fill the whole square, no transparency.
```

#### `textures/blocks/alternator_superconductor.png` — Alternateur (bobine supraconductrice)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/alternator_superconductor`

```text
electric alternator with superconducting coil: steel housing with icy cyan windings, small frost pixels and a light blue glow. Main colour around #78C8E6. It is a BLOCK face: fill the whole square, no transparency.
```

#### `textures/blocks/substation.png` — Sous-station électrique

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/substation`

```text
electrical substation/transformer: dark steel box with 2 white ceramic insulators on top, orange copper bushings and a yellow high-voltage warning triangle. Main colour around #BE783C. It is a BLOCK face: fill the whole square, no transparency.
```

## 5. Fluides (10 × 2 = 20) — `textures/blocks/fluids/`

Pas de teinte appliquée par le code : la couleur est dans la texture. `_still` = surface au repos, `_flow` = écoulement.
Textures statiques 16×16 (une animation 16×(16×N) + `.mcmeta` est possible plus tard).

#### `textures/blocks/fluids/uf6_natural_still.png` — UF₆ naturel (0,7 % U-235) (repos)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/uf6_natural_still`

```text
Minecraft fluid texture, still surface of uranium hexafluoride gas, natural: pale yellow-green translucent gas; gas (rises, puffy clouds, semi-transparent look but drawn opaque); gentle wave/ripple pattern like vanilla water_still single frame. Main colour around #C8E678. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/uf6_natural_flow.png` — UF₆ naturel (0,7 % U-235) (écoulement)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/uf6_natural_flow`

```text
Minecraft fluid texture, FLOWING uranium hexafluoride gas, natural: pale yellow-green translucent gas; gas (rises, puffy clouds, semi-transparent look but drawn opaque); diagonal streaks flowing downward like vanilla water_flow single frame. Main colour around #C8E678. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/uf6_enriched_still.png` — UF₆ enrichi (repos)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/uf6_enriched_still`

```text
Minecraft fluid texture, still surface of uranium hexafluoride gas, enriched: slightly more saturated lime-green gas; gas (rises, puffy clouds, semi-transparent look but drawn opaque); gentle wave/ripple pattern like vanilla water_still single frame. Main colour around #B4DC5A. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/uf6_enriched_flow.png` — UF₆ enrichi (écoulement)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/uf6_enriched_flow`

```text
Minecraft fluid texture, FLOWING uranium hexafluoride gas, enriched: slightly more saturated lime-green gas; gas (rises, puffy clouds, semi-transparent look but drawn opaque); diagonal streaks flowing downward like vanilla water_flow single frame. Main colour around #B4DC5A. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/uf6_depleted_still.png` — UF₆ appauvri (repos)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/uf6_depleted_still`

```text
Minecraft fluid texture, still surface of uranium hexafluoride gas, depleted: dull greyish green gas; gas (rises, puffy clouds, semi-transparent look but drawn opaque); gentle wave/ripple pattern like vanilla water_still single frame. Main colour around #A0C86E. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/uf6_depleted_flow.png` — UF₆ appauvri (écoulement)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/uf6_depleted_flow`

```text
Minecraft fluid texture, FLOWING uranium hexafluoride gas, depleted: dull greyish green gas; gas (rises, puffy clouds, semi-transparent look but drawn opaque); diagonal streaks flowing downward like vanilla water_flow single frame. Main colour around #A0C86E. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/sulfuric_acid_still.png` — Acide sulfurique (H₂SO₄) (repos)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/sulfuric_acid_still`

```text
Minecraft fluid texture, still surface of sulfuric acid: oily dense yellow liquid; liquid; gentle wave/ripple pattern like vanilla water_still single frame. Main colour around #E6D23C. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/sulfuric_acid_flow.png` — Acide sulfurique (H₂SO₄) (écoulement)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/sulfuric_acid_flow`

```text
Minecraft fluid texture, FLOWING sulfuric acid: oily dense yellow liquid; liquid; diagonal streaks flowing downward like vanilla water_flow single frame. Main colour around #E6D23C. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/hydrofluoric_acid_still.png` — Acide fluorhydrique (HF) (repos)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/hydrofluoric_acid_still`

```text
Minecraft fluid texture, still surface of hydrofluoric acid: very pale cyan almost clear liquid/vapour; gas (rises, puffy clouds, semi-transparent look but drawn opaque); gentle wave/ripple pattern like vanilla water_still single frame. Main colour around #A0E6E6. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/hydrofluoric_acid_flow.png` — Acide fluorhydrique (HF) (écoulement)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/hydrofluoric_acid_flow`

```text
Minecraft fluid texture, FLOWING hydrofluoric acid: very pale cyan almost clear liquid/vapour; gas (rises, puffy clouds, semi-transparent look but drawn opaque); diagonal streaks flowing downward like vanilla water_flow single frame. Main colour around #A0E6E6. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/tbp_solvent_still.png` — Solvant TBP (PUREX) (repos)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/tbp_solvent_still`

```text
Minecraft fluid texture, still surface of TBP solvent: light amber, slightly oily organic liquid; liquid; gentle wave/ripple pattern like vanilla water_still single frame. Main colour around #C8B478. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/tbp_solvent_flow.png` — Solvant TBP (PUREX) (écoulement)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/tbp_solvent_flow`

```text
Minecraft fluid texture, FLOWING TBP solvent: light amber, slightly oily organic liquid; liquid; diagonal streaks flowing downward like vanilla water_flow single frame. Main colour around #C8B478. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/boric_acid_still.png` — Acide borique liquide (repos)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/boric_acid_still`

```text
Minecraft fluid texture, still surface of boric acid solution: milky very light blue-white liquid; liquid; gentle wave/ripple pattern like vanilla water_still single frame. Main colour around #E6F0FA. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/boric_acid_flow.png` — Acide borique liquide (écoulement)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/boric_acid_flow`

```text
Minecraft fluid texture, FLOWING boric acid solution: milky very light blue-white liquid; liquid; diagonal streaks flowing downward like vanilla water_flow single frame. Main colour around #E6F0FA. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/demineralized_water_still.png` — Eau déminéralisée (repos)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/demineralized_water_still`

```text
Minecraft fluid texture, still surface of demineralized water: clean bright blue water, clearer than vanilla water; liquid; gentle wave/ripple pattern like vanilla water_still single frame. Main colour around #3C78E6. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/demineralized_water_flow.png` — Eau déminéralisée (écoulement)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/demineralized_water_flow`

```text
Minecraft fluid texture, FLOWING demineralized water: clean bright blue water, clearer than vanilla water; liquid; diagonal streaks flowing downward like vanilla water_flow single frame. Main colour around #3C78E6. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/clean_steam_still.png` — Vapeur propre (repos)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/clean_steam_still`

```text
Minecraft fluid texture, still surface of clean steam: white-light grey puffy steam; gas (rises, puffy clouds, semi-transparent look but drawn opaque); gentle wave/ripple pattern like vanilla water_still single frame. Main colour around #E6F0FA. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/clean_steam_flow.png` — Vapeur propre (écoulement)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/clean_steam_flow`

```text
Minecraft fluid texture, FLOWING clean steam: white-light grey puffy steam; gas (rises, puffy clouds, semi-transparent look but drawn opaque); diagonal streaks flowing downward like vanilla water_flow single frame. Main colour around #E6F0FA. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/contaminated_steam_still.png` — Vapeur contaminée (radioactive) (repos)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/contaminated_steam_still`

```text
Minecraft fluid texture, still surface of contaminated radioactive steam: pale sickly green-white steam; gas (rises, puffy clouds, semi-transparent look but drawn opaque); gentle wave/ripple pattern like vanilla water_still single frame. Main colour around #B4E678. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

#### `textures/blocks/fluids/contaminated_steam_flow.png` — Vapeur contaminée (radioactive) (écoulement)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> blocks/fluids/contaminated_steam_flow`

```text
Minecraft fluid texture, FLOWING contaminated radioactive steam: pale sickly green-white steam; gas (rises, puffy clouds, semi-transparent look but drawn opaque); diagonal streaks flowing downward like vanilla water_flow single frame. Main colour around #B4E678. It is a BLOCK face: fill the whole square, no transparency. Make it **seamlessly tileable** (left/right and top/bottom edges must match).
```

## 6. Minerais bruts, poudres, produits chimiques — `textures/items/`

Poudres : petit tas conique comme `redstone`/`glowstone_dust` vanilla.

#### `textures/items/raw_uraninite.png` — Uraninite brute

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/raw_uraninite`

```text
a raw chunk of uraninite (pitchblende): black-brown lumpy rock with greenish-yellow crust spots. Main colour around #3C7832. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/raw_zircon.png` — Zircon brut

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/raw_zircon`

```text
a raw zircon chunk: cluster of pale violet-grey translucent crystals. Main colour around #9696AA. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/raw_lead.png` — Plomb brut

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/raw_lead`

```text
a raw galena chunk: dark blue-grey cubic metallic rock. Main colour around #5A5064. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/fluorite_dust.png` — Poudre de fluorite

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/fluorite_dust`

```text
a small pile of cyan-blue fluorite powder. Main colour around #50A0C8. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/sulfur_dust.png` — Poudre de soufre

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/sulfur_dust`

```text
a small pile of bright yellow sulfur powder. Main colour around #E6D232. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/baryte_dust.png` — Poudre de baryte (BaSO₄)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/baryte_dust`

```text
a small pile of cream-white baryte powder. Main colour around #E1D7C8. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/boron_dust.png` — Poudre de bore

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/boron_dust`

```text
a small pile of white-light grey boron (borax) powder. Main colour around #E6E6F0. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/graphite.png` — Graphite

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/graphite`

```text
a small pile of black shiny graphite flakes/powder. Main colour around #28282A. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/crushed_uraninite.png` — Uraninite concassée

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/crushed_uraninite`

```text
a small heap of crushed uraninite gravel: dark grey-green fragments. Main colour around #468C3C. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/yellowcake.png` — Yellowcake (U₃O₈)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/yellowcake`

```text
a small pile of bright yellow-orange yellowcake powder (U3O8). Main colour around #E6C83C. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/uo2_powder.png` — Poudre de dioxyde d'uranium (UO₂)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/uo2_powder`

```text
a small pile of dark charcoal-black uranium dioxide powder. Main colour around #3C3C3C. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/pu239_oxide_powder.png` — Poudre d'oxyde de plutonium

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/pu239_oxide_powder`

```text
a small glass vial with olive-dark green plutonium oxide powder inside, yellow radiation label. Main colour around #963CA0. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/boron_carbide_powder.png` — Poudre de carbure de bore (B₄C)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/boron_carbide_powder`

```text
a small pile of very dark grey-black boron carbide powder with a few shiny specks. Main colour around #1E1E23. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/uo2_pellet.png` — Pastille UO₂

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/uo2_pellet`

```text
a single uranium dioxide fuel pellet: small dark grey-black cylinder seen at 3/4 angle, matte ceramic. Main colour around #323237. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/mox_pellet.png` — Pastille MOX

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/mox_pellet`

```text
a single MOX fuel pellet: small dark reddish-brown ceramic cylinder at 3/4 angle. Main colour around #5A3C3C. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/vitrified_waste.png` — Déchets de fission vitrifiés

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/vitrified_waste`

```text
a vitrified waste block: small dark green glass log with glossy highlights and a radiation symbol sticker. Main colour around #285A28. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/corium.png` — Corium

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/corium`

```text
a lump of corium: lava-like molten mass, black crust with glowing orange-yellow cracks. Main colour around #FF781E. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

## 7. Lingots et tube — `textures/items/`

Forme commune : lingot vanilla (trapèze vu en 3/4, face du dessus plus claire). Seule la couleur change.

#### `textures/items/zirconium_ingot.png` — Lingot de zirconium

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/zirconium_ingot`

```text
an ingot of zirconium: pale grey metal with a faint blue tint. Main colour around #AAAABE. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes.
```

#### `textures/items/zircaloy_ingot.png` — Lingot de Zircaloy

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/zircaloy_ingot`

```text
an ingot of zircaloy: light grey metal, slightly darker than zirconium. Main colour around #A0A5B4. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes.
```

#### `textures/items/steel_ingot.png` — Lingot d'acier

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/steel_ingot`

```text
an ingot of steel: neutral medium grey metal. Main colour around #8C8C96. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes.
```

#### `textures/items/high_pressure_steel_ingot.png` — Lingot d'acier haute pression

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/high_pressure_steel_ingot`

```text
an ingot of high pressure steel: dark blue-grey dense steel with a stamped line. Main colour around #6E7382. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes.
```

#### `textures/items/alloy_steel_ingot.png` — Lingot d'acier allié

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/alloy_steel_ingot`

```text
an ingot of alloy steel: grey-blue metal with a slight violet tint. Main colour around #78788C. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes.
```

#### `textures/items/titanium_ingot.png` — Lingot de titane

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/titanium_ingot`

```text
an ingot of titanium: bright light grey metal with subtle iridescent blue-violet edge. Main colour around #BEBEC8. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes.
```

#### `textures/items/inconel_ingot.png` — Lingot d'Inconel

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/inconel_ingot`

```text
an ingot of Inconel superalloy: warm bronze-brown-grey metal. Main colour around #AA785A. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes.
```

#### `textures/items/electrum_ingot.png` — Lingot d'électrum

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/electrum_ingot`

```text
an ingot of electrum: pale gold-silver yellow metal, shiny. Main colour around #E6C86E. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes.
```

#### `textures/items/boron_ingot.png` — Lingot de bore

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/boron_ingot`

```text
an ingot of boron: dull dark brown-grey metalloid bar. Main colour around #C8C8D2. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes.
```

#### `textures/items/copper_ingot.png` — Lingot de cuivre

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/copper_ingot`

```text
an ingot of copper: orange copper metal. Main colour around #C86E3C. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes.
```

#### `textures/items/silver_ingot.png` — Lingot d'argent

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/silver_ingot`

```text
an ingot of silver: very bright white-silver metal. Main colour around #D2D7E1. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes.
```

#### `textures/items/nickel_ingot.png` — Lingot de nickel

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/nickel_ingot`

```text
an ingot of nickel: pale warm grey-beige metal. Main colour around #B4B4A0. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes.
```

#### `textures/items/tin_ingot.png` — Lingot d'étain

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/tin_ingot`

```text
an ingot of tin: light whitish grey metal, matte. Main colour around #C8C8D2. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes.
```

#### `textures/items/chromium_ingot.png` — Lingot de chrome

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/chromium_ingot`

```text
an ingot of chromium: bright bluish mirror-like metal. Main colour around #96AABE. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes.
```

#### `textures/items/lead_ingot.png` — Lingot de plomb

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/lead_ingot`

```text
an ingot of lead: dull dark blue-grey soft metal. Main colour around #505460. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes.
```

#### `textures/items/depleted_uranium_ingot.png` — Lingot d'uranium appauvri

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/depleted_uranium_ingot`

```text
an ingot of depleted uranium: dark grey-green metal, slightly oxidised. Main colour around #3C503C. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes.
```

#### `textures/items/reprocessed_uranium_ingot.png` — Uranium de retraitement

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/reprocessed_uranium_ingot`

```text
an ingot of reprocessed uranium: dark green-grey metal with a small yellow stamp. Main colour around #466E46. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same shape as the vanilla iron ingot (3/4 view trapezoid, lighter top face, 1-pixel highlight), only the colour changes.
```

#### `textures/items/zircaloy_tube.png` — Tube de Zircaloy vide

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/zircaloy_tube`

```text
an empty zircaloy fuel cladding tube: long thin light grey metal tube placed diagonally. Main colour around #B4B9C8. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

## 8. Combustible et déchets — `textures/items/`

#### `textures/items/uo2_fuel_assembly.png` — Assemblage combustible UO₂

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/uo2_fuel_assembly`

```text
a nuclear fuel assembly (UO2): square bundle of thin grey fuel rods held by spacer grids, drawn diagonally, metal top nozzle. Main colour around #464650. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/mox_fuel_assembly.png` — Assemblage combustible MOX

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/mox_fuel_assembly`

```text
a MOX nuclear fuel assembly: same square rod bundle drawn diagonally but with reddish-brown rod tips and a purple stripe. Main colour around #643C3C. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/spent_fuel_hot.png` — Assemblage usé (chaud)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/spent_fuel_hot`

```text
a spent nuclear fuel assembly, HOT: rod bundle drawn diagonally, darkened, glowing orange-red heat and a faint blue Cherenkov edge. Main colour around #C85A28. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/spent_fuel_cooled.png` — Assemblage usé (refroidi)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/spent_fuel_cooled`

```text
a spent nuclear fuel assembly, cooled: rod bundle drawn diagonally, dull brownish-olive, no glow. Main colour around #78783C. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/lead_cask_empty.png` — Fût en plomb (vide)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/lead_cask_empty`

```text
an empty lead waste cask: small heavy grey drum/barrel with open top and thick rim. Main colour around #5A606E. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/lead_cask_sealed.png` — Fût en plomb (scellé)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/lead_cask_sealed`

```text
a sealed lead waste cask: dark grey heavy drum with bolted lid and yellow radiation trefoil. Main colour around #3C404C. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

## 9. Composants — `textures/items/`

#### `textures/items/control_rod_head.png` — Tête de barre de contrôle (B₄C)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/control_rod_head`

```text
a control rod head: black boron carbide rod cluster spider (star-shaped hub with thin black rods hanging). Main colour around #1E1E23. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/turbine_shaft.png` — Arbre de turbine

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/turbine_shaft`

```text
a turbine shaft: long polished steel shaft placed diagonally with collars. Main colour around #9696A0. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/bearing_high_speed.png` — Roulement haute vitesse

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/bearing_high_speed`

```text
a high-speed ball bearing: steel ring seen from front with small balls visible. Main colour around #AAAAB4. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/turbine_blade_mk1.png` — Pale de turbine MK1

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/turbine_blade_mk1`

```text
a single turbine blade MK1: curved grey steel blade, slightly rusty. Main colour around #A0A0AA. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/turbine_blade_mk2.png` — Pale de turbine MK2

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/turbine_blade_mk2`

```text
a single turbine blade MK2: curved blue-grey alloy steel blade, clean. Main colour around #B4B4BE. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/turbine_blade_mk3.png` — Pale de turbine MK3

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/turbine_blade_mk3`

```text
a single turbine blade MK3: curved bright titanium blade with iridescent sheen. Main colour around #C8C8D2. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/alternator_coil_copper.png` — Bobine d'alternateur (cuivre)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/alternator_coil_copper`

```text
an alternator coil: spool wound with orange copper wire. Main colour around #C86E3C. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/alternator_coil_electrum.png` — Bobine d'alternateur (électrum)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/alternator_coil_electrum`

```text
an alternator coil: spool wound with pale gold electrum wire. Main colour around #E6C86E. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/alternator_coil_superconductor.png` — Bobine d'alternateur (supraconductrice)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/alternator_coil_superconductor`

```text
an alternator coil: spool wound with icy cyan superconducting tape, frost pixels. Main colour around #78C8E6. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/transformer_winding.png` — Enroulement de transformateur

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/transformer_winding`

```text
a transformer winding: rectangular iron core with orange copper windings on both legs. Main colour around #BE783C. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/ceramic_insulator.png` — Isolateur céramique

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/ceramic_insulator`

```text
a ceramic insulator: white ribbed porcelain disc stack (high-voltage insulator). Main colour around #EBEBE6. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/filter_hepa.png` — Cartouche filtrante HEPA

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/filter_hepa`

```text
a HEPA filter cartridge: round white canister with pleated white filter visible, screw thread. Main colour around #DCDCF0. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/filter_iodine.png` — Cartouche filtrante à l'iode

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/filter_iodine`

```text
an iodine filter cartridge: round canister, violet band, black activated carbon visible. Main colour around #C8AADC. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

## 10. Outils, protection, manuel — `textures/items/`

#### `textures/items/geiger_counter.png` — Compteur Geiger

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/geiger_counter`

```text
a Geiger counter: small dark grey handheld box with analog needle gauge and a probe on a cable. Main colour around #3C3C3C. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/dosimeter.png` — Dosimètre

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/dosimeter`

```text
a personal dosimeter: small green-black badge/pen device with a tiny LCD screen. Main colour around #285028. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/reactor_wrench.png` — Clé d'ingénieur

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/reactor_wrench`

```text
an engineer's wrench: yellow-handled steel wrench placed diagonally. Main colour around #C8AA3C. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/engineer_manual.png` — Manuel de l'ingénieur

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/engineer_manual`

```text
an engineer's manual: dark blue book with a small yellow radiation trefoil on the cover. Main colour around #1E5082. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/potassium_iodide.png` — Comprimés d'iodure de potassium

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/potassium_iodide`

```text
potassium iodide tablets: small white blister pack with round white pills, red cross mark. Main colour around #F0F0F0. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/hazmat_helmet.png` — Casque NRBC

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/hazmat_helmet`

```text
a yellow NRBC hazmat helmet with a full-face gas mask, clear visor and filter cartridge. Main colour around #E6C828. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/hazmat_chestplate.png` — Plastron NRBC

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/hazmat_chestplate`

```text
a yellow NRBC hazmat suit jacket, rubbery, black zip. Main colour around #E6C828. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/hazmat_leggings.png` — Jambières NRBC

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/hazmat_leggings`

```text
yellow NRBC hazmat suit trousers, rubbery. Main colour around #E6C828. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

#### `textures/items/hazmat_boots.png` — Bottes NRBC

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/hazmat_boots`

```text
black rubber NRBC boots with yellow cuffs. Main colour around #E6C828. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items.
```

## 11. Seaux de fluides (10) — `textures/items/`

Base : seau vanilla en fer, contenu visible en haut. Garde exactement le même seau pour les 10.

#### `textures/items/uf6_natural_bucket.png` — Seau — UF₆ naturel (0,7 % U-235)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/uf6_natural_bucket`

```text
a vanilla-style iron bucket filled with uranium hexafluoride gas, natural: pale yellow-green translucent gas visible at the top (gas: pale cloud puffing out of the bucket). Main colour around #C8E678. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same bucket shape as vanilla water_bucket.
```

#### `textures/items/uf6_enriched_bucket.png` — Seau — UF₆ enrichi

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/uf6_enriched_bucket`

```text
a vanilla-style iron bucket filled with uranium hexafluoride gas, enriched: slightly more saturated lime-green gas visible at the top (gas: pale cloud puffing out of the bucket). Main colour around #B4DC5A. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same bucket shape as vanilla water_bucket.
```

#### `textures/items/uf6_depleted_bucket.png` — Seau — UF₆ appauvri

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/uf6_depleted_bucket`

```text
a vanilla-style iron bucket filled with uranium hexafluoride gas, depleted: dull greyish green gas visible at the top (gas: pale cloud puffing out of the bucket). Main colour around #A0C86E. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same bucket shape as vanilla water_bucket.
```

#### `textures/items/sulfuric_acid_bucket.png` — Seau — Acide sulfurique (H₂SO₄)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/sulfuric_acid_bucket`

```text
a vanilla-style iron bucket filled with sulfuric acid: oily dense yellow liquid visible at the top (gas: pale cloud puffing out of the bucket). Main colour around #E6D23C. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same bucket shape as vanilla water_bucket.
```

#### `textures/items/hydrofluoric_acid_bucket.png` — Seau — Acide fluorhydrique (HF)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/hydrofluoric_acid_bucket`

```text
a vanilla-style iron bucket filled with hydrofluoric acid: very pale cyan almost clear liquid/vapour visible at the top (gas: pale cloud puffing out of the bucket). Main colour around #A0E6E6. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same bucket shape as vanilla water_bucket.
```

#### `textures/items/tbp_solvent_bucket.png` — Seau — Solvant TBP (PUREX)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/tbp_solvent_bucket`

```text
a vanilla-style iron bucket filled with TBP solvent: light amber, slightly oily organic liquid visible at the top (gas: pale cloud puffing out of the bucket). Main colour around #C8B478. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same bucket shape as vanilla water_bucket.
```

#### `textures/items/boric_acid_bucket.png` — Seau — Acide borique liquide

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/boric_acid_bucket`

```text
a vanilla-style iron bucket filled with boric acid solution: milky very light blue-white liquid visible at the top (gas: pale cloud puffing out of the bucket). Main colour around #E6F0FA. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same bucket shape as vanilla water_bucket.
```

#### `textures/items/demineralized_water_bucket.png` — Seau — Eau déminéralisée

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/demineralized_water_bucket`

```text
a vanilla-style iron bucket filled with demineralized water: clean bright blue water, clearer than vanilla water visible at the top (gas: pale cloud puffing out of the bucket). Main colour around #3C78E6. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same bucket shape as vanilla water_bucket.
```

#### `textures/items/clean_steam_bucket.png` — Seau — Vapeur propre

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/clean_steam_bucket`

```text
a vanilla-style iron bucket filled with clean steam: white-light grey puffy steam visible at the top (gas: pale cloud puffing out of the bucket). Main colour around #E6F0FA. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same bucket shape as vanilla water_bucket.
```

#### `textures/items/contaminated_steam_bucket.png` — Seau — Vapeur contaminée (radioactive)

- Taille : **16×16**
- Import : `python3 tools/import_texture.py <image> items/contaminated_steam_bucket`

```text
a vanilla-style iron bucket filled with contaminated radioactive steam: pale sickly green-white steam visible at the top (gas: pale cloud puffing out of the bucket). Main colour around #B4E678. It is an INVENTORY ITEM icon: subject centered, about 12–14 pixels wide, **transparent background** (PNG with alpha; if impossible use a flat pure magenta #FF00FF background), 1-pixel dark outline like vanilla items. Same bucket shape as vanilla water_bucket.
```

## 12. Couches d'armure NRBC (2) — `textures/models/armor/`

Format armure vanilla 64×32 (même placement UV que `iron_layer_1.png` / `iron_layer_2.png`). Le plus fiable : donner à ChatGPT l'image vanilla correspondante en pièce jointe et demander de la repeindre.

#### `textures/models/armor/hazmat_layer_1.png` — Armure NRBC couche 1

- Taille : **64×32** · fond transparent conservé
- Import : `python3 tools/import_texture.py <image> models/armor/hazmat_layer_1 --size 64x32 --opaque`

```text
Repaint the attached vanilla Minecraft armor texture iron_layer_1.png (64×32, keep EXACT same UV layout and transparent areas) as a yellow NRBC hazmat suit: helmet, chestplate and arms, boots (layer 1). Rubbery yellow #E6C828 with darker yellow folds, black rubber seams, full-face gas mask with clear blue-grey visor and a round grey filter cartridge on the face, black boots. Pixel art, hard pixels, no anti-aliasing. Output exactly 64×32 layout (render at 1024×512, 16×16 screen pixels per texture pixel).
```

#### `textures/models/armor/hazmat_layer_2.png` — Armure NRBC couche 2

- Taille : **64×32** · fond transparent conservé
- Import : `python3 tools/import_texture.py <image> models/armor/hazmat_layer_2 --size 64x32 --opaque`

```text
Repaint the attached vanilla Minecraft armor texture iron_layer_2.png (64×32, keep EXACT same UV layout and transparent areas) as a yellow NRBC hazmat suit: leggings (layer 2). Rubbery yellow #E6C828 with darker yellow folds, black rubber seams, black boots. Pixel art, hard pixels, no anti-aliasing. Output exactly 64×32 layout (render at 1024×512, 16×16 screen pixels per texture pixel).
```

## 13. Checklist

| # | Fichier | Fait |
|---|---|---|
| 1 | `textures/blocks/alternator_copper.png` | [ ] |
| 2 | `textures/blocks/alternator_electrum.png` | [ ] |
| 3 | `textures/blocks/alternator_superconductor.png` | [ ] |
| 4 | `textures/blocks/baryte_concrete.png` | [ ] |
| 5 | `textures/blocks/baryte_ore.png` | [ ] |
| 6 | `textures/blocks/boron_ore.png` | [ ] |
| 7 | `textures/blocks/centrifuge_mk1.png` | [ ] |
| 8 | `textures/blocks/centrifuge_mk2.png` | [ ] |
| 9 | `textures/blocks/centrifuge_mk3.png` | [ ] |
| 10 | `textures/blocks/chromium_ore.png` | [ ] |
| 11 | `textures/blocks/condenser.png` | [ ] |
| 12 | `textures/blocks/converter_mk1.png` | [ ] |
| 13 | `textures/blocks/converter_mk2.png` | [ ] |
| 14 | `textures/blocks/converter_mk3.png` | [ ] |
| 15 | `textures/blocks/cooling_tower.png` | [ ] |
| 16 | `textures/blocks/copper_ore.png` | [ ] |
| 17 | `textures/blocks/core_catcher.png` | [ ] |
| 18 | `textures/blocks/crusher_mk1.png` | [ ] |
| 19 | `textures/blocks/crusher_mk2.png` | [ ] |
| 20 | `textures/blocks/crusher_mk3.png` | [ ] |
| 21 | `textures/blocks/distiller_mk1.png` | [ ] |
| 22 | `textures/blocks/distiller_mk2.png` | [ ] |
| 23 | `textures/blocks/distiller_mk3.png` | [ ] |
| 24 | `textures/blocks/fluids/boric_acid_flow.png` | [ ] |
| 25 | `textures/blocks/fluids/boric_acid_still.png` | [ ] |
| 26 | `textures/blocks/fluids/clean_steam_flow.png` | [ ] |
| 27 | `textures/blocks/fluids/clean_steam_still.png` | [ ] |
| 28 | `textures/blocks/fluids/contaminated_steam_flow.png` | [ ] |
| 29 | `textures/blocks/fluids/contaminated_steam_still.png` | [ ] |
| 30 | `textures/blocks/fluids/demineralized_water_flow.png` | [ ] |
| 31 | `textures/blocks/fluids/demineralized_water_still.png` | [ ] |
| 32 | `textures/blocks/fluids/hydrofluoric_acid_flow.png` | [ ] |
| 33 | `textures/blocks/fluids/hydrofluoric_acid_still.png` | [ ] |
| 34 | `textures/blocks/fluids/sulfuric_acid_flow.png` | [ ] |
| 35 | `textures/blocks/fluids/sulfuric_acid_still.png` | [ ] |
| 36 | `textures/blocks/fluids/tbp_solvent_flow.png` | [ ] |
| 37 | `textures/blocks/fluids/tbp_solvent_still.png` | [ ] |
| 38 | `textures/blocks/fluids/uf6_depleted_flow.png` | [ ] |
| 39 | `textures/blocks/fluids/uf6_depleted_still.png` | [ ] |
| 40 | `textures/blocks/fluids/uf6_enriched_flow.png` | [ ] |
| 41 | `textures/blocks/fluids/uf6_enriched_still.png` | [ ] |
| 42 | `textures/blocks/fluids/uf6_natural_flow.png` | [ ] |
| 43 | `textures/blocks/fluids/uf6_natural_still.png` | [ ] |
| 44 | `textures/blocks/fluorite_ore.png` | [ ] |
| 45 | `textures/blocks/graphite_block.png` | [ ] |
| 46 | `textures/blocks/leacher_mk1.png` | [ ] |
| 47 | `textures/blocks/leacher_mk2.png` | [ ] |
| 48 | `textures/blocks/leacher_mk3.png` | [ ] |
| 49 | `textures/blocks/lead_block.png` | [ ] |
| 50 | `textures/blocks/lead_ore.png` | [ ] |
| 51 | `textures/blocks/mixer_mk1.png` | [ ] |
| 52 | `textures/blocks/mixer_mk2.png` | [ ] |
| 53 | `textures/blocks/mixer_mk3.png` | [ ] |
| 54 | `textures/blocks/nickel_ore.png` | [ ] |
| 55 | `textures/blocks/pool_mk1.png` | [ ] |
| 56 | `textures/blocks/pool_mk2.png` | [ ] |
| 57 | `textures/blocks/pool_mk3.png` | [ ] |
| 58 | `textures/blocks/pressurizer.png` | [ ] |
| 59 | `textures/blocks/purex_mk1.png` | [ ] |
| 60 | `textures/blocks/purex_mk2.png` | [ ] |
| 61 | `textures/blocks/purex_mk3.png` | [ ] |
| 62 | `textures/blocks/reactor_casing.png` | [ ] |
| 63 | `textures/blocks/reactor_controller_mk1.png` | [ ] |
| 64 | `textures/blocks/reactor_controller_mk2.png` | [ ] |
| 65 | `textures/blocks/reactor_controller_mk3.png` | [ ] |
| 66 | `textures/blocks/shielding_block.png` | [ ] |
| 67 | `textures/blocks/silver_ore.png` | [ ] |
| 68 | `textures/blocks/sinter_mk1.png` | [ ] |
| 69 | `textures/blocks/sinter_mk2.png` | [ ] |
| 70 | `textures/blocks/sinter_mk3.png` | [ ] |
| 71 | `textures/blocks/steam_separator.png` | [ ] |
| 72 | `textures/blocks/substation.png` | [ ] |
| 73 | `textures/blocks/sulfur_ore.png` | [ ] |
| 74 | `textures/blocks/tin_ore.png` | [ ] |
| 75 | `textures/blocks/titanium_ore.png` | [ ] |
| 76 | `textures/blocks/turbine_mk1.png` | [ ] |
| 77 | `textures/blocks/turbine_mk2.png` | [ ] |
| 78 | `textures/blocks/turbine_mk3.png` | [ ] |
| 79 | `textures/blocks/uranium_ore.png` | [ ] |
| 80 | `textures/blocks/zircon_ore.png` | [ ] |
| 81 | `textures/items/alloy_steel_ingot.png` | [ ] |
| 82 | `textures/items/alternator_coil_copper.png` | [ ] |
| 83 | `textures/items/alternator_coil_electrum.png` | [ ] |
| 84 | `textures/items/alternator_coil_superconductor.png` | [ ] |
| 85 | `textures/items/baryte_dust.png` | [ ] |
| 86 | `textures/items/bearing_high_speed.png` | [ ] |
| 87 | `textures/items/boric_acid_bucket.png` | [ ] |
| 88 | `textures/items/boron_carbide_powder.png` | [ ] |
| 89 | `textures/items/boron_dust.png` | [ ] |
| 90 | `textures/items/boron_ingot.png` | [ ] |
| 91 | `textures/items/ceramic_insulator.png` | [ ] |
| 92 | `textures/items/chromium_ingot.png` | [ ] |
| 93 | `textures/items/clean_steam_bucket.png` | [ ] |
| 94 | `textures/items/contaminated_steam_bucket.png` | [ ] |
| 95 | `textures/items/control_rod_head.png` | [ ] |
| 96 | `textures/items/copper_ingot.png` | [ ] |
| 97 | `textures/items/corium.png` | [ ] |
| 98 | `textures/items/crushed_uraninite.png` | [ ] |
| 99 | `textures/items/demineralized_water_bucket.png` | [ ] |
| 100 | `textures/items/depleted_uranium_ingot.png` | [ ] |
| 101 | `textures/items/dosimeter.png` | [ ] |
| 102 | `textures/items/electrum_ingot.png` | [ ] |
| 103 | `textures/items/engineer_manual.png` | [ ] |
| 104 | `textures/items/filter_hepa.png` | [ ] |
| 105 | `textures/items/filter_iodine.png` | [ ] |
| 106 | `textures/items/fluorite_dust.png` | [ ] |
| 107 | `textures/items/geiger_counter.png` | [ ] |
| 108 | `textures/items/graphite.png` | [ ] |
| 109 | `textures/items/hazmat_boots.png` | [ ] |
| 110 | `textures/items/hazmat_chestplate.png` | [ ] |
| 111 | `textures/items/hazmat_helmet.png` | [ ] |
| 112 | `textures/items/hazmat_leggings.png` | [ ] |
| 113 | `textures/items/high_pressure_steel_ingot.png` | [ ] |
| 114 | `textures/items/hydrofluoric_acid_bucket.png` | [ ] |
| 115 | `textures/items/inconel_ingot.png` | [ ] |
| 116 | `textures/items/lead_cask_empty.png` | [ ] |
| 117 | `textures/items/lead_cask_sealed.png` | [ ] |
| 118 | `textures/items/lead_ingot.png` | [ ] |
| 119 | `textures/items/mox_fuel_assembly.png` | [ ] |
| 120 | `textures/items/mox_pellet.png` | [ ] |
| 121 | `textures/items/nickel_ingot.png` | [ ] |
| 122 | `textures/items/potassium_iodide.png` | [ ] |
| 123 | `textures/items/pu239_oxide_powder.png` | [ ] |
| 124 | `textures/items/raw_lead.png` | [ ] |
| 125 | `textures/items/raw_uraninite.png` | [ ] |
| 126 | `textures/items/raw_zircon.png` | [ ] |
| 127 | `textures/items/reactor_wrench.png` | [ ] |
| 128 | `textures/items/reprocessed_uranium_ingot.png` | [ ] |
| 129 | `textures/items/silver_ingot.png` | [ ] |
| 130 | `textures/items/spent_fuel_cooled.png` | [ ] |
| 131 | `textures/items/spent_fuel_hot.png` | [ ] |
| 132 | `textures/items/steel_ingot.png` | [ ] |
| 133 | `textures/items/sulfur_dust.png` | [ ] |
| 134 | `textures/items/sulfuric_acid_bucket.png` | [ ] |
| 135 | `textures/items/tbp_solvent_bucket.png` | [ ] |
| 136 | `textures/items/tin_ingot.png` | [ ] |
| 137 | `textures/items/titanium_ingot.png` | [ ] |
| 138 | `textures/items/transformer_winding.png` | [ ] |
| 139 | `textures/items/turbine_blade_mk1.png` | [ ] |
| 140 | `textures/items/turbine_blade_mk2.png` | [ ] |
| 141 | `textures/items/turbine_blade_mk3.png` | [ ] |
| 142 | `textures/items/turbine_shaft.png` | [ ] |
| 143 | `textures/items/uf6_depleted_bucket.png` | [ ] |
| 144 | `textures/items/uf6_enriched_bucket.png` | [ ] |
| 145 | `textures/items/uf6_natural_bucket.png` | [ ] |
| 146 | `textures/items/uo2_fuel_assembly.png` | [ ] |
| 147 | `textures/items/uo2_pellet.png` | [ ] |
| 148 | `textures/items/uo2_powder.png` | [ ] |
| 149 | `textures/items/vitrified_waste.png` | [ ] |
| 150 | `textures/items/yellowcake.png` | [ ] |
| 151 | `textures/items/zircaloy_ingot.png` | [ ] |
| 152 | `textures/items/zircaloy_tube.png` | [ ] |
| 153 | `textures/items/zirconium_ingot.png` | [ ] |
| 154 | `textures/models/armor/hazmat_layer_1.png` | [ ] |
| 155 | `textures/models/armor/hazmat_layer_2.png` | [ ] |
