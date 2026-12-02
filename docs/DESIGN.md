# New Reactors : cahier des charges v1

Statut : **brouillon de référence**. Simulation nucléaire réaliste simplifiée, cycle du combustible complet, 3 paliers (MK1 / MK2 / MK3).

## 0. Contraintes plateforme (Minecraft 1.10.2)

- Pas de DataComponents (1.20.5+) : les données par item/bloc passent par **NBT**.
- Pas de NeoForge : cible **Forge 12.18.3.2511**.
- Énergie : capability Forge `CapabilityEnergy.ENERGY` / `IEnergyStorage` (disponible depuis 1.10.2-12.18.1.2080). Les mods CoFH/RF anciens ne sont pas exposés nativement → compatibilité RF via adaptateur ou mod tiers à évaluer plus tard.
- Unité : affichage **RF/t** (1 FE = 1 RF), stockage interne en FE.

## 1. Principes généraux

- Simulation découplée : moteur (neutronique, thermique, chimie, radiations) indépendant des BlockEntities.
- Chaque matière porte un `MaterialData` (NBT) : `purity` (0–1), `enrichment` (% U-235), `burnup` (GWj/t), `radioactivity` (mSv/h), `temperature` (°C), `pressure` (bar).
- Toutes les valeurs physiques sont dans un fichier de config (`config/newreactors.cfg`), tuning sans recompiler.

## 2. Cycle du combustible

### 2.1 Étapes

| # | Machine | Entrée | Sortie |
|---|---|---|---|
| 1 | Concasseur + Lixiviation | Uraninite + H₂SO₄ | Yellowcake (U₃O₈) |
| 2 | Unité de conversion (fluoration) | U₃O₈ + HF/F₂ | UF₆ (gaz) |
| 3 | Cascade de centrifugeuses | UF₆ naturel (0,7 % U-235) | UF₆ enrichi + U appauvri (U-238) |
| 4 | Four de frittage + presse | UF₆ enrichi → UO₂ | Pastilles UO₂ |
| 5 | Assembleuse | Pastilles + gaines Zircaloy | Assemblage combustible |
| 6 | Piscine de refroidissement | Assemblage usé (chaud, radioactif) | Assemblage refroidi |
| 7 | Usine PUREX | Assemblage refroidi | U retraité + Pu-239 + déchets ultimes (~5 %) |
| 8 | Filière MOX | U appauvri + Pu-239 | Assemblage MOX |
| 9 | Vitrification + fûts plomb | Déchets ultimes | Fût blindé plomb |

### 2.2 Paliers des machines

Chaque machine de transformation existe en MK1 / MK2 / MK3.

| Caractéristique | MK1 | MK2 | MK3 |
|---|---|---|---|
| Pureté chimique | ~85–90 % (poisons neutroniques) | ~98 % | 99,99 % |
| Enrichissement max | ~2 % U-235 | 3–5 % (REB) | jusqu'à 20 % HALEU |
| Pertes matière | élevées | moyennes | quasi nulles |
| PUREX / MOX | non | oui | optimal |

Un assemblage hors spécification (pureté/enrichissement insuffisants pour le réacteur cible) est refusé à l'insertion.

## 3. Réacteurs

### 3.1 MK1 — Graphite-eau expérimental

- Multiblock 15×15×15 max (intérieur).
- Blocs : Casing blindé, Controller, Fuel Rods, Control Rods, modérateur graphite, Cheminée basique.
- Combustible faiblement enrichi. Rendement modeste. Produit du Pu-239 pour la filière MOX.

### 3.2 MK2 — Réacteur à eau bouillante (REB / BWR)

- Cycle direct : l'eau bout dans la cuve, la vapeur traverse le cœur.
- Blocs : Séparateur/sécheur de vapeur (haut de cuve), Turbine MK2, Condenseur, Tour aéroréfrigérante.
- Vapeur radioactive : turbine et condenseur doivent être entourés de blindage (sinon radiations au joueur et aux machines voisines).
- Gabarit propre incluant auxiliaires externes.

### 3.3 MK3 — Réacteur pressurisé européen (EPR)

