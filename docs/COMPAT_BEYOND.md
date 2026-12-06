# Compatibilité FTB Beyond 1.10.2

Source : liste des jars du pack fournie par Nathan (`mods Beyond 1.10.2.zip`, 186 jars, `mcmod.info`). Pas de dépendance de compilation : tout passe par le dictionnaire de minerais, les noms de fluides Forge et les capabilities Forge (`core/ModCompat`, règles pures `sim/chem/OreCompatRules`).

## Fait

| Point | Mods concernés | Ce que fait New Reactors |
|---|---|---|
| Minerais en double | Thermal Foundation, IC2, Mekanism, Immersive Engineering, Forestry, TechReborn, Railcraft | En postInit, si un autre mod a un bloc dans `oreCopper`, `oreTin`, `oreLead`/`oreGalena`, `oreSilver`, `oreNickel`, `oreSulfur`, `oreTitanium`/`oreIlmenite`, `oreChromium`/`oreChrome`, notre minerai n'est plus généré (log `Compat : …`). Config `compat.skipDuplicateOres` (vrai par défaut). Uraninite, zircon, fluorite, bore, baryte, Nébrium : toujours générés (chaîne propre au mod) |
| Lingots / poudres | Tous + UniDict | Nos recettes prennent les clés du dictionnaire (`ingotCopper`, `ingotLead`, `ingotSteel`, `ingotSilver`, `ingotNickel`, `ingotElectrum`, `ingotTin`, `ingotTitanium`, `dustSulfur`…) : les lingots des autres mods marchent. UniDict unifie les sorties |
| Alias chrome | TechReborn | `ingotChrome` / `oreChrome` en plus de `ingotChromium` / `oreChromium` |
| Vapeur | Thermal Foundation, Mekanism, Railcraft (fluide Forge `steam`) | La turbine accepte `steam` comme vapeur propre (convertie à l'entrée) |
| Énergie | Mods à Forge Energy (`CapabilityEnergy`) | Nos machines, câbles, batteries, ports exposent déjà Forge Energy |

## Non fait / à vérifier en jeu

| Point | Statut |
|---|---|
| Énergie Thermal Expansion / Thermal Dynamics (RF CoFH) | Je ne sais pas si CoFH 1.10.2 (4.1.x) lit Forge Energy : à tester avec un câble Thermal Dynamics sur un port électrique. Sinon : passerelle Flux Networks ou RFTools |
| Énergie IC2 (EU) | Pas de Forge Energy natif connu en 1.10.2 : convertisseur nécessaire |
| Turbines Extreme Reactors / Mekanism | Notre port de vapeur sort `clean_steam`, pas `steam` : les turbines des autres mods ne la prennent pas |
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
