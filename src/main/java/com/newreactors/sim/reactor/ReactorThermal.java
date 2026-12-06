package com.newreactors.sim.reactor;

/**
 * Thermique et sécurité du réacteur MK1 (pur Java).
 *
 * Chaleur en % (0..100). Gain = sortie effective × facteur (×4, plancher 0,04 %/tick sans eau) ;
 * refroidissement passif + eau déminéralisée.
 * Seuils : 50 % alerte, 80 % dégâts combustible (sortie × DAMAGED_EFFICIENCY), 100 % fusion.
 * Barres de contrôle : 0 = retirées (pleine sortie), 1 = insérées (sortie nulle).
 * SCRAM : insère toutes les barres et coupe la sortie jusqu'à réarmement.
 */
public final class ReactorThermal {

    public enum Alert { NORMAL, WARNING, DAMAGE, MELTDOWN }

    public static final double WARNING_HEAT = 50.0;
    public static final double DAMAGE_HEAT = 80.0;
    public static final double MELTDOWN_HEAT = 100.0;
    /** Gain de chaleur (%/tick) à la puissance max MK1 sans refroidissement. */
    public static final double GAIN_PER_TICK_AT_MAX = 0.05;
    /** Sans eau : gain de chaleur multiplié (cœur à sec, plus aucune évacuation). */
    public static final double DRY_GAIN_MULT = 4.0;
    /** Sans eau : gain minimal (%/tick) dès que le cœur produit → fusion en ~2 min même à faible puissance. */
    public static final double DRY_MIN_GAIN_PER_TICK = 0.04;
    /** Refroidissement passif (%/tick) : à l'arrêt, ou en complément de l'eau. Nul sans eau quand le cœur produit. */
    public static final double PASSIVE_COOLING_PER_TICK = 0.01;
    /** Refroidissement ajouté par l'eau déminéralisée (%/tick). */
    public static final double COOLANT_COOLING_PER_TICK = 0.04;
    /** Réservoir d'eau minimal du réacteur (mB). */
    public static final int COOLANT_MIN_CAPACITY = 10_000;
    /** Réservoir d'eau : au moins 20 ticks de consommation à pleine puissance. */
    public static final int COOLANT_BUFFER_TICKS = 20;
    /** Rendement de la sortie quand le combustible est endommagé (80 %+). */
    public static final double DAMAGED_EFFICIENCY = 0.5;
    /** Chaleur sous laquelle le SCRAM peut être réarmé. */
    public static final double RESET_BELOW_HEAT = 50.0;

    private double heat;
    private double rodInsertion;   // 0..1
    private boolean scrammed;
    /** Sortie max du palier (RF/t) : sert à normaliser le gain de chaleur. */
    private double maxRf = ReactorPhysics.MK1_MAX_RF;

    public ReactorThermal() {}

    /**
     * Eau déminéralisée consommée pour une sortie de {@code rfOut} RF/t : 1 mB pour
     * {@link CondenserModel#CONDENSATE_RATIO} mB de vapeur produite, soit exactement le condensat rendu par
     * le condenseur (boucle fermée à toute puissance). MK1 2 000 RF/t → 1 mB/t, MK2 10 000 → 5 mB/t,
     * MK3 10 M → 5 000 mB/t. Retourne {mB à consommer, reste de vapeur reporté au tick suivant}.
     */
    public static long[] coolantDemand(long remainder, int rfOut) {
        return CondenserModel.condensate(remainder, SteamCycle.steamForRf(rfOut));
    }

    /** Capacité du réservoir d'eau du réacteur selon sa sortie max (RF/t). */
    public static int coolantCapacity(int maxRf) {
        long perTick = coolantDemand(0, maxRf)[0];
        return (int) Math.max(COOLANT_MIN_CAPACITY, Math.min(Integer.MAX_VALUE, perTick * COOLANT_BUFFER_TICKS));
    }

    public void setMaxRf(double maxRf) {
        this.maxRf = Math.max(1.0, maxRf);
    }

