# Compatibilité FTB Beyond 1.10.2

Source : liste des jars du pack fournie par Nathan (`mods Beyond 1.10.2.zip`, 186 jars, `mcmod.info`). Pas de dépendance de compilation : tout passe par le dictionnaire de minerais, les noms de fluides Forge et les capabilities Forge (`core/ModCompat`, règles pures `sim/chem/OreCompatRules`).

## Fait

| Point | Mods concernés | Ce que fait New Reactors |
|---|---|---|
| Minerais en double | Thermal Foundation, IC2, Mekanism, Immersive Engineering, Forestry, TechReborn, Railcraft | En postInit, si un autre mod a un bloc dans `oreCopper`, `oreTin`, `oreLead`/`oreGalena`, `oreSilver`, `oreNickel`, `oreSulfur`, `oreTitanium`/`oreIlmenite`, `oreChromium`/`oreChrome`, notre minerai n'est plus généré (log `Compat : …`). Config `compat.skipDuplicateOres` (vrai par défaut). Uraninite, zircon, fluorite, bore, baryte, Nébrium : toujours générés (chaîne propre au mod) |
| Lingots / poudres | Tous + UniDict | Nos recettes prennent les clés du dictionnaire (`ingotCopper`, `ingotLead`, `ingotSteel`, `ingotSilver`, `ingotNickel`, `ingotElectrum`, `ingotTin`, `ingotTitanium`, `dustSulfur`…) : les lingots des autres mods marchent. UniDict unifie les sorties |
| Alias chrome | TechReborn | `ingotChrome` / `oreChrome` en plus de `ingotChromium` / `oreChromium` |
| Vapeur | Thermal Foundation, Mekanism, Railcraft (fluide Forge `steam`) | La turbine accepte `steam` comme vapeur propre (convertie à l'entrée) |
| Raccordement câbles / tuyaux / conduits | Tous (Thermal Dynamics, EnderIO, Mekanism, Pipez-like, IE, RFTools…) | `block/Caps` : chaque bloc du mod cherche le voisin par la capability sur la face, puis sans face (`null`), puis API historiques : `IInventory` / `ISidedInventory` vanilla (vieux coffres / machines), API RF CoFH `cofh.api.energy.IEnergyReceiver` par réflexion (blocs RF sans Forge Energy). Utilisé par câbles objets / BT / tuyaux (raccord visuel + livraison), extracteur, batteries, sous-station, alternateur, turbine, port électrique, ports vapeur / Nébrium / déchets, condenseur, machines, réservoirs. Règle de chaîne conservée : turbine / arbre / alternateur / ligne HT ne se branchent pas sur un câble étranger (passer par sous-station ou batterie). Vérifié aussi : Extreme Reactors (port de puissance → Forge Energy), Draconic (cristaux I/O ; pylône RF passif = passer par un cristal), XNet, AE2, Refined Storage, Extra Utilities 2, Railcraft, Refined Relocation ; TechReborn : câbles API RebornCore non raccordables. Vérifié sur les jars (EnderIO 3.1.183, Thermal Dynamics 2.0.10.16, Mekanism 9.2.4.103) : faces de sortie sous-station / alternateur en `canExtract=true` pour que le câble universel Mekanism s'y raccorde. Non géré : EU IC2 (convertisseur requis), gaz Mekanism, blocs RF-only qui *poussent* vers nous (API RF non embarquée) |
| Énergie | Mods à Forge Energy (`CapabilityEnergy`) : Thermal Dynamics (Fluxduct, vu en jeu), EnderIO (conduits Forge Energy), Flux Networks ; Mekanism, RFTools à tester | Nos machines, câbles, batteries, ports exposent déjà Forge Energy |
| Vapeur vers les turbines des autres mods | Extreme Reactors, Mekanism (turbine industrielle), Railcraft | Port de vapeur, contrôleur et tuyaux : si la cible refuse `clean_steam`, la vapeur part en `steam` (`ModCompat.fillSteam`) |
| The One Probe | theoneprobe + topaddons | Réacteur (chaleur, température, RF/t, corium retenu ; aussi en visant un port), turbine (RF/t, vapeur), réservoir (fluide, mB). Branché par IMC + `Proxy` (`core/TopCompat`), sans API à la compilation ; échec = message dans le log |
| SAG Mill | EnderIO | Envoi IMC `recipe:sagmill` (XML) : uraninite ×2, zircon ×2, fluorite ×4, bore ×3, baryte ×4, Nébrium ×1 + 25 % ×1, 3 600 RF. **Format XML non vérifié** sur EnderIO 3.1 : erreur dans le log si refusé |

Ordre de chargement : `after:` IC2, EnderIO, draconicevolution, thermalfoundation, thermalexpansion, immersiveengineering, bigreactors, JEI, Mekanism. **Jamais `after:unidict`** (UniDict est `after:*` → cycle de tri FML).

## Non fait / à vérifier en jeu

| Point | Statut |
|---|---|
| Énergie IC2 (EU) | Pas de Forge Energy natif connu en 1.10.2 : convertisseur nécessaire |
| Recettes Mekanism (enrichissement, broyeur), Thermal (pulvérisateur) | Format des messages IMC introuvable (docs sans clés, sources 1.10 en 404) : pas fait. Possible via CraftTweaker (présent) une fois la syntaxe vérifiée |
| Uranium IC2 / Extreme Reactors (yellorium) | Pas convertible en uraninite (`MaterialData` propre au mod) |
| JEI (recettes machines), The One Probe | Demande l'API à la compilation (hors ligne ici) : plus tard |
| Conflits d'ID d'effets / enchantements | Le mod n'enregistre ni potion ni enchantement : rien à faire |

## Mods du pack utiles pour la compat

- `CoFHCore-1.10.2-4.1.11.16-universal.jar`
- `CraftTweaker-1.10.2-3.0.26.jar`
- `EnderIO-1.10.2-3.1.183.jar`
- `ExtremeReactors-1.10.2-0.4.5.30.jar`
- `FluxNetworks-1.10.2-1.2.5.jar`
- `ImmersiveEngineering-0.10-61.jar`
- `Mekanism-1.10.2-9.2.4.103.jar`
- `MekanismGenerators-1.10.2-9.2.4.103.jar`
- `MekanismTools-1.10.2-9.2.4.103.jar`
- `Railcraft_1.10.2-10.1.2.jar`
- `TechReborn-1.10.2-2.1.17.233-universal.jar`
- `ThermalDynamics-1.10.2-2.0.10.16-universal.jar`
- `ThermalExpansion-1.10.2-5.1.9.23-universal.jar`
- `ThermalFoundation-1.10.2-2.1.5.12-universal.jar`
- `UniDict-1.10.2-2.9b.jar`
- `appliedenergistics2-rv4-stable-1.jar`
- `forestry_1.10.2-5.2.17.385.jar`
- `immersivepetroleum-1.10.2-1.1.3.jar`
- `industrialcraft-2-2.6.252-ex110.jar`
- `jei_1.10.2-3.14.7.419.jar`
- `refinedstorage-1.2.26.jar`
- `rftools-1.1x-6.13.jar`
- `theoneprobe-1.1x-1.4.14.jar`
