package com.newreactors.sim.reactor;

/**
 * Télémétrie indicative du réacteur (pur Java). Valeurs d'affichage dérivées de l'état du jeu :
 * elles ne pilotent pas la simulation (sauf la pression, qui suit le pressuriseur).
 *
 * - k_eff : 0 sans combustible ; 0,90 barres insérées ; jusqu'à ~1,02 barres retirées, combustible neuf.
 * - Puissance thermique : RF/t × MWTH_PER_RF (MK3 10 M RF/t ≈ 4 500 MWth, ordre de grandeur d'un EPR).
 * - Température cœur : 20 °C à 0 % de chaleur, ~2 820 °C à 100 % (fusion de l'UO2).
 * - Pression primaire : 1 bar à froid, nominale à 50 % de chaleur, double à 100 % (surpression).
 */
public final class ReactorTelemetry {

    /** MWth par RF/t de sortie. */
    public static final double MWTH_PER_RF = 4.5e-4;
    public static final double AMBIENT_C = 20.0;
    /** °C par % de chaleur. */
    public static final double C_PER_HEAT = 28.0;
    /** k_eff barres insérées à fond (sous-critique). */
    public static final double K_SUBCRITICAL = 0.90;
    /** Réactivité max ajoutée barres retirées, combustible neuf de qualité 1. */
    public static final double K_SPAN = 0.12;
    /** Pression de saturation sans pressuriseur (MK3) : le primaire bout. */
    public static final double UNREGULATED_BAR = 70.0;
    /** Facteur de refroidissement de l'eau quand le pressuriseur MK3 est coupé. */
    public static final double NO_PRESSURIZER_COOLING = 0.5;

    private ReactorTelemetry() {}

    /**
     * @param hasFuel  un assemblage neuf est chargé et la structure est valide
     * @param quality  qualité du combustible 0..1 (ReactorPhysics.quality)
     * @param wear     usure 0..1 (burnup / max)
     * @param rods     insertion des barres 0..1
     * @param boron    facteur bore 0..1 (BoronPoison.factor)
     * @param running  réacteur en marche (arrêt = barres considérées insérées)
     */
    public static double kEff(boolean hasFuel, double quality, double wear, double rods, double boron, boolean running) {
        if (!hasFuel) return 0.0;
        double r = running ? clamp01(rods) : 1.0;
        return K_SUBCRITICAL + K_SPAN * clamp01(quality) * (1.0 - clamp01(wear)) * (1.0 - r) * clamp01(boron);
    }

    public static double thermalMw(int rfPerTick) {
        return Math.max(0, rfPerTick) * MWTH_PER_RF;
    }

    public static double coreTemperature(double heatPercent) {
        return AMBIENT_C + C_PER_HEAT * clamp(heatPercent, 0, 100);
    }

    /** Pression nominale du primaire (bar) : RBMK ~65, REB ~70, EPR ~155. */
    public static double nominalPressure(ReactorTier tier) {
        switch (tier) {
            case MK2: return 70.0;
            case MK3: return 155.0;
            default: return 65.0;
        }
    }

    /** Pression primaire (bar). MK3 sans pressuriseur : nominale ramenée à UNREGULATED_BAR. */
    public static double pressure(ReactorTier tier, double heatPercent, boolean pressurizerOn) {
        double nom = (tier == ReactorTier.MK3 && !pressurizerOn) ? UNREGULATED_BAR : nominalPressure(tier);
        double h = clamp(heatPercent, 0, 100);
        double p = 1.0 + (nom - 1.0) * Math.min(h / 50.0, 1.0);
        if (h > 50.0) p += nom * (h - 50.0) / 50.0;
        return p;
    }

    /**
     * Facteur appliqué au refroidissement par l'eau : 0 pompe primaire coupée,
     * NO_PRESSURIZER_COOLING si MK3 sans pressuriseur, 1 sinon.
     */
    public static double coolantFactor(ReactorTier tier, boolean primaryPump, boolean pressurizerOn) {
        if (!primaryPump) return 0.0;
        if (tier == ReactorTier.MK3 && !pressurizerOn) return NO_PRESSURIZER_COOLING;
        return 1.0;
    }

    private static double clamp01(double v) { return clamp(v, 0, 1); }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
