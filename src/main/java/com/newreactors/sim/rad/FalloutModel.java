package com.newreactors.sim.rad;

/**
 * Retombées d'une fusion (pur Java) : zone de contamination à la taille du cratère, terre contaminée autour,
 * trinitite au fond, débit des blocs radioactifs proches.
 */
public final class FalloutModel {

    /** Débit au contact (mSv/h) : terre contaminée, trinitite. */
    public static final double SOIL_MSV_PER_H = 20.0;
    public static final double TRINITITE_MSV_PER_H = 10.0;
    /** Rayon de recherche des blocs radioactifs autour du joueur (blocs). */
    public static final int SCAN_RADIUS = 4;
    /** Décroissance de la terre contaminée : chance par tick aléatoire (≈ 68 s) → ~30 min en moyenne. */
    public static final int SOIL_DECAY_ONE_IN = 26;
    /** Fond du cratère : parts trinitite / magma / obsidienne (le reste garde la roche). */
    public static final double FLOOR_TRINITITE = 0.40, FLOOR_MAGMA = 0.15, FLOOR_OBSIDIAN = 0.15;
    /** Feux sur le bord : anneau 0,95 R – 1,2 R, chance par colonne. */
    public static final double RIM_FIRE_CHANCE = 0.08;

    private FalloutModel() {}

    /** Rayon de la zone de contamination : 1,5 × rayon du cratère, 24 blocs minimum. */
    public static double zoneRadius(int craterRadius) {
        return Math.max(ContaminationModel.RADIUS_BLOCKS, 1.5 * craterRadius);
    }

    /** Chance de terre contaminée pour une colonne à distance d du centre : 50 % au bord du cratère → 0 à 2 R. */
    public static double soilChance(double d, int craterRadius) {
        if (d < craterRadius || d >= 2.0 * craterRadius) return 0;
        return 0.5 * (1.0 - (d - craterRadius) / craterRadius);
    }

    /** Débit d'un bloc radioactif à distance² d2 (blocs²) : contact / (1 + d²). */
    public static double blockRate(double contactRate, double d2) {
        return contactRate / (1.0 + d2);
    }
}
