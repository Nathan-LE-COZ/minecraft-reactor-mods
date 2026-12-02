package com.newreactors.sim.reactor;

/** Règles de gabarit du multiblock MK1 (intérieur uniquement, hors casing). */
public final class StructureRules {

    /** Dimension max de l'intérieur par axe (ajustable en config). */
    public static final int MAX_INTERIOR_DIM = 15;
    /** Volume max de l'intérieur = MAX_INTERIOR_DIM³ (plafond absolu, config ≤ 15). */
    public static final int MAX_INTERIOR_VOLUME = MAX_INTERIOR_DIM * MAX_INTERIOR_DIM * MAX_INTERIOR_DIM;
    /** Dimension effective (config). Fixée par NRConfig au démarrage. */
    private static int effectiveDim = MAX_INTERIOR_DIM;

    public static void setEffectiveDim(int dim) {
        effectiveDim = Math.max(1, Math.min(MAX_INTERIOR_DIM, dim));
    }

    public static int getEffectiveDim() {
        return effectiveDim;
    }

    private StructureRules() {}

    /** Vrai si la boîte d'intérieur (dx, dy, dz en blocs) respecte la limite par axe. */
    public static boolean isWithinLimits(int dx, int dy, int dz) {
        return dx >= 1 && dy >= 1 && dz >= 1
                && dx <= effectiveDim && dy <= effectiveDim && dz <= effectiveDim;
    }

    /** Vrai si le volume d'intérieur est exploitable (au moins un bloc, pas plus que le max). */
    public static boolean isValidVolume(int volume) {
        return volume >= 1 && volume <= effectiveDim * effectiveDim * effectiveDim;
    }
}
