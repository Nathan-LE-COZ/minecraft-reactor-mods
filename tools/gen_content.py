#!/usr/bin/env python3
"""Génère le contenu enregistré (items, blocs, fluides, OreDict, worldgen,
modèles JSON, textures placeholder, fichiers lang) pour New Reactors.

Source unique de vérité : les tableaux ci-dessous. Relancer après modification :
    python3 tools/gen_content.py
"""
import json
import os
import random
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
MODID = "newreactors"
JAVA_PKG = "com.newreactors.init"
JAVA_DIR = os.path.join(ROOT, "src/main/java/com/newreactors/init")
RES = os.path.join(ROOT, "src/main/resources/assets", MODID)

# ---------------------------------------------------------------------------
# Blocs (name, en, fr, color, hardness, harvest_level, kind)
#   kind: "ore" (worldgen + OreDict), "block" (bloc simple)
# ---------------------------------------------------------------------------
BLOCKS = [
    ("uranium_ore",   "Uraninite Ore",   "Minerai d'uraninite", (60, 110, 40),  3.0, 2, "ore", "oreUranium"),
    ("zircon_ore",    "Zircon Ore",      "Minerai de zircon",   (150, 150, 170), 3.0, 2, "ore", "oreZircon"),
    ("fluorite_ore",  "Fluorite Ore",    "Minerai de fluorite", (80, 160, 200),  3.0, 2, "ore", "oreFluorite"),
    ("sulfur_ore",    "Sulfur Ore",      "Minerai de soufre",   (220, 200, 40),  3.0, 2, "ore", "oreSulfur"),
    ("nickel_ore",    "Nickel Ore",      "Minerai de nickel",   (140, 140, 120), 3.0, 2, "ore", "oreNickel"),
    ("tin_ore",       "Tin Ore",         "Minerai d'étain",     (190, 190, 200), 3.0, 1, "ore", "oreTin"),
    ("chromium_ore",  "Chromium Ore",    "Minerai de chrome",   (120, 150, 170), 3.0, 2, "ore", "oreChromium"),
    ("silver_ore",    "Silver Ore",      "Minerai d'argent",    (200, 205, 215), 3.0, 2, "ore", "oreSilver"),
    ("titanium_ore",  "Ilmenite Ore",    "Minerai d'ilménite (titane)", (70, 60, 70), 3.0, 2, "ore", "oreTitanium"),
    ("baryte_ore",    "Baryte Ore",      "Minerai de baryte",   (225, 215, 200), 3.0, 1, "ore", "oreBaryte"),
    ("copper_ore",    "Copper Ore",      "Minerai de cuivre",   (200, 110, 60),  3.0, 1, "ore", "oreCopper"),
    ("boron_ore",     "Borax Ore",       "Minerai de bore (borax)", (230, 230, 240), 3.0, 2, "ore", "oreBoron"),
    ("lead_ore",      "Lead Ore",        "Minerai de plomb",    (90, 80, 100),   3.0, 1, "ore", "oreLead"),
    ("nebrium_ore",   "Nebrium Ore",     "Minerai de Nébrium",  (60, 22, 28),    5.0, 3, "ore", "oreNebrium"),
    ("lead_block",    "Lead Block",      "Bloc de plomb",       (80, 84, 96),    5.0, 1, "block", "blockLead"),
    ("shielding_block", "Radiation Shielding Block", "Bloc blindé au plomb", (120, 124, 140), 6.0, 1, "block", None),
    ("baryte_concrete", "Baryte Concrete", "Béton baryté",       (150, 140, 120), 4.0, 0, "block", None),
    ("graphite_block", "Graphite Block", "Bloc de graphite",     (40, 40, 42),    1.5, 0, "block", "blockGraphite"),
]

# Machines de conversion : 4 types × 3 paliers (enregistrées par init/ModMachines.java)
MACHINE_TYPES = [("crusher", "Crusher", "Concasseur"), ("leacher", "Leacher", "Unité de lixiviation"),
                 ("converter", "Converter", "Unité de conversion UF6"), ("centrifuge", "Centrifuge", "Centrifugeuse"),
                 ("sinter", "Sinter", "Four de frittage"),
                 ("pool", "Pool", "Piscine de refroidissement"), ("purex", "PUREX", "Usine PUREX"),
                 ("distiller", "Distiller", "Distillateur"), ("mixer", "Mixer", "Mélangeur chimique"),
                 ("foundry", "Induction Foundry", "Fonderie à induction")]
MACHINE_TIERS = [("mk1", "MK1", (120, 90, 60)), ("mk2", "MK2", (110, 110, 130)), ("mk3", "MK3", (150, 150, 170))]
for _tid, _ten, _fr in MACHINE_TYPES:
    for _pid, _pname, _pcol in MACHINE_TIERS:
        BLOCKS.append((f"{_tid}_{_pid}", f"{_ten} {_pname}", f"{_fr} {_pname}", _pcol, 3.5, 1, "machine", None))

# Réacteur MK1 : casing + contrôleur (enregistrés par init/ModReactors.java)
BLOCKS.append(("reactor_casing", "Reactor Casing", "Casing de réacteur", (90, 90, 100), 5.0, 2, "reactor", None))
BLOCKS.append(("reactor_controller_mk1", "Reactor Controller MK1", "Contrôleur de réacteur MK1", (70, 70, 85), 5.0, 2, "reactor", None))
BLOCKS.append(("turbine_mk1", "Turbine MK1", "Turbine MK1", (150, 150, 170), 5.0, 2, "reactor", None))
BLOCKS.append(("turbine_mk2", "Turbine MK2", "Turbine MK2", (170, 170, 190), 5.0, 2, "reactor", None))
BLOCKS.append(("turbine_mk3", "Turbine MK3", "Turbine MK3", (190, 190, 210), 5.0, 2, "reactor", None))
BLOCKS.append(("reactor_controller_mk2", "Reactor Controller MK2", "Contrôleur de réacteur MK2", (80, 80, 100), 5.0, 2, "reactor", None))
BLOCKS.append(("reactor_controller_mk3", "Reactor Controller MK3", "Contrôleur de réacteur MK3", (90, 90, 120), 5.0, 2, "reactor", None))
BLOCKS.append(("core_catcher", "Core Catcher", "Récupérateur de corium", (60, 60, 70), 8.0, 2, "reactor", None))
BLOCKS.append(("steam_separator", "Steam Separator", "Séparateur de vapeur (MK2)", (100, 130, 160), 5.0, 2, "reactor", None))
BLOCKS.append(("pressurizer", "Pressurizer", "Pressuriseur (MK3)", (110, 100, 140), 5.0, 2, "reactor", None))
# Condenseur (sortie turbine) et tour aéroréfrigérante (refroidissement du condenseur) : init/ModReactors.java
BLOCKS.append(("condenser", "Condenser", "Condenseur", (90, 140, 150), 5.0, 2, "reactor", None))
BLOCKS.append(("cooling_tower", "Cooling Tower", "Tour aéroréfrigérante", (175, 175, 168), 4.0, 1, "reactor", None))
# Chaudière de démarrage (combustible + eau → vapeur, avant le premier réacteur) : init/ModReactors.java
BLOCKS.append(("fuel_boiler", "Starter Boiler", "Chaudière de démarrage", (170, 95, 55), 3.5, 1, "reactor", None))
BLOCKS.append(("alternator_copper", "Alternator (Copper Coil)", "Alternateur (bobine cuivre)", (200, 110, 60), 4.0, 2, "reactor", None))
BLOCKS.append(("alternator_electrum", "Alternator (Electrum Coil)", "Alternateur (bobine électrum)", (230, 200, 110), 4.0, 2, "reactor", None))
BLOCKS.append(("alternator_superconductor", "Alternator (Superconductor Coil)", "Alternateur (bobine supraconductrice)", (120, 200, 230), 4.0, 2, "reactor", None))
BLOCKS.append(("substation", "Substation", "Sous-station électrique", (190, 120, 60), 4.0, 2, "reactor", None))
# Ports du réacteur (dans la coque, reliés au contrôleur quand la structure est valide) : init/ModReactors.java
BLOCKS.append(("reactor_water_port", "Reactor Water Port", "Port d'eau du réacteur", (60, 110, 200), 5.0, 2, "reactor", None))
BLOCKS.append(("reactor_steam_port", "Reactor Steam Port", "Port de vapeur du réacteur", (210, 215, 225), 5.0, 2, "reactor", None))
BLOCKS.append(("reactor_power_port", "Reactor Power Port", "Port électrique du réacteur", (190, 60, 50), 5.0, 2, "reactor", None))
# Retombées de fusion (init/ModReactors.java, block/RadioactiveBlock) : textures tools/fallout_textures.py
BLOCKS.append(("fallout_soil", "Fallout Soil", "Terre contaminée", (96, 86, 50), 0.6, 0, "reactor", None))
BLOCKS.append(("trinitite", "Trinitite", "Trinitite (sable vitrifié)", (70, 110, 60), 2.0, 0, "reactor", None))
BLOCKS.append(("reactor_glass", "Reactor Glass", "Verre de réacteur", (170, 210, 220), 5.0, 2, "reactor", None))
BLOCKS.append(("reactor_access_port", "Reactor Access Port", "Port d'accès du réacteur", (190, 150, 60), 5.0, 2, "reactor", None))
BLOCKS.append(("reactor_fuel_input_port", "Reactor Fuel Input Port", "Port combustible du réacteur", (80, 170, 90), 5.0, 2, "reactor", None))
BLOCKS.append(("reactor_fuel_output_port", "Reactor Spent Fuel Port", "Port combustible usé du réacteur", (150, 90, 170), 5.0, 2, "reactor", None))
BLOCKS.append(("reactor_nebrium_port", "Reactor Nebrium Input Port", "Port d'entrée Nébrium du réacteur", (200, 40, 40), 5.0, 3, "reactor", None))
BLOCKS.append(("reactor_nebrium_output_port", "Reactor Nebrium Output Port", "Port de sortie Nébrium du réacteur", (110, 50, 45), 5.0, 3, "reactor", None))
# Raccordements (tuyau, arbre, câbles) et batteries : init/ModTransport.java
BLOCKS.append(("fluid_pipe", "Fluid Pipe", "Tuyau", (150, 150, 160), 2.0, 1, "reactor", None))
BLOCKS.append(("drive_shaft", "Drive Shaft", "Arbre de transmission", (120, 120, 130), 2.0, 1, "reactor", None))
BLOCKS.append(("hv_cable", "High-Voltage Line", "Ligne haute tension", (60, 60, 70), 2.0, 1, "reactor", None))
BLOCKS.append(("lv_cable", "Low-Voltage Cable", "Câble basse tension", (200, 110, 60), 1.0, 0, "reactor", None))
BLOCKS.append(("nebrium_pipe", "Nebrium Pipe", "Tuyau en Nébrium", (190, 40, 40), 4.0, 3, "reactor", None))
BLOCKS.append(("fluid_tank", "Fluid Tank", "Réservoir", (150, 160, 170), 3.0, 1, "reactor", None))
BLOCKS.append(("nebrium_tank", "Nebrium Tank", "Réservoir en Nébrium", (160, 40, 40), 6.0, 3, "reactor", None))
BLOCKS.append(("item_cable", "Item Cable", "Câble d'objets", (120, 130, 150), 1.5, 0, "reactor", None))
BLOCKS.append(("item_extractor", "Item Extractor", "Extracteur d'objets", (110, 120, 140), 2.5, 1, "reactor", None))
BLOCKS.append(("battery", "Battery", "Batterie", (70, 140, 90), 3.0, 1, "reactor", None))
BLOCKS.append(("creative_battery", "Creative Battery", "Batterie créative", (170, 60, 200), 3.0, 1, "reactor", None))

