package com.newreactors.recipe;

import com.newreactors.init.ModBlocks;
import com.newreactors.init.ModItems;
import com.newreactors.init.ModReactors;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;


/**
 * Recettes du mod. Les items d'autres mods passent par RecipeUtil (fallback vanilla/OreDict).
 * Les recettes fluides (distillation, mélange, centrifugation...) ne sont pas des crafts : elles
 * relèvent des machines (non encore implémentées).
 */
public final class ModRecipes {

    private ModRecipes() {}

    public static void register() {
        registerSmelting();
        registerAlloys();
        registerStorage();
        registerFuel();
        registerStructure();
        registerReactorParts();
        registerPower();
        registerTransport();
        registerTools();
        registerMachines();
    }

    /**
     * Machines : une recette complète par palier, de plus en plus exigeante.
     * MK1 = carter acier + commande redstone ; MK2 = acier HP/allié + moteur (enroulement) + isolant ;
     * MK3 = Inconel/titane + moteur à bobine électrum + isolant. Le composant central dépend du type.
     */
    private static void registerMachines() {
        for (com.newreactors.sim.chem.MachineType type : com.newreactors.sim.chem.MachineType.values()) {
            Object c = machineComponent(type);
            GameRegistry.addRecipe(new ShapedOreRecipe(machine(type, "mk1"),
                    "FCF", "CTC", "FFF",
                    'F', "ingotSteel", 'C', c, 'T', "dustRedstone"));
            GameRegistry.addRecipe(new ShapedOreRecipe(machine(type, "mk2"),
                    "HAH", "CTC", "AWA",
                    'H', "ingotHighPressureSteel", 'A', "ingotAlloySteel", 'C', c,
                    'T', ModItems.TRANSFORMER_WINDING, 'W', ModItems.CERAMIC_INSULATOR));
            GameRegistry.addRecipe(new ShapedOreRecipe(machine(type, "mk3"),
                    "IXI", "CTC", "IKI",
                    'I', "ingotInconel", 'X', "ingotTitanium", 'C', c,
                    'T', ModItems.ALTERNATOR_COIL_ELECTRUM, 'K', ModItems.CERAMIC_INSULATOR));
        }
    }

    /** Composant caractéristique de chaque machine. */
    private static Object machineComponent(com.newreactors.sim.chem.MachineType type) {
        switch (type) {
            case CRUSHER: return Blocks.PISTON;                       // concasseur à mâchoires
            case LEACHER: return Items.CAULDRON;                      // cuve de lixiviation
            case CONVERTER: return "ingotNickel";                     // alliages Ni résistants à l'HF
            case CENTRIFUGE: return ModItems.BEARING_HIGH_SPEED;      // rotor haute vitesse
            case SINTER: return Blocks.FURNACE;                       // four de frittage
            case COOLING_POOL: return ModBlocks.BARYTE_CONCRETE;      // bassin en béton
            case PUREX: return "blockGlass";                          // colonnes d'extraction, boîtes à gants
            case DISTILLER: return Items.BREWING_STAND;               // appareil de distillation
            case MIXER: return ModItems.TURBINE_SHAFT;                // arbre d'agitateur
            case FOUNDRY: return ModBlocks.GRAPHITE_BLOCK;            // creuset en graphite
            default: return "ingotSteel";
        }
    }

