package com.newreactors.sim.fluid;

/**
 * Règles de transport des fluides (sans Minecraft, testables).
 * Le Nébrium (fondu, enrichi, appauvri) ronge le tuyau en acier : seul le tuyau Nébrium le transporte.
 * Réservoirs (acier et Nébrium) : tous les fluides, Nébrium compris ; ils ne diffèrent que par la capacité.
 * Réservoir : un seul fluide à la fois ; la sortie est le fond (le dessus pour un gaz), coupée par un signal redstone.
 */
public final class FluidTransport {

    public static final int STEEL_TANK_MB = 16_000;
    public static final int NEBRIUM_TANK_MB = 32_000;
    /** Débit max poussé par la sortie d'un réservoir, par tick. */
    public static final int TANK_PUSH_PER_TICK = 1_000;

    public enum Carrier { STEEL, NEBRIUM }

    private FluidTransport() {}

    public static boolean isNebrium(String fluidName) {
        return "molten_nebrium".equals(fluidName) || "enriched_nebrium".equals(fluidName)
                || "depleted_nebrium".equals(fluidName);
    }

    /** Le tuyau {@code c} transporte-t-il ce fluide ? */
    public static boolean accepts(Carrier c, String fluidName) {
        return fluidName != null && (c == Carrier.NEBRIUM || !isNebrium(fluidName));
    }

    /** Un réservoir (acier ou Nébrium) accepte tous les fluides. */
    public static boolean tankAccepts(Carrier c, String fluidName) {
        return fluidName != null;
    }

    public static int capacity(Carrier c) {
        return c == Carrier.NEBRIUM ? NEBRIUM_TANK_MB : STEEL_TANK_MB;
    }

    /** Face de sortie du réservoir : true = vers le bas (liquide), false = vers le haut (gaz). */
    public static boolean outputDown(boolean gaseous) {
        return !gaseous;
    }

    /** Hauteur du fluide rendu (0..1) ; un réservoir non vide montre toujours au moins une fine couche. */
    public static double level(int amount, int capacity) {
        if (amount <= 0 || capacity <= 0) return 0;
        return Math.max(1 / 16.0, Math.min(1.0, amount / (double) capacity));
    }

    /** Signal de comparateur 0..15 (1 dès qu'il y a du fluide, 15 plein). */
    public static int comparator(int amount, int capacity) {
        if (amount <= 0 || capacity <= 0) return 0;
        return 1 + (int) Math.floor(14.0 * Math.min(1.0, amount / (double) capacity));
    }
}
