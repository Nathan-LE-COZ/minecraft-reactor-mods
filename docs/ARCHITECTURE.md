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
| `com.newreactors.core` | Registres, mod entry point, config |
| `com.newreactors.sim.material` | `MaterialData` (pureté, enrichissement, burnup, radioactivité) |
| `com.newreactors.sim.chem` | Réactions par étape, pertes par palier |
| `com.newreactors.sim.neutron` | Réactivité, k_eff, flux |
| `com.newreactors.sim.thermal` | Chaleur, pression, refroidissement |
| `com.newreactors.sim.rad` | Radiations, blindage |
| `com.newreactors.sim.power` | Turbine, alternateur, transformateur |
| `com.newreactors.block` | Blocs, BlockEntities (Controller, machines, Casing, ports) |
| `com.newreactors.multiblock` | Validation des gabarits MK1/MK2/MK3 (dimensions par palier, dans `sim.reactor.StructureRules`) |
| `com.newreactors.energy` | Capability Forge `IEnergyStorage`, pont RF |
| `com.newreactors.gui` | Containers, écrans, sync client/serveur |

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
