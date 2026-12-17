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
| 2 | Unité de conversion (fluoration) | U₃O₈ (ou lingot d'U retraité, sortie PUREX) + HF/F₂ | UF₆ (gaz) |
| 3 | Cascade de centrifugeuses | UF₆ naturel (0,7 % U-235) | UF₆ enrichi + U appauvri (U-238) |
| 4a | Unité de conversion (reconversion) | UF₆ enrichi | Poudre UO₂ (données matière conservées) |
| 4b | Unité de conversion (reconversion) | UF₆ appauvri (queues) | Lingot d'uranium appauvri |
| 5 | Four de frittage | Poudre UO₂ | Pastilles UO₂ |
| 6 | Établi (assemblage) | 6 pastilles + tube Zircaloy + 2 acier | Assemblage combustible |
| 7 | Piscine de refroidissement | Assemblage usé (chaud, radioactif) | Assemblage refroidi |
| 8 | Usine PUREX | Assemblage refroidi + solvant TBP | U retraité + poudre PuO₂ + déchets vitrifiés |
| 9 | Four de frittage (MOX) | Poudre PuO₂ + UF₆ appauvri (matrice) | Pastilles MOX (~4,5 % U-235 équivalent) |
| 10 | Fûts | Déchets vitrifiés + fût (plomb, acier, U appauvri) | Fût scellé |

- Un lot de fluide de même type arrivant dans un réservoir déjà occupé est mélangé (moyenne pondérée des données matière).
- U appauvri : blindage des fûts de transport (usage réel). Pas de plutonium métal : le cycle civil produit du PuO₂.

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

- Multiblock 9×9×9 max (intérieur, 729 blocs). Gabarits par palier : MK1 9, MK2 15, MK3 30 blocs par axe.
- Blocs : Casing blindé, Controller, Fuel Rods, Control Rods, modérateur graphite, Cheminée basique.
- Combustible faiblement enrichi. Rendement modeste. Produit du Pu-239 pour la filière MOX.

### 3.2 MK2 — Réacteur à eau bouillante (REB / BWR)

- Cycle direct : l'eau bout dans la cuve, la vapeur traverse le cœur.
- Blocs : Séparateur/sécheur de vapeur (haut de cuve), Turbine MK2, Condenseur, Tour aéroréfrigérante.
- Vapeur radioactive : turbine et condenseur doivent être entourés de blindage (sinon radiations au joueur et aux machines voisines).
- Gabarit intérieur 15×15×15 max (3 375 blocs). Gabarit propre incluant auxiliaires externes.

### 3.3 MK3 — Réacteur pressurisé européen (EPR)

- Cycle indirect à 3 circuits :
  1. Primaire : eau haute pression (ne bout pas), régulée par Pressuriseur, vers les Générateurs de Vapeur.
  2. Secondaire : vapeur propre → Turbine multi-étages MK3 → Condenseur.
  3. Tertiaire : refroidissement par Tour aéroréfrigérante ou prise d'eau externe.
- Salle des machines hors radioactivité.
- Double enceinte de confinement, injection de bore (en plus des barres de contrôle).
- Gabarit intérieur 30×30×30 max (27 000 blocs).
- Cuve visible à travers le verre (`ReactorRenderer`) : eau du primaire montant du fond (85 % de la hauteur à réservoir plein, texture `models/reactor_water.png` teintée bleu, 55 %, défilement, surface qui ondule), bulles au-dessus de 20 % de chaleur (nombre et vitesse croissants jusqu'à 100 %), couche de vapeur sous le plafond (jusqu'à 35 % de la hauteur, `reactor_steam.png`, 35 %). Niveaux synchronisés au 1/32 (`vWater`, `vSteam`, `vHeat`).
- Core Catcher sous la cuve : retient le corium sans détruire la base. Le corium tombe dans ses 4 slots (GUI propre 176×166, `CoreCatcherTile`) ; insertion impossible, retrait (main, trémie) **seulement sous 30 % de chaleur du cœur** (`ReactorAuxRules.CORIUM_EXTRACT_MAX_HEAT`). Le réacteur redevient utilisable quand le core catcher et le contrôleur sont vides de corium. Casser le bloc lâche le corium.
- Pressuriseur : résistances chauffantes alimentées en RF (`PressurizerTile`, réserve 400 000 RF, **1 000 RF/t** quand il est allumé, consommateur du réseau BT : câble, batterie ou sous-station sur n'importe quelle face). Sans courant, la régulation tombe comme s'il était coupé (refroidissement ×0,5, pression 70 bar). **Consommation provisoire.**

### 3.4 Implémentation (état courant)

- Séparateur et pressuriseur : clic main vide = GUI d'information lue sur le contrôleur voisin (`ReactorAuxBlock`, `GuiInfo`). Core catcher : GUI à slots sur sa propre position (`GuiCoreCatcher`).
- Équipement au-dessus de la cuve (`controller.up()`) : séparateur de vapeur (MK2), pressuriseur (MK3). Absent ou mauvais bloc = multiblock invalide. Voisins du contrôleur : air, coque, équipement du palier, core catcher (MK3) ou turbine (sortie vapeur). **Non testé en jeu.**
- Recettes : séparateur `AHA/HCH/AHA` (acier allié, acier HP, casing) ; pressuriseur `IXI/HCH/IXI` (Inconel, titane, acier HP, casing). **Provisoires**, à valider.
- Refus hors spec à l'insertion (`ReactorTile.insertItem`) : seuils `ReactorTier.minPurity` / `maxEnrichment` (MK1 0,85 / 2,0 ; MK2 0,98 / 5,0 ; MK3 0,9999 / 20,0). **Seuils déduits de §2.2, à valider.**
- Blindage : transmission = 0,5^(plomb / 1,0 + béton / 2,0) (demi-couches). Raycast centre→joueur, pas 0,25 bloc. Blocs comptés : plomb (`LEAD_BLOCK`, `SHIELDING_BLOCK`) et béton baryté (`BARYTE_CONCRETE`). **Valeurs HVL à valider, non testé en jeu.**
- Injection de bore MK3 (fluide `boric_acid`, choix validé) : réservoir 4000 mB, MK3 seulement. Facteur de puissance `1/(1 + mB/500)` (`BoronPoison`), 1 mB consommé toutes les 20 ticks en production. Affichage mB dans le GUI réacteur. **Constantes à régler en jeu. Non testé en jeu.**
- Config de faces (par contrôleur, GUI réacteur, boutons 4–6) : eau déminéralisée (défaut toutes), bore (défaut haut), vapeur en sortie (défaut toutes). Valeur `-1` = toutes, sinon `EnumFacing.ordinal()`. Cycle : toutes → bas → haut → N → S → O → E. Persistance NBT (`faceCoolant`, `faceBoron`, `faceSteam`). Le seau passe par la capability de la face cliquée (`BucketHelper`). Thermal Dynamics / Mekanism utilisent la capability Forge standard : pas d'intégration dédiée. **Seau et tuyaux non vérifiés en jeu.**
- Télémétrie et commandes (GUI réacteur 256×240, charte `docs/GUI_STYLE.md` §4, `ReactorTelemetry`) : k_eff (0 sans combustible, 0,90 barres insérées/arrêt, jusqu'à 1,02), puissance thermique (RF/t × 0,018 MWth : MK3 max ≈ 4 500 MWth), température cœur (20 °C + 28 °C par % de chaleur, 2 820 °C à 100 %), pression primaire (1 bar à froid, nominale MK1 65 / MK2 70 / MK3 155 bar à 50 % de chaleur, double à 100 %), pureté / U-235 / burnup de l'assemblage actif, dose de l'inventaire du contrôleur (`RadiationHandler.itemRate`, sans blindage). **Valeurs indicatives, sauf la pression qui suit le pressuriseur.**
- Eau du réacteur proportionnelle à la puissance (`ReactorThermal.coolantDemand`) : 1 mB d'eau déminéralisée pour 1 000 mB de vapeur produite au tick précédent, reste reporté (NBT `coolantRest`). MK1 2 000 RF/t → 1 mB/t, MK2 10 000 → 5 mB/t, MK3 250 k → 125 mB/t. À l'arrêt : il faut ≥ 1 mB présent pour le refroidissement par l'eau, rien n'est consommé. Réservoir = max(10 000, 20 ticks de pleine puissance) : 10 000 mB pour les trois paliers.
- Commandes (boutons 7–10, NBT `running`, `primaryPump`, `secondaryPump`, `pressurizer`, défaut tout en marche) : arrêt = plus de production ni de burnup ; pompe primaire coupée = plus d'eau consommée ni de refroidissement par l'eau ; pompe secondaire coupée = la vapeur n'est plus poussée vers la turbine ; pressuriseur MK3 coupé = refroidissement par l'eau ×0,5 et pression ramenée à 70 bar (le primaire bout). **Non testé en jeu.**
- Condenseur et tour aéroréfrigérante (`CondenserTile`, `CondenserModel`) : la turbine pousse sa vapeur détendue (fluide `exhaust_steam`) par la capability fluide de tout voisin (tuyau ou condenseur collé). Le condenseur l'accepte via `fill` (simulable). Capacité = blocs de tour connectés × 100 000 mB/t (64 max) + sources d'eau adjacentes × 2 000 mB/t, budget remis à zéro à chaque tick monde. Condensat : 1 mB d'eau déminéralisée pour 1 000 mB de vapeur, soit exactement la consommation du réacteur (`ReactorThermal.coolantDemand`, boucle fermée à toute puissance), réservoir 16 000 mB, poussé aux voisins (sauf turbines et condenseurs), extraction possible. Turbine MK2/MK3 : vapeur non condensée à 50 % ; MK1 non pénalisée. Recettes `SCS/C C/SCS` (acier, cuivre) et `KSK/K K/KSK` ×4 (béton baryté, acier). Textures placeholder. Eau vanilla par tuyau ou aspirée d'un réservoir collé (1 000 mB/t max par face) : réservoir 8 000 mB, 1 mB consommé pour 100 mB de vapeur (`COOLING_WATER_RATIO`), en complément tours + sources. **Non testé en jeu.**
- Machines (`MachineTile`, toutes) : face d'entrée (fluides + insertion items slot 0) et face de sortie (extraction fluides + items slots 1–3), défaut toutes. Boutons GUI machine (ids 0–1), NBT `faceIn`/`faceOut`. GUI machines : charte `docs/GUI_STYLE.md` (176×222, état `MachineStatus`). **Non testé en jeu.**

### 3.5 Nébrium (matériau fictif, demande de Nathan du 5 décembre)

- Minerai `nebrium_ore` (pierre de l'End veinée de rouge : modèle `end_stone` + overlay) : **End seulement**, remplace la pierre de l'End, y 10–75, 6 essais de filon de 4 par chunk (config `worldgen.nebrium_ore_end`), pioche diamant (niveau 3), dureté 5. Drop : `raw_nebrium` (Fortune).
- Chaîne (`NebriumChain`) : brut au four → `nebrium_ingot` ; brut au concasseur → 2 `nebrium_dust` ; poussière à la **fonderie à induction** (`foundry`, 10e machine, MK1/2/3, 400 ticks, composant creuset = bloc de graphite) → 250 mB `molten_nebrium` ; fondu à la centrifugeuse **MK3 uniquement** : 1000 mB → 100 mB `enriched_nebrium` + 900 mB `depleted_nebrium` (pertes du palier). Retraitement : mélangeur, eau déminéralisée (entrée) + appauvri (2e entrée) 1000/1000 mB → 1000 mB `boric_acid`.
- Ports Nébrium (MK3) : **entrée** `reactor_nebrium_port` (`Kind.NEBRIUM`, « Port d'entrée Nébrium ») : remplissage en enrichi seulement (MK3), rien ne sort ; recette `DID/TCT/DBD` (poussière, Inconel, titane, casing, lingot de bore). **Sortie** `reactor_nebrium_output_port` (`Kind.NEBRIUM_OUT`) : vidange de l'appauvri seulement, poussé aux voisins (200 mB par face et par tick) ; recette sans forme port d'entrée + trémie (comme les ports combustible) ; flèche vers le haut (`tools/nebrium_output_port_texture.py`). Seau : enrichi sur l'entrée, seau vide sur la sortie. Clic main vide sur l'un ou l'autre = GUI d'information (`GuiInfo.Kind.NEBRIUM`). Le boost exige le port d'entrée.
- Boost (`NebriumBoost`) : réservoirs 4000 mB. Production × (1 + 2 × enrichi/4000), ×3 plein. 5 mB d'enrichi → 5 mB d'appauvri toutes les 20 ticks en production (`CONSUMPTION_MB`, 5 mB/s : 4000 mB ≈ 13 min ; limité à la place libre de l'appauvri). Appauvri plein ou enrichi vide = pas de boost. Chaleur, eau et vapeur suivent la production ; usure du combustible × (1 → 1,5). Bore et barres freinent toujours. NBT `nebriumIn`, `nebriumOut`.
- Outils (`NebriumGear`) : niveau 4, 3000 utilisations, vitesse 16, +6 dégâts, enchantabilité 18, réparation au lingot ; épée = cible enflammée 4 s. Recettes vanilla avec lingots de Nébrium et manches en titane.
- Armure booster (`NebriumArmor`, `NebriumBonus`) : protections 4/7/9/4, robustesse 4, durabilité ×50. Pièce = effet : casque vision nocturne, plastron force I, jambières vitesse I, bottes saut I. Set complet : + célérité II, résistance au feu, résistance I. Effets 15 s renouvelés, invisibles : sans particules, sans icône HUD, absents de la liste de l'inventaire (`client/HiddenEffects`, effet ambiant sans particules retiré de la table client le temps de dessiner l'inventaire) ; un effet plus fort n'est pas écrasé. Renforts Inconel.
- **Toutes les valeurs sont à équilibrer en jeu. Non testé en jeu.**

## 4. Thermique, sécurité et accidents

Bilan par tick (`ReactorThermal`) : gain = 0,05 % × sortie / sortie max du palier. Refroidissement = 0,04 % × facteur eau + 0,01 % passif. **Le passif ne joue qu'à l'arrêt ou avec de l'eau** : sans eau, un cœur qui produit chauffe toujours, même à faible puissance. **Cœur à sec** (aucune eau, cœur en production) : gain ×4 (`DRY_GAIN_MULT`), plancher 0,04 %/tick (`DRY_MIN_GAIN_PER_TICK`). Exemples sans eau : pleine puissance → fusion en ~600 ticks (30 s) ; petit réacteur (3×3×3 MK1, ~657 RF/t) → plancher, fusion en ~2 500 ticks (~2 min) ; 5×5×5 MK1 (~1 030 RF/t) → ~1 000 ticks (~50 s). Eau partielle : bilan normal, pas de ×4. Avec eau, la pleine puissance est stable.

| Seuil de chaleur | Effet |
|---|---|
| 50 % | Alerte : message chat (joueurs à moins de 32 blocs) + son, une seule fois par franchissement. Baisse du rendement neutronique |
| 80 % | Endommagement des gaines → fuite radioactive dans le primaire. Risque de surpression (vapeur ou H₂) si non évacuée |
| 100 % | Fusion du cœur (**corium**). MK1/MK2 (et MK3 sans core catcher) : explosion = **cratère sphérique** (`core/ReactorBlast`, `sim/reactor/CraterShape`) centré sur l'intérieur, rayon `ReactorPhysics.explosionRadius(palier, volume intérieur)` — MK1 10→15, MK2 30→45, MK3 50→75 blocs, interpolé sur (∛volume − 1) / (dim max − 1) ; 5×5×5 MK1 = 13. Ignore la résistance aux explosions (la coque arrêtait l'explosion vanilla), sauf blocs incassables ; aucun drop ; creusé par coquilles depuis le centre (400 k positions / 30 k blocs max par tick, chunks chargés seulement), onde de boules de feu + grondement. Entités vivantes : mort sous R/2, 64 → 4 dégâts de R/2 à R. Fin du cratère (`ReactorBlast.scorch`, `sim/rad/FalloutModel`) : fond 40 % **trinitite** (10 mSv/h au contact, permanente), 15 % magma, 15 % obsidienne ; feux sur l'anneau 0,95–1,2 R (8 % par colonne) ; **terre contaminée** (20 mSv/h au contact, redevient terre en ~30 min) sur herbe / terre / sable de R à 2 R (50 % au bord → 0). Débit des blocs : contact / (1 + d²), cube ±4 autour du joueur, source « retombées ». Zone de contamination : rayon `FalloutModel.zoneRadius` = max(24, 1,5 R), centrée sur l'intérieur. Puis 4 items corium au sol, zone de contamination (rayon max(24, 1,5 × rayon du cratère), 300 mSv/h au centre décroissant, 30 min). MK3 avec Core Catcher : il retient le corium, pas d'explosion ni de zone ; le combustible devient 4 corium qui tombent dans le core catcher (pupitre « CORIUM RETENU ») ; retrait sous 30 % de chaleur, le réacteur redevient utilisable une fois le core catcher vidé |

- **SCRAM** : insertion immédiate de toutes les control rods. **Réarmement possible à toute chaleur** (plus de seuil 50 %) : barres retirées, un cœur chaud repart vers la fusion. Après une fusion contenue (MK3), réarmer lève le verrou `contained` sans vider le core catcher ; fusion suivante avec un core catcher non vide = **core catcher saturé → explosion** (`meltdown`).
- Déchets : assemblages usés sortent chauds et radioactifs → **piscine obligatoire** avant PUREX ou stockage plomb. Extraction auto via pipes/hoppers sur Access Port, mais l'objet sort chaud.

## 5. Chaîne électrique

- Cuve (ou GV) → Turbine → (arbre) → Alternateur **ou port électrique de la cuve** → (ligne HT) → Sous-station → (câble BT) → réseau. **Chaîne obligatoire** : la turbine ne pousse que vers un alternateur, l'alternateur que vers une sous-station, et seule la sous-station alimente câbles et machines.
- Un alternateur n'accepte l'énergie que d'une turbine, une sous-station que d'un alternateur (les câbles s'y connectent mais ne peuvent rien y injecter).
- Pas de Power Tap sur la cuve.
- **Chaudière de démarrage** (`fuel_boiler`, `block/BoilerTile`, `sim/power/BoilerModel`, ajoutée le 17/12/2026 après l'audit) : seule source d'énergie du mod avant le premier réacteur. Brûle tout combustible de four (durée de chauffe = temps au four / 4 : charbon 400 ticks), 10 mB d'eau → 100 mB/t de vapeur propre poussée aux voisins (turbine MK1 collée, tuyau, vapeur « steam » des autres mods). ≈ 176 RF/t au réseau après alternateur cuivre + sous-station : une machine MK1. Eau : seau, tuyau (vanilla ou déminéralisée), sources collées 50 mB/t chacune ; réservoirs 8 000 mB. Feu en veille sans eau ou vapeur pleine (rien de gaspillé). Façade allumée + lumière 13 + fumée en marche. GUI : slot combustible (maj-clic), flamme, jauges eau / vapeur. Combustible en main + clic droit = dans le foyer. Recette `CCC/CBC/IFI` (cuivre, seau, fer, four) : toute la chaîne chaudière → turbine MK1 → alternateur cuivre → sous-station → câble BT → machines MK1 se fabrique à l'établi et au four (vérifié par `tools/audit_obtain.py`). **Non testé en jeu.**
- Sortie : énergie injectée dans le réseau via capability Forge (FE), affichée en RF/t.

### 5.1 Raccordements (à la Big Reactors)

Plus besoin de coller les blocs : tuyaux et câbles relient tout. Les maillons collés restent permis.

| Bloc | Rôle | Transporte |
|---|---|---|
| Port d'eau (`reactor_water_port`) | Remplace un bloc de coque | Entrée eau déminéralisée → réacteur |
| Port de vapeur (`reactor_steam_port`) | Remplace un bloc de coque | Sortie vapeur (poussée chaque tick, respecte la pompe secondaire) |
| Port d'accès (`reactor_access_port`) | Remplace un bloc de coque | Items via capability item, **sans filtre** (8 emplacements du contrôleur) |
| Port combustible (`reactor_fuel_input_port`) | Remplace un bloc de coque | Insertion d'assemblages **neufs** UO2 / MOX seulement, aucune extraction (`FuelPortHandler.Mode.IN`). GUI propre (8 emplacements, neufs / usés / corium) |
| Port combustible usé (`reactor_fuel_output_port`) | Remplace un bloc de coque | **Pousse** usés chauds / refroidis et corium vers les inventaires voisins hors réacteur, 1 objet par emplacement toutes les 10 ticks (`ReactorPortTile.PUSH_PERIOD`) ; extraction externe limitée aux mêmes objets. Même GUI |
| Câble d'objets (`item_cable`) | Conduit objets, passif | Ce qui y est poussé (trémie, extracteur, port usé) part tout de suite vers le premier inventaire du réseau qui l'accepte, en tourniquet ; jamais vers la source ni un extracteur. Ne stocke rien, ne tire rien |
| Extracteur (`item_extractor`) | Face avant (FACING, 6 directions) collée à un inventaire | Tire jusqu'à 8 objets / 10 ticks d'un emplacement qui passe le filtre et pousse par l'arrière. Filtre 9 fantômes, liste noire (défaut, vide = tout) ou blanche ; objet + métadonnée, NBT ignoré. Clé = tourner, redstone = pause |
| Port électrique (`reactor_power_port`) | Remplace un bloc de coque, rôle d'alternateur | RF des turbines alimentées par ce réacteur → ligne HT / sous-station |
| Tuyau (`fluid_pipe`) | Conduit fluide | Tout fluide, livraison instantanée aux extrémités du réseau |

- Machines → tuyaux : chaque machine **pousse** son produit fluide (`tankOut`, + queues de la centrifugeuse) vers les voisins de ses faces de sortie (tuyau, port d'eau, autre machine), 200 mB/t max (`MachineTile.PUSH_PER_TICK`). Les tuyaux restent passifs (aucune aspiration). Drapeau `pushing` : le fluide poussé ne peut pas revenir dans la même machine par le tuyau. Distillateur : pompe intégrée, +50 mB/t d'eau par source d'eau vanilla collée à une face d'entrée (`WATER_PER_SOURCE`, source non consommée).
| Arbre de transmission (`drive_shaft`) | Turbine → alternateur | Énergie |
| Ligne HT (`hv_cable`) | Alternateur → sous-station | Énergie |
| Câble BT (`lv_cable`) | Sous-station → machines/batteries | Énergie |
| Batterie (`battery`) | Stock BT, vide à la pose | 1 000 000 RF, 10 000 RF/t |
| Batterie créative (`creative_battery`) | Source infinie, sans recette | 100 000 RF/t |
| Verre de réacteur (`reactor_glass`) | Hublot dans la coque | — |

- Règles (`EnergyRoute`, testées) : turbine → arbre|alternateur ; arbre → arbre|alternateur ; alternateur → HT|sous-station ; HT → HT|sous-station ; sous-station → BT|batterie|machine ; BT → BT|batterie|machine ; batterie → BT|machine. Aucun raccourci ; une batterie ne charge jamais une autre batterie.
- Réseau (`ConduitTile`) : sans tampon. BFS (2 048 conduits max) mis en cache, invalidé à chaque changement de voisin. Répartition sur toutes les extrémités valides, source exclue.
- Coque formée (`FormedBlock`, propriété `formed` = none/mk1/mk2/mk3) : quand la structure est valide, le contrôleur bascule toute la surface (coque + ports) en texture formée **du palier** et relie les ports. Le casing (`ReactorCasingBlock`) prend en plus une partie selon sa position (`part` = face / corner / frame_x / frame_y / frame_z) : cadre sur les arêtes, quelle que soit la taille. Meta casing : 0 = normal, 1 + (palier − 1) × 5 + partie. Structure cassée / contrôleur détruit / fusion → retour à la texture normale.
- Verre de réacteur (`reactor_glass`, `ReactorGlassBlock`) : compte comme coque, n'importe où. Rendu cutout, faces internes verre/verre masquées. Recette **provisoire** : casing + 2 verres → 2.
- Port électrique : la turbine reste obligatoire. Chemin conseillé : port de vapeur → tuyau → turbine, puis le RF de la turbine ressort par le port électrique → ligne HT → sous-station → câble BT. Pas besoin d'alternateur ni d'arbre. La turbine retient quel contrôleur lui a envoyé de la vapeur (`TurbineTile.feeder`, valable 2 s, posé pendant `pushSteam` / `pushSteamFromPort`). Ce qu'aucun alternateur ou arbre collé ne prend part vers `ReactorTile.deliverPower`. Rendement du port = bobine du palier (`PowerChain.portCoil` : MK1 cuivre 90 %, MK2 électrum 95 %, MK3 supra 99 %). Une turbine ou un arbre collés au port y injectent aussi. Le port ne stocke rien, ne s'extrait pas et ne reçoit ni des câbles ni des sous-stations. Clic droit à main nue : liaison + RF/t sortis. Recette **provisoire** : casing + bobine d'alternateur cuivre + cuivre. L'ancienne chaîne turbine → arbre → alternateur reste possible.
- Recherche de l'intérieur (`sim/reactor/InteriorScan`, 3 tests) : chaque voisin d'air du contrôleur est essayé séparément ; le premier qui donne un volume fermé dans les limites du palier est l'intérieur. Le contrôleur peut donc avoir de l'air devant lui.
- Cadre obligatoire (`ReactorTile.framesComplete`, comme Big Reactors) : les 12 arêtes et 8 coins de la boîte (intérieur + 1) doivent être en casing. Tolérés : séparateur/pressuriseur au-dessus du contrôleur, core catcher (MK3). Verre et ports interdits sur le cadre.
- Barres visibles (`client/ReactorRenderer`, TESR du contrôleur, `sim/reactor/RodLayout`) : une colonne tous les 2 blocs de l'intérieur (5×5×5 → 4, 7×7×7 → 9), remplie du centre vers les bords au prorata des assemblages chargés (8 emplacements). Combustible jaune (pleine lumière en production, terne sinon), barres de contrôle grises descendant du haut selon l'insertion. Purement visuel : pas de collision, le combustible reste dans le contrôleur. État synchronisé au client (`getUpdatePacket`, clés `vValid`, `vMin`, `vMax`, `vFuel`, `vActive`, `vIns`) à chaque changement. Textures `textures/models/fuel_rod.png`, `control_rod.png` (répétées par bloc en hauteur).
- GUI d'information commun (`GuiInfo`, `ContainerInfo`, interface `InfoTile`, ids 3 à 5) : turbine (palier, vapeur en réservoir, débit / max, RF/t, vapeur au condenseur, réacteur relié ; jauges vapeur et charge), condenseur (blocs de tour, sources, capacité, vapeur reçue / condensée, condensat ; jauges eau de refroidissement et condensat), alternateur et sous-station (rôle, bobine, entrée, sortie, pertes ; jauge de rendement). LED et ligne d'état (pas de vapeur, sans condenseur 50 %, saturé, sortie bloquée…). Clic droit à main vide, accroupi = poser un bloc contre. Remplace les messages de chat. Ports de réacteur : clic droit = GUI du contrôleur (portée du container réacteur portée à 32 blocs). Fond dessiné par le code, comme la batterie.
- Interface batterie (`GuiBattery`, `ContainerBattery`, id GUI 2) : clic droit (accroupi = poser un bloc contre). Jauge d'énergie, charge en RF et %, entrée et sortie en RF/t (dernier tick), temps avant plein ou vide, LED d'état. Fond dessiné par le code selon la charte `GUI_STYLE.md`, sans texture dédiée.
- Diagnostic : clic droit à main nue sur un port (relié ou non + coordonnées du contrôleur), la turbine ou le condenseur.
- Recettes **provisoires** : tuyau ×4 `SGS` (acier, verre) ; arbre ×4 3 acier en colonne ; HT ×6 isolateur céramique + cuivre ; BT ×6 laine + cuivre ; batterie plomb + cuivre + redstone ; ports = casing + tuyau + cuivre (eau) / + 2 acier (vapeur), casing + entonnoir (accès).
- Textures provisoires, demandées à ChatGPT (`docs/DEMANDE_CHATGPT_RACCORDEMENTS.md`). **Non testé en jeu.**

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
- Formule implémentée (17/12/2026, après audit) : `RF/t = minRf + (maxRf − minRf) × clamp(taille × qualité × facteurUsure)`.
  - taille = ∛volume intérieur / côté max du palier (MK1 9, MK2 15, MK3 30) : une cuve 3×3×3 MK1 vaut 1/3 (avant : volume / 729 = 1/27).
  - facteurUsure = 1 jusqu'à 70 % du burnup, puis linéaire jusqu'à 0,5 en fin de vie (avant : 1 − usure, jusqu'à 0).
  - RF/t nets moyens (alternateur cuivre + sous-station) : MK1 3³ 543, 9³ 1 452 ; MK2 3³ 2 069, 15³ 8 483.
- MK2 : **500 à 10 000 RF/t**
- MK3 : **10 000 RF/t à 250 000 RF/t** (endgame ; 10 M avant le 17/12/2026, écart démesuré avec le MK2)

### 9.2 Durée d'un assemblage
- Dépend de la pureté, de la taille du réacteur et de la puissance demandée.
- Durée d'un assemblage (minutes réelles), à pureté et taille standard, varie selon la pureté de base et le niveau de la machine de fabrication :
  - MK1 : **5 à 20 min**
  - MK2 : **20 à 30 min**
  - MK3 : **30 à 60 min**

### 9.3 Crafts
- Décision : **recettes uniquement avec les items du mod** (+ OreDict vanilla : redstone, fer, obsidienne, verre).
- Minerais du mod : uranium, zircon, fluorite, soufre, bore, plomb, cuivre, nickel, étain, chrome, argent, ilménite (titane), baryte.
- Drops : uranium → uraninite brute, zircon → zircon brut, plomb → plomb brut, fluorite/soufre/baryte 2–4 poudres, bore 1–3 poudres (Fortune). Cuivre, nickel, étain, chrome, argent, ilménite : le bloc, à fondre. Toucher de soie : le bloc se fond vers le même produit.
- Alliages : acier (fer + graphite), acier allié (acier + Cr + Ni), acier HP, Zircaloy (Zr + Sn + Cr), Inconel (Ni + Cr + acier HP), électrum (or + argent).
- Machines : une recette complète par palier, de plus en plus exigeante. MK1 = carter acier + commande redstone ; MK2 = acier HP/allié + moteur (enroulement cuivre) + isolant céramique ; MK3 = Inconel/titane + moteur à bobine électrum + isolant. Composant propre au type : piston (concasseur), chaudron (lixiviation), nickel (conversion, résiste à l'HF), roulement (centrifugeuse), four (frittage), béton baryté (piscine), verre (PUREX), alambic (distillateur), arbre (mélangeur).
- Turbines : pales acier (MK1), acier allié (MK2), titane (MK3).
- Réacteurs : contrôleur MK1 = casing + tête de barre ; MK2 ajoute acier allié ; MK3 ajoute Inconel et HP acier.
- Masque NRBC : pièces seules ×(1 − 0,15 × pièces) (1 → ×0,85, 3 → ×0,55) ; tenue complète ×0,1 ; cartouche HEPA dans l'inventaire ×0,02 ; cartouche iode = même effet que le comprimé (×0,5), cumulable. Cartouches : 1 usure/s d'exposition, 1 800 pts (30 min), détruites à l'usure (`FilterItem`). Récupération de dose (`RadiationModel.recovery`) : 5 mSv/min + 10 % de la dose par minute. 300 → 250 mSv en < 1 min, 2 000 → 250 en ≈ 19 min. Le réacteur en marche n'irradie pas le joueur : sources = inventaire (`itemRate`, assemblage usé chaud = 5 × `fuelRate`, ≈ 1 500 mSv/h à 60 GWj/t) + zones de fusion. Passage en nausée ou en dégâts graves : message de chat (`msg.newreactors.irradiated`) avec dose, débit, source principale (`RadiationHandler.mainSource`), pièces NRBC, HEPA. Le Geiger affiche aussi la source principale. Dose bornée à 2 000 mSv (`MAX_DOSE`, aussi appliqué aux vieilles doses enregistrées), remise à zéro à la mort (`PlayerEvent.Clone`). Pendant les nausées : barre d'action chaque seconde (dose, débit, source, minutes restantes `minutesToRecover`). Le dosimètre donne aussi ces minutes. Clé d'ingénieur : accroupi + clic droit = démontage d'un bloc du mod avec son contenu.

## 10. Manuel de l'ingénieur (livre in-game)

- Item `engineer_manual` : offert à la 1re connexion (config `giveManualOnFirstJoin`), recette livre + charbon.
- Contenu : `assets/newreactors/manual/<langue>.json` (fr_FR, en_US ; surchargeable par resource pack).
- Entrées JSON : `h` (titre), `text`, `table`, `items`, `process` (entrées → machine → sorties, étiquettes mB), `recipe`, `link`, `pagebreak`, `allRecipes`.
- Recettes lues dans le CraftingManager/FurnaceRecipes : jamais désynchronisées de ModRecipes. Clic sur un item = sa recette ; clic droit / Retour arrière = page précédente ; molette / flèches = pages.
- **Livre ouvert 2 pages** (17/12/2026, demande de Nathan « comme le livre ») : fond `textures/gui/engineer_manual_book.png` 400×226 (`tools/manual_book_texture.py`, cuir bleu nuit comme l'icône, coins laiton, pages crème, tranche). Page gauche + page droite d'un même chapitre (`GuiManual` : `CX_L` 16, `CX_R` 214, `CW` 172, `CH` 162) ; titre du chapitre en tête de page gauche, lien « Sommaire » en tête de page droite, flèches de page tournée et numéros en pied. Flèches / molette = double page suivante ; un lien ouvre la double page qui contient la cible. Icônes 8 par ligne. Paragraphe de 2/3 de page ou moins jamais coupé. Captures du vrai client : `docs/gui/manual/`.
- Captures sans joueur (dev) : `-Dnewreactors.shots=<dossier> -Dnewreactors.shots.pages=chapitre:page,...` + `xvfb-run ./gradlew --offline runClient -x getAssets` (`client/DevShots` : ouvre le manuel au menu principal, capture, ferme le jeu).

## 11. Questions ouvertes
- Textures : placeholders, vraies textures à fournir (MCP IA ou token, à confirmer par Nathan).
- Validation en jeu : génération, chaîne machines, GUI, SCRAM, chaîne vapeur → turbine → alternateur → sous-station, recettes.
