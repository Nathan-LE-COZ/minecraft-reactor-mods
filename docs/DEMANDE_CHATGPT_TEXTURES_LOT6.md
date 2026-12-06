# Demande ChatGPT : textures, lot 6 (Nébrium)

Branche **`correctifs-reacteur`**. Nathan a inventé le **Nébrium**, un métal fictif : roche sombre veinée de rouge profond, fondu rouge vif et visqueux à haute capacité thermique. L'enrichi sert de boost au réacteur MK3. L'appauvri est rouge terne / brunâtre et se retraite en acide borique.

Claude a fait le code, les modèles et des placeholders. **Tu ne refais que les PNG listés.**

**Pas de commit avant le « go » de Nathan.** Livre **une étape à la fois** (§6).

## 0. Ne pas toucher

- Tout ce qui est sorti des lots 1 à 5 et de la refonte des GUI en cuivre massif.
- Les JSON (blockstates, modèles), le Java, `GuiLayouts.java`.
- **Port Nébrium** (`reactor_nebrium_port` + `_mk1/_mk2/_mk3`) : **fait par Claude**, ne pas refaire. Il reprend le port d'accès avec un losange rouge dans la trappe et une LED rouge. Planche : `docs/gui/lot6_port_nebrium.png`.

## 1. Règles communes (mêmes que les lots 2 à 5)

- Script Python, **une carte ASCII de 16 lignes de 16 caractères par texture**, une palette par matière.
- PNG RGBA 16×16 (armure 64×32), noms exacts, opaques sauf mention (fond transparent pour les objets).
- Palette Nébrium : `#3A0A0E` `#6E1218` `#A51C22` `#D8342E` `#FF7A66`, du plus sombre au plus clair. Appauvri : `#3C2018` `#5E3428` `#7A4A38` `#96604A`.

## 2. Étape A : minerai, matières, fluides (11)

| Fichier | Attendu |
|---|---|
| `textures/blocks/nebrium_ore.png` | **Texture pleine** (pas d'overlay sur la pierre du jeu) : roche presque noire (`#26–#34`), veines rouges en diagonale avec 3–4 pixels clairs. Le placeholder de Claude donne l'idée ; garde les veines lisibles de loin. |
| `textures/items/raw_nebrium.png` | Pépite brute rouge sombre dans sa gangue noire, dans la famille de `raw_uraninite` / `raw_lead`. |
| `textures/items/nebrium_dust.png`, `nebrium_ingot.png` | En jeu, la poudre de redstone et le lingot de fer vanilla sont recolorés avec la palette ci-dessus (`VanillaItemPalettes`). Les PNG ne servent qu'en repli : fais-les sur la même forme que les autres lingots et poudres du mod. |
| `textures/items/{molten,enriched,depleted}_nebrium_bucket.png` | Seau vanilla, liquide : fondu rouge `#DC1E1E`, enrichi rouge vif lumineux `#FF4632` avec 2 reflets clairs, appauvri brun terne `#784A38`. Même gabarit que les seaux du lot tuyaux / seaux. |
| `textures/blocks/fluids/{molten,enriched,depleted}_nebrium_{still,flow}.png` | 16×16, raccordables. Fondu et enrichi : liquide épais, marbrures lentes (lave sans les points jaunes) ; enrichi plus clair et plus lumineux. Appauvri : boue brun-rouge mate. `flow` = même matière en traînées diagonales. |

## 3. Étape B : outils et armure (11) — **FAITE par Claude le 5 décembre, ne pas refaire**

Proposition ChatGPT refusée par Nathan. Fait par `tools/nebrium_gear_textures.py` : silhouettes Minecraft par défaut (diamant vanilla 1.10.2) recolorées en rampe rouge, manche en bois vanilla ; épée sur le modèle de Nathan (`tools/ref/nebrium_sword_ref.png`) en rouge, gemme incandescente ; icônes d'armure sur ses modèles 16×16 (`tools/ref/nebrium_<pièce>_ref.png`) en rouge. Planches `docs/gui/lot6_outils_armure.png`, `docs/gui/lot6_couches_armure.png`.

Ancienne demande, pour mémoire :

| Fichier | Attendu |
|---|---|
| `textures/items/nebrium_{pickaxe,axe,shovel,sword,hoe}.png` | Silhouettes des outils vanilla en diamant, tête en Nébrium (palette rouge, reflets `#FF7A66`), **manche en titane** violet gris `#64556F` / `#897694` à la place du bois. |
| `textures/items/nebrium_{helmet,chestplate,leggings,boots}.png` | Silhouettes des icônes d'armure vanilla, plaques rouges, liserés Inconel beige `#A29B7F`. |
| `textures/models/armor/nebrium_layer_1.png`, `nebrium_layer_2.png` | 64×32, gabarit des couches d'armure vanilla (layer_1 = casque, plastron, bottes ; layer_2 = jambières). Plaques rouges segmentées, joints Inconel. Transparent hors des zones utilisées. |

## 4. Étape C : fonderie à induction (12) + 2 fonds GUI — **FAITE par Claude le 5 décembre, ne pas refaire**

Proposition ChatGPT refusée par Nathan. Fait par `tools/foundry_textures.py` (coque du mélangeur du palier, creuset à bobine d'induction). Fonds GUI : ceux générés par `tools/gui_layouts.py` sont gardés. Planche `docs/gui/lot6_fonderie.png`. **Lot 6 terminé.**

Ancienne demande, pour mémoire :

| Fichier (`textures/blocks/`) | Attendu |
|---|---|
| `foundry_mk1/mk2/mk3_{front,front_on,side,top}` | Même famille que les 9 machines (carter du palier : MK1 brun, MK2 acier bleu, MK3 gris clair, cf. `mixer_mk*`). Face avant : bouche du creuset en graphite. `front_on` : bouche rouge-orange incandescente. Côtés : bobines d'induction en cuivre. Dessus : couvercle avec évent. |

| Fichier (`textures/gui/`) | Attendu |
|---|---|
| `machine_foundry.png` | Généré par `tools/gui_layouts.py` (`LAYOUTS["foundry"]` : slot d'entrée, flèche, jauges énergie et fondu). Retouche seulement le décor, avec la méthode de `DEMANDE_CHATGPT_GUI_REFONTE.md` §2. |
| `info_nebrium.png` | Fond d'information 200×112, 3 jauges (`INFO_BACKGROUNDS["info_nebrium"]`). Même méthode. |

Pour les GUI, **les coordonnées ne bougent pas** : `GuiLayouts.java` doit ressortir identique après génération.

## 5. Placeholders actuels

Aplats de couleur avec un contour noir (outils, armure, fluides, seaux, fonderie). Minerai et port : faits par Claude.

## 6. Livraison

- Une étape à la fois, avec une planche avant / après agrandie ×8.
- Fluides : une planche 3×3 tuiles pour vérifier les raccords.
- Outils et armure : la planche avec les outils en diamant vanilla à côté, pour comparer les silhouettes.
- `git diff --stat`, qui ne doit lister que les PNG cités (et `tools/gui_layouts.py` pour l'étape C).
- Le rendu en jeu n'est pas vérifiable hors Minecraft : le signaler.
- Après le « go » : commit sur `correctifs-reacteur` et note datée dans `docs/NOTE_MODIFICATIONS_IA.md`.
