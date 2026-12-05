package com.newreactors.sim.reactor;

/** Règles de l'équipement du réacteur (pur Java) : pressuriseur alimenté, corium du core catcher. */
public final class ReactorAuxRules {

    /** Résistances chauffantes du pressuriseur MK3 : consommation quand il est en marche (RF/t). Provisoire. */
    public static final int PRESSURIZER_RF_PER_TICK = 1_000;
    /** Tampon d'énergie du pressuriseur : 20 s de marche. */
    public static final int PRESSURIZER_BUFFER = PRESSURIZER_RF_PER_TICK * 400;
    /** Le corium ne se retire du core catcher qu'une fois le cœur refroidi sous ce seuil (% de chaleur). */
    public static final double CORIUM_EXTRACT_MAX_HEAT = 30.0;
    /** Emplacements du core catcher. */
    public static final int CATCHER_SLOTS = 4;

    private ReactorAuxRules() {}

    /** Le pressuriseur régule-t-il ? Allumé par le pupitre ET assez d'énergie pour ce tick. */
    public static boolean pressurizerActive(boolean switchedOn, int storedRf) {
        return switchedOn && storedRf >= PRESSURIZER_RF_PER_TICK;
    }

    /** Peut-on retirer le corium ? Cœur sous le seuil (pas de réacteur relié = refroidi). */
    public static boolean canExtractCorium(double heatPercent) {
        return heatPercent < CORIUM_EXTRACT_MAX_HEAT;
    }
}
