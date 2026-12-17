package com.newreactors.sim.reactor;

/**
 * Forme du cratère de fusion (pur Java). Parcours par coquilles de Chebyshev k = 0..R (onde qui part du centre) ;
 * bord déchiqueté : rayon local entre 85 % et 100 % de R, tiré d'un hachage des coordonnées.
 */
public final class CraterShape {

    private CraterShape() {}

    public interface Visitor {
        void visit(int dx, int dy, int dz);
    }

    /** Visite toutes les positions à distance de Chebyshev exactement k. Renvoie le nombre visité. */
    public static int shell(int k, Visitor v) {
        int n = 0;
        if (k == 0) { v.visit(0, 0, 0); return 1; }
        for (int dx = -k; dx <= k; dx++) {
            for (int dy = -k; dy <= k; dy++) {
                if (Math.abs(dx) == k || Math.abs(dy) == k) {
                    for (int dz = -k; dz <= k; dz++) { v.visit(dx, dy, dz); n++; }
                } else {
                    v.visit(dx, dy, -k); v.visit(dx, dy, k); n += 2;
                }
            }
        }
        return n;
    }

    /** Vrai si le décalage (dx, dy, dz) est dans le cratère de rayon r (bord déchiqueté selon la position absolue). */
    public static boolean inside(int dx, int dy, int dz, int r, int x, int y, int z) {
        double d2 = (double) dx * dx + (double) dy * dy + (double) dz * dz;
        double inner = 0.85 * r;
        if (d2 <= inner * inner) return true;
        double rr = r * (0.85 + 0.15 * hash01(x, y, z));
        return d2 <= rr * rr;
    }

    static double hash01(int x, int y, int z) {
        long h = x * 73856093L ^ y * 19349663L ^ z * 83492791L;
        h ^= (h >>> 13);
        h *= 0x5bd1e995L;
        h ^= (h >>> 15);
        return (h & 0xFFFF) / 65535.0;
    }
}
