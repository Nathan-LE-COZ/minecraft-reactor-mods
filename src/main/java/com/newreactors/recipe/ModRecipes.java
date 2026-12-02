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
        registerTools();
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
                "ABA", "HTH", "ABA",
                'A', "ingotAlloySteel", 'B', ModItems.BEARING_HIGH_SPEED,
                'H', "ingotHighPressureSteel", 'T', ModItems.TURBINE_SHAFT));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModReactors.TURBINE_MK3),
                "IBI", "HTH", "IBI",
                'I', "ingotInconel", 'B', ModItems.BEARING_HIGH_SPEED,
                'H', "ingotHighPressureSteel", 'T', ModItems.TURBINE_SHAFT));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModReactors.CONTROLLER_MK2),
                new ItemStack(ModReactors.CASING), ModItems.CONTROL_ROD_HEAD, "ingotAlloySteel"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModReactors.CONTROLLER_MK3),
                new ItemStack(ModReactors.CASING), ModItems.CONTROL_ROD_HEAD, "ingotInconel", "ingotHighPressureSteel"));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModReactors.CORE_CATCHER),
                "ZBZ", "BCB", "ZBZ",
                'Z', "ingotZircaloy", 'B', "dustBoronCarbide", 'C', new ItemStack(ModReactors.CASING)));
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
        // Bore : réduction de la poudre en lingot
        GameRegistry.addSmelting(ModItems.BORON_DUST, new ItemStack(ModItems.BORON_INGOT), 0.5f);
    }

    private static void registerAlloys() {
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.STEEL_INGOT), "ingotIron", "dustGraphite"));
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
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModBlocks.SHIELDING_BLOCK, 4),
                "LRL", "RSR", "LRL",
                'L', "ingotLead",
                'R', Blocks.OBSIDIAN,
                'S', "ingotSteel"));
        // Combinaison NRBC : plomb + laine jaune + vitre (casque)
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.HAZMAT_HELMET),
                "LLL", "LGL", 'L', "ingotLead", 'G', Blocks.GLASS_PANE));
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
        // Turbine MK1 : arbre + roulement au centre, acier et acier haute pression autour
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModReactors.TURBINE_MK1),
                "SBS", "HTH", "SBS",
                'S', "ingotSteel", 'B', ModItems.BEARING_HIGH_SPEED,
                'H', "ingotHighPressureSteel", 'T', ModItems.TURBINE_SHAFT));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.CONTROL_ROD_HEAD),
                "SBS", "SPS", "SBS",
                'S', "ingotSteel", 'B', "dustBoronCarbide", 'P', Blocks.STICKY_PISTON));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(ModItems.LEAD_CASK_EMPTY),
                "LSL", "L L", "LSL",
                'L', "ingotLead", 'S', "ingotSteel"));
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.LEAD_CASK_SEALED),
                ModItems.LEAD_CASK_EMPTY, ModItems.VITRIFIED_WASTE, "ingotLead"));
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
        GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(ModItems.POTASSIUM_IODIDE, 4),
                Blocks.WATERLILY, Blocks.WATERLILY, Items.SUGAR, Items.PAPER));
    }
}
