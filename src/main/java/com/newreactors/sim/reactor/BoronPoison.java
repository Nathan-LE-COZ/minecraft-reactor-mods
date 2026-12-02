package com.newreactors.sim.reactor;

/**
 * Poison neutronique au bore (acide borique injecté, MK3 uniquement).
 * Facteur multiplicatif sur la puissance : 1 à 0 mB, 0,5 à BORON_HALF_MB, décroît sans jamais atteindre 0.
 * Constantes à régler (pas de config encore).
 */
public final class BoronPoison {

    /** Quantité (mB) qui divise la puissance par deux. */
    public static final double BORON_HALF_MB = 500.0;
    /** Consommation (mB) du réservoir pendant la production, 1 mB toutes les N ticks. */
    public static final int CONSUMPTION_PERIOD_TICKS = 20;

    private BoronPoison() {}

    public static double factor(int boronMb) {
        if (boronMb <= 0) return 1.0;
        return 1.0 / (1.0 + boronMb / BORON_HALF_MB);
    }
}
