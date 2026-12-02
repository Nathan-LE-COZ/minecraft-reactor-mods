package com.newreactors.sim.reactor;

/** Règles de gabarit du multiblock (intérieur uniquement, hors casing). Limites par palier, cf. ReactorTier. */
public final class StructureRules {

    private StructureRules() {}

    /** Vrai si la boîte d'intérieur (dx, dy, dz en blocs) respecte la dimension max du palier. */
    public static boolean isWithinLimits(ReactorTier tier, int dx, int dy, int dz) {
        int max = tier.maxInteriorDim;
        return dx >= 1 && dy >= 1 && dz >= 1 && dx <= max && dy <= max && dz <= max;
    }

    /** Vrai si le volume d'intérieur est exploitable (au moins un bloc, pas plus que le volume max du palier). */
    public static boolean isValidVolume(ReactorTier tier, int volume) {
        return volume >= 1 && volume <= tier.maxVolume();
    }
}
