package com.newreactors.sim.reactor;

/**
 * Paliers de réacteur. Gabarit intérieur max par axe : MK1 9, MK2 15, MK3 30 blocs.
 * Plages validées : MK1 100–2 000 RF/t (5–20 min), MK2 500–10 000 RF/t (20–30 min), MK3 10 k–10 M RF/t (30–60 min).
 */
public enum ReactorTier {
    MK1("mk1", 9, 100, 2_000, 5.0, 20.0),
    MK2("mk2", 15, 500, 10_000, 20.0, 30.0),
    MK3("mk3", 30, 10_000, 10_000_000, 30.0, 60.0);

    public final String id;
    /** Dimension max de l'intérieur par axe (blocs). */
    public final int maxInteriorDim;
    public final int minRf;
    public final int maxRf;
    /** Durée d'un assemblage (minutes) pour pureté 1.0 / 0.0. */
    public final double minDurationMin;
    public final double maxDurationMin;

    ReactorTier(String id, int maxInteriorDim, int minRf, int maxRf, double minDurationMin, double maxDurationMin) {
        this.id = id;
        this.maxInteriorDim = maxInteriorDim;
        this.minRf = minRf;
        this.maxRf = maxRf;
        this.minDurationMin = minDurationMin;
        this.maxDurationMin = maxDurationMin;
    }

    /** Volume d'intérieur max (dim³) : sert de référence pleine taille. */
    public int maxVolume() {
        return maxInteriorDim * maxInteriorDim * maxInteriorDim;
    }

    /** Ce palier possède-t-il un Core Catcher (récupérateur de corium) ? */
    public boolean hasCoreCatcher() {
        return this == MK3;
    }
}
