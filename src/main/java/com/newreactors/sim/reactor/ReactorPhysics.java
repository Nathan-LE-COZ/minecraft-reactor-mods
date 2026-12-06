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

    /**
     * Sortie par palier : minRf à maxRf, pondérée par taille (volume / volume max du palier),
     * qualité et usure.
     */
    public static int outputRf(ReactorTier tier, int volume, double quality, double wear) {
        double size = clamp01((double) volume / tier.maxVolume());
        double factor = clamp01(size * clamp01(quality) * (1.0 - clamp01(wear)));
        return (int) Math.round(tier.minRf + (tier.maxRf - tier.minRf) * factor);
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