# Blocs de coque « formés » quand la structure est valide : texture selon le palier (formed=none/mk1/mk2/mk3).
# Ports : textures <nom>_mkN. Casing : en plus une partie (coin / arête X,Y,Z / face), textures
# reactor_casing_mkN_{face,corner,frame_h,frame_v} (cadre sur les arêtes, quelle que soit la taille).
FORMED_BLOCKS = {"reactor_casing", "reactor_water_port", "reactor_steam_port", "reactor_access_port", "reactor_power_port",
                 "reactor_fuel_input_port", "reactor_fuel_output_port", "reactor_nebrium_port",
                 "reactor_nebrium_output_port"}
FORMED_TIERS = ("mk1", "mk2", "mk3")
CASING_PARTS = ("face", "corner", "frame_x", "frame_y", "frame_z")
# Faces de coque formée : variantes tirées au hasard par position (poids). Une seule aujourd'hui (le panneau
# radioactif est sur les coins) ; ajouter ("face_<nom>", poids) + texture pour en remettre.
CASING_FACE_VARIANTS = (("face", 1),)
# Couleur de fond et liseré par palier (placeholders) : MK1 graphite / vert, MK2 acier bleu / cyan, MK3 béton clair / jaune
TIER_COLORS = {"mk1": ((70, 72, 78), (80, 200, 120)), "mk2": ((80, 92, 110), (90, 190, 230)),
               "mk3": ((175, 178, 182), (230, 190, 50))}
# Blocs à connexions (modèles multipart écrits à la main dans resources, jamais régénérés)
CONDUIT_BLOCKS = {"fluid_pipe", "nebrium_pipe", "drive_shaft", "hv_cable", "lv_cable", "item_cable",
                  "item_extractor"}  # extracteur : 6 orientations, blockstate fait main aussi
# Machines orientées (FACING horizontal, face avant vers le joueur à la pose) : textures <nom>_{front,side,top}
# Blocs orientés hors machines (même modèle orientable + variante _on, blockstate active/facing)
ORIENTABLE_BLOCKS = {"fuel_boiler"}
# Blocs énergie / annexes en colonne (dessus et dessous = top, 4 côtés = side) : textures <nom>_{top,side}
COLUMN_BLOCKS = {"turbine_mk1", "turbine_mk2", "turbine_mk3", "condenser", "alternator_copper",
                 "alternator_electrum", "alternator_superconductor", "substation", "battery", "creative_battery",
                 "steam_separator", "pressurizer", "core_catcher"}

# ---------------------------------------------------------------------------
# Items basiques (name, en, fr, color, oredict or None)
# ---------------------------------------------------------------------------
# Outils et équipement spéciaux (constructeur Java à utiliser à la place de NRItem)
SPECIAL_ITEMS = {
    "reactor_wrench": 'new com.newreactors.core.WrenchItem("reactor_wrench")',
    "engineer_manual": 'new com.newreactors.core.ManualItem("engineer_manual")',
    "geiger_counter": 'new com.newreactors.rad.RadiationTool("geiger_counter", com.newreactors.rad.RadiationTool.Kind.GEIGER)',
    "dosimeter": 'new com.newreactors.rad.RadiationTool("dosimeter", com.newreactors.rad.RadiationTool.Kind.DOSIMETER)',
    "potassium_iodide": 'new com.newreactors.rad.RadiationTool("potassium_iodide", com.newreactors.rad.RadiationTool.Kind.IODINE)',
    "filter_hepa": 'new com.newreactors.rad.FilterItem("filter_hepa", com.newreactors.rad.FilterItem.Kind.HEPA)',
    "filter_iodine": 'new com.newreactors.rad.FilterItem("filter_iodine", com.newreactors.rad.FilterItem.Kind.IODINE)',
    "hazmat_helmet": 'new com.newreactors.rad.HazmatArmor("hazmat_helmet", net.minecraft.inventory.EntityEquipmentSlot.HEAD)',
    "hazmat_chestplate": 'new com.newreactors.rad.HazmatArmor("hazmat_chestplate", net.minecraft.inventory.EntityEquipmentSlot.CHEST)',
    "hazmat_leggings": 'new com.newreactors.rad.HazmatArmor("hazmat_leggings", net.minecraft.inventory.EntityEquipmentSlot.LEGS)',
    "hazmat_boots": 'new com.newreactors.rad.HazmatArmor("hazmat_boots", net.minecraft.inventory.EntityEquipmentSlot.FEET)',
}
# Outils et armure en Nébrium (com.newreactors.gear.NebriumGear)
for _t in ("pickaxe", "axe", "shovel", "sword", "hoe"):
    SPECIAL_ITEMS[f"nebrium_{_t}"] = f'com.newreactors.gear.NebriumGear.tool("nebrium_{_t}")'
for _p, _slot in (("helmet", "HEAD"), ("chestplate", "CHEST"), ("leggings", "LEGS"), ("boots", "FEET")):
    SPECIAL_ITEMS[f"nebrium_{_p}"] = f'new com.newreactors.gear.NebriumArmor("nebrium_{_p}", net.minecraft.inventory.EntityEquipmentSlot.{_slot})'
# Minerais à roche propre (texture pleine, pas d'overlay sur la pierre du jeu)
FULL_TEXTURE_ORES = set()
# Pierre de base du modèle des minerais (overlay par-dessus) ; défaut : pierre
ORE_BASE = {"nebrium_ore": "minecraft:blocks/end_stone"}
# Outils tenus en main (modèle item/handheld)
HANDHELD_ITEMS = {f"nebrium_{_t}" for _t in ("pickaxe", "axe", "shovel", "sword", "hoe")}

# Items qui portent des données matière en NBT (classe FuelItem)
FUEL_ITEMS = {"uo2_fuel_assembly", "mox_fuel_assembly", "spent_fuel_hot", "spent_fuel_cooled"}

