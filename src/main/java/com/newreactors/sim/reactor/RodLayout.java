package com.newreactors.sim.reactor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Disposition des barres visibles dans le réacteur : une colonne tous les 2 blocs de l'intérieur,
 * triées du centre vers les bords (le chargement remplit d'abord le centre).
 */
public final class RodLayout {

    private RodLayout() {}

    /** Colonnes (dx, dz) relatives au coin minimal de l'intérieur, pour un intérieur large de w × d. */
    public static List<int[]> columns(int w, int d) {
        List<int[]> out = new ArrayList<>();
        for (int x = 0; x < w; x += 2) {
            for (int z = 0; z < d; z += 2) out.add(new int[]{x, z});
        }
        final double cx = (w - 1) / 2.0, cz = (d - 1) / 2.0;
        out.sort(Comparator.comparingDouble(c -> (c[0] - cx) * (c[0] - cx) + (c[1] - cz) * (c[1] - cz)));
        return out;
    }

    /** Colonnes chargées : proportionnel au nombre d'assemblages (sur {@code slots}), au moins 1 s'il y en a. */
    public static int loadedColumns(int columns, int assemblies, int slots) {
        if (assemblies <= 0 || columns <= 0 || slots <= 0) return 0;
        int n = (int) Math.ceil(columns * Math.min(assemblies, slots) / (double) slots);
        return Math.max(1, Math.min(columns, n));
    }
}