    /** Outils (manche en titane) et armure booster (renforts Inconel) en Nébrium. */
    private static void registerNebriumGear() {
        Object n = "ingotNebrium", t = "ingotTitanium", i = "ingotInconel";
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.NEBRIUM_PICKAXE), "NNN", " T ", " T ", 'N', n, 'T', t));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.NEBRIUM_AXE), "NN", "NT", " T", 'N', n, 'T', t));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.NEBRIUM_SHOVEL), "N", "T", "T", 'N', n, 'T', t));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.NEBRIUM_SWORD), "N", "N", "T", 'N', n, 'T', t));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.NEBRIUM_HOE), "NN", " T", " T", 'N', n, 'T', t));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.NEBRIUM_HELMET), "NIN", "N N", 'N', n, 'I', i));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.NEBRIUM_CHESTPLATE), "N N", "NIN", "NNN", 'N', n, 'I', i));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.NEBRIUM_LEGGINGS), "NIN", "N N", "N N", 'N', n, 'I', i));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.NEBRIUM_BOOTS), "I I", "N N", 'N', n, 'I', i));
    }

    private static ItemStack machine(com.newreactors.sim.chem.MachineType type, String tier) {
        net.minecraft.item.Item item = net.minecraft.item.Item.getByNameOrId(
                com.newreactors.core.NewReactors.MODID + ":" + type.id + "_" + tier);
        return new ItemStack(item);
    }

    /*
     * Recettes des pièces de réacteur : uniquement items New Reactors + OreDict vanilla (redstone, fer).
     * Le cuivre n'existe pas dans le mod : la bobine cuivre utilise la poudre de redstone comme conducteur.
     */
    private static void registerReactorParts() {
        // Contrôleur MK1 : casing + tête de barre (le plus simple des trois paliers)
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModReactors.CONTROLLER_MK1),
                new ItemStack(ModReactors.CASING), ModItems.CONTROL_ROD_HEAD));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModReactors.TURBINE_MK2),
                "ABA", "LTL", "HBH",
                'A', "ingotAlloySteel", 'B', ModItems.BEARING_HIGH_SPEED, 'H', "ingotHighPressureSteel",
                'L', ModItems.TURBINE_BLADE_MK2, 'T', ModItems.TURBINE_SHAFT));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModReactors.TURBINE_MK3),
                "IBI", "LTL", "XCX",
                'I', "ingotInconel", 'B', ModItems.BEARING_HIGH_SPEED, 'X', "ingotTitanium",
                'C', ModItems.CERAMIC_INSULATOR, 'L', ModItems.TURBINE_BLADE_MK3, 'T', ModItems.TURBINE_SHAFT));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModReactors.CONTROLLER_MK2),
                new ItemStack(ModReactors.CASING), ModItems.CONTROL_ROD_HEAD, "ingotAlloySteel"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModReactors.CONTROLLER_MK3),
                new ItemStack(ModReactors.CASING), ModItems.CONTROL_ROD_HEAD, "ingotInconel", "ingotHighPressureSteel"));
        // Core Catcher : béton sacrificiel (baryté) + réfractaire zirconium + B4C (absorbeur) sur casing
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModReactors.CORE_CATCHER),
                "KZK", "BCB", "KZK",
                'K', ModBlocks.BARYTE_CONCRETE, 'Z', "ingotZirconium", 'B', "dustBoronCarbide",
                'C', new ItemStack(ModReactors.CASING)));
        // Séparateur de vapeur (MK2) : acier HP + acier allié sur casing
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModReactors.STEAM_SEPARATOR),
                "AHA", "HCH", "AHA",
                'A', "ingotAlloySteel", 'H', "ingotHighPressureSteel", 'C', new ItemStack(ModReactors.CASING)));
        // Condenseur : faisceau de tubes cuivre dans une calandre acier
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModReactors.CONDENSER),
                "SCS", "C C", "SCS",
                'S', "ingotSteel", 'C', "ingotCopper"));
        // Tour aéroréfrigérante ×4 : coque béton (baryté) + armature acier
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModReactors.COOLING_TOWER, 4),
                "KSK", "K K", "KSK",
                'K', ModBlocks.BARYTE_CONCRETE, 'S', "ingotSteel"));
        // Pressuriseur (MK3) : Inconel + titane + acier HP sur casing
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModReactors.PRESSURIZER),
                "IXI", "HCH", "IXI",
                'I', "ingotInconel", 'X', "ingotTitanium", 'H', "ingotHighPressureSteel",
                'C', new ItemStack(ModReactors.CASING)));
    }

    /** Chaîne électrique : bobines, enroulement, isolant, alternateurs et sous-station. */
    private static void registerPower() {
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.TRANSFORMER_WINDING),
                "RRR", "RSR", "RRR", 'R', "ingotCopper", 'S', "ingotSteel"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.CERAMIC_INSULATOR),
                "dustBoronCarbide", "dustBoronCarbide", "ingotZirconium"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.ALTERNATOR_COIL_COPPER),
                ModItems.TRANSFORMER_WINDING, ModItems.CERAMIC_INSULATOR, "ingotCopper", "ingotSteel"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.ALTERNATOR_COIL_ELECTRUM),
                ModItems.ALTERNATOR_COIL_COPPER, "ingotElectrum", "ingotElectrum"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.ALTERNATOR_COIL_SUPERCONDUCTOR),
                ModItems.ALTERNATOR_COIL_ELECTRUM, "ingotBoron", "ingotInconel", "ingotInconel"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModReactors.ALTERNATOR_COPPER),
                new ItemStack(ModReactors.CASING), ModItems.ALTERNATOR_COIL_COPPER, "ingotSteel"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModReactors.ALTERNATOR_ELECTRUM),
                new ItemStack(ModReactors.CASING), ModItems.ALTERNATOR_COIL_ELECTRUM, "ingotSteel"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModReactors.ALTERNATOR_SUPERCONDUCTOR),
                new ItemStack(ModReactors.CASING), ModItems.ALTERNATOR_COIL_SUPERCONDUCTOR, "ingotSteel"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModReactors.SUBSTATION),
                new ItemStack(ModReactors.CASING), ModItems.TRANSFORMER_WINDING, ModItems.TRANSFORMER_WINDING,
                ModItems.CERAMIC_INSULATOR, "ingotSteel"));
    }

    private static void registerSmelting() {
        GameRegistry.addSmelting(ModItems.RAW_ZIRCON, new ItemStack(ModItems.ZIRCONIUM_INGOT), 0.5f);
        GameRegistry.addSmelting(ModItems.RAW_LEAD, new ItemStack(ModItems.LEAD_INGOT), 0.5f);
        GameRegistry.addSmelting(Items.COAL, new ItemStack(ModItems.GRAPHITE), 0.1f);
        GameRegistry.addSmelting(ModBlocks.COPPER_ORE, new ItemStack(ModItems.COPPER_INGOT), 0.7f);
        GameRegistry.addSmelting(ModBlocks.NICKEL_ORE, new ItemStack(ModItems.NICKEL_INGOT), 0.7f);
        GameRegistry.addSmelting(ModBlocks.TIN_ORE, new ItemStack(ModItems.TIN_INGOT), 0.7f);
        GameRegistry.addSmelting(ModBlocks.CHROMIUM_ORE, new ItemStack(ModItems.CHROMIUM_INGOT), 0.7f);
        // Minerais récupérés au toucher de soie : même produit que le minage normal
        GameRegistry.addSmelting(ModBlocks.URANIUM_ORE, new ItemStack(ModItems.RAW_URANINITE), 0.7f);
        GameRegistry.addSmelting(ModBlocks.ZIRCON_ORE, new ItemStack(ModItems.ZIRCONIUM_INGOT), 0.7f);
        GameRegistry.addSmelting(ModBlocks.LEAD_ORE, new ItemStack(ModItems.LEAD_INGOT), 0.7f);
        GameRegistry.addSmelting(ModBlocks.FLUORITE_ORE, new ItemStack(ModItems.FLUORITE_DUST, 2), 0.5f);
        GameRegistry.addSmelting(ModBlocks.SULFUR_ORE, new ItemStack(ModItems.SULFUR_DUST, 2), 0.5f);
        GameRegistry.addSmelting(ModBlocks.BORON_ORE, new ItemStack(ModItems.BORON_DUST, 2), 0.5f);
        GameRegistry.addSmelting(ModBlocks.SILVER_ORE, new ItemStack(ModItems.SILVER_INGOT), 0.7f);
        GameRegistry.addSmelting(ModBlocks.TITANIUM_ORE, new ItemStack(ModItems.TITANIUM_INGOT), 1.0f);
        GameRegistry.addSmelting(ModBlocks.BARYTE_ORE, new ItemStack(ModItems.BARYTE_DUST, 2), 0.5f);
        // Bore : réduction de la poudre en lingot
        GameRegistry.addSmelting(ModItems.BORON_DUST, new ItemStack(ModItems.BORON_INGOT), 0.5f);
        // Nébrium : lingot au four depuis le brut (la poussière part à la fonderie)
        GameRegistry.addSmelting(ModItems.RAW_NEBRIUM, new ItemStack(ModItems.NEBRIUM_INGOT), 2.0f);
        registerNebriumGear();
    }

    private static void registerAlloys() {
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.STEEL_INGOT), "ingotIron", "dustGraphite"));
        // Électrum : alliage or + argent
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.ELECTRUM_INGOT, 2), "ingotGold", "ingotSilver"));
        // Acier allié (type Cr-Ni) : 3 acier + chrome + nickel
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.ALLOY_STEEL_INGOT, 4),
                "ingotSteel", "ingotSteel", "ingotSteel", "ingotChromium", "ingotNickel"));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.HIGH_PRESSURE_STEEL_INGOT),
                "SGS", "ZES", "SGS",
                'S', "ingotSteel", 'G', "dustGraphite", 'Z', "ingotZirconium",
                'E', "ingotAlloySteel"));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.ZIRCALOY_INGOT, 4),
                "ZTZ", "ZCZ",
                'Z', "ingotZirconium", 'T', "ingotTin", 'C', "ingotChromium"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.BORON_CARBIDE_POWDER, 2),
                "dustBoron", "dustBoron", "dustGraphite", "dustGraphite"));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.INCONEL_INGOT, 2),
                "NCN", "HNH",
                'N', "ingotNickel", 'C', "ingotChromium", 'H', "ingotHighPressureSteel"));
    }

    /** Blocs de stockage 9 lingots <-> 1 bloc. */
    private static void registerStorage() {
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModBlocks.LEAD_BLOCK),
                "LLL", "LLL", "LLL", 'L', "ingotLead"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.LEAD_INGOT, 9), ModBlocks.LEAD_BLOCK));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModBlocks.GRAPHITE_BLOCK),
                "GGG", "GGG", "GGG", 'G', "dustGraphite"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.GRAPHITE, 9), ModBlocks.GRAPHITE_BLOCK));
    }

    private static void registerFuel() {
        // Tube de Zircaloy vide : 6 lingots en 2 colonnes
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.ZIRCALOY_TUBE),
                "Z Z", "Z Z", "Z Z", 'Z', "ingotZircaloy"));
        // Assemblages : tube + 6 pastilles + 2 lingots d'acier, données matière copiées
        net.minecraftforge.oredict.RecipeSorter.register("newreactors:fuel_assembly", FuelAssemblyRecipe.class,
                net.minecraftforge.oredict.RecipeSorter.Category.SHAPELESS, "after:minecraft:shapeless");
        GameRegistry.addRecipe(new FuelAssemblyRecipe(new ItemStack(ModItems.UO2_FUEL_ASSEMBLY),
                "tubeZircaloy", "pelletUO2", "pelletUO2", "pelletUO2", "pelletUO2", "pelletUO2", "pelletUO2",
                "ingotSteel", "ingotSteel"));
        GameRegistry.addRecipe(new FuelAssemblyRecipe(new ItemStack(ModItems.MOX_FUEL_ASSEMBLY),
                "tubeZircaloy", "pelletMOX", "pelletMOX", "pelletMOX", "pelletMOX", "pelletMOX", "pelletMOX",
                "ingotSteel", "ingotSteel"));
    }

    private static void registerStructure() {
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModReactors.CASING, 4),
                "SGS", "LSL", "SGS",
                'S', "ingotSteel", 'G', "dustGraphite", 'L', "ingotLead"));
        // Béton baryté : granulat de baryte (BaSO4) + sable + gravier + eau
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModBlocks.BARYTE_CONCRETE, 8),
                "BSB", "GWG", "BSB",
                'B', "dustBaryte", 'S', Blocks.SAND, 'G', Blocks.GRAVEL, 'W', Items.WATER_BUCKET));
        // Blindage : plomb + béton baryté + acier
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModBlocks.SHIELDING_BLOCK, 4),
                "LRL", "RSR", "LRL",
                'L', "ingotLead",
                'R', ModBlocks.BARYTE_CONCRETE,
                'S', "ingotSteel"));
        // Combinaison NRBC : masque = plomb + visière + cartouches HEPA (particules) et iode (iode radioactif)
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.HAZMAT_HELMET),
                "LLL", "HGI", 'L', "ingotLead", 'G', Blocks.GLASS_PANE,
                'H', ModItems.FILTER_HEPA, 'I', ModItems.FILTER_IODINE));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.HAZMAT_CHESTPLATE),
                "LWL", "LLL", "LLL", 'L', "ingotLead", 'W', new ItemStack(Blocks.WOOL, 1, 4)));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.HAZMAT_LEGGINGS),
                "LLL", "LWL", "L L", 'L', "ingotLead", 'W', new ItemStack(Blocks.WOOL, 1, 4)));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.HAZMAT_BOOTS),
                "L L", "W W", 'L', "ingotLead", 'W', new ItemStack(Blocks.WOOL, 1, 4)));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.TURBINE_SHAFT),
                "H", "H", "H", 'H', "ingotHighPressureSteel"));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.BEARING_HIGH_SPEED),
                "SCS", "CGC", "SCS",
                'S', "ingotSteel", 'C', "ingotCopper", 'G', "dustGraphite"));
        // Pales : acier (MK1), acier allié (MK2), titane (MK3, comme les derniers étages BP réels)
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.TURBINE_BLADE_MK1, 2),
                "  I", " I ", "I  ", 'I', "ingotSteel"));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.TURBINE_BLADE_MK2, 2),
                "  I", " I ", "I  ", 'I', "ingotAlloySteel"));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.TURBINE_BLADE_MK3, 2),
                "  I", " I ", "I  ", 'I', "ingotTitanium"));
        // Chaudière de démarrage : cuve cuivre + seau sur un four, socle fer (aucune machine requise)
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModReactors.FUEL_BOILER),
                "CCC", "CBC", "IFI",
                'C', "ingotCopper", 'B', net.minecraft.init.Items.BUCKET, 'I', "ingotIron", 'F', Blocks.FURNACE));
        // Turbine MK1 : arbre + roulements + pales MK1 dans un carter acier
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModReactors.TURBINE_MK1),
                "SBS", "LTL", "SBS",
                'S', "ingotSteel", 'B', ModItems.BEARING_HIGH_SPEED,
                'L', ModItems.TURBINE_BLADE_MK1, 'T', ModItems.TURBINE_SHAFT));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.CONTROL_ROD_HEAD),
                "SBS", "SPS", "SBS",
                'S', "ingotSteel", 'B', "dustBoronCarbide", 'P', Blocks.STICKY_PISTON));
        // Fût de transport : plomb + acier + uranium appauvri (blindage gamma réel des châteaux de transport)
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.LEAD_CASK_EMPTY),
                "LSL", "D D", "LSL",
                'L', "ingotLead", 'S', "ingotSteel", 'D', "ingotDepletedUranium"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.LEAD_CASK_SEALED),
                ModItems.LEAD_CASK_EMPTY, ModItems.VITRIFIED_WASTE, "ingotLead"));
        // Corium (fusion du cœur) : confinement dans le même château de plomb.
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.LEAD_CASK_SEALED),
                ModItems.LEAD_CASK_EMPTY, ModItems.CORIUM, "ingotLead"));
    }

    private static void registerTools() {
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.GEIGER_COUNTER),
                "ingotLead", "ingotLead", "ingotLead", "ingotLead",
                "ingotCopper", "ingotCopper",
                ModItems.CERAMIC_INSULATOR, Blocks.GLASS_PANE, "dustRedstone"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.DOSIMETER),
                "ingotSteel", "ingotSteel", "ingotSteel", "ingotSteel", "gemQuartz", "dustRedstone"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.FILTER_HEPA),
                "dustGraphite", "dustGraphite", "dustGraphite", "dustGraphite",
                Items.PAPER, Items.PAPER, Items.PAPER, Blocks.IRON_BARS, Blocks.IRON_BARS));
        // Cartouche iode : charbon actif (charbon de bois) imprégné d'iodure de potassium
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.FILTER_IODINE),
                new ItemStack(Items.COAL, 1, 1), new ItemStack(Items.COAL, 1, 1), ModItems.POTASSIUM_IODIDE,
                Items.PAPER, Blocks.IRON_BARS));
        // Clé d'ingénieur (démontage des blocs du mod)
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.REACTOR_WRENCH),
                "S S", " S ", " S ", 'S', "ingotSteel"));
        // Manuel de l'ingénieur : livre + charbon (dispo dès le début, aussi offert à la 1re connexion)
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.ENGINEER_MANUAL),
                Items.BOOK, new ItemStack(Items.COAL, 1, net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE)));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.POTASSIUM_IODIDE, 4),
                Blocks.WATERLILY, Blocks.WATERLILY, Items.SUGAR, Items.PAPER));
    }

    /** Ports de coque, raccordements (tuyau, arbre, ligne HT, câble BT) et batterie. Batterie créative : aucune recette. */
    private static void registerTransport() {
        ItemStack casing = new ItemStack(com.newreactors.init.ModReactors.CASING);
        ItemStack pipe = new ItemStack(com.newreactors.init.ModTransport.FLUID_PIPE);
        // Tuyau ×4 : acier autour d'un verre
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(com.newreactors.init.ModTransport.FLUID_PIPE, 4),
                "SGS", 'S', "ingotSteel", 'G', "blockGlass"));
        // Tuyau Nébrium ×4 (seul à porter le Nébrium) : 4 tuyaux, lingots de Nébrium, titane, verre de réacteur
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(com.newreactors.init.ModTransport.NEBRIUM_PIPE, 4),
                "TNT", "PGP", "TNT", 'T', "ingotTitanium", 'N', "ingotNebrium", 'P', pipe,
                'G', com.newreactors.init.ModReactors.GLASS));
        // Réservoir acier (16 000 mB) : cadre d'acier, vitres
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(com.newreactors.init.ModTransport.FLUID_TANK),
                "SGS", "G G", "SGS", 'S', "ingotSteel", 'G', "blockGlass"));
        // Réservoir Nébrium (64 000 mB, tout fluide) : réservoir acier gainé d'Inconel, Nébrium, verre de réacteur
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(com.newreactors.init.ModTransport.NEBRIUM_TANK),
                "INI", "GTG", "INI", 'I', "ingotInconel", 'N', "ingotNebrium",
                'G', com.newreactors.init.ModReactors.GLASS, 'T', new ItemStack(com.newreactors.init.ModTransport.FLUID_TANK)));
        // Arbre de transmission ×4 : barre d'acier
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(com.newreactors.init.ModTransport.DRIVE_SHAFT, 4),
                "S", "S", "S", 'S', "ingotSteel"));
        // Ligne haute tension ×6 : âme cuivre, isolateurs céramique
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(com.newreactors.init.ModTransport.HV_CABLE, 6),
                "III", "CCC", "III", 'I', ModItems.CERAMIC_INSULATOR, 'C', "ingotCopper"));
        // Câble basse tension ×6 : cuivre gainé de laine
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(com.newreactors.init.ModTransport.LV_CABLE, 6),
                "WWW", "CCC", "WWW", 'W', Blocks.WOOL, 'C', "ingotCopper"));
        // Batterie (vide) : plomb-acide, bornes cuivre
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(com.newreactors.init.ModTransport.BATTERY),
                "LCL", "LRL", "LCL", 'L', "ingotLead", 'C', "ingotCopper", 'R', "dustRedstone"));
        // Ports de coque
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(com.newreactors.init.ModReactors.WATER_PORT),
                casing, pipe, "ingotCopper"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(com.newreactors.init.ModReactors.STEAM_PORT),
                casing, pipe, "ingotSteel", "ingotSteel"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(com.newreactors.init.ModReactors.ACCESS_PORT),
                casing, new ItemStack(Blocks.HOPPER)));
        // Ports combustible : entrée (neufs seulement, acier), sortie (usés + corium éjectés, plomb)
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModReactors.FUEL_IN_PORT),
                casing, new ItemStack(Blocks.HOPPER), "ingotSteel"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModReactors.FUEL_OUT_PORT),
                casing, new ItemStack(Blocks.HOPPER), "ingotLead"));
        // Port Nébrium (MK3) : coque, Inconel, titane, 4 poussières de Nébrium, lingot de bore
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModReactors.NEBRIUM_PORT),
                "DID", "TCT", "DBD", 'D', "dustNebrium", 'I', "ingotInconel", 'T', "ingotTitanium",
                'C', casing, 'B', "ingotBoron"));
        // Port de sortie Nébrium : port d'entrée + trémie (comme les ports combustible)
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModReactors.NEBRIUM_OUT_PORT),
                new ItemStack(ModReactors.NEBRIUM_PORT), new ItemStack(Blocks.HOPPER)));
        // Câble d'objets ×8 : gaine fer, fenêtre verre, redstone
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(com.newreactors.init.ModTransport.ITEM_CABLE, 8),
                "III", "GRG", "III", 'I', "ingotIron", 'G', "blockGlass", 'R', "dustRedstone"));
        // Extracteur d'objets : piston, trémie, câble d'objets
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(com.newreactors.init.ModTransport.ITEM_EXTRACTOR),
                " P ", "IHI", " C ", 'P', new ItemStack(Blocks.PISTON), 'I', "ingotIron", 'H', new ItemStack(Blocks.HOPPER),
                'C', new ItemStack(com.newreactors.init.ModTransport.ITEM_CABLE)));
        // Port électrique : casing + bobine d'alternateur cuivre + cuivre (rôle d'alternateur sur la cuve)
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModReactors.POWER_PORT),
                casing, ModItems.ALTERNATOR_COIL_COPPER, "ingotCopper"));
        // Verre de réacteur ×2 : casing + 2 verres
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModReactors.GLASS, 2),
                casing, "blockGlass", "blockGlass"));
    }
}