    public double getMaxRf() {
        return maxRf;
    }

    public ReactorThermal(double heat, double rodInsertion, boolean scrammed) {
        this.heat = clamp(heat, 0, MELTDOWN_HEAT);
        this.rodInsertion = clamp(rodInsertion, 0, 1);
        this.scrammed = scrammed;
    }

    /**
     * Avance d'un tick.
     * @param rawRf   sortie calculée par ReactorPhysics (RF/t), avant barres/SCRAM/dégâts
     * @param coolant vrai si de l'eau déminéralisée circule
     * @return sortie réelle en RF/t pour ce tick
     */
    public int step(int rawRf, boolean coolant) {
        return step(rawRf, coolant ? 1.0 : 0.0);
    }

    /**
     * Avance d'un tick avec un refroidissement par l'eau partiel.
     * @param coolantFactor 0 = pas d'eau (ou pompe coupée), 1 = refroidissement complet
     */
    public int step(int rawRf, double coolantFactor) {
        int out = scrammed ? 0 : (int) Math.round(rawRf * (1.0 - rodInsertion) * efficiency());
        double gain = GAIN_PER_TICK_AT_MAX * (double) out / maxRf;
        double cf = Math.max(0.0, Math.min(1.0, coolantFactor));
        // Sans eau, un cœur qui produit n'évacue rien : le refroidissement passif ne joue qu'à l'arrêt ou avec de l'eau.
        // (Avant : passif 0,01 %/tick > gain à faible puissance → un petit réacteur sans eau ne chauffait jamais.)
        boolean dry = out > 0 && cf <= 0.0;
        // Cœur à sec : chauffe ×4, avec un plancher (avant : 2 400 ticks à pleine puissance, bien plus à faible puissance).
        if (dry) gain = Math.max(DRY_MIN_GAIN_PER_TICK, gain * DRY_GAIN_MULT);
        double passive = dry ? 0.0 : PASSIVE_COOLING_PER_TICK;
        double cooling = passive + COOLANT_COOLING_PER_TICK * cf;
        heat = clamp(heat + gain - cooling, 0, MELTDOWN_HEAT);
        return out;
    }

    /** Rendement selon l'état du combustible. */
    public double efficiency() {
        return heat >= DAMAGE_HEAT ? DAMAGED_EFFICIENCY : 1.0;
    }

    /** Vrai si {@code now} est un niveau d'alerte plus grave que {@code prev} (déclenche une alerte unique). */
    public static boolean escalated(Alert prev, Alert now) {
        return now.ordinal() > prev.ordinal();
    }

    public Alert alert() {
        if (heat >= MELTDOWN_HEAT) return Alert.MELTDOWN;
        if (heat >= DAMAGE_HEAT) return Alert.DAMAGE;
        if (heat >= WARNING_HEAT) return Alert.WARNING;
        return Alert.NORMAL;
    }

    public void setRodInsertion(double insertion) {
        this.rodInsertion = clamp(insertion, 0, 1);
    }

    /** Arrêt d'urgence : barres insérées à fond, sortie coupée. */
    public void scram() {
        this.scrammed = true;
        this.rodInsertion = 1.0;
    }

    /** Réarme le SCRAM si la chaleur est redescendue sous le seuil. Renvoie vrai si réarmé. */
    public boolean resetScram() {
        if (heat < RESET_BELOW_HEAT) {
            scrammed = false;
            rodInsertion = 0.0;
            return true;
        }
        return false;
    }

    public double getHeat() { return heat; }

    /** Restaure la chaleur (chargement NBT). */
    public void setHeat(double heat) {
        this.heat = clamp(heat, 0, MELTDOWN_HEAT);
    }

    /** Fusion contenue (Core Catcher) : chaleur gardée au maximum, sortie coupée, pas d'explosion. */
    public void contain() {
        this.heat = MELTDOWN_HEAT;
        scram();
    }
    public double getRodInsertion() { return rodInsertion; }
    public boolean isScrammed() { return scrammed; }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