ITEMS = [
    # Minerais bruts & poudres
    ("raw_uraninite",       "Raw Uraninite",            "Uraninite brute",            (60, 120, 50),  "rawUraninite"),
    ("raw_zircon",          "Raw Zircon",               "Zircon brut",                (150, 150, 170), "rawZircon"),
    ("raw_lead",            "Raw Lead",                 "Plomb brut",                 (90, 80, 100),  "rawLead"),
    ("fluorite_dust",       "Fluorite Dust",            "Poudre de fluorite",         (80, 160, 200), "dustFluorite"),
    ("sulfur_dust",         "Sulfur Dust",              "Poudre de soufre",           (230, 210, 50), "dustSulfur"),
    ("baryte_dust",         "Baryte Dust",              "Poudre de baryte (BaSO₄)",   (225, 215, 200), "dustBaryte"),
    ("boron_dust",          "Boron Dust",               "Poudre de bore",             (230, 230, 240), "dustBoron"),
    ("graphite",            "Graphite",                 "Graphite",                   (40, 40, 42),   "dustGraphite"),
    ("crushed_uraninite",   "Crushed Uraninite",        "Uraninite concassée",        (70, 140, 60),  "crushedUraninite"),
    # Intermédiaires du cycle
    ("yellowcake",          "Yellowcake (U3O8)",        "Yellowcake (U₃O₈)",          (230, 200, 60), "dustYellowcake"),
    ("uo2_powder",          "Uranium Dioxide Powder",   "Poudre de dioxyde d'uranium (UO₂)", (60, 60, 60), "dustUO2"),
    ("uo2_pellet",          "UO2 Pellet",               "Pastille UO₂",               (50, 50, 55),   "pelletUO2"),
    ("mox_pellet",          "MOX Pellet",               "Pastille MOX",               (90, 60, 60),   "pelletMOX"),
    ("pu239_oxide_powder",  "Plutonium Oxide Powder",   "Poudre d'oxyde de plutonium", (150, 60, 160), "dustPlutoniumOxide"),
    ("boron_carbide_powder","Boron Carbide Powder",     "Poudre de carbure de bore (B₄C)", (30, 30, 35), "dustBoronCarbide"),
    ("vitrified_waste",     "Vitrified Fission Waste",  "Déchets de fission vitrifiés", (40, 90, 40), "wasteVitrified"),
    ("corium",              "Corium",                   "Corium",                     (255, 120, 30), "corium"),
    # Lingots & alliages
    ("zirconium_ingot",     "Zirconium Ingot",          "Lingot de zirconium",        (170, 170, 190), "ingotZirconium"),
    ("zircaloy_ingot",      "Zircaloy Ingot",           "Lingot de Zircaloy",         (160, 165, 180), "ingotZircaloy"),
    ("zircaloy_tube",       "Zircaloy Tube (empty)",    "Tube de Zircaloy vide",      (180, 185, 200), "tubeZircaloy"),
    ("steel_ingot",         "Steel Ingot",              "Lingot d'acier",             (140, 140, 150), "ingotSteel"),
    ("high_pressure_steel_ingot", "High Pressure Steel Ingot", "Lingot d'acier haute pression", (110, 115, 130), "ingotHighPressureSteel"),
    ("alloy_steel_ingot",   "Alloy Steel Ingot",        "Lingot d'acier allié",       (120, 120, 140), "ingotAlloySteel"),
    ("titanium_ingot",      "Titanium Ingot",           "Lingot de titane",           (190, 190, 200), "ingotTitanium"),
    ("inconel_ingot",       "Inconel Ingot",            "Lingot d'Inconel",           (170, 120, 90), "ingotInconel"),
    ("electrum_ingot",      "Electrum Ingot",           "Lingot d'électrum",          (230, 200, 110), "ingotElectrum"),
    ("boron_ingot",         "Boron Ingot",              "Lingot de bore",             (200, 200, 210), "ingotBoron"),
    ("copper_ingot",        "Copper Ingot",             "Lingot de cuivre",           (200, 110, 60), "ingotCopper"),
    ("silver_ingot",        "Silver Ingot",             "Lingot d'argent",            (210, 215, 225), "ingotSilver"),
    ("nickel_ingot",        "Nickel Ingot",             "Lingot de nickel",           (180, 180, 160), "ingotNickel"),
    ("tin_ingot",           "Tin Ingot",                "Lingot d'étain",             (200, 200, 210), "ingotTin"),
    ("chromium_ingot",      "Chromium Ingot",           "Lingot de chrome",           (150, 170, 190), "ingotChromium"),
    ("lead_ingot",          "Lead Ingot",               "Lingot de plomb",            (80, 84, 96),   "ingotLead"),
    ("depleted_uranium_ingot", "Depleted Uranium Ingot","Lingot d'uranium appauvri",  (60, 80, 60),   "ingotDepletedUranium"),
    ("reprocessed_uranium_ingot", "Reprocessed Uranium Ingot", "Uranium de retraitement", (70, 110, 70), "ingotReprocessedUranium"),
    # Assemblages combustibles & déchets
    ("uo2_fuel_assembly",   "UO2 Fuel Assembly",        "Assemblage combustible UO₂", (70, 70, 80),   "fuelUO2"),
    ("mox_fuel_assembly",   "MOX Fuel Assembly",        "Assemblage combustible MOX", (100, 60, 60),  "fuelMOX"),
    ("spent_fuel_hot",      "Spent Fuel Assembly (hot)","Assemblage usé (chaud)",     (200, 90, 40),  "spentFuelHot"),
    ("spent_fuel_cooled",   "Spent Fuel Assembly (cooled)","Assemblage usé (refroidi)", (120, 120, 60), "spentFuelCooled"),
    ("lead_cask_empty",     "Lead Waste Cask (empty)",  "Fût en plomb (vide)",        (90, 96, 110),  None),
    ("lead_cask_sealed",    "Lead Waste Cask (sealed)", "Fût en plomb (scellé)",      (60, 64, 76),   None),
    # Pièces mécaniques & électriques
    ("control_rod_head",    "Control Rod Head (B4C)",   "Tête de barre de contrôle (B₄C)", (30, 30, 35), None),
    ("turbine_shaft",       "Turbine Shaft",            "Arbre de turbine",           (150, 150, 160), None),
    ("bearing_high_speed",  "High-Speed Bearing",       "Roulement haute vitesse",    (170, 170, 180), None),
    ("turbine_blade_mk1",   "Turbine Blade MK1",        "Pale de turbine MK1",        (160, 160, 170), None),
    ("turbine_blade_mk2",   "Turbine Blade MK2",        "Pale de turbine MK2",        (180, 180, 190), None),
    ("turbine_blade_mk3",   "Turbine Blade MK3",        "Pale de turbine MK3",        (200, 200, 210), None),
    ("alternator_coil_copper", "Copper Alternator Coil","Bobine d'alternateur (cuivre)", (200, 110, 60), None),
    ("alternator_coil_electrum", "Electrum Alternator Coil", "Bobine d'alternateur (électrum)", (230, 200, 110), None),
    ("alternator_coil_superconductor", "Superconductor Alternator Coil", "Bobine d'alternateur (supraconductrice)", (120, 200, 230), None),
    ("transformer_winding", "Transformer Winding",      "Enroulement de transformateur", (190, 120, 60), None),
    ("ceramic_insulator",   "Ceramic Insulator",        "Isolateur céramique",        (235, 235, 230), None),
    ("filter_hepa",         "HEPA Filter Cartridge",    "Cartouche filtrante HEPA",   (220, 220, 240), None),
    ("filter_iodine",       "Iodine Filter Cartridge",  "Cartouche filtrante à l'iode", (200, 170, 220), None),
    # Outils & équipements joueur
    ("geiger_counter",      "Geiger Counter",           "Compteur Geiger",            (60, 60, 60),   None),
    ("dosimeter",           "Dosimeter",                "Dosimètre",                  (40, 80, 40),   None),
    ("reactor_wrench",      "Reactor Wrench",           "Clé d'ingénieur",            (200, 170, 60), None),
    ("engineer_manual",     "Engineer's Manual",        "Manuel de l'ingénieur",      (30, 80, 130),  None),
    ("potassium_iodide",    "Potassium Iodide Tablets", "Comprimés d'iodure de potassium", (240, 240, 240), None),
    ("hazmat_helmet",       "NRBC Helmet",              "Casque NRBC",                (230, 200, 40), None),
    ("hazmat_chestplate",   "NRBC Chestplate",          "Plastron NRBC",              (230, 200, 40), None),
    ("hazmat_leggings",     "NRBC Leggings",            "Jambières NRBC",             (230, 200, 40), None),
    ("hazmat_boots",        "NRBC Boots",               "Bottes NRBC",                (230, 200, 40), None),
    # Nébrium (matériau fictif) : minerai, poudre, lingot, outils, armure booster
    ("raw_nebrium",         "Raw Nebrium",              "Nébrium brut",               (110, 30, 35),  "rawNebrium"),
    ("nebrium_dust",        "Nebrium Dust",             "Poussière de Nébrium",       (170, 40, 40),  "dustNebrium"),
    ("nebrium_ingot",       "Nebrium Ingot",            "Lingot de Nébrium",          (200, 35, 35),  "ingotNebrium"),
    ("nebrium_pickaxe",     "Nebrium Pickaxe",          "Pioche en Nébrium",          (200, 35, 35),  None),
    ("nebrium_axe",         "Nebrium Axe",              "Hache en Nébrium",           (200, 35, 35),  None),
    ("nebrium_shovel",      "Nebrium Shovel",           "Pelle en Nébrium",           (200, 35, 35),  None),
    ("nebrium_sword",       "Nebrium Sword",            "Épée en Nébrium",            (200, 35, 35),  None),
    ("nebrium_hoe",         "Nebrium Hoe",              "Houe en Nébrium",            (200, 35, 35),  None),
    ("nebrium_helmet",      "Nebrium Helmet",           "Casque en Nébrium",          (200, 35, 35),  None),
    ("nebrium_chestplate",  "Nebrium Chestplate",       "Plastron en Nébrium",        (200, 35, 35),  None),
    ("nebrium_leggings",    "Nebrium Leggings",         "Jambières en Nébrium",       (200, 35, 35),  None),
    ("nebrium_boots",       "Nebrium Boots",            "Bottes en Nébrium",          (200, 35, 35),  None),
]

# ---------------------------------------------------------------------------
# Fluides / gaz (name, en, fr, color, gaseous, density)
# ---------------------------------------------------------------------------
FLUIDS = [
    ("uf6_natural",         "Uranium Hexafluoride (natural)", "UF₆ naturel (0,7 % U-235)", (200, 230, 120), True,  -1),
    ("uf6_enriched",        "Uranium Hexafluoride (enriched)", "UF₆ enrichi",             (180, 220, 90),  True,  -1),
    ("uf6_depleted",        "Uranium Hexafluoride (depleted)", "UF₆ appauvri",            (160, 200, 110), True,  -1),
    ("sulfuric_acid",       "Sulfuric Acid",            "Acide sulfurique (H₂SO₄)",    (230, 210, 60),  False,  1),
    ("hydrofluoric_acid",   "Hydrofluoric Acid",        "Acide fluorhydrique (HF)",     (160, 230, 230), True,  -1),
    ("tbp_solvent",         "TBP Solvent",              "Solvant TBP (PUREX)",          (200, 180, 120), False,  1),
    ("boric_acid",          "Boric Acid",               "Acide borique liquide",        (230, 240, 250), False,  1),
    ("demineralized_water", "Demineralized Water",      "Eau déminéralisée",            (60, 120, 230),  False,  1),
    ("clean_steam",         "Clean Steam",              "Vapeur propre",                (230, 240, 250), True,  -1),
    ("contaminated_steam",  "Contaminated Steam",       "Vapeur contaminée (radioactive)", (180, 230, 120), True, -1),
    ("exhaust_steam",       "Exhaust Steam",            "Vapeur détendue (sortie turbine)", (205, 210, 215), True, -1),
    ("molten_nebrium",      "Molten Nebrium",           "Nébrium fondu",                (220, 30, 30),   False, 3000),
    ("enriched_nebrium",    "Enriched Nebrium",         "Nébrium enrichi",              (255, 70, 50),   False, 3000),
    ("depleted_nebrium",    "Depleted Nebrium",         "Nébrium appauvri",             (120, 60, 45),   False, 3000),
]

# ---------------------------------------------------------------------------
# Worldgen : (block_name, veins_per_chunk, vein_size, min_y, max_y)
# ---------------------------------------------------------------------------
# Minerais qui lâchent un produit brut (sinon le bloc lui-même, à fondre) : nom -> (item, min, max)
ORE_DROPS = {
    "uranium_ore":  ("raw_uraninite", 1, 1),
    "zircon_ore":   ("raw_zircon", 1, 1),
    "lead_ore":     ("raw_lead", 1, 1),
    "fluorite_ore": ("fluorite_dust", 2, 4),
    "sulfur_ore":   ("sulfur_dust", 2, 4),
    "boron_ore":    ("boron_dust", 1, 3),
    "baryte_ore":   ("baryte_dust", 2, 4),
    "nebrium_ore":  ("raw_nebrium", 1, 1),
}

WORLDGEN = {
    "uranium_ore":  (4, 6, 5, 40),
    "zircon_ore":   (6, 8, 0, 64),
    "fluorite_ore": (6, 9, 5, 60),
    "sulfur_ore":   (5, 8, 0, 50),
    "boron_ore":    (4, 7, 10, 60),
    "copper_ore":   (6, 8, 0, 64),
    "nickel_ore":   (5, 8, 0, 50),
    "tin_ore":      (6, 8, 0, 64),
    "chromium_ore": (5, 8, 0, 50),
    "silver_ore":   (4, 8, 0, 40),
    "titanium_ore": (4, 6, 0, 48),
    "baryte_ore":   (5, 8, 10, 64),
    "lead_ore":     (8, 8, 0, 60),
    "nebrium_ore":  (6, 4, 10, 75),
}
# Minerais de l'End : remplacent la pierre de l'End (clé de config <nom>_end), modèle sur end_stone
END_ORES = {"nebrium_ore"}

# ---------------------------------------------------------------------------
# Génération Java
# ---------------------------------------------------------------------------
HEADER = "// GÉNÉRÉ par tools/gen_content.py — ne pas éditer à la main.\n"

def jname(s):
    return s.upper()

def write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(text)

