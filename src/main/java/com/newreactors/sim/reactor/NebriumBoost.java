package com.newreactors.sim.reactor;

/**
 * Boost au Nébrium enrichi (réacteur MK3) : production × (1 + MAX_EXTRA × remplissage du réservoir enrichi).
 * Chaleur et eau suivent la production (même facteur) ; usure du combustible × wearFactor.
 * CONSUMPTION_MB d'enrichi consommés par période (5 mB/s) en production, transformés en autant d'appauvri.
 * Sans enrichi, ou réservoir d'appauvri plein : pas de boost. Constantes à équilibrer en jeu.
 */
public final class NebriumBoost {

    public static final int CAPACITY_MB = 4000;
    /** Boost maximal ajouté (×3 au total réservoir plein). */
    public static final double MAX_EXTRA = 2.0;
    public static final int CONSUMPTION_PERIOD_TICKS = 20;
    /** mB d'enrichi consommés (et d'appauvri rendus) par période : 5 mB/s. */
    public static final int CONSUMPTION_MB = 5;
    /** Usure du combustible au boost maximal (interpolée). */
    public static final double MAX_WEAR = 1.5;

    private NebriumBoost() {}

    public static boolean active(int enrichedMb, int depletedMb) {
        return enrichedMb > 0 && depletedMb < CAPACITY_MB;
    }

    public static double factor(int enrichedMb, int depletedMb) {
        if (!active(enrichedMb, depletedMb)) return 1.0;
        return 1.0 + MAX_EXTRA * Math.min(1.0, enrichedMb / (double) CAPACITY_MB);
    }

    /** Usure : 1 sans boost, MAX_WEAR au boost maximal. */
    public static double wearFactor(double boost) {
        double t = Math.max(0.0, Math.min(1.0, (boost - 1.0) / MAX_EXTRA));
        return 1.0 + (MAX_WEAR - 1.0) * t;
    }
}
