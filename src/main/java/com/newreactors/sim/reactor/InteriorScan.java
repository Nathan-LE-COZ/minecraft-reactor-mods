package com.newreactors.sim.reactor;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/**
 * Recherche de l'intérieur du réacteur : parcours de l'air depuis un bloc voisin du contrôleur.
 * Le contrôleur est sur la coque : un de ses voisins d'air est l'intérieur, un autre peut être l'extérieur.
 * On essaie donc chaque voisin séparément ; le côté extérieur échoue (trou ou limites dépassées).
 */
public final class InteriorScan {

    public enum Cell { AIR, SHELL, OTHER }

    /** Accès au monde : nature du bloc en (x, y, z). */
    public interface Grid {
        Cell at(int x, int y, int z);
    }

    /** Intérieur trouvé : volume et boîte englobante (bornes incluses). */
    public static final class Result {
        public final int volume, minX, minY, minZ, maxX, maxY, maxZ;

        Result(int volume, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
            this.volume = volume;
            this.minX = minX; this.minY = minY; this.minZ = minZ;
            this.maxX = maxX; this.maxY = maxY; this.maxZ = maxZ;
        }
    }

    private static final int[][] DIRS = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

    private InteriorScan() {}

    /** Essaie chaque voisin d'air du contrôleur (cx, cy, cz) ; renvoie le premier intérieur fermé valide, sinon null. */
    public static Result find(Grid g, ReactorTier t, int cx, int cy, int cz) {
        for (int[] d : DIRS) {
            int x = cx + d[0], y = cy + d[1], z = cz + d[2];
            if (g.at(x, y, z) != Cell.AIR) continue;
            Result r = scan(g, t, x, y, z, cx, cy, cz);
            if (r != null) return r;
        }
        return null;
    }

    /** Parcours depuis (sx, sy, sz). Null si l'air touche autre chose que la coque, ou dépasse les limites du palier. */
    public static Result scan(Grid g, ReactorTier t, int sx, int sy, int sz, int cx, int cy, int cz) {
        Set<Long> seen = new HashSet<>();
        Deque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{sx, sy, sz});
        int minX = sx, maxX = sx, minY = sy, maxY = sy, minZ = sz, maxZ = sz;
        while (!queue.isEmpty()) {
            int[] p = queue.poll();
            if (!seen.add(key(p[0], p[1], p[2]))) continue;
            if (!StructureRules.isValidVolume(t, seen.size())) return null;
            minX = Math.min(minX, p[0]); maxX = Math.max(maxX, p[0]);
            minY = Math.min(minY, p[1]); maxY = Math.max(maxY, p[1]);
            minZ = Math.min(minZ, p[2]); maxZ = Math.max(maxZ, p[2]);
            if (!StructureRules.isWithinLimits(t, maxX - minX + 1, maxY - minY + 1, maxZ - minZ + 1)) return null;
            for (int[] d : DIRS) {
                int x = p[0] + d[0], y = p[1] + d[1], z = p[2] + d[2];
                if (x == cx && y == cy && z == cz) continue;
                Cell c = g.at(x, y, z);
                if (c == Cell.AIR) {
                    if (!seen.contains(key(x, y, z))) queue.add(new int[]{x, y, z});
                } else if (c != Cell.SHELL) {
                    return null; // trou dans la coque
                }
            }
        }
        return new Result(seen.size(), minX, minY, minZ, maxX, maxY, maxZ);
    }

    /** Même codage que BlockPos.toLong (26 / 12 / 26 bits). */
    private static long key(int x, int y, int z) {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (y & 0xFFF) << 26) | (z & 0x3FFFFFF);
    }
}
