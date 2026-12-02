package com.newreactors.sim.reactor;

/** Règles de gabarit du multiblock MK1 (intérieur uniquement, hors casing). */
public final class StructureRules {

    /** Dimension max de l'intérieur par axe (ajustable en config). */
    public static final int MAX_INTERIOR_DIM = 15;
    /** Volume max de l'intérieur = MAX_INTERIOR_DIM³. */
    public static final int MAX_INTERIOR_VOLUME = MAX_INTERIOR_DIM * MAX_INTERIOR_DIM * MAX_INTERIOR_DIM;

    private StructureRules() {}

    /** Vrai si la boîte d'intérieur (dx, dy, dz en blocs) respecte la limite par axe. */
    public static boolean isWithinLimits(int dx, int dy, int dz) {
        return dx >= 1 && dy >= 1 && dz >= 1
                && dx <= MAX_INTERIOR_DIM && dy <= MAX_INTERIOR_DIM && dz <= MAX_INTERIOR_DIM;
    }

    /** Vrai si le volume d'intérieur est exploitable (au moins un bloc, pas plus que le max). */
    public static boolean isValidVolume(int volume) {
        return volume >= 1 && volume <= MAX_INTERIOR_VOLUME;
    }
}
