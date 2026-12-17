package com.newreactors.sim.reactor;

import com.newreactors.sim.material.MaterialData;

/**
 * Physique des réacteurs (pur Java).
 * Sortie : bornes du palier. Durée d'assemblage : bornes du palier selon la pureté.
 */
public final class ReactorPhysics {

    /** Bornes MK1 (raccourcis, cf. ReactorTier). */
    public static final int MK1_MIN_RF = ReactorTier.MK1.minRf;
    public static final int MK1_MAX_RF = ReactorTier.MK1.maxRf;
    /** Enrichissement de référence (% U-235) : au-delà, la qualité ne progresse plus. */
    public static final double REFERENCE_ENRICHMENT = 2.0;
    /** Ticks Minecraft par minute (20 ticks/s). */
    public static final int TICKS_PER_MINUTE = 1200;

    private ReactorPhysics() {}

    /** Qualité du combustible (0..1) : pureté × enrichissement relatif. */
    public static double quality(MaterialData fuel) {
        double enrichFactor = Math.min(fuel.getEnrichment() / REFERENCE_ENRICHMENT, 1.0);
        return clamp01(fuel.getPurity() * enrichFactor);
    }

    /** Sortie MK1 (raccourci). */
    public static int outputRf(int volume, double quality, double wear) {
        return outputRf(ReactorTier.MK1, volume, quality, wear);
    }

    /** Usure (burnup / max) sous laquelle l'assemblage donne toute sa puissance. */
    public static final double WEAR_KNEE = 0.7;
    /** Puissance restante en fin de vie (usure 1.0). */
    public static final double END_OF_LIFE_FACTOR = 0.5;

    /**
     * Sortie par palier : minRf à maxRf, pondérée par taille, qualité et usure.
     * Taille : côté moyen de l'intérieur (∛volume) / côté max du palier — une cuve 3×3×3 MK1 vaut 1/3, pas 1/27.
     * Usure : pleine puissance jusqu'à 70 % du burnup, puis baisse linéaire jusqu'à 50 % en fin de vie.
     */
    public static int outputRf(ReactorTier tier, int volume, double quality, double wear) {
        double size = sizeFactor(tier, volume);
        double factor = clamp01(size * clamp01(quality) * wearFactor(wear));
        return (int) Math.round(tier.minRf + (tier.maxRf - tier.minRf) * factor);
    }

    /** Facteur de taille 0..1 : ∛volume / côté max du palier. */
    public static double sizeFactor(ReactorTier tier, int volume) {
        return clamp01(Math.cbrt(Math.max(0, volume)) / tier.maxInteriorDim);
    }

    /** Facteur d'usure : 1 jusqu'à {@link #WEAR_KNEE}, puis linéaire jusqu'à {@link #END_OF_LIFE_FACTOR} à 1.0. */
    public static double wearFactor(double wear) {
        double w = clamp01(wear);
        if (w <= WEAR_KNEE) return 1.0;
        return 1.0 - (1.0 - END_OF_LIFE_FACTOR) * (w - WEAR_KNEE) / (1.0 - WEAR_KNEE);
    }

    /** Durée d'un assemblage par palier (minutes) : pureté 1.0 → min, pureté 0 → max. */
    public static double durationMinutes(ReactorTier tier, double purity) {
        double p = clamp01(purity);
        return tier.maxDurationMin - (tier.maxDurationMin - tier.minDurationMin) * p;
    }

    /** Durée MK1 (raccourci). */
    public static double durationMinutes(double purity) {
        return durationMinutes(ReactorTier.MK1, purity);
    }

    public static double durationTicks(double purity) {
        return durationTicks(ReactorTier.MK1, purity);
    }

    public static double durationTicks(ReactorTier tier, double purity) {
        return durationMinutes(tier, purity) * TICKS_PER_MINUTE;
    }

    private static double clamp01(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    /** Rayon du cratère de fusion (blocs) : min (plus petit intérieur) / max (intérieur max) par palier. */
    public static final int[][] EXPLOSION_RADIUS = {{10, 15}, {30, 45}, {50, 75}};

    /**
     * Rayon du cratère selon le palier et le volume intérieur : MK1 10–15, MK2 30–45, MK3 50–75 blocs.
     * Interpolé sur la taille linéaire (∛volume − 1) / (dim max − 1), bornée 0..1.
     */
    public static int explosionRadius(ReactorTier tier, int interiorVolume) {
        int[] r = EXPLOSION_RADIUS[tier.ordinal()];
        double side = Math.cbrt(Math.max(1, interiorVolume));
        double t = Math.max(0.0, Math.min(1.0, (side - 1.0) / (tier.maxInteriorDim - 1.0)));
        return (int) Math.round(r[0] + (r[1] - r[0]) * t);
    }
}
