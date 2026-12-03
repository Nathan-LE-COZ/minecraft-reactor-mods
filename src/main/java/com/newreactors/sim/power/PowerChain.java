package com.newreactors.sim.power;

/** Rendements de la chaîne électrique (pur Java). Entrée/sortie en RF/t. */
public final class PowerChain {

    /** Bobines d'alternateur, du moins bon au meilleur rendement. */
    public enum Coil {
        COPPER(0.90), ELECTRUM(0.95), SUPERCONDUCTOR(0.99);

        public final double efficiency;

        Coil(double efficiency) {
            this.efficiency = efficiency;
        }
    }

    /** Rendement de la sous-station (transformateur). */
    public static final double SUBSTATION_EFFICIENCY = 0.98;

    private PowerChain() {}

    /** Port électrique de la cuve : rendement d'alternateur selon le palier (MK1 cuivre, MK2 électrum, MK3 supra). */
    public static Coil portCoil(com.newreactors.sim.reactor.ReactorTier tier) {
        switch (tier) {
            case MK2: return Coil.ELECTRUM;
            case MK3: return Coil.SUPERCONDUCTOR;
            default: return Coil.COPPER;
        }
    }

    public static int alternatorOutput(int rfIn, Coil coil) {
        return (int) Math.floor(Math.max(0, rfIn) * coil.efficiency);
    }

    public static int substationOutput(int rfIn) {
        return (int) Math.floor(Math.max(0, rfIn) * SUBSTATION_EFFICIENCY);
    }
}
