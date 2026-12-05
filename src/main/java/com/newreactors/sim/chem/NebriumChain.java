package com.newreactors.sim.chem;

/**
 * Chaîne du Nébrium (matériau fictif) : minerai -> brut -> poussière (concasseur) -> Nébrium fondu (fonderie)
 * -> enrichi + appauvri (centrifugeuse MK3) ; l'appauvri est retraité en acide borique (mélangeur).
 * Constantes à équilibrer en jeu.
 */
public final class NebriumChain {

    /** Concasseur : poussières par Nébrium brut (avant pertes du palier). */
    public static final int DUST_PER_RAW = 2;
    /** Fonderie : Nébrium fondu (mB) par poussière (avant pertes du palier). */
    public static final int MOLTEN_PER_DUST_MB = 250;
    /** Centrifugeuse : lot de Nébrium fondu (mB) et fractions produites. */
    public static final int CENTRIFUGE_BATCH_MB = 1000;
    public static final double ENRICHED_FRACTION = 0.10;

    private NebriumChain() {}

    public static int moltenMb(Tier tier) {
        return (int) Math.round(MOLTEN_PER_DUST_MB * ChemEngine.yieldFactor(tier));
    }

    /** L'enrichissement du Nébrium exige une centrifugeuse MK3. */
    public static boolean canEnrich(Tier tier) {
        return tier == Tier.MK3;
    }

    public static int enrichedMb(Tier tier) {
        return (int) Math.round(CENTRIFUGE_BATCH_MB * ENRICHED_FRACTION * ChemEngine.yieldFactor(tier));
    }

    public static int depletedMb(Tier tier) {
        return (int) Math.round(CENTRIFUGE_BATCH_MB * (1.0 - ENRICHED_FRACTION) * ChemEngine.yieldFactor(tier));
    }
}