def gen_java():
    # Items
    lines = [HEADER, f"package {JAVA_PKG};\n",
             "import com.newreactors.core.FuelItem;",
             "import com.newreactors.core.NRItem;",
             "import net.minecraft.item.Item;",
             "import net.minecraftforge.fml.common.registry.GameRegistry;",
             "import net.minecraftforge.oredict.OreDictionary;\n",
             "public final class ModItems {"]
    for name, *_ in ITEMS:
        lines.append(f"    public static Item {jname(name)};")
    lines.append("\n    public static void register() {")
    for name, en, fr, color, od in ITEMS:
        if name in SPECIAL_ITEMS:
            ctor = SPECIAL_ITEMS[name]
        else:
            cls = "FuelItem" if name in FUEL_ITEMS else "NRItem"
            ctor = f"new {cls}(\"{name}\")"
        lines.append(f"        {jname(name)} = register({ctor}, \"{name}\");")
        if od:
            lines.append(f"        OreDictionary.registerOre(\"{od}\", {jname(name)});")
    lines.append("    }\n")
    lines.append(f"    public static int count() {{ return {len(ITEMS)}; }}\n")
    lines.append("    private static Item register(Item item, String name) {\n"
                 "        GameRegistry.register(item.setRegistryName(\"%s\", name));\n"
                 "        return item;\n    }\n}" % MODID)
    write(os.path.join(JAVA_DIR, "ModItems.java"), "\n".join(lines) + "\n")

    # Blocs
    lines = [HEADER, f"package {JAVA_PKG};\n",
             "import com.newreactors.core.NRBlock;",
             "import com.newreactors.core.NRItemBlock;",
             "import com.newreactors.core.NROre;",
             "import net.minecraft.block.Block;",
             "import net.minecraft.block.material.Material;",
             "import net.minecraftforge.fml.common.registry.GameRegistry;",
             "import net.minecraftforge.oredict.OreDictionary;\n",
             "public final class ModBlocks {"]
    NR_BLOCKS = [b for b in BLOCKS if b[6] not in ("machine", "reactor")]
    for b in NR_BLOCKS:
        lines.append(f"    public static Block {jname(b[0])};")
    lines.append("\n    public static void register() {")
    for name, en, fr, color, hard, lvl, kind, od in NR_BLOCKS:
        if name in ORE_DROPS:
            item, lo, hi = ORE_DROPS[name]
            ctor = f"new NROre(\"{name}\", {hard}f, {lvl}, \"{MODID}:{item}\", {lo}, {hi})"
        else:
            ctor = f"new NRBlock(Material.ROCK, \"{name}\", {hard}f, {lvl})"
        lines.append(f"        {jname(name)} = register({ctor}, \"{name}\");")
        if od:
            lines.append(f"        OreDictionary.registerOre(\"{od}\", {jname(name)});")
    lines.append("    }\n")
    lines.append(f"    public static int count() {{ return {len(NR_BLOCKS)}; }}\n")
    lines.append("    private static Block register(Block block, String name) {\n"
                 "        block.setRegistryName(\"%s\", name);\n"
                 "        GameRegistry.register(block);\n"
                 "        GameRegistry.register(new NRItemBlock(block).setRegistryName(\"%s\", name));\n"
                 "        return block;\n    }\n}" % (MODID, MODID))
    write(os.path.join(JAVA_DIR, "ModBlocks.java"), "\n".join(lines) + "\n")

    # Fluides
    lines = [HEADER, f"package {JAVA_PKG};\n",
             "import com.newreactors.core.NRFluid;",
             "import net.minecraftforge.fluids.Fluid;",
             "import net.minecraftforge.fluids.FluidRegistry;\n",
             "public final class ModFluids {"]
    for name, *_ in FLUIDS:
        lines.append(f"    public static Fluid {jname(name)};")
    lines.append("\n    public static void register() {")
    for name, en, fr, color, gas, dens in FLUIDS:
        lines.append(f"        {jname(name)} = new NRFluid(\"{name}\", {str(gas).lower()}, {dens}).register();")
    lines.append("        ALL = new Fluid[] {" + ", ".join(jname(f[0]) for f in FLUIDS) + "};")
    lines.append("    }\n")
    lines.append("    /** Rempli dans register() : un tableau initialisé à la déclaration capturerait null. */")
    lines.append("    public static Fluid[] ALL;")
    lines.append("    public static int count() { return ALL.length; }\n}")
    write(os.path.join(JAVA_DIR, "ModFluids.java"), "\n".join(lines) + "\n")

    # Worldgen
    lines = [HEADER, f"package {JAVA_PKG};\n",
             "import com.newreactors.init.ModBlocks;",
             "import net.minecraft.util.math.BlockPos;",
             "import net.minecraft.world.World;",
             "import net.minecraft.world.chunk.IChunkGenerator;",
             "import net.minecraft.world.chunk.IChunkProvider;",
                          "import net.minecraft.world.gen.feature.WorldGenMinable;",
             "import net.minecraftforge.fml.common.IWorldGenerator;",
             "import java.util.Random;\n",
             "public final class ModWorldGen implements IWorldGenerator {",
             "    @Override",
             "    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {",
             "        int dim = world.provider.getDimension();",
             "        // Surface : minerais dans la pierre ; End : minerais dans la pierre de l'End",
             "        if (dim != 0 && dim != 1) return;"]
    for name, (count, size, miny, maxy) in WORLDGEN.items():
        end = name in END_ORES
        key = name + "_end" if end else name
        lines.append(f"        if (dim == {1 if end else 0}) {{ int[] p = com.newreactors.core.NRConfig.oreParams(\"{key}\");")
        lines.append(
            f"        for (int i = 0; i < p[0]; i++) {{\n"
            f"            int x = chunkX * 16 + 8 + random.nextInt(16); // +8 : évite de charger les chunks voisins\n"
            f"            int y = p[2] + random.nextInt(Math.max(1, p[3] - p[2]));\n"
            f"            int z = chunkZ * 16 + 8 + random.nextInt(16);\n"
            f"            new WorldGenMinable(ModBlocks.{jname(name)}.getDefaultState(), p[1]"
            + (", net.minecraft.block.state.pattern.BlockMatcher.forBlock(net.minecraft.init.Blocks.END_STONE)" if end else "")
            + ").generate(world, random, new BlockPos(x, y, z));\n"
            f"        }} }}")
    lines.append("    }\n}")
    write(os.path.join(JAVA_DIR, "ModWorldGen.java"), "\n".join(lines) + "\n")

