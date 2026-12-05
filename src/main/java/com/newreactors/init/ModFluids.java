// GÉNÉRÉ par tools/gen_content.py — ne pas éditer à la main.

package com.newreactors.init;

import com.newreactors.core.NRFluid;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

public final class ModFluids {
    public static Fluid UF6_NATURAL;
    public static Fluid UF6_ENRICHED;
    public static Fluid UF6_DEPLETED;
    public static Fluid SULFURIC_ACID;
    public static Fluid HYDROFLUORIC_ACID;
    public static Fluid TBP_SOLVENT;
    public static Fluid BORIC_ACID;
    public static Fluid DEMINERALIZED_WATER;
    public static Fluid CLEAN_STEAM;
    public static Fluid CONTAMINATED_STEAM;
    public static Fluid EXHAUST_STEAM;
    public static Fluid MOLTEN_NEBRIUM;
    public static Fluid ENRICHED_NEBRIUM;
    public static Fluid DEPLETED_NEBRIUM;

    public static void register() {
        UF6_NATURAL = new NRFluid("uf6_natural", true, -1).register();
        UF6_ENRICHED = new NRFluid("uf6_enriched", true, -1).register();
        UF6_DEPLETED = new NRFluid("uf6_depleted", true, -1).register();
        SULFURIC_ACID = new NRFluid("sulfuric_acid", false, 1).register();
        HYDROFLUORIC_ACID = new NRFluid("hydrofluoric_acid", true, -1).register();
        TBP_SOLVENT = new NRFluid("tbp_solvent", false, 1).register();
        BORIC_ACID = new NRFluid("boric_acid", false, 1).register();
        DEMINERALIZED_WATER = new NRFluid("demineralized_water", false, 1).register();
        CLEAN_STEAM = new NRFluid("clean_steam", true, -1).register();
        CONTAMINATED_STEAM = new NRFluid("contaminated_steam", true, -1).register();
        EXHAUST_STEAM = new NRFluid("exhaust_steam", true, -1).register();
        MOLTEN_NEBRIUM = new NRFluid("molten_nebrium", false, 3000).register();
        ENRICHED_NEBRIUM = new NRFluid("enriched_nebrium", false, 3000).register();
        DEPLETED_NEBRIUM = new NRFluid("depleted_nebrium", false, 3000).register();
        ALL = new Fluid[] {UF6_NATURAL, UF6_ENRICHED, UF6_DEPLETED, SULFURIC_ACID, HYDROFLUORIC_ACID, TBP_SOLVENT, BORIC_ACID, DEMINERALIZED_WATER, CLEAN_STEAM, CONTAMINATED_STEAM, EXHAUST_STEAM, MOLTEN_NEBRIUM, ENRICHED_NEBRIUM, DEPLETED_NEBRIUM};
    }

    /** Rempli dans register() : un tableau initialisé à la déclaration capturerait null. */
    public static Fluid[] ALL;
    public static int count() { return ALL.length; }
}
