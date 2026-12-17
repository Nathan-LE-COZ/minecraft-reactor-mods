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

    /** SAG Mill (EnderIO) : minerai propre au mod → {produit, nombre, produit bonus, chance bonus}. */
    public static final String[][] SAG_MILL = {
            {"uranium_ore", "raw_uraninite", "2", "", "0"},
            {"zircon_ore", "raw_zircon", "2", "", "0"},
            {"fluorite_ore", "fluorite_dust", "4", "", "0"},
            {"boron_ore", "boron_dust", "3", "", "0"},
            {"baryte_ore", "baryte_dust", "4", "", "0"},
            {"nebrium_ore", "raw_nebrium", "1", "raw_nebrium", "0.25"},
    };
    /** Coût d'un broyage SAG Mill (µI / RF), celui des minerais vanilla dans EnderIO. */
    public static final int SAG_ENERGY = 3600;

    private OreCompatRules() {}

    /** Recettes SAG Mill au format XML d'EnderIO (message IMC « recipe:sagmill »). */
    public static String sagMillXml() {
        StringBuilder b = new StringBuilder("<SAGMillRecipes><recipeGroup name=\"NewReactors\">");
        for (String[] r : SAG_MILL) {
            b.append("<recipe name=\"").append(r[0]).append("\" energyCost=\"").append(SAG_ENERGY).append("\">")
             .append("<input><itemStack modID=\"newreactors\" itemName=\"").append(r[0]).append("\"/></input><output>")
             .append("<itemStack modID=\"newreactors\" itemName=\"").append(r[1]).append("\" number=\"").append(r[2]).append("\"/>");
            if (!r[3].isEmpty()) {
                b.append("<itemStack modID=\"newreactors\" itemName=\"").append(r[3]).append("\" chance=\"").append(r[4]).append("\"/>");
            }
            b.append("</output></recipe>");
        }
        return b.append("</recipeGroup></SAGMillRecipes>").toString();
    }

    /** Vrai si notre minerai peut être cédé à un autre mod. */
    public static boolean isCommon(String ore) {
        return COMMON_ORES.containsKey(ore);
    }
}
