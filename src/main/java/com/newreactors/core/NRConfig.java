package com.newreactors.core;

import net.minecraftforge.common.config.Configuration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/** Config du mod : config/newreactors.cfg. Valeurs par défaut = celles du cahier des charges. */
public final class NRConfig {

    private static Configuration cfg;
    private static final Map<String, int[]> ORES = new HashMap<>();

    /** Coupe la génération de nos minerais communs déjà fournis par un autre mod (cuivre, étain, plomb…). */
    public static boolean skipDuplicateOres = true;

    /** Manuel offert à la première connexion. */
    public static boolean giveManualOnFirstJoin = true;

    private NRConfig() {}

    public static void load(File dir) {
        cfg = new Configuration(new File(dir, "newreactors.cfg"));
        cfg.load();
        ore("uranium_ore", 4, 6, 5, 40);
        ore("zircon_ore", 6, 8, 0, 64);
        ore("fluorite_ore", 6, 9, 5, 60);
        ore("sulfur_ore", 5, 8, 0, 50);
        ore("boron_ore", 4, 7, 10, 60);
        ore("copper_ore", 6, 8, 0, 64);
        ore("nickel_ore", 5, 8, 0, 50);
        ore("tin_ore", 6, 8, 0, 64);
        ore("chromium_ore", 5, 8, 0, 50);
        ore("silver_ore", 4, 8, 0, 40);
        ore("titanium_ore", 4, 6, 0, 48);
        ore("baryte_ore", 5, 8, 10, 64);
        ore("lead_ore", 8, 8, 0, 60);
        ore("nebrium_ore_end", 6, 4, 10, 75); // End seulement, dans la pierre de l'End
        skipDuplicateOres = cfg.getBoolean("skipDuplicateOres", "compat", true,
                "Ne génère pas nos minerais communs (cuivre, étain, plomb, argent, nickel, soufre, titane, chrome) "
                        + "si un autre mod en fournit déjà un (dictionnaire de minerais)");
        giveManualOnFirstJoin = cfg.getBoolean("giveManualOnFirstJoin", "general", true,
                "Donne le Manuel de l'ingénieur à la première connexion");
        if (cfg.hasChanged()) cfg.save();
    }

    private static void ore(String name, int veins, int size, int minY, int maxY) {
        int v = cfg.getInt("veinsPerChunk", "worldgen." + name, veins, 0, 64, "Filons par chunk");
        int s = cfg.getInt("veinSize", "worldgen." + name, size, 1, 64, "Taille d'un filon");
        int lo = cfg.getInt("minY", "worldgen." + name, minY, 0, 255, "Y minimum");
        int hi = cfg.getInt("maxY", "worldgen." + name, maxY, 1, 255, "Y maximum");
        ORES.put(name, new int[] {v, s, lo, hi});
    }

    /** Coupe la génération d'un minerai (filons par chunk = 0). */
    public static void disableOre(String name) {
        int[] p = oreParams(name).clone();
        p[0] = 0;
        ORES.put(name, p);
    }

    /** {filons par chunk, taille, Y min, Y max} pour un minerai. Valeurs par défaut si non chargé. */
    public static int[] oreParams(String name) {
        int[] p = ORES.get(name);
        return p != null ? p : new int[] {4, 6, 0, 64};
    }
}