def gen_assets():
    # Lang
    en = {}
    fr = {}
    for name, en_n, fr_n, *_ in ITEMS:
        en[f"item.{MODID}.{name}.name"] = en_n
        fr[f"item.{MODID}.{name}.name"] = fr_n
    for b in BLOCKS:
        en[f"tile.{MODID}.{b[0]}.name"] = b[1]
        fr[f"tile.{MODID}.{b[0]}.name"] = b[2]
    for f_ in FLUIDS:
        en[f"fluid.{f_[0]}"] = f_[1]
        fr[f"fluid.{f_[0]}"] = f_[2]
    en.update({
        "gui.newreactors.reactor": "Reactor %s",
        "gui.newreactors.heat": "Heat: %s %%",
        "gui.newreactors.rods": "Rods: %s %%",
        "gui.newreactors.output": "Output: %s RF/t",
        "gui.newreactors.status.valid": "Structure: OK",
        "gui.newreactors.status.invalid": "Structure: INVALID",
        "gui.newreactors.status.contained": "CORIUM RETAINED",
        "gui.newreactors.scram": "SCRAM",
        "gui.newreactors.reset": "Reset",
        "gui.newreactors.rod_minus": "-10 %%",
        "gui.newreactors.rod_plus": "+10 %%",
        "gui.newreactors.face.any": "All",
        "gui.newreactors.face.down": "Bot",
        "gui.newreactors.face.up": "Top",
        "gui.newreactors.face.north": "N",
        "gui.newreactors.face.south": "S",
        "gui.newreactors.face.west": "W",
        "gui.newreactors.face.east": "E",
        "gui.newreactors.face_coolant": "Water: %s",
        "gui.newreactors.face_boron": "Boron: %s",
        "gui.newreactors.face_steam": "Steam: %s",
        "gui.newreactors.boron": "Boron: %s mB",
        "gui.newreactors.face_in": "In: %s",
        "gui.newreactors.face_out": "Out: %s",
        "gui.newreactors.face_in_short": "In: %s",
        "gui.newreactors.face_out_short": "Out: %s",
        "gui.newreactors.face_in.tip": "Input face (fluids + input slot): %s",
        "gui.newreactors.face_out.tip": "Output face (fluids + output slots): %s",
        "gui.newreactors.state.0": "Off",
        "gui.newreactors.state.1": "Active",
        "gui.newreactors.state.2": "Waiting",
        "gui.newreactors.state.3": "Blocked",
        "gui.newreactors.io.input": "Input",
        "gui.newreactors.io.outputs": "Outputs",
        "gui.newreactors.progress": "Progress",
        "gui.newreactors.fuel": "Fuel",
        "gui.newreactors.equipment": "Equipment",
        "gui.newreactors.scr.state": "State",
        "gui.newreactors.scr.energy": "Energy",
        "gui.newreactors.scr.cycle": "Cycle",
        "gui.newreactors.scr.tbp": "TBP/cycle",
        "gui.newreactors.scr.acid": "Acid/cycle",
        "gui.newreactors.scr.hf": "HF/cycle",
        "gui.newreactors.scr.enrich": "Max U-235",
        "gui.newreactors.scr.burnup": "Burnup GWd/t",
        "gui.newreactors.empty": "Empty",
        "gui.newreactors.na": "Unavailable (MK3 only)",
        "gui.newreactors.scram.tip": "Emergency shutdown: all rods inserted",
        "gui.newreactors.reset.tip": "Re-arm after SCRAM (allowed while hot: meltdown risk)",
        "gui.newreactors.rods.tip": "Control rods -/+ 10 %%",
        "gui.newreactors.face_coolant.tip": "Demineralized water input face: %s",
        "gui.newreactors.face_boron.tip": "Boric acid input face: %s",
        "gui.newreactors.face_steam.tip": "Steam output face: %s",
        "gui.newreactors.tg.run": "Reactor",
        "gui.newreactors.tg.primary": "Pump I",
        "gui.newreactors.tg.secondary": "Pump II",
        "gui.newreactors.tg.pressurizer": "Pressur.",
        "gui.newreactors.tg.run.tip": "Off: no production, no fuel burnup",
        "gui.newreactors.tg.primary.tip": "Off: no water cooling",
        "gui.newreactors.tg.secondary.tip": "Off: steam is no longer sent to the turbine",
        "gui.newreactors.tg.pressurizer.tip": "Off: water cooling halved, 70 bar",
        "gui.newreactors.r.output": "Output",
        "gui.newreactors.r.keff": "k_eff",
        "gui.newreactors.r.power": "P th",
        "gui.newreactors.r.temp": "Temp.",
        "gui.newreactors.r.pressure": "Press.",
        "tooltip.newreactors.steel_no_nebrium": "Steel: refuses Nebrium (corrodes)",
        "tooltip.newreactors.nebrium_pipe": "Carries every fluid, Nebrium included",
        "tooltip.newreactors.tank.empty": "Empty (capacity %s mB)",
        "tooltip.newreactors.tank.content": "%s: %s / %s mB",
        "tooltip.newreactors.tank.output": "Outputs bottom first (top for gases), then sides to pipes and machines; redstone closes it",
        "tooltip.newreactors.tank.nebrium_ok": "Holds every fluid, Nebrium included",
        "msg.newreactors.tank_empty": "Tank empty (capacity %s mB)",
        "msg.newreactors.tank_content": "Tank: %s, %s / %s mB",
        "gui.newreactors.r.boost": "Boost",
        "gui.newreactors.r.boost.title": "Nebrium boost (MK3)",
        "gui.newreactors.r.boost.no_port.1": "No Nebrium port in the casing:",
        "gui.newreactors.r.boost.no_port.2": "swap a casing block for a Nebrium port.",
        "gui.newreactors.r.boost.empty.1": "Pipe Enriched Nebrium into the port",
        "gui.newreactors.r.boost.empty.2": "(pipe from the MK3 centrifuge output).",
        "gui.newreactors.r.boost.full.1": "Depleted tank full: boost stopped.",
        "gui.newreactors.r.boost.full.2": "Pipe/tank next to the port (to the mixer).",
        "gui.newreactors.r.boost.idle.1": "Nebrium loaded: the boost applies",
        "gui.newreactors.r.boost.idle.2": "once the reactor produces power.",
        "gui.newreactors.r.boost.active.1": "Output multiplied: more heat,",
        "gui.newreactors.r.boost.active.2": "more water/steam and faster fuel wear.",
        "gui.newreactors.r.purity": "Purity",
        "gui.newreactors.r.enrich": "U-235",
        "gui.newreactors.r.burnup": "GWd/t",
        "gui.newreactors.r.dose": "mSv/h",
        "gui.newreactors.r.boron": "Boron",
        "msg.newreactors.geiger": "Radiation: %s mSv/h (main source: %s)",
        "msg.newreactors.irradiated": "Radiation sickness: %s mSv accumulated, %s mSv/h, main source: %s. Hazmat suit %s/4, HEPA: %s.",
        "msg.newreactors.source_zone": "contamination zone",
        "msg.newreactors.source_none": "none",
        "msg.newreactors.source_fallout": "fallout (contaminated ground)",
        "msg.newreactors.hepa_on": "active",
        "msg.newreactors.hepa_off": "none",
        "msg.newreactors.dosimeter": "Accumulated dose: %s mSv (below the nausea threshold in %s min without exposure)",
        "msg.newreactors.sick_status": "Radiation sickness: %s mSv | %s mSv/h (%s) | better in ~%s min",
        "subtitles.newreactors.item.geiger.click": "Geiger counter clicks",
        "subtitles.newreactors.block.reactor.alarm": "Reactor alarm",
        "subtitles.newreactors.block.turbine.run": "Turbine spins",
        "subtitles.newreactors.block.crusher.run": "Crusher grinds",
        "msg.newreactors.iodine": "Iodine protection active for 20 min",
        "msg.newreactors.alert_warning": "\u00a7eReactor at %s, %s, %s: heat above 50 %%.",
        "msg.newreactors.condenser_cooling": "Condenser cooling: %s tower blocks, %s water sources, capacity %s mB steam/t, piped water %s mB",
        "msg.newreactors.condenser_steam": "Condenser steam: offered %s mB, condensed %s mB (last second), demineralized water in tank %s mB",
        "msg.newreactors.turbine_status": "Turbine: steam %s / %s mB, output %s RF/t, steam to condenser %s mB",
        "msg.newreactors.port_linked": "Port linked to the controller at %s, %s, %s",
        "msg.newreactors.port_unlinked": "Port not linked: reactor structure incomplete",
        "msg.newreactors.aux_unlinked": "No reactor controller next to this block",
        "msg.newreactors.fluid_refused": "%s not accepted here (wrong fluid or tank full)",
        "msg.newreactors.boron_mk3_only": "Boric acid: MK3 reactor only",
        "msg.newreactors.power_port": "Power port output: %s RF/t",
        "gui.newreactors.info.steam_tank": "Steam",
        "gui.newreactors.info.load": "Turbine load",
        "gui.newreactors.info.cooling_water": "Cooling water",
        "gui.newreactors.info.condensate": "Condensate",
        "gui.newreactors.info.efficiency": "Efficiency",
        "gui.newreactors.info.tier": "Tier",
        "gui.newreactors.info.steam_flow": "Flow",
        "gui.newreactors.info.output": "Output",
        "gui.newreactors.info.to_condenser": "To condenser",
        "gui.newreactors.info.reactor": "Reactor",
        "gui.newreactors.info.linked": "linked",
        "gui.newreactors.info.not_linked": "none",
        "gui.newreactors.info.towers": "Tower blocks",
        "gui.newreactors.info.sources": "Water sources",
        "gui.newreactors.info.capacity": "Capacity",
        "gui.newreactors.info.steam_in": "Steam in",
        "gui.newreactors.info.condensed": "Condensed",
        "gui.newreactors.info.role": "Role",
        "gui.newreactors.info.alternator": "Alternator",
        "gui.newreactors.info.substation": "Substation",
        "gui.newreactors.info.coil": "Coil",
        "gui.newreactors.info.coil_0": "Copper",
        "gui.newreactors.info.coil_1": "Electrum",
        "gui.newreactors.info.coil_2": "Superconductor",
        "gui.newreactors.info.input": "Input",
        "gui.newreactors.info.losses": "Losses",
        "gui.newreactors.info.pressure": "Pressure",
        "gui.newreactors.info.heat": "Core heat",
        "gui.newreactors.info.corium": "Corium",
        "gui.newreactors.info.nominal": "Nominal",
        "gui.newreactors.info.regulation": "Regulation",
        "gui.newreactors.info.on": "on",
        "gui.newreactors.info.off": "off",
        "gui.newreactors.info.core_temp": "Core temp.",
        "gui.newreactors.info.steam_out": "Steam out",
        "gui.newreactors.info.reactor_invalid": "Reactor structure invalid",
        "gui.newreactors.info.pressurizer_off": "Pressurizer off: primary boils",
        "gui.newreactors.info.pressure_high": "Pressure too high!",
        "gui.newreactors.info.pressure_regulated": "Pressure regulated",
        "gui.newreactors.info.separator_idle": "Idle: reactor not producing",
        "gui.newreactors.info.separator_full": "Full: steam not taken",
        "gui.newreactors.info.corium_retained": "Corium retained: empty the core catcher",
        "gui.newreactors.info.catcher_ready": "Ready: no corium",
        "gui.newreactors.info.boiler_water": "Water",
        "gui.newreactors.info.boiler_steam": "Steam",
        "gui.newreactors.info.boiler_burn": "Fire",
        "gui.newreactors.info.boiler_running": "Boiling %d mB/t",
        "gui.newreactors.info.boiler_no_water": "Needs water",
        "gui.newreactors.info.boiler_steam_full": "Steam full",
        "gui.newreactors.info.boiler_no_fuel": "Needs fuel",
        "gui.newreactors.info.boost": "Boost",
        "gui.newreactors.info.enriched": "Enriched",
        "gui.newreactors.info.depleted": "Depleted",
        "gui.newreactors.info.nebrium_rate": "Use",
        "gui.newreactors.info.nebrium_mk3_only": "MK3 reactor only",
        "gui.newreactors.info.nebrium_empty": "No enriched Nebrium",
        "gui.newreactors.info.nebrium_full": "Depleted tank full: drain it",
        "gui.newreactors.info.nebrium_idle": "Reactor not producing",
        "gui.newreactors.info.nebrium_active": "Boost active: x%s",
        "tooltip.newreactors.nebrium_armor": "Nebrium booster: %s",
        "tooltip.newreactors.nebrium_set": "Full set (%s/4): Haste II, Fire Resistance, Resistance I",
        "tooltip.newreactors.nebrium_tool": "Nebrium: harvest level 4, very fast",
        "tooltip.newreactors.nebrium_sword": "Nebrium: sets the target on fire",
        "effect.newreactors.night_vision": "Night Vision",
        "effect.newreactors.strength": "Strength I",
        "effect.newreactors.speed": "Speed I",
        "effect.newreactors.jump": "Jump Boost I",
        "msg.newreactors.nebrium_mk3_only": "Nebrium: MK3 reactor only",
        "gui.newreactors.info.fresh": "New fuel",
        "gui.newreactors.info.spent": "Spent fuel",
        "gui.newreactors.fuel_port.hint_in": "New UO2 / MOX only",
        "gui.newreactors.fuel_port.hint_out": "Spent + corium pushed out",
        "gui.newreactors.extractor.whitelist": "Whitelist",
        "gui.newreactors.extractor.blacklist": "Blacklist",
        "gui.newreactors.extractor.mode": "Filter",
        "gui.newreactors.extractor.only": "Only",
        "gui.newreactors.extractor.except": "All except",
        "gui.newreactors.extractor.front": "Pulls from",
        "gui.newreactors.extractor.moved": "Moved",
        "gui.newreactors.info.heaters": "Heaters",
        "gui.newreactors.info.pressurizer_unpowered": "No power: regulation lost",
        "gui.newreactors.info.corium_extractable": "Cooled: corium can be removed",
        "gui.newreactors.info.corium_cooling": "Cool the core below %d %%",
        "gui.newreactors.info.running": "Running",
        "gui.newreactors.info.turbine_idle": "Idle: no steam",
        "gui.newreactors.info.turbine_blocked": "Steam but no RF output",
        "gui.newreactors.info.turbine_no_condenser": "No condenser: 50 %% yield",
        "gui.newreactors.info.condenser_idle": "Idle: no steam from a turbine",
        "gui.newreactors.info.condenser_saturated": "Saturated: add towers or water",
        "gui.newreactors.info.power_idle": "Idle: nothing coming in",
        "gui.newreactors.info.power_blocked": "Output blocked: check the next link",
        "gui.newreactors.battery.energy": "Stored energy",
        "gui.newreactors.battery.charge": "Charge",
        "gui.newreactors.battery.in": "Input",
        "gui.newreactors.battery.out": "Output",
        "gui.newreactors.battery.infinite": "Unlimited",
        "gui.newreactors.battery.full_in": "Full in %s",
        "gui.newreactors.battery.empty_in": "Empty in %s",
        "gui.newreactors.battery.idle": "Idle: nothing flowing",
        "gui.newreactors.battery.no_source": "Empty: no power source",
        "msg.newreactors.alert_damage": "\u00a7cReactor at %s, %s, %s: fuel cladding damaged (heat above 80 %%), output halved!",
        "gui.newreactors.energy": "Energy: %s / %s RF",
        "gui.newreactors.tank_in": "In",
        "gui.newreactors.tank_out": "Out",
        "gui.newreactors.tank_tails": "Tails",
        "gui.newreactors.machine.crusher": "Crusher",
        "gui.newreactors.machine.leacher": "Leaching Unit",
        "gui.newreactors.machine.converter": "UF6 Conversion Unit",
        "gui.newreactors.machine.centrifuge": "Centrifuge",
        "gui.newreactors.machine.sinter": "Sintering Furnace",
        "gui.newreactors.machine.pool": "Cooling Pool",
        "gui.newreactors.machine.purex": "PUREX Plant",
        "gui.newreactors.machine.distiller": "Distiller",
        "gui.newreactors.machine.mixer": "Chemical Mixer",
        "gui.newreactors.machine.foundry": "Induction Foundry",
        "tooltip.newreactors.enrichment": "Enrichment: %s %% U-235",
        "tooltip.newreactors.purity": "Purity: %s %%",
        "tooltip.newreactors.burnup": "Burnup: %s GWd/t",
        "gui.newreactors.manual.contents": "Contents",
        "gui.newreactors.manual.crafting": "Crafting",
        "gui.newreactors.manual.smelting": "Furnace",
        "gui.newreactors.manual.norecipe": "No recipe (machine product or drop)",
        "gui.newreactors.manual.hint": "Click an item to see its recipe. Backspace: back",
        "gui.newreactors.manual.missing": "Manual file not found",
        "msg.newreactors.manual_given": "You received the Engineer's Manual.",
    })
    fr.update({
        "gui.newreactors.reactor": "Réacteur %s",
        "gui.newreactors.heat": "Chaleur : %s %%",
        "gui.newreactors.rods": "Barres : %s %%",
        "gui.newreactors.output": "Sortie : %s RF/t",
        "gui.newreactors.status.valid": "Structure : OK",
        "gui.newreactors.status.invalid": "Structure : INVALIDE",
        "gui.newreactors.status.contained": "CORIUM RETENU",
        "gui.newreactors.scram": "SCRAM",
        "gui.newreactors.reset": "Réarmer",
        "gui.newreactors.rod_minus": "-10 %%",
        "gui.newreactors.rod_plus": "+10 %%",
        "gui.newreactors.face.any": "Tous",
        "gui.newreactors.face.down": "Bas",
        "gui.newreactors.face.up": "Haut",
        "gui.newreactors.face.north": "N",
        "gui.newreactors.face.south": "S",
        "gui.newreactors.face.west": "O",
        "gui.newreactors.face.east": "E",
        "gui.newreactors.face_coolant": "Eau : %s",
        "gui.newreactors.face_boron": "Bore : %s",
        "gui.newreactors.face_steam": "Vap : %s",
        "gui.newreactors.boron": "Bore : %s mB",
        "gui.newreactors.face_in": "Entrée : %s",
        "gui.newreactors.face_out": "Sortie : %s",
        "gui.newreactors.face_in_short": "E : %s",
        "gui.newreactors.face_out_short": "S : %s",
        "gui.newreactors.face_in.tip": "Face d'entrée (fluides + slot d'entrée) : %s",
        "gui.newreactors.face_out.tip": "Face de sortie (fluides + slots de sortie) : %s",
        "gui.newreactors.state.0": "Arrêt",
        "gui.newreactors.state.1": "Actif",
        "gui.newreactors.state.2": "Attente",
        "gui.newreactors.state.3": "Bloqué",
        "gui.newreactors.io.input": "Entrée",
        "gui.newreactors.io.outputs": "Sorties",
        "gui.newreactors.progress": "Progression",
        "gui.newreactors.fuel": "Combustible",
        "gui.newreactors.equipment": "Équipements",
        "gui.newreactors.scr.state": "État",
        "gui.newreactors.scr.energy": "Énergie",
        "gui.newreactors.scr.cycle": "Cycle",
        "gui.newreactors.scr.tbp": "TBP/cycle",
        "gui.newreactors.scr.acid": "Acide/cycle",
        "gui.newreactors.scr.hf": "HF/cycle",
        "gui.newreactors.scr.enrich": "U-235 max",
        "gui.newreactors.scr.burnup": "Burnup GWj/t",
        "gui.newreactors.empty": "Vide",
        "gui.newreactors.na": "Indisponible (MK3 uniquement)",
        "gui.newreactors.scram.tip": "Arrêt d'urgence : toutes les barres insérées",
        "gui.newreactors.reset.tip": "Réarmer après SCRAM (possible à chaud : risque de fusion)",
        "gui.newreactors.rods.tip": "Barres de contrôle -/+ 10 %%",
        "gui.newreactors.face_coolant.tip": "Face d'entrée eau déminéralisée : %s",
        "gui.newreactors.face_boron.tip": "Face d'entrée acide borique : %s",
        "gui.newreactors.face_steam.tip": "Face de sortie vapeur : %s",
        "gui.newreactors.tg.run": "Réacteur",
        "gui.newreactors.tg.primary": "Pompe I",
        "gui.newreactors.tg.secondary": "Pompe II",
        "gui.newreactors.tg.pressurizer": "Pressur.",
        "gui.newreactors.tg.run.tip": "Arrêt : plus de production ni d'usure du combustible",
        "gui.newreactors.tg.primary.tip": "Coupée : plus de refroidissement par l'eau",
        "gui.newreactors.tg.secondary.tip": "Coupée : la vapeur n'est plus envoyée à la turbine",
        "gui.newreactors.tg.pressurizer.tip": "Coupé : refroidissement par l'eau ÷2, 70 bar",
        "gui.newreactors.r.output": "Sortie",
        "gui.newreactors.r.keff": "k_eff",
        "gui.newreactors.r.power": "P th",
        "gui.newreactors.r.temp": "Temp.",
        "gui.newreactors.r.pressure": "Press.",
        "tooltip.newreactors.steel_no_nebrium": "Acier : refuse le Nébrium (corrosion)",
        "tooltip.newreactors.nebrium_pipe": "Transporte tous les fluides, Nébrium compris",
        "tooltip.newreactors.tank.empty": "Vide (capacité %s mB)",
        "tooltip.newreactors.tank.content": "%s : %s / %s mB",
        "tooltip.newreactors.tank.output": "Sortie par le fond (dessus pour un gaz), puis côtés vers tuyaux et machines ; redstone = fermée",
        "tooltip.newreactors.tank.nebrium_ok": "Contient tous les fluides, Nébrium compris",
        "msg.newreactors.tank_empty": "Réservoir vide (capacité %s mB)",
        "msg.newreactors.tank_content": "Réservoir : %s, %s / %s mB",
        "gui.newreactors.r.boost": "Boost",
        "gui.newreactors.r.boost.title": "Boost Nébrium (MK3)",
        "gui.newreactors.r.boost.no_port.1": "Aucun port Nébrium dans la coque :",
        "gui.newreactors.r.boost.no_port.2": "remplace un bloc de coque par un port Nébrium.",
        "gui.newreactors.r.boost.empty.1": "Envoie du Nébrium enrichi dans le port",
        "gui.newreactors.r.boost.empty.2": "(tuyau depuis la sortie de la centrifugeuse MK3).",
        "gui.newreactors.r.boost.full.1": "Appauvri plein : boost arrêté.",
        "gui.newreactors.r.boost.full.2": "Tuyau/réservoir collé au port (vers le mélangeur).",
        "gui.newreactors.r.boost.idle.1": "Nébrium chargé : le boost s'applique",
        "gui.newreactors.r.boost.idle.2": "dès que le réacteur produit.",
        "gui.newreactors.r.boost.active.1": "Production multipliée : plus de chaleur,",
        "gui.newreactors.r.boost.active.2": "d'eau/vapeur et d'usure du combustible.",
        "gui.newreactors.r.purity": "Pureté",
        "gui.newreactors.r.enrich": "U-235",
        "gui.newreactors.r.burnup": "GWj/t",
        "gui.newreactors.r.dose": "mSv/h",
        "gui.newreactors.r.boron": "Bore",
        "msg.newreactors.geiger": "Rayonnement : %s mSv/h (source principale : %s)",
        "msg.newreactors.irradiated": "Mal des rayons : %s mSv cumulés, %s mSv/h, source principale : %s. Tenue NRBC %s/4, HEPA : %s.",
        "msg.newreactors.source_zone": "zone de contamination",
        "msg.newreactors.source_none": "aucune",
        "msg.newreactors.source_fallout": "retombées (sol contaminé)",
        "msg.newreactors.hepa_on": "active",
        "msg.newreactors.hepa_off": "aucune",
        "msg.newreactors.dosimeter": "Dose cumulée : %s mSv (sous le seuil des nausées dans %s min sans exposition)",
        "msg.newreactors.sick_status": "Mal des rayons : %s mSv | %s mSv/h (%s) | fini dans ~%s min",
        "subtitles.newreactors.item.geiger.click": "Crépitement du compteur Geiger",
        "subtitles.newreactors.block.reactor.alarm": "Alarme du réacteur",
        "subtitles.newreactors.block.turbine.run": "Turbine en rotation",
        "subtitles.newreactors.block.crusher.run": "Concasseur en marche",
        "msg.newreactors.iodine": "Protection à l'iode active pendant 20 min",
        "msg.newreactors.alert_warning": "\u00a7eRéacteur en %s, %s, %s : chaleur au-dessus de 50 %%.",
        "msg.newreactors.condenser_cooling": "Condenseur, refroidissement : %s blocs de tour, %s sources d'eau, capacité %s mB de vapeur/t, eau en tuyau %s mB",
        "msg.newreactors.condenser_steam": "Condenseur, vapeur : offerte %s mB, condensée %s mB (dernière seconde), eau déminéralisée en réservoir %s mB",
        "msg.newreactors.turbine_status": "Turbine : vapeur %s / %s mB, sortie %s RF/t, vapeur envoyée au condenseur %s mB",
        "msg.newreactors.port_linked": "Port relié au contrôleur en %s, %s, %s",
        "msg.newreactors.port_unlinked": "Port non relié : structure du réacteur incomplète",
        "msg.newreactors.aux_unlinked": "Aucun contrôleur de réacteur à côté de ce bloc",
        "msg.newreactors.fluid_refused": "%s refusé ici (mauvais fluide ou réservoir plein)",
        "msg.newreactors.boron_mk3_only": "Acide borique : réacteur MK3 uniquement",
        "msg.newreactors.power_port": "Sortie du port électrique : %s RF/t",
        "gui.newreactors.info.steam_tank": "Vapeur",
        "gui.newreactors.info.load": "Charge turbine",
        "gui.newreactors.info.cooling_water": "Eau de refroidissement",
        "gui.newreactors.info.condensate": "Condensat",
        "gui.newreactors.info.efficiency": "Rendement",
        "gui.newreactors.info.tier": "Palier",
        "gui.newreactors.info.steam_flow": "Débit",
        "gui.newreactors.info.output": "Sortie",
        "gui.newreactors.info.to_condenser": "Au condenseur",
        "gui.newreactors.info.reactor": "Réacteur",
        "gui.newreactors.info.linked": "relié",
        "gui.newreactors.info.not_linked": "aucun",
        "gui.newreactors.info.towers": "Blocs de tour",
        "gui.newreactors.info.sources": "Sources d'eau",
        "gui.newreactors.info.capacity": "Capacité",
        "gui.newreactors.info.steam_in": "Vapeur reçue",
        "gui.newreactors.info.condensed": "Condensée",
        "gui.newreactors.info.role": "Rôle",
        "gui.newreactors.info.alternator": "Alternateur",
        "gui.newreactors.info.substation": "Sous-station",
        "gui.newreactors.info.coil": "Bobine",
        "gui.newreactors.info.coil_0": "Cuivre",
        "gui.newreactors.info.coil_1": "Électrum",
        "gui.newreactors.info.coil_2": "Supraconducteur",
        "gui.newreactors.info.input": "Entrée",
        "gui.newreactors.info.losses": "Pertes",
        "gui.newreactors.info.pressure": "Pression",
        "gui.newreactors.info.heat": "Chaleur cœur",
        "gui.newreactors.info.corium": "Corium",
        "gui.newreactors.info.nominal": "Nominale",
        "gui.newreactors.info.regulation": "Régulation",
        "gui.newreactors.info.on": "active",
        "gui.newreactors.info.off": "coupée",
        "gui.newreactors.info.core_temp": "Temp. cœur",
        "gui.newreactors.info.steam_out": "Vapeur sortie",
        "gui.newreactors.info.reactor_invalid": "Structure du réacteur invalide",
        "gui.newreactors.info.pressurizer_off": "Pressuriseur coupé : le primaire bout",
        "gui.newreactors.info.pressure_high": "Pression trop haute !",
        "gui.newreactors.info.pressure_regulated": "Pression régulée",
        "gui.newreactors.info.separator_idle": "Arrêt : le réacteur ne produit pas",
        "gui.newreactors.info.separator_full": "Plein : vapeur non reprise",
        "gui.newreactors.info.corium_retained": "Corium retenu : vider le core catcher",
        "gui.newreactors.info.catcher_ready": "Prêt : aucun corium",
        "gui.newreactors.info.boiler_water": "Eau",
        "gui.newreactors.info.boiler_steam": "Vapeur",
        "gui.newreactors.info.boiler_burn": "Feu",
        "gui.newreactors.info.boiler_running": "Chauffe %d mB/t",
        "gui.newreactors.info.boiler_no_water": "Manque d'eau",
        "gui.newreactors.info.boiler_steam_full": "Vapeur pleine",
        "gui.newreactors.info.boiler_no_fuel": "Sans combustible",
        "gui.newreactors.info.boost": "Boost",
        "gui.newreactors.info.enriched": "Enrichi",
        "gui.newreactors.info.depleted": "Appauvri",
        "gui.newreactors.info.nebrium_rate": "Conso.",
        "gui.newreactors.info.nebrium_mk3_only": "Réacteur MK3 uniquement",
        "gui.newreactors.info.nebrium_empty": "Pas de Nébrium enrichi",
        "gui.newreactors.info.nebrium_full": "Appauvri plein : vidangez-le",
        "gui.newreactors.info.nebrium_idle": "Réacteur à l'arrêt",
        "gui.newreactors.info.nebrium_active": "Boost actif : x%s",
        "tooltip.newreactors.nebrium_armor": "Booster Nébrium : %s",
        "tooltip.newreactors.nebrium_set": "Set complet (%s/4) : Célérité II, Résistance au feu, Résistance I",
        "tooltip.newreactors.nebrium_tool": "Nébrium : niveau de minage 4, très rapide",
        "tooltip.newreactors.nebrium_sword": "Nébrium : enflamme la cible",
        "effect.newreactors.night_vision": "Vision nocturne",
        "effect.newreactors.strength": "Force I",
        "effect.newreactors.speed": "Vitesse I",
        "effect.newreactors.jump": "Saut amélioré I",
        "msg.newreactors.nebrium_mk3_only": "Nébrium : réacteur MK3 uniquement",
        "gui.newreactors.info.fresh": "Neufs",
        "gui.newreactors.info.spent": "Usés",
        "gui.newreactors.fuel_port.hint_in": "UO2 / MOX neufs seulement",
        "gui.newreactors.fuel_port.hint_out": "Usés + corium éjectés",
        "gui.newreactors.extractor.whitelist": "Liste blanche",
        "gui.newreactors.extractor.blacklist": "Liste noire",
        "gui.newreactors.extractor.mode": "Filtre",
        "gui.newreactors.extractor.only": "Seulement",
        "gui.newreactors.extractor.except": "Tout sauf",
        "gui.newreactors.extractor.front": "Tire de",
        "gui.newreactors.extractor.moved": "Déplacés",
        "gui.newreactors.info.heaters": "Résistances",
        "gui.newreactors.info.pressurizer_unpowered": "Sans courant : régulation perdue",
        "gui.newreactors.info.corium_extractable": "Refroidi : corium récupérable",
        "gui.newreactors.info.corium_cooling": "Refroidir le cœur sous %d %%",
        "gui.newreactors.info.running": "En marche",
        "gui.newreactors.info.turbine_idle": "À l'arrêt : pas de vapeur",
        "gui.newreactors.info.turbine_blocked": "Vapeur mais aucun RF",
        "gui.newreactors.info.turbine_no_condenser": "Sans condenseur : rendement 50 %%",
        "gui.newreactors.info.condenser_idle": "À l'arrêt : aucune vapeur de turbine",
        "gui.newreactors.info.condenser_saturated": "Saturé : ajoute des tours ou de l'eau",
        "gui.newreactors.info.power_idle": "À l'arrêt : rien n'arrive",
        "gui.newreactors.info.power_blocked": "Sortie bloquée : vérifie le maillon suivant",
        "gui.newreactors.battery.energy": "Énergie stockée",
        "gui.newreactors.battery.charge": "Charge",
        "gui.newreactors.battery.in": "Entrée",
        "gui.newreactors.battery.out": "Sortie",
        "gui.newreactors.battery.infinite": "Illimitée",
        "gui.newreactors.battery.full_in": "Pleine dans %s",
        "gui.newreactors.battery.empty_in": "Vide dans %s",
        "gui.newreactors.battery.idle": "En attente : rien ne passe",
        "gui.newreactors.battery.no_source": "Vide : aucune source",
        "msg.newreactors.alert_damage": "\u00a7cRéacteur en %s, %s, %s : gaines endommagées (chaleur au-dessus de 80 %%), sortie divisée par deux !",
        "gui.newreactors.energy": "Énergie : %s / %s RF",
        "gui.newreactors.tank_in": "Entrée",
        "gui.newreactors.tank_out": "Sortie",
        "gui.newreactors.tank_tails": "Queues",
        "gui.newreactors.machine.crusher": "Concasseur",
        "gui.newreactors.machine.leacher": "Unité de lixiviation",
        "gui.newreactors.machine.converter": "Unité de conversion UF₆",
        "gui.newreactors.machine.centrifuge": "Centrifugeuse",
        "gui.newreactors.machine.sinter": "Four de frittage",
        "gui.newreactors.machine.pool": "Piscine de refroidissement",
        "gui.newreactors.machine.purex": "Usine PUREX",
        "gui.newreactors.machine.distiller": "Distillateur",
        "gui.newreactors.machine.mixer": "Mélangeur chimique",
        "gui.newreactors.machine.foundry": "Fonderie à induction",
        "tooltip.newreactors.enrichment": "Enrichissement : %s %% U-235",
        "tooltip.newreactors.purity": "Pureté : %s %%",
        "tooltip.newreactors.burnup": "Burnup : %s GWj/t",
        "gui.newreactors.manual.contents": "Sommaire",
        "gui.newreactors.manual.crafting": "Établi",
        "gui.newreactors.manual.smelting": "Four",
        "gui.newreactors.manual.norecipe": "Pas de recette (produit de machine ou drop)",
        "gui.newreactors.manual.hint": "Clic sur un item : sa recette. Retour arrière : page précédente",
        "gui.newreactors.manual.missing": "Fichier du manuel introuvable",
        "msg.newreactors.manual_given": "Tu as reçu le Manuel de l'ingénieur.",
    })
    # Seaux de fluide (créés par init/ModFluidBlocks.java)
    for f_ in FLUIDS:
        name, en_n, fr_n, color = f_[0], f_[1], f_[2], f_[3]
        en[f"item.{MODID}.{name}_bucket.name"] = f"{en_n} Bucket"
        fr[f"item.{MODID}.{name}_bucket.name"] = f"Seau {fr_n}"
        write(os.path.join(RES, f"models/item/{name}_bucket.json"), json.dumps(
            {"parent": "item/generated", "textures": {"layer0": f"{MODID}:items/{name}_bucket"}}, indent=2))
    # Fichiers lang écrits après les seaux, sinon leurs noms manquent
    # 1.10.2 : noms de fichiers lang en casse mixte (en_US, fr_FR) ; minuscules seulement à partir de 1.11
    en["itemGroup.newreactors"] = "New Reactors"
    fr["itemGroup.newreactors"] = "Nouveaux réacteurs"
    write(os.path.join(RES, "lang/en_US.lang"),
          "\n".join(f"{k}={v}" for k, v in sorted(en.items())) + "\n")
    write(os.path.join(RES, "lang/fr_FR.lang"),
          "\n".join(f"{k}={v}" for k, v in sorted(fr.items())) + "\n")

    # Modèles items / blocs
    for name, *_ in ITEMS:
        parent = "item/handheld" if name in HANDHELD_ITEMS else "item/generated"
        write(os.path.join(RES, f"models/item/{name}.json"), json.dumps(
            {"parent": parent, "textures": {"layer0": f"{MODID}:items/{name}"}}, indent=2))
    for b in BLOCKS:
        name = b[0]
        if name in CONDUIT_BLOCKS:
            continue  # modèles multipart faits main
        tp = f"{MODID}:blocks/{name}"
        if b[6] == "machine" or name in ORIENTABLE_BLOCKS:
            model = {"parent": "block/orientable",
                     "textures": {"front": tp + "_front", "side": tp + "_side", "top": tp + "_top",
                                  "particle": tp + "_side"}}
        elif name in COLUMN_BLOCKS:
            model = {"parent": "block/cube_column",
                     "textures": {"end": tp + "_top", "side": tp + "_side", "particle": tp + "_side"}}
        elif b[6] == "ore" and name not in FULL_TEXTURE_ORES:
            # Pierre du jeu (pack de ressources compris) + éclats du mod par-dessus, comme l'herbe vanilla.
            # Overlay produit par tools/ore_overlay.py ; rendu CUTOUT_MIPPED (NRBlock).
            faces = ("down", "up", "north", "south", "west", "east")
            model = {"parent": "block/block",
                     "textures": {"particle": tp, "stone": ORE_BASE.get(name, "minecraft:blocks/stone"), "overlay": tp + "_overlay"},
                     "elements": [{"from": [0, 0, 0], "to": [16, 16, 16],
                                   "faces": {f: {"texture": t, "cullface": f} for f in faces}}
                                  for t in ("#stone", "#overlay")]}
        else:
            model = {"parent": "block/cube_all", "textures": {"all": tp}}
        write(os.path.join(RES, f"models/block/{name}.json"), json.dumps(model, indent=2))
        write(os.path.join(RES, f"models/item/{name}.json"), json.dumps(
            {"parent": f"{MODID}:block/{name}"}, indent=2))
        if b[6] == "machine" or name in ORIENTABLE_BLOCKS:
            # Variante allumée (machine en marche) : même modèle, face avant <nom>_front_on
            on = dict(model["textures"], front=tp + "_front_on")
            write(os.path.join(RES, f"models/block/{name}_on.json"), json.dumps(
                {"parent": "block/orientable", "textures": on}, indent=2))
            variants = {}
            for active, suffix in (("false", ""), ("true", "_on")):
                for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
                    v = {"model": f"{MODID}:{name}{suffix}"}
                    if y:
                        v["y"] = y
                    variants[f"active={active},facing={f}"] = v
            write(os.path.join(RES, f"blockstates/{name}.json"), json.dumps({"variants": variants}, indent=2))
        elif name == "reactor_casing":
            variants = {}
            for part in CASING_PARTS:
                variants[f"formed=none,part={part}"] = {"model": f"{MODID}:{name}"}
            for t in FORMED_TIERS:
                base = f"{MODID}:blocks/{name}_{t}_"
                faces = {  # cadre : frame_v vertical, frame_h horizontal (dessus/dessous : Z = vertical)
                    "face": dict.fromkeys(("down", "up", "north", "south", "west", "east"), "face"),
                    "corner": dict.fromkeys(("down", "up", "north", "south", "west", "east"), "corner"),
                    "frame_x": {"down": "frame_h", "up": "frame_h", "north": "frame_h", "south": "frame_h",
                                "west": "corner", "east": "corner"},
                    "frame_y": {"down": "corner", "up": "corner", "north": "frame_v", "south": "frame_v",
                                "west": "frame_v", "east": "frame_v"},
                    "frame_z": {"down": "frame_v", "up": "frame_v", "north": "corner", "south": "corner",
                                "west": "frame_h", "east": "frame_h"},
                }
                for part in CASING_PARTS:
                    tx = {k: base + v for k, v in faces[part].items()}
                    tx["particle"] = base + "face"
                    write(os.path.join(RES, f"models/block/{name}_{t}_{part}.json"), json.dumps(
                        {"parent": "block/cube", "textures": tx}, indent=2))
                    variants[f"formed={t},part={part}"] = {"model": f"{MODID}:{name}_{t}_{part}"}
                choices = []
                for var, weight in CASING_FACE_VARIANTS:
                    if var != "face":
                        tx = dict.fromkeys(("down", "up", "north", "south", "west", "east", "particle"), base + var)
                        write(os.path.join(RES, f"models/block/{name}_{t}_{var}.json"), json.dumps(
                            {"parent": "block/cube", "textures": tx}, indent=2))
                    choices.append({"model": f"{MODID}:{name}_{t}_{var}", "weight": weight})
                variants[f"formed={t},part=face"] = choices if len(choices) > 1 else {"model": choices[0]["model"]}
            write(os.path.join(RES, f"blockstates/{name}.json"), json.dumps({"variants": variants}, indent=2))
        elif name in FORMED_BLOCKS:
            variants = {"formed=none": {"model": f"{MODID}:{name}"}}
            for t in FORMED_TIERS:
                write(os.path.join(RES, f"models/block/{name}_{t}.json"), json.dumps(
                    {"parent": "block/cube_all", "textures": {"all": f"{MODID}:blocks/{name}_{t}"}}, indent=2))
                variants[f"formed={t}"] = {"model": f"{MODID}:{name}_{t}"}
            write(os.path.join(RES, f"blockstates/{name}.json"), json.dumps({"variants": variants}, indent=2))
        else:
            write(os.path.join(RES, f"blockstates/{name}.json"), json.dumps(
                {"variants": {"normal": {"model": f"{MODID}:{name}"}}}, indent=2))
    for f_ in FLUIDS:
        name = f_[0]
        write(os.path.join(RES, f"blockstates/{name}.json"), json.dumps(
            {"forge_marker": 1, "variants": {"fluid": {"model": "forge:fluid", "custom": {"fluid": name}}}}, indent=2))

    # Textures placeholder (à remplacer par de vrais assets)
    def tex(path, color, speckle=False, size=16):
        # Ne jamais écraser une texture existante (les vraies textures sont faites à part, ex. Texel)
        if os.path.exists(path):
            return
        img = Image.new("RGBA", (size, size), (*color, 255))
        d = ImageDraw.Draw(img)
        d.rectangle([0, 0, size - 1, size - 1], outline=(0, 0, 0, 255))
        if speckle:
            rnd = random.Random(path)
            for _ in range(12):
                x, y = rnd.randrange(size), rnd.randrange(size)
                d.point((x, y), fill=(255, 255, 255, 255))
        os.makedirs(os.path.dirname(path), exist_ok=True)
        img.save(path)

    for name, *rest in ITEMS:
        color = rest[2]
        tex(os.path.join(RES, f"textures/items/{name}.png"), color)
    for b in BLOCKS:
        name, color = b[0], b[3]
        if b[6] == "machine" or name in ORIENTABLE_BLOCKS:
            faces = ("front", "front_on", "side", "top")
        elif name in COLUMN_BLOCKS:
            faces = ("side", "top")
        else:
            faces = None
        if faces:
            for face in faces:
                tex(os.path.join(RES, f"textures/blocks/{name}_{face}.png"), color)
        else:
            tex(os.path.join(RES, f"textures/blocks/{name}.png"), color, speckle=(b[6] == "ore"))
    # Coque formée (placeholders) : face unie raccordable, cadre sur coins et arêtes, liseré du palier
    for t in FORMED_TIERS:
        bg, accent = TIER_COLORS[t]
        dark = tuple(max(0, c - 35) for c in bg)
        for kind in ("face", "corner", "frame_h", "frame_v"):
            path = os.path.join(RES, f"textures/blocks/reactor_casing_{t}_{kind}.png")
            if os.path.exists(path):
                continue
            img = Image.new("RGBA", (16, 16), (*bg, 255))
            d = ImageDraw.Draw(img)
            if kind == "face":
                d.line([0, 15, 15, 15], fill=(*dark, 255))   # joint discret, mur continu
                d.line([15, 0, 15, 15], fill=(*dark, 255))
            else:
                if kind in ("corner", "frame_v"):
                    d.rectangle([0, 0, 2, 15], fill=(*dark, 255)); d.rectangle([13, 0, 15, 15], fill=(*dark, 255))
                    d.line([3, 0, 3, 15], fill=(*accent, 255)); d.line([12, 0, 12, 15], fill=(*accent, 255))
                if kind in ("corner", "frame_h"):
                    d.rectangle([0, 0, 15, 2], fill=(*dark, 255)); d.rectangle([0, 13, 15, 15], fill=(*dark, 255))
                    d.line([0, 3, 15, 3], fill=(*accent, 255)); d.line([0, 12, 15, 12], fill=(*accent, 255))
            img.save(path)
        for name in sorted(FORMED_BLOCKS - {"reactor_casing"}):
            path = os.path.join(RES, f"textures/blocks/{name}_{t}.png")
            if os.path.exists(path):
                continue
            img = Image.open(os.path.join(RES, f"textures/blocks/{name}.png")).convert("RGBA").resize((16, 16), Image.NEAREST)
            ImageDraw.Draw(img).rectangle([0, 0, 15, 15], outline=(*bg, 255))
            ImageDraw.Draw(img).rectangle([1, 1, 14, 14], outline=(*accent, 255))
            img.save(path)
    for f_ in FLUIDS:
        name, color = f_[0], f_[3]
        tex(os.path.join(RES, f"textures/items/{name}_bucket.png"), color)
        tex(os.path.join(RES, f"textures/blocks/fluids/{name}_still.png"), color)
        tex(os.path.join(RES, f"textures/blocks/fluids/{name}_flow.png"), color)

