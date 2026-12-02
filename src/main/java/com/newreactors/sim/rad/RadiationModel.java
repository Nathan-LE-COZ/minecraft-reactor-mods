package com.newreactors.sim.rad;

/**
 * Modèle de dose (pur Java). Débits en mSv/h, dose cumulée en mSv.
 * Blindage : combinaison NRBC complète ×0.1, iodure de potassium ×0.5 (effet temporaire).
 */
public final class RadiationModel {

    /** Combinaison complète avec cartouche HEPA en service. */
    public static final double HAZMAT_FACTOR = 0.1;
    /** Combinaison complète sans cartouche HEPA utilisable. */
    public static final double HAZMAT_NO_FILTER_FACTOR = 0.3;
    /** Durée de vie d'une cartouche filtrante : 1 usure par seconde de service, 30 min. */
    public static final int FILTER_DURABILITY = 1800;
    public static final double IODINE_FACTOR = 0.5;
    /** Dose en dessous de laquelle la personne se remet (mSv retirés par minute). */
    public static final double RECOVERY_PER_MINUTE = 0.5;
    /** Seuil nausées (mSv). */
    public static final double SICKNESS_DOSE = 250.0;
    /** Seuil dégâts graves (mSv). */
    public static final double SEVERE_DOSE = 1000.0;

    private RadiationModel() {}

    /** Débit d'un combustible selon burnup (GWj/t) et enrichissement (% U-235). */
    public static double fuelRate(double burnupGwdPerTon, double enrichmentPct) {
        return 0.5 + 5.0 * Math.max(0, burnupGwdPerTon) + 0.2 * Math.max(0, enrichmentPct);
    }

    /** Dose reçue pendant {@code seconds} secondes à {@code rateMsvPerH}, selon l'équipement. */
    public static double exposure(double rateMsvPerH, boolean hazmat, boolean iodine, double seconds) {
        return exposure(rateMsvPerH, hazmat, hazmat, iodine, seconds);
    }

    /** Idem avec l'état de la cartouche HEPA : combinaison seule ×0,3, avec HEPA ×0,1. */
    public static double exposure(double rateMsvPerH, boolean hazmat, boolean hepa, boolean iodine, double seconds) {
        double suit = !hazmat ? 1.0 : hepa ? HAZMAT_FACTOR : HAZMAT_NO_FILTER_FACTOR;
        double f = suit * (iodine ? IODINE_FACTOR : 1.0);
        return Math.max(0, rateMsvPerH) * f * seconds / 3600.0;
    }

    /** 0 = aucun effet, 1 = nausées, 2 = dégâts graves. */
    public static int sicknessLevel(double doseMsv) {
        if (doseMsv >= SEVERE_DOSE) return 2;
        if (doseMsv >= SICKNESS_DOSE) return 1;
        return 0;
    }
}
