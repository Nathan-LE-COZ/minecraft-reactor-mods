# New Reactors : architecture et jalons

## 1. Couches

```
┌────────────────────────────────────────────┐
│ Client : GUI, rendu, sons, tooltips        │
├────────────────────────────────────────────┤
│ BlockEntities / Blocks / Items (Forge)     │  ← colle le moteur au monde Minecraft
├────────────────────────────────────────────┤
│ Moteur de simulation (pur Java, sans MC)   │  ← thermique, neutronique, chimie, radiations
├────────────────────────────────────────────┤
│ Données : MaterialData, configs, registres │
└────────────────────────────────────────────┘
```

Règle : le moteur n'importe jamais `net.minecraft.*`. Il reçoit des `float`/`double` et renvoie des états. Testable en JUnit sans lancer Minecraft.

## 2. Packages

| Package | Rôle |
|---|---|
| `com.newreactors.core` | Point d'entrée, proxys, onglet, config (`NRConfig`), `NRFluid`, seaux (`NRBucket`, `BucketHelper`), cratère de fusion (`ReactorBlast`), compat autres mods (`ModCompat`, `TopCompat` ; accès voisins tolérant `block/Caps`) |
| `com.newreactors.init` | Registres (`ModItems`, `ModBlocks`, `ModFluids`, `ModWorldGen` générés par `tools/gen_content.py`), `ModTransport`, `ModRecipes` |
| `com.newreactors.sim.material` | `MaterialData` (pureté, enrichissement, burnup, radioactivité), ordre de l'onglet créatif (`TabOrder`) |
| `com.newreactors.sim.chem` | Réactions par étape, pertes par palier, chaîne Nébrium (`NebriumChain`) |
| `com.newreactors.sim.reactor` | k_eff, thermique, pression, gabarits (`StructureRules`), boost Nébrium (`NebriumBoost`), forme du cratère (`CraterShape`) |
| `com.newreactors.sim.rad` | Radiations, blindage, zones et retombées (`FalloutModel`) |
| `com.newreactors.sim.power` | Turbine, alternateur, transformateur, routage énergie (`EnergyRoute`) |
| `com.newreactors.sim.fluid` | Règles tuyaux/réservoirs (`FluidTransport` : capacités, acier vs Nébrium, sortie bas/haut), transparence (`FluidLook`) |
| `com.newreactors.block` | Blocs et TileEntities : contrôleur, machines, coque, ports, conduits (`ConduitBlock`/`ConduitTile`), extracteur (`ItemExtractorBlock`), réservoirs (`FluidTankBlock`/`FluidTankTile`), blocs radioactifs (`RadioactiveBlock`) |
| `com.newreactors.gui` | Containers, écrans, `GuiLayouts` (généré par `tools/gui_layouts.py`) |
| `com.newreactors.client` | Proxy client, rendus TESR (`ReactorRenderer`, `FluidTankRenderer`), manuel (`client.manual`) |
| `com.newreactors.gear` | Outils et armure Nébrium (`NebriumGear`, `NebriumArmor`, `NebriumBonus`) |
| `com.newreactors.material`, `recipe`, `rad` | Côté Minecraft : items matière, recettes machines, effets de radiation |

Le moteur `sim.*` n'importe pas `net.minecraft.*` (tests JUnit sans jeu).

## 2 bis. Outils (`tools/`)

| Script | Rôle |
|---|---|
| `gen_content.py` | Lang, modèles, blockstates, classes `Mod*` générées, placeholders (n'écrase jamais une texture). `--gui` : fonds GUI |
| `gui_layouts.py` | Source unique des coordonnées GUI (Python → `GuiLayouts.java`) et dessin des fonds |
| `gui_mockup.py` | Maquettes ×4 dans `docs/gui/mockups/` |
| `fluid_animation.py` | Animation (frames + `.mcmeta`) et alpha des fluides ; table ALPHA = `FluidLook.java` |
| `gen_sounds.py` | Sons synthétisés (numpy → OGG) |
| `gen_texture_prompts.py` | `docs/TEXTURES_PROMPTS.md` |
| `import_texture.py`, `import_folder.py` | Import d'images IA en pixel art 16×16 |
| `ore_overlay.py` | Éclats de minerai en overlay transparent |
| `nebrium_ore_texture.py` | Minerai de Nébrium sur pierre de l'End vanilla |
| `foundry_textures.py` | Fonderie MK1–MK3 |
| `nebrium_gear_textures.py` | Outils et armure Nébrium |
| `tank_pipe_textures.py` | Tuyau Nébrium, réservoirs |
| `reactor_casing_textures.py` | Coque formée MK1–MK3 industrielle : faces, arêtes à bandes de danger, coins à panneau radioactif ; fonds des ports raccord |
| `fallout_textures.py` | Retombées de fusion : terre contaminée (cendres, éclats jaune-vert), trinitite (verre vert, bulles) |
| `nebrium_output_port_texture.py` | Port de sortie Nébrium (flèche du port usé, teintes de l'appauvri) |
| `extractor_body_texture.py` | Flèche du corps de l'extracteur |
| `check_lot3.py` | Contrôle des textures du lot 3 |

## 3. Données (NBT)

`MaterialData` stocké dans le NBT de l'item ou de la BlockEntity :

```
purity: float        // 0..1
enrichment: float    // % U-235, 0..20
burnup: float        // GWj/t
radioactivity: float // mSv/h
temperature: float   // °C
pressure: float      // bar
```

Sérialisation via `writeToNBT` / `readFromNBT` sur chaque entité concernée.

## 4. Tick serveur

1. `Multiblock.validate()` (uniquement sur changement de structure)
2. `Machine.tick()` (chimie)
3. `Reactor.tick()` (neutronique → thermique → vapeur)
4. `Power.tick()` (turbine → alternateur → capability energy)
5. `Sync.send()` (paquets vers GUI ouvertes, throttle 4 Hz)

## 5. Jalons

### Jalon 1 — Données et chaîne de matière
- `MaterialData` + NBT
- Machines MK1/MK2/MK3 : Concasseur/Lixiviation, Conversion, Centrifugeuses, Four, Assembleuse
- Piscine, PUREX, MOX, vitrification plomb
- Tests JUnit du moteur chimie

### Jalon 2 — Réacteur MK1 + chaîne vapeur MK1
- Multiblock MK1 (9×9×9), Controller, Fuel Rods, Control Rods
- Thermique, seuils 50/80/100 %
- Turbine MK1 → Alternateur MK1 → Transformateur (capability energy)
- GUI complète du Controller

### Jalon 3 — Réacteur MK2 (REB)
- Gabarit MK2 + Séparateur/Sécheur, Turbine MK2, Condenseur, Tour aéroréfrigérante
- Radiations de la vapeur + blindage

### Jalon 4 — Réacteur MK3 (EPR)
- Gabarit MK3, 3 circuits, Générateurs de vapeur, Pressuriseur, bore
- Core Catcher, double enceinte
- Turbine multi-étages MK3

## 6. Premier pas recommandé

Jalon 1, sous-étape 1 : `MaterialData` + tests JUnit. Aucun bloc Minecraft tant que le moteur n'est pas validé.
