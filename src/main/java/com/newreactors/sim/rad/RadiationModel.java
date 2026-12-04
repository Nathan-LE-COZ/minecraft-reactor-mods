package com.newreactors.sim.rad;

/**
 * Modèle de dose (pur Java). Débits en mSv/h, dose cumulée en mSv.
 * Blindage : combinaison NRBC complète ×0,1 (×0,02 avec cartouche HEPA), iodure de potassium ×0,5 (effet temporaire).
 */
public final class RadiationModel {

    /** Combinaison complète avec cartouche HEPA en service. */
    public static final double HAZMAT_FACTOR = 0.02;
    /** Combinaison complète sans cartouche HEPA utilisable. */
    public static final double HAZMAT_NO_FILTER_FACTOR = 0.1;
    /** Durée de vie d'une cartouche filtrante : 1 usure par seconde de service, 30 min. */
    public static final int FILTER_DURABILITY = 1800;
    public static final double IODINE_FACTOR = 0.5;
    /** Récupération fixe (mSv retirés par minute). Avant : 0,5, soit 100 min de nausées pour 300 mSv. */
    public static final double RECOVERY_PER_MINUTE = 5.0;
    /** Récupération proportionnelle : part de la dose retirée par minute (10 %, constante de temps 10 min). */
    public static final double RECOVERY_FRACTION_PER_MINUTE = 0.10;
    /** Réduction par pièce NRBC quand la tenue est incomplète (1 pièce ×0,85 … 3 pièces ×0,55). */
    public static final double PIECE_REDUCTION = 0.15;
    /** Seuil nausées (mSv). */
    public static final double SICKNESS_DOSE = 250.0;
    /** Seuil dégâts graves (mSv). */
    public static final double SEVERE_DOSE = 1000.0;
    /**
     * Dose maximale enregistrée (mSv). Au-delà, plus d'effet supplémentaire ; borne aussi les vieilles doses
     * accumulées avec l'ancienne récupération (0,5 mSv/min), qui donnaient des heures de nausées.
     */
    public static final double MAX_DOSE = 2000.0;

    private RadiationModel() {}

    /** Débit d'un combustible selon burnup (GWj/t) et enrichissement (% U-235). */
    public static double fuelRate(double burnupGwdPerTon, double enrichmentPct) {
        return 0.5 + 5.0 * Math.max(0, burnupGwdPerTon) + 0.2 * Math.max(0, enrichmentPct);
    }

    /** Dose reçue pendant {@code seconds} secondes à {@code rateMsvPerH}, selon l'équipement. */
    public static double exposure(double rateMsvPerH, boolean hazmat, boolean iodine, double seconds) {
        return exposure(rateMsvPerH, hazmat, hazmat, iodine, seconds);
    }

    /** Idem avec l'état de la cartouche HEPA : combinaison seule ×0,1, avec HEPA ×0,02. */
    public static double exposure(double rateMsvPerH, boolean hazmat, boolean hepa, boolean iodine, double seconds) {
        double suit = !hazmat ? 1.0 : hepa ? HAZMAT_FACTOR : HAZMAT_NO_FILTER_FACTOR;
        double f = suit * (iodine ? IODINE_FACTOR : 1.0);
        return Math.max(0, rateMsvPerH) * f * seconds / 3600.0;
    }

    /** Facteur de la tenue selon le nombre de pièces NRBC portées (0..4) et la cartouche HEPA (tenue complète seulement). */
    public static double suitFactor(int pieces, boolean hepa) {
        int n = Math.max(0, Math.min(4, pieces));
        if (n == 4) return hepa ? HAZMAT_FACTOR : HAZMAT_NO_FILTER_FACTOR;
        return 1.0 - PIECE_REDUCTION * n;
    }

    /** Dose reçue pendant {@code seconds} secondes avec {@code pieces} pièces NRBC. */
    public static double exposure(double rateMsvPerH, int pieces, boolean hepa, boolean iodine, double seconds) {
        double f = suitFactor(pieces, hepa) * (iodine ? IODINE_FACTOR : 1.0);
        return Math.max(0, rateMsvPerH) * f * seconds / 3600.0;
    }

    /** Dose retirée pendant {@code seconds} secondes : fixe + proportionnelle, sans dépasser la dose. */
    public static double recovery(double doseMsv, double seconds) {
        double d = Math.max(0, doseMsv);
        return Math.min(d, (RECOVERY_PER_MINUTE + RECOVERY_FRACTION_PER_MINUTE * d) * seconds / 60.0);
    }

    /** Dose bornée à [0, MAX_DOSE]. */
    public static double clampDose(double doseMsv) {
        return Math.max(0, Math.min(MAX_DOSE, doseMsv));
    }

    /** Minutes sans exposition pour repasser sous le seuil des nausées (0 si déjà dessous). */
    public static double minutesToRecover(double doseMsv) {
        double d = clampDose(doseMsv);
        if (d < SICKNESS_DOSE) return 0;
        double a = RECOVERY_PER_MINUTE, k = RECOVERY_FRACTION_PER_MINUTE;
        return Math.log((a + k * d) / (a + k * SICKNESS_DOSE)) / k;
    }

    /** 0 = aucun effet, 1 = nausées, 2 = dégâts graves. */
    public static int sicknessLevel(double doseMsv) {
        if (doseMsv >= SEVERE_DOSE) return 2;
        if (doseMsv >= SICKNESS_DOSE) return 1;
        return 0;
    }
}