def gen_gui_texture():
    """Charte GUI commune (docs/GUI_STYLE.md, tools/gui_layouts.py) : un fond par machine
    (textures/gui/machine_<id>.png), le réacteur (reactor_controller.png),
    la feuille de sprites partagée (gui_sprites.png) et GuiLayouts.java (positions pour le Java)."""
    import sys
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import gui_layouts as G
    gdir = os.path.join(RES, "textures/gui")
    os.makedirs(gdir, exist_ok=True)
    for mid, layout in G.LAYOUTS.items():
        background = G.purex_background() if mid == "purex" else G.machine_background(layout)
        background.save(os.path.join(gdir, f"machine_{mid}.png"))
    G.reactor_background().save(os.path.join(gdir, "reactor_controller.png"))
    for name in G.INFO_BACKGROUNDS:
        G.info_background(name).save(os.path.join(gdir, name + ".png"))
    G.core_catcher_background().save(os.path.join(gdir, "core_catcher.png"))
    G.boiler_background().save(os.path.join(gdir, "fuel_boiler.png"))
    G.fuel_port_background().save(os.path.join(gdir, "fuel_port.png"))
    G.item_extractor_background().save(os.path.join(gdir, "item_extractor.png"))
    G.sprites().save(os.path.join(gdir, "gui_sprites.png"))
    old = os.path.join(gdir, "machine.png")          # ancien fond commun, remplacé par machine_<id>.png
    if os.path.exists(old):
        os.remove(old)
    write(os.path.join(os.path.dirname(JAVA_DIR), "gui", "GuiLayouts.java"),
          G.java_layouts([(f[0], f[3]) for f in FLUIDS]))


def gen_armor_textures():
    """Couches d'armure (64×32) : placeholders NRBC jaune, Nébrium rouge."""
    for prefix, col in (("hazmat", (230, 200, 40)), ("nebrium", (180, 30, 30))):
        for n in (1, 2):
            path = os.path.join(RES, f"textures/models/armor/{prefix}_layer_{n}.png")
            if os.path.exists(path):  # ne jamais écraser une vraie texture
                continue
            img = Image.new("RGBA", (64, 32), (*col, 255))
            d = ImageDraw.Draw(img)
            d.rectangle([0, 0, 63, 31], outline=(60, 50, 10, 255))
            os.makedirs(os.path.join(RES, "textures/models/armor"), exist_ok=True)
            img.save(path)

if __name__ == "__main__":
    import sys
    gen_java()
    gen_assets()
    # Fonds et sprites GUI (charte, retouchés par ChatGPT) : seulement à la demande, sinon ils seraient écrasés
    if "--gui" in sys.argv:
        gen_gui_texture()
    gen_armor_textures()
    print(f"OK : {len(ITEMS)} items, {len(BLOCKS)} blocs, {len(FLUIDS)} fluides, {len(WORLDGEN)} worldgen")
