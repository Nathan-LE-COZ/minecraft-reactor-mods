package com.newreactors.sim.chem;

import com.newreactors.sim.material.MaterialData;

/**
 * Moteur de conversion pur Java (aucune dépendance Minecraft).
 *
 * Modèle de cascade : alimentation à FEED_PCT % U-235, queues (tails) à TAILS_PCT %.
 * Fraction massique du produit enrichi à x % : (F − T) / (x − T)  (bilan matière classique).
 */
public final class ChemEngine {

    /** Uranium naturel (% U-235). */
    public static final double FEED_PCT = 0.7;
    /** Appauvrissement des queues (% U-235). */
    public static final double TAILS_PCT = 0.2;

    /** Acide sulfurique consommé par crue traitée (mB). */
    public static final int ACID_PER_CRUSHED_MB = 100;
    /** Acide fluorhydrique consommé par yellowcake (mB). */
    public static final int HF_PER_YELLOWCAKE_MB = 400;
    /** UF6 naturel produit par yellowcake (mB, avant pertes). */
    public static final int UF6_PER_YELLOWCAKE_MB = 1000;
    /** Volume d'UF6 traité par cycle de centrifugation (mB, avant pertes). */
    public static final int CENTRIFUGE_BATCH_MB = 1000;

    private ChemEngine() {}

    /** Fraction du rendement conservée après pertes (0..1). */
    public static double yieldFactor(Tier tier) {
        return 1.0 - tier.lossFraction;
    }

    /** Pureté plafonnée par le palier, le reste de la matière est inchangé. */
    public static MaterialData applyTier(MaterialData in, Tier tier) {
        return new MaterialData(
                Math.min(in.getPurity(), tier.purity),
                in.getEnrichment(),
                in.getBurnup(),
                in.getRadioactivity(),
                in.getTemperature(),
                in.getPressure());
    }

    /** Fraction massique du flux de produit pour un enrichissement cible (sans pertes). */
    public static double productFraction(double productPct) {
        if (productPct <= FEED_PCT) {
            return 1.0; // pas d'enrichissement : tout le flux passe
        }
        return (FEED_PCT - TAILS_PCT) / (productPct - TAILS_PCT);
    }

    /**
     * Découpe un lot d'UF6 naturel en produit enrichi et en queues appauvries.
     * @return {productMb, tailsMb} ; la différence avec feedMb correspond aux pertes.
     */
    public static int[] centrifuge(Tier tier, int feedMb) {
        double frac = productFraction(tier.maxEnrichment);
        double y = yieldFactor(tier);
        int product = (int) Math.round(feedMb * frac * y);
        int tails = (int) Math.round(feedMb * (1.0 - frac) * y);
        return new int[] {product, tails};
    }

    /** Matière du produit enrichi : enrichissement au maximum du palier. */
    public static MaterialData enrichedProduct(MaterialData feed, Tier tier) {
        MaterialData base = applyTier(feed, tier);
        return new MaterialData(base.getPurity(), tier.maxEnrichment, base.getBurnup(),
                base.getRadioactivity(), base.getTemperature(), base.getPressure());
    }

    /** Matière des queues : enrichissement TAILS_PCT. */
    public static MaterialData tailsProduct(MaterialData feed, Tier tier) {
        MaterialData base = applyTier(feed, tier);
        return new MaterialData(base.getPurity(), TAILS_PCT, base.getBurnup(),
                base.getRadioactivity(), base.getTemperature(), base.getPressure());
    }

    /** UF6 appauvri consommé par lot de frittage MOX (mB) : matrice uranium du MOX. */
    public static final int UF6_PER_SINTER_BATCH_MB = 200;
    /** Reconversion (unité de conversion) : UF6 par poudre UO2 ou par lingot d'uranium appauvri. */
    public static final int UF6_PER_RECONVERSION_MB = 200;
    /** Pastilles produites par lot (1 poudre UO2 ou 1 poudre PuO2), avant pertes. */
    public static final int PELLETS_PER_SINTER_BATCH = 2;

    /** Matière d'une pastille frittée : enrichissement conservé, pureté plafonnée par le palier. */
    public static MaterialData pelletProduct(MaterialData feed, Tier tier) {
        return applyTier(feed, tier);
    }

    /**
     * Teneur fissile équivalente du MOX (% U-235 équivalent). Un MOX REP contient ~7-8 % de Pu,
     * soit environ 4,5 % d'U-235 équivalent. La matrice (uranium appauvri) donne la pureté.
     */
    public static final double MOX_EQUIVALENT_ENRICHMENT = 4.5;

    /** Pastille MOX : pureté de la matrice appauvrie plafonnée par le palier, teneur fissile du Pu. */
    public static MaterialData moxPelletProduct(MaterialData depletedMatrix, Tier tier) {
        MaterialData base = applyTier(depletedMatrix, tier);
        return new MaterialData(base.getPurity(), MOX_EQUIVALENT_ENRICHMENT, 0.0,
                base.getRadioactivity(), base.getTemperature(), base.getPressure());
    }

    /** Solvant TBP consommé par assemblage retraité (mB). */
    public static final int TBP_PER_PUREX_MB = 1000;

    /**
     * Répartition PUREX par assemblage refroidi (unités d'items, arrondies).
     * Ordre : {uranium retraité, oxyde de plutonium (PuO2), déchets vitrifiés}.
     * Ratio cible 94 / 1 / 5 : le plutonium et les déchets sont plancher à 1 pour rester visibles.
     */
    public static int[] purexSplit(Tier tier) {
        int uranium = outputCount(8, tier);
        return new int[] {uranium, 1, 1};
    }

    /** Nombre d'items produits à partir de {@code base}, après pertes du palier (minimum 1). */
    public static int outputCount(int base, Tier tier) {
        return Math.max(1, (int) Math.round(base * yieldFactor(tier)));
    }
}
