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
                 ("distiller", "Distiller", "Distillateur"), ("mixer", "Mixer", "Mélangeur chimique")]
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
BLOCKS.append(("alternator_copper", "Alternator (Copper Coil)", "Alternateur (bobine cuivre)", (200, 110, 60), 4.0, 2, "reactor", None))
BLOCKS.append(("alternator_electrum", "Alternator (Electrum Coil)", "Alternateur (bobine électrum)", (230, 200, 110), 4.0, 2, "reactor", None))
BLOCKS.append(("alternator_superconductor", "Alternator (Superconductor Coil)", "Alternateur (bobine supraconductrice)", (120, 200, 230), 4.0, 2, "reactor", None))
BLOCKS.append(("substation", "Substation", "Sous-station électrique", (190, 120, 60), 4.0, 2, "reactor", None))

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
    "hazmat_helmet": 'new com.newreactors.rad.HazmatArmor("hazmat_helmet", net.minecraft.inventory.EntityEquipmentSlot.HEAD)',
    "hazmat_chestplate": 'new com.newreactors.rad.HazmatArmor("hazmat_chestplate", net.minecraft.inventory.EntityEquipmentSlot.CHEST)',
    "hazmat_leggings": 'new com.newreactors.rad.HazmatArmor("hazmat_leggings", net.minecraft.inventory.EntityEquipmentSlot.LEGS)',
    "hazmat_boots": 'new com.newreactors.rad.HazmatArmor("hazmat_boots", net.minecraft.inventory.EntityEquipmentSlot.FEET)',
}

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
}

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
             "        // Dimension overworld uniquement",
             "        if (world.provider.getDimension() != 0) return;"]
    for name, (count, size, miny, maxy) in WORLDGEN.items():
        lines.append(f"        {{ int[] p = com.newreactors.core.NRConfig.oreParams(\"{name}\");")
        lines.append(
            f"        for (int i = 0; i < p[0]; i++) {{\n"
            f"            int x = chunkX * 16 + 8 + random.nextInt(16); // +8 : évite de charger les chunks voisins\n"
            f"            int y = p[2] + random.nextInt(Math.max(1, p[3] - p[2]));\n"
            f"            int z = chunkZ * 16 + 8 + random.nextInt(16);\n"
            f"            new WorldGenMinable(ModBlocks.{jname(name)}.getDefaultState(), p[1]).generate(world, random, new BlockPos(x, y, z));\n"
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
        "gui.newreactors.scram": "SCRAM",
        "gui.newreactors.reset": "Reset",
        "gui.newreactors.rod_minus": "-10%",
        "gui.newreactors.rod_plus": "+10%",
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
        "gui.newreactors.telemetry": "Telemetry",
        "gui.newreactors.commands": "Controls",
        "gui.newreactors.tel.keff": "k_eff",
        "gui.newreactors.tel.power": "Power",
        "gui.newreactors.tel.temp": "Core T",
        "gui.newreactors.tel.pressure": "Pressure",
        "gui.newreactors.tel.purity": "Purity",
        "gui.newreactors.tel.enrich": "U-235",
        "gui.newreactors.tel.burnup": "Burnup",
        "gui.newreactors.tel.dose": "Dose",
        "gui.newreactors.unit.burnup": "GWd/t",
        "gui.newreactors.on": "ON",
        "gui.newreactors.off": "OFF",
        "gui.newreactors.btn.run": "Reactor: %s",
        "gui.newreactors.btn.primary": "Primary: %s",
        "gui.newreactors.btn.secondary": "Secondary: %s",
        "gui.newreactors.btn.pressurizer": "Pressurizer: %s",
        "msg.newreactors.geiger": "Radiation: %s mSv/h",
        "msg.newreactors.dosimeter": "Accumulated dose: %s mSv",
        "msg.newreactors.iodine": "Iodine protection active for 20 min",
        "gui.newreactors.energy": "Energy: %s / %s RF",
        "gui.newreactors.progress": "Progress: %s %%",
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
        "gui.newreactors.scram": "SCRAM",
        "gui.newreactors.reset": "Réarmer",
        "gui.newreactors.rod_minus": "-10%",
        "gui.newreactors.rod_plus": "+10%",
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
        "gui.newreactors.telemetry": "Télémétrie",
        "gui.newreactors.commands": "Commandes",
        "gui.newreactors.tel.keff": "k_eff",
        "gui.newreactors.tel.power": "Puissance",
        "gui.newreactors.tel.temp": "T cœur",
        "gui.newreactors.tel.pressure": "Pression",
        "gui.newreactors.tel.purity": "Pureté",
        "gui.newreactors.tel.enrich": "U-235",
        "gui.newreactors.tel.burnup": "Burnup",
        "gui.newreactors.tel.dose": "Dose",
        "gui.newreactors.unit.burnup": "GWj/t",
        "gui.newreactors.on": "ON",
        "gui.newreactors.off": "OFF",
        "gui.newreactors.btn.run": "Réacteur : %s",
        "gui.newreactors.btn.primary": "Pompe I : %s",
        "gui.newreactors.btn.secondary": "Pompe II : %s",
        "gui.newreactors.btn.pressurizer": "Pressur. : %s",
        "msg.newreactors.geiger": "Rayonnement : %s mSv/h",
        "msg.newreactors.dosimeter": "Dose cumulée : %s mSv",
        "msg.newreactors.iodine": "Protection à l'iode active pendant 20 min",
        "gui.newreactors.energy": "Énergie : %s / %s RF",
        "gui.newreactors.progress": "Progression : %s %%",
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
        write(os.path.join(RES, f"models/item/{name}.json"), json.dumps(
            {"parent": "item/generated", "textures": {"layer0": f"{MODID}:items/{name}"}}, indent=2))
    for b in BLOCKS:
        name = b[0]
        write(os.path.join(RES, f"models/block/{name}.json"), json.dumps(
            {"parent": "block/cube_all", "textures": {"all": f"{MODID}:blocks/{name}"}}, indent=2))
        write(os.path.join(RES, f"models/item/{name}.json"), json.dumps(
            {"parent": f"{MODID}:block/{name}"}, indent=2))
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
        tex(os.path.join(RES, f"textures/blocks/{name}.png"), color, speckle=(b[6] == "ore"))
    for f_ in FLUIDS:
        name, color = f_[0], f_[3]
        tex(os.path.join(RES, f"textures/items/{name}_bucket.png"), color)
        tex(os.path.join(RES, f"textures/blocks/fluids/{name}_still.png"), color)
        tex(os.path.join(RES, f"textures/blocks/fluids/{name}_flow.png"), color)

def gen_gui_texture():
    """Fonds d'interface 256×256 (fond en 0,0 ; sprites à droite). Thème panneau de contrôle sombre.
    Slot placé en (x, y) : cadre x-1..x+16 (comme vanilla). Sprites : flèche pleine (176,0) 24×16,
    barre d'énergie pleine (176,16) 6×60, jauge de chaleur pleine (0,250) 160×3."""
    STEEL, HI, LO, OUT = (58, 63, 71), (108, 115, 126), (28, 31, 36), (8, 9, 11)
    INSET, INSET_HI, INSET_LO = (34, 38, 44), (74, 80, 90), (16, 18, 21)

    def bevel(d, x0, y0, x1, y1, fill, hi, lo):
        d.rectangle([x0, y0, x1, y1], fill=fill)
        d.line([x0, y0, x1 - 1, y0], fill=hi); d.line([x0, y0, x0, y1 - 1], fill=hi)
        d.line([x0 + 1, y1, x1, y1], fill=lo); d.line([x1, y0 + 1, x1, y1], fill=lo)

    def panel(d, w, h):
        d.rectangle([0, 0, w - 1, h - 1], fill=OUT)
        bevel(d, 1, 1, w - 2, h - 2, STEEL, HI, LO)
        for cx, cy in [(4, 4), (w - 5, 4), (4, h - 5), (w - 5, h - 5)]:   # rivets
            d.point((cx, cy), fill=HI); d.point((cx + 1, cy + 1), fill=LO)

    def inset(d, x0, y0, x1, y1, fill=INSET):
        bevel(d, x0, y0, x1, y1, fill, INSET_LO, INSET_HI)

    def hazard(d, x0, y0, x1, y1):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                d.point((x, y), fill=(230, 180, 30) if ((x + y) // 3) % 2 == 0 else (25, 25, 25))

    def slot(d, x, y, tint=None):
        lo = INSET_LO if tint is None else tuple(c // 2 for c in tint)
        hi = INSET_HI if tint is None else tint
        bevel(d, x - 1, y - 1, x + 16, y + 16, (44, 48, 55), lo, hi)

    def player_inv(d, top):
        inset(d, 6, top - 3, 169, top + 77, (48, 52, 60))
        for r in range(3):
            for c in range(9):
                slot(d, 8 + 18 * c, top + 18 * r)
        for c in range(9):
            slot(d, 8 + 18 * c, top + 58)

    def title_band(d, w):
        inset(d, 5, 3, w - 6, 15, (36, 40, 47))
        hazard(d, 16, 5, 27, 12); hazard(d, w - 28, 5, w - 17, 12)

    def arrow(d, x, y, fill, edge):
        # flèche 24×16 : corps 16×6 + pointe triangulaire 8 px
        d.rectangle([x, y + 5, x + 15, y + 10], fill=fill)
        d.polygon([(x + 15, y + 1), (x + 23, y + 7), (x + 23, y + 8), (x + 15, y + 14)], fill=fill)
        d.line([x, y + 5, x + 15, y + 5], fill=edge); d.line([x, y + 10, x + 15, y + 10], fill=edge)

    def sprites(img):
        d = ImageDraw.Draw(img)
        arrow(d, 176, 0, (90, 220, 120), (40, 150, 70))                       # flèche pleine
        for i in range(60):                                                   # énergie : rouge (bas) -> jaune (haut)
            t = i / 59
            c = (255, int(120 + 110 * t), int(20 + 40 * t))
            d.line([176, 16 + 59 - i, 181, 16 + 59 - i], fill=c)
            if i % 6 == 0: d.line([176, 16 + 59 - i, 181, 16 + 59 - i], fill=(200, 90, 10))
        for i in range(160):                                                  # chaleur : vert -> jaune -> rouge
            t = i / 159
            c = (int(60 + 195 * min(1, t * 2)), int(200 - 170 * max(0, t * 2 - 1)), 40)
            d.line([i, 250, i, 252], fill=c)

    os.makedirs(os.path.join(RES, "textures/gui"), exist_ok=True)
    IN_TINT, OUT_TINT = (70, 140, 220), (230, 150, 50)

    # ---- Machines : fond 176×166 ---------------------------------------------
    m = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    md = ImageDraw.Draw(m)
    panel(md, 176, 190)
    title_band(md, 176)
    inset(md, 5, 17, 149, 77)                                   # zone process
    inset(md, 7, 13, 14, 74, (18, 20, 24))                      # cadre énergie (remplissage x8..13, y14..73)
    for y in range(20, 74, 6): md.point((13, y), fill=(60, 64, 72))
    for tx, col in [(152, (51, 153, 255)), (160, (51, 255, 170)), (168, (170, 170, 170))]:
        inset(md, tx - 1, 13, tx + 5, 70, (18, 20, 24))          # réservoirs (remplissage x..x+4, y14..69)
        for y in range(20, 70, 7): md.point((tx + 4, y), fill=(60, 64, 72))
        md.rectangle([tx, 72, tx + 4, 74], fill=col)            # pastille couleur (entrée/sortie/queues)
    slot(md, 44, 34, IN_TINT)
    for x, y in [(116, 34), (134, 34), (134, 14)]:
        slot(md, x, y, OUT_TINT)
    arrow(md, 66, 36, (24, 27, 32), (16, 18, 21))               # flèche vide (le GUI dessine la pleine par-dessus)
    player_inv(md, 108)
    sprites(m)
    m.save(os.path.join(RES, "textures/gui/machine.png"))

    # ---- Réacteur : fond 176×186 ----------------------------------------------
    r = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    rd = ImageDraw.Draw(r)
    panel(rd, 176, 220)
    title_band(rd, 176)
    inset(rd, 6, 17, 169, 44, (30, 34, 40))                     # baie combustible
    hazard(rd, 8, 19, 167, 20)
    for i in range(8):
        slot(rd, 16 + 18 * i, 24, IN_TINT)
    inset(rd, 6, 70, 169, 94, (14, 24, 18))                     # écran de télémétrie
    for y in range(72, 93, 2): rd.line([8, y, 167, y], fill=(18, 30, 22))   # scanlines
    inset(rd, 7, 95, 168, 99, (18, 20, 24))                     # jauge de chaleur (remplissage x8..167, y96..98)
    player_inv(rd, 138)
    sprites(r)
    r.save(os.path.join(RES, "textures/gui/reactor_controller.png"))

def gen_armor_textures():
    """Couches d'armure NRBC (64×32) : placeholder jaune."""
    for n in (1, 2):
        img = Image.new("RGBA", (64, 32), (230, 200, 40, 255))
        d = ImageDraw.Draw(img)
        d.rectangle([0, 0, 63, 31], outline=(60, 50, 10, 255))
        os.makedirs(os.path.join(RES, "textures/models/armor"), exist_ok=True)
        img.save(os.path.join(RES, f"textures/models/armor/hazmat_layer_{n}.png"))

if __name__ == "__main__":
    gen_java()
    gen_assets()
    gen_gui_texture()
    gen_armor_textures()
    print(f"OK : {len(ITEMS)} items, {len(BLOCKS)} blocs, {len(FLUIDS)} fluides, {len(WORLDGEN)} worldgen")
