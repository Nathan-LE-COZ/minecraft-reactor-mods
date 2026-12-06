package com.newreactors.sim.chem;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Règles de compatibilité (pur Java) : minerais communs qu'on cède aux autres mods, nom de la vapeur générique.
 * Uraninite, zircon, fluorite, bore, baryte, Nébrium : propres au mod, toujours générés.
 */
public final class OreCompatRules {

    /** Nom Forge de la vapeur des autres mods (Thermal Foundation, Mekanism, Railcraft). */
    public static final String FOREIGN_STEAM = "steam";

    /** Notre minerai → clés du dictionnaire qui, fournies par un autre mod, coupent sa génération. */
    public static final Map<String, String[]> COMMON_ORES;

    static {
        Map<String, String[]> m = new LinkedHashMap<>();
        m.put("copper_ore", new String[] {"oreCopper"});
        m.put("tin_ore", new String[] {"oreTin"});
        m.put("lead_ore", new String[] {"oreLead", "oreGalena"});
        m.put("silver_ore", new String[] {"oreSilver"});
        m.put("nickel_ore", new String[] {"oreNickel"});
        m.put("sulfur_ore", new String[] {"oreSulfur"});
        m.put("titanium_ore", new String[] {"oreTitanium", "oreIlmenite"});
        m.put("chromium_ore", new String[] {"oreChromium", "oreChrome"});
        COMMON_ORES = Collections.unmodifiableMap(m);
    }

    private OreCompatRules() {}

    /** Vrai si notre minerai peut être cédé à un autre mod. */
    public static boolean isCommon(String ore) {
        return COMMON_ORES.containsKey(ore);
    }
}
