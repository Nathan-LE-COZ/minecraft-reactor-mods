package com.newreactors.sim.fluid;

import java.util.HashMap;
import java.util.Map;

/**
 * Opacité des fluides posés et dans les réservoirs. L'alpha est dans la texture (tools/fluid_animation.py, même
 * table) ; ici on dit seulement quels fluides passent en rendu translucide. Eau, acides clairs, solvant et vapeurs :
 * translucides ; UF6, Nébrium : opaques.
 */
public final class FluidLook {

    /** Alpha de la texture (0..255), à garder identique à ALPHA dans tools/fluid_animation.py. */
    private static final Map<String, Integer> ALPHA = new HashMap<>();

    static {
        ALPHA.put("demineralized_water", 140);
        ALPHA.put("boric_acid", 165);
        ALPHA.put("sulfuric_acid", 185);
        ALPHA.put("tbp_solvent", 185);
        ALPHA.put("hydrofluoric_acid", 150);
        ALPHA.put("clean_steam", 120);
        ALPHA.put("exhaust_steam", 120);
        ALPHA.put("contaminated_steam", 150);
    }

    private FluidLook() {}

    public static int alpha(String fluidName) {
        Integer a = fluidName == null ? null : ALPHA.get(fluidName);
        return a == null ? 255 : a;
    }

    public static boolean isTranslucent(String fluidName) {
        return alpha(fluidName) < 255;
    }
}
