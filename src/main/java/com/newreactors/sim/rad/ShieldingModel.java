package com.newreactors.sim.rad;

/**
 * Atténuation de la radiation par blindage (pur Java).
 * Modèle à demi-couche (HVL) : chaque HVL divise le débit par 2.
 * Plomb : 1 bloc = 1 HVL. Béton baryté : 1 HVL = 2 blocs (moins dense).
 */
public final class ShieldingModel {

    /** Épaisseur (blocs) divisant le débit par 2 pour le plomb. */
    public static final double LEAD_HVL_BLOCKS = 1.0;
    /** Épaisseur (blocs) divisant le débit par 2 pour le béton baryté. */
    public static final double CONCRETE_HVL_BLOCKS = 2.0;

    private ShieldingModel() {}

    /** Facteur de transmission (0..1) pour un nombre de blocs de plomb et de béton traversés. */
    public static double transmission(int leadBlocks, int concreteBlocks) {
        double halvings = Math.max(0, leadBlocks) / LEAD_HVL_BLOCKS
                + Math.max(0, concreteBlocks) / CONCRETE_HVL_BLOCKS;
        return Math.pow(0.5, halvings);
    }
}
