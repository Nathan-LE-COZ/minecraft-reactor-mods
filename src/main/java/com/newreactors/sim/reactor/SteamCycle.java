package com.newreactors.sim.reactor;

/**
 * Cycle vapeur simplifié : le réacteur produit de la vapeur propre, la turbine la convertit en RF.
 * Rendement global RF_PER_MB (RF par mB de vapeur).
 */
public final class SteamCycle {

    /** Rendement turbine MK1 : RF produits par mB de vapeur propre. */
    public static final double RF_PER_MB = 2.0;

    private SteamCycle() {}

    /** Vapeur (mB) nécessaire pour produire {@code rf} RF/t. Arrondi au supérieur. */
    public static int steamForRf(int rf) {
        return (int) Math.ceil(Math.max(0, rf) / RF_PER_MB);
    }

    /** RF/t produits à partir de {@code mb} de vapeur. Arrondi à l'inférieur. */
    public static int rfForSteam(int mb) {
        return (int) Math.floor(Math.max(0, mb) * RF_PER_MB);
    }
}
