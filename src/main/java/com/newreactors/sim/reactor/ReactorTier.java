package com.newreactors.sim.reactor;

/**
 * Paliers de réacteur. Même gabarit pour les trois (intérieur ≤ 15), seules la sortie et la durée changent.
 * Plages validées : MK1 100–2 000 RF/t (5–20 min), MK2 500–10 000 RF/t (20–30 min), MK3 10 k–10 M RF/t (30–60 min).
 */
public enum ReactorTier {
    MK1("mk1", 100, 2_000, 5.0, 20.0),
    MK2("mk2", 500, 10_000, 20.0, 30.0),
    MK3("mk3", 10_000, 10_000_000, 30.0, 60.0);

    public final String id;
    public final int minRf;
    public final int maxRf;
    /** Durée d'un assemblage (minutes) pour pureté 1.0 / 0.0. */
    public final double minDurationMin;
    public final double maxDurationMin;

    ReactorTier(String id, int minRf, int maxRf, double minDurationMin, double maxDurationMin) {
        this.id = id;
        this.minRf = minRf;
        this.maxRf = maxRf;
        this.minDurationMin = minDurationMin;
        this.maxDurationMin = maxDurationMin;
    }

    /** Ce palier possède-t-il un Core Catcher (récupérateur de corium) ? */
    public boolean hasCoreCatcher() {
        return this == MK3;
    }
}
