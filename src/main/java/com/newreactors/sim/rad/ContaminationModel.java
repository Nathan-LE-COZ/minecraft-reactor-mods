package com.newreactors.sim.rad;

/**
 * Zone de contamination après fusion du cœur (pur Java).
 * Débit maximal au centre, décroissance linéaire jusqu'à zéro au rayon.
 */
public final class ContaminationModel {

    /** Débit au centre de la zone (mSv/h). */
    public static final double PEAK_MSV_PER_H = 300.0;
    /** Rayon de la zone (blocs). */
    public static final double RADIUS_BLOCKS = 24.0;
    /** Durée de la contamination : 30 minutes (ticks). */
    public static final long DURATION_TICKS = 30L * 60L * 20L;
    /** Corium libéré par fusion (items). */
    public static final int CORIUM_PER_MELTDOWN = 4;

    private ContaminationModel() {}

    /** Débit à une distance donnée du centre (blocs), zone de rayon par défaut. 0 hors zone. */
    public static double rateAt(double distanceBlocks) {
        return rateAt(distanceBlocks, RADIUS_BLOCKS);
    }

    /** Débit à une distance donnée du centre d'une zone de rayon {@code radius} (blocs). 0 hors zone. */
    public static double rateAt(double distanceBlocks, double radius) {
        if (distanceBlocks < 0 || distanceBlocks >= radius) return 0;
        return PEAK_MSV_PER_H * (1.0 - distanceBlocks / radius);
    }
}
