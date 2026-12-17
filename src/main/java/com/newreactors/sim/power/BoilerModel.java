package com.newreactors.sim.power;

/**
 * Chaudière de démarrage (pur Java) : brûle un combustible de four, transforme l'eau en vapeur propre
 * pour une turbine MK1. Sert à alimenter les premières machines avant le premier réacteur.
 *
 * 100 mB/t de vapeur → turbine MK1 200 RF/t → alternateur cuivre + sous-station ≈ 176 RF/t sur le réseau BT.
 * Charbon (1 600 ticks au four) → 400 ticks de chauffe → 40 000 mB de vapeur ≈ 80 000 RF à la turbine.
 */
public final class BoilerModel {

    /** Vapeur produite par tick de chauffe (mB). */
    public static final int STEAM_PER_TICK = 100;
    /** Eau consommée par tick de chauffe (mB) : 1 mB d'eau → 10 mB de vapeur. */
    public static final int WATER_PER_TICK = 10;
    /** Durée de chauffe = temps de combustion au four / 4. */
    public static final int BURN_DIVISOR = 4;
    public static final int WATER_CAPACITY = 8_000;
    public static final int STEAM_CAPACITY = 8_000;
    /** Vapeur poussée par tick vers les voisins (tuyaux, turbines). */
    public static final int PUSH_PER_TICK = 1_000;
    /** Eau aspirée par source d'eau collée, par tick. */
    public static final int WATER_PER_SOURCE = 50;

    private BoilerModel() {}

    /** Ticks de chauffe pour un combustible de {@code furnaceBurnTime} ticks au four (0 = pas un combustible). */
    public static int burnTicks(int furnaceBurnTime) {
        return furnaceBurnTime <= 0 ? 0 : Math.max(1, furnaceBurnTime / BURN_DIVISOR);
    }

    /** Vapeur totale produite par un combustible (mB). */
    public static long steamPerFuel(int furnaceBurnTime) {
        return (long) burnTicks(furnaceBurnTime) * STEAM_PER_TICK;
    }

    /** Un tick de chauffe est possible : assez d'eau et de place pour la vapeur (sinon le feu est mis en veille). */
    public static boolean canBoil(int water, int steamRoom) {
        return water >= WATER_PER_TICK && steamRoom >= STEAM_PER_TICK;
    }
}
