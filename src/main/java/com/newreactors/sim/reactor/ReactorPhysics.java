package com.newreactors.sim.reactor;

import com.newreactors.sim.material.MaterialData;

/**
 * Physique du réacteur MK1 (pur Java).
 * Sortie : 100 à 2000 RF/t. Durée d'assemblage : 5 à 20 min selon la pureté.
 */
public final class ReactorPhysics {

    /** Plancher de sortie quand le réacteur tourne (RF/t). */
    public static final int MK1_MIN_RF = 100;
    /** Plafond de sortie MK1 (RF/t). */
    public static final int MK1_MAX_RF = 2000;
    /** Volume d'intérieur à partir duquel la taille du cœur est jugée pleine (7×7×7). */
    public static final double FULL_SIZE_VOLUME = 343.0;
    /** Enrichissement de référence du palier MK1 (% U-235). */
    public static final double REFERENCE_ENRICHMENT = 2.0;
    /** Durée min/max d'un assemblage MK1 (minutes réelles). */
    public static final double MIN_DURATION_MIN = 5.0;
    public static final double MAX_DURATION_MIN = 20.0;
    /** Ticks Minecraft par minute (20 ticks/s). */
    public static final int TICKS_PER_MINUTE = 1200;

    private ReactorPhysics() {}

    /** Qualité du combustible (0..1) : pureté × enrichissement relatif. */
    public static double quality(MaterialData fuel) {
        double enrichFactor = Math.min(fuel.getEnrichment() / REFERENCE_ENRICHMENT, 1.0);
        return clamp01(fuel.getPurity() * enrichFactor);
    }

    /**
     * Sortie instantanée en RF/t.
     * @param volume  volume d'intérieur du cœur (blocs)
     * @param quality qualité du combustible (0..1)
     * @param wear    usure de l'assemblage (0 = neuf, 1 = épuisé)
     */
    public static int outputRf(int volume, double quality, double wear) {
        return outputRf(ReactorTier.MK1, volume, quality, wear);
    }

    /** Sortie par palier : minRf à maxRf, pondérée par taille, qualité et usure. */
    public static int outputRf(ReactorTier tier, int volume, double quality, double wear) {
        double size = clamp01(volume / FULL_SIZE_VOLUME);
        double factor = clamp01(size * clamp01(quality) * (1.0 - clamp01(wear)));
        return (int) Math.round(tier.minRf + (tier.maxRf - tier.minRf) * factor);
    }

    /** Durée d'un assemblage par palier (minutes). */
    public static double durationMinutes(ReactorTier tier, double purity) {
        double p = clamp01(purity);
        return tier.maxDurationMin - (tier.maxDurationMin - tier.minDurationMin) * p;
    }

    public static double durationTicks(ReactorTier tier, double purity) {
        return durationMinutes(tier, purity) * TICKS_PER_MINUTE;
    }

    /** Durée d'un assemblage en minutes : pureté 1.0 → 5 min, pureté 0 → 20 min. */
    public static double durationMinutes(double purity) {
        double p = clamp01(purity);
        return MAX_DURATION_MIN - (MAX_DURATION_MIN - MIN_DURATION_MIN) * p;
    }

    /** Durée d'un assemblage en ticks. */
    public static double durationTicks(double purity) {
        return durationMinutes(purity) * TICKS_PER_MINUTE;
    }

    private static double clamp01(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
}