- Cycle indirect à 3 circuits :
  1. Primaire : eau haute pression (ne bout pas), régulée par Pressuriseur, vers les Générateurs de Vapeur.
  2. Secondaire : vapeur propre → Turbine multi-étages MK3 → Condenseur.
  3. Tertiaire : refroidissement par Tour aéroréfrigérante ou prise d'eau externe.
- Salle des machines hors radioactivité.
- Double enceinte de confinement, injection de bore (en plus des barres de contrôle).
- Core Catcher sous la cuve : retient le corium sans détruire la base.

## 4. Thermique, sécurité et accidents

| Seuil de chaleur | Effet |
|---|---|
| 50 % | Alerte. Baisse du rendement neutronique |
| 80 % | Endommagement des gaines → fuite radioactive dans le primaire. Risque de surpression (vapeur ou H₂) si non évacuée |
| 100 % | Fusion du cœur (**corium**). MK1/MK2 : percement de la cuve, contamination massive, explosion vapeur/H₂. MK3 : Core Catcher retient le corium si refroidissement d'urgence actif |

- **SCRAM** : insertion immédiate de toutes les control rods.
- Déchets : assemblages usés sortent chauds et radioactifs → **piscine obligatoire** avant PUREX ou stockage plomb. Extraction auto via pipes/hoppers sur Access Port, mais l'objet sort chaud.

## 5. Chaîne électrique

- Cuve (ou GV) → Turbine (RPM, pression) → Alternateur → Transformateur / sous-station → réseau.
- Pas de Power Tap sur la cuve.
- Sortie : énergie injectée dans le réseau via capability Forge (FE), affichée en RF/t.

## 6. Interface et instrumentation

- Commandes : On/Off, SCRAM, control rods 0–100 %, pompes primaire/secondaire, pressuriseur et bore (MK3).
- Télémétrie : k_eff / flux neutronique, puissance thermique (MWth), températures (°C), pressions (bar), pureté, enrichissement (% U-235 ou MOX), burnup (GWj/t), radioactivité (mSv/h), production nette (RF/t).

## 7. Hors v1

- Modes multijoueur avancés, ComputerCraft, compat RF tierce, sons/visuels avancés, réacteurs MK4+.

## 8. Limites de simplification (assumées)

- Neutronique : modèle à 0 dimension par cœur (pas de Monte-Carlo), coefficients de réactivité configurables.
- Chimie : réactions simplifiées (rendements et pertes par palier), pas de bilan molaire complet.
- Radiations : propagation par distance et blindage (plomb, béton), pas de transport de particules.

## 9. Réacteurs : production, stockage, crafts (validé par Nathan)

### 9.1 Puissance de sortie
- Pas de buffer interne : le réacteur transforme la chaleur en électricité et la sort directement sur le réseau (capability FE, RF/t affiché).
- MK1 : **100 à 2000 RF/t**, selon taille, qualité et usure du combustible.
- Formule de travail (à confirmer en jeu) : `RF/t = taille × qualité combustible × facteur palier × (1 − usure)`.
- MK2 et MK3 : plages **à définir**. MK3 au maximum : 100 k, 1 M ou 10 M RF/t (à trancher).

### 9.2 Durée d'un assemblage
- Dépend de la pureté, de la taille du réacteur et de la puissance demandée.
- Durée d'un assemblage (minutes réelles), à pureté et taille standard, varie selon la pureté de base et le niveau de la machine de fabrication :
  - MK1 : **5 à 20 min**
  - MK2 : **20 à 30 min**
  - MK3 : **30 à 60 min**

### 9.3 Crafts
- Cible : **tous les mods 1.10.2** (Draconic Evolution, Ender IO, RFTools, Mekanism, IndustrialCraft, etc.), en plus de nos items.
- Items précis et versions : à lister avant de figer les recettes.

## 10. Questions ouvertes
- Plages RF/t MK2 et MK3.
- Puissance max MK3 (100 k / 1 M / 10 M RF/t).
- Plages RF/t MK2 et MK3 (MK1 : 100 à 2000 RF/t validé).
- Liste exacte des items/versions des mods à utiliser en ingrédients.
