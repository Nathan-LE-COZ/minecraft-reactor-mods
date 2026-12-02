package com.newreactors.sim.chem;

/**
 * Paliers de machines/réacteurs. Valeurs = hypothèses de config (à équilibrer en jeu).
 * rfPerTick : consommation électrique en RF/t (= FE/t, 1 FE = 1 RF).
 * Repères 1.10.2 (non vérifiés) : Ender IO Alloy Smelter 20 / 60 / 100 RF/t par capacitor ; Ender IO Crafter jusqu à 1250 RF/t ; Mekanism 20 FE/t de base. Réacteurs : 28 k RF/t par turbine (forum, non vérifié).
 */
public enum Tier {
    MK1("mk1", 0.88,   2.0, 0.15,  1.0,  100),
    MK2("mk2", 0.98,   5.0, 0.05,  1.6, 400),
    MK3("mk3", 0.9999, 20.0, 0.001, 2.5, 1250);

    public final String id;
    /** Pureté chimique maximale atteignable (fraction 0..1). */
    public final double purity;
    /** Enrichissement maximal produit (% U-235). */
    public final double maxEnrichment;
    /** Pertes matière par traitement (fraction 0..1). */
    public final double lossFraction;
    /** Multiplicateur de vitesse. */
    public final double speed;
    /** Consommation électrique par tick actif (RF/t). */
    public final int rfPerTick;

    Tier(String id, double purity, double maxEnrichment, double lossFraction, double speed, int rfPerTick) {
        this.id = id;
        this.purity = purity;
        this.maxEnrichment = maxEnrichment;
        this.lossFraction = lossFraction;
        this.speed = speed;
        this.rfPerTick = rfPerTick;
    }
}
