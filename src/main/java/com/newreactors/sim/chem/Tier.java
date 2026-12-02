package com.newreactors.sim.chem;

/**
 * Paliers de machines/réacteurs. Valeurs = hypothèses de config (à équilibrer en jeu).
 * rfPerTick : consommation électrique en RF/t (= FE/t, 1 FE = 1 RF).
 * Repère : Thermal Expansion 5 Pulverizer = 20 à 60 RF/t ; nos machines industrielles sont 4× par palier.
 */
public enum Tier {
    MK1("mk1", 0.88,   2.0, 0.15,  1.0,  160),
    MK2("mk2", 0.98,   5.0, 0.05,  1.6, 640),
    MK3("mk3", 0.9999, 20.0, 0.001, 2.5, 2560);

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
