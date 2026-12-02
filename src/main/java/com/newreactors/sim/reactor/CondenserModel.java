package com.newreactors.sim.reactor;

/**
 * Condenseur (pur Java). La vapeur détendue en sortie de turbine est condensée si le condenseur a
 * assez de refroidissement : tour aéroréfrigérante (blocs connectés) ou prise d'eau (sources d'eau adjacentes).
 *
 * - Capacité (mB de vapeur/tick) = tours × TOWER_MB_PER_BLOCK + sources × WATER_SOURCE_MB.
 * - Complément : eau de refroidissement amenée par tuyau/réservoir, consommée à raison de
 *   1 mB pour COOLING_WATER_RATIO mB de vapeur (circuit ouvert, l'eau réchauffée est rejetée).
 * - Condensat : 1 mB d'eau déminéralisée pour CONDENSATE_RATIO mB de vapeur (le réacteur consomme 1 mB/tick ;
 *   MK1 à pleine puissance ≈ 1 000 mB/t de vapeur → 1 mB/t d'eau : boucle fermée).
 * - Turbine MK2/MK3 : la vapeur non condensée ne rend que NO_CONDENSER_EFFICIENCY (contre-pression).
 *   MK1 (cycle expérimental, cheminée) : pas de pénalité.
 */
public final class CondenserModel {

    public static final int TOWER_MB_PER_BLOCK = 100_000;
    /** Blocs de tour comptés au maximum (64 × 100 000 = 6,4 M mB/t, au-dessus d'une turbine MK3). */
    public static final int MAX_TOWER_BLOCKS = 64;
    public static final int WATER_SOURCE_MB = 2_000;
    public static final int CONDENSATE_RATIO = 1_000;
    /** mB de vapeur condensés par mB d'eau de refroidissement amenée par tuyau (1 source = 20 mB/t). */
    public static final int COOLING_WATER_RATIO = 100;
    public static final double NO_CONDENSER_EFFICIENCY = 0.5;

    private CondenserModel() {}

    /** Capacité de condensation (mB de vapeur par tick). */
    public static long capacity(int towerBlocks, int waterSources) {
        int t = Math.max(0, Math.min(MAX_TOWER_BLOCKS, towerBlocks));
        return (long) t * TOWER_MB_PER_BLOCK + (long) Math.max(0, waterSources) * WATER_SOURCE_MB;
    }

    /** Eau de refroidissement (mB) consommée pour condenser {@code steamMb} au-delà de la capacité fixe, bornée au stock. */
    public static int coolingWaterNeeded(long steamMb, int stockMb) {
        if (steamMb <= 0 || stockMb <= 0) return 0;
        long need = (steamMb + COOLING_WATER_RATIO - 1) / COOLING_WATER_RATIO;
        return (int) Math.min(stockMb, need);
    }

    /**
     * Eau produite : (reste + vapeur) / CONDENSATE_RATIO. Renvoie {eau mB, nouveau reste}.
     * Le reste (vapeur pas encore convertie) est gardé par le condenseur entre les ticks.
     */
    public static long[] condensate(long remainder, long steamMb) {
        long total = Math.max(0, remainder) + Math.max(0, steamMb);
        return new long[] {total / CONDENSATE_RATIO, total % CONDENSATE_RATIO};
    }

    /** RF/t de la turbine pour {@code mb} de vapeur dont {@code condensedMb} condensés. */
    public static int turbineRf(TurbineTier tier, int mb, int condensedMb) {
        int m = Math.max(0, mb);
        int c = Math.max(0, Math.min(m, condensedMb));
        double eff = tier == TurbineTier.MK1 ? 1.0 : NO_CONDENSER_EFFICIENCY;
        return SteamCycle.rfForSteam(c) + (int) Math.floor(SteamCycle.rfForSteam(m - c) * eff);
    }
}
