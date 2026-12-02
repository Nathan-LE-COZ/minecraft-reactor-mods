package com.newreactors.sim.material;

/**
 * Données physiques d'une matière (pastille, assemblage, UF6...).
 * Pur Java : aucune dépendance à Minecraft, testable en JUnit.
 */
public final class MaterialData {

    /** Enrichissement maximal supporté par le modèle (HALEU, % U-235). */
    public static final double MAX_ENRICHMENT = 20.0;
    /** Burnup au-delà duquel un assemblage est considéré épuisé (GWj/t). */
    public static final double MAX_BURNUP = 60.0;
    /** Teneur naturelle en U-235 (%). */
    public static final double NATURAL_ENRICHMENT = 0.7;

    private double purity;        // 0..1
    private double enrichment;    // % U-235, 0..MAX_ENRICHMENT
    private double burnup;        // GWj/t, 0..MAX_BURNUP
    private double radioactivity; // mSv/h, >= 0
    private double temperature;   // °C, >= -273.15
    private double pressure;      // bar, >= 0

    public MaterialData(double purity, double enrichment, double burnup,
                        double radioactivity, double temperature, double pressure) {
        this.purity = clamp(purity, 0.0, 1.0);
        this.enrichment = clamp(enrichment, 0.0, MAX_ENRICHMENT);
        this.burnup = clamp(burnup, 0.0, MAX_BURNUP);
        this.radioactivity = Math.max(0.0, radioactivity);
        this.temperature = Math.max(-273.15, temperature);
        this.pressure = Math.max(0.0, pressure);
    }

    /** Uranium naturel frais : pureté 100 %, 0,7 % U-235, 20 °C, 1 bar. */
    public static MaterialData natural() {
        return new MaterialData(1.0, NATURAL_ENRICHMENT, 0.0, 0.0, 20.0, 1.0);
    }

    /** Vérifie que la matière respecte une spécification (palier de machine ou de réacteur). */
    public boolean meetsSpec(double minPurity, double maxEnrichment) {
        return purity >= minPurity && enrichment <= maxEnrichment;
    }

    /** Nouvelle matière irradiée de {@code gwdPerTon} GWj/t, plafonnée à MAX_BURNUP. */
    public MaterialData irradiate(double gwdPerTon) {
        return new MaterialData(purity, enrichment, burnup + Math.max(0.0, gwdPerTon),
                radioactivity, temperature, pressure);
    }

    /** Mélange de deux lots (ex. deux arrivées d'UF6) : moyenne pondérée par les quantités. */
    public static MaterialData mix(MaterialData a, double qa, MaterialData b, double qb) {
        double t = qa + qb;
        if (t <= 0) return a;
        double wa = qa / t, wb = qb / t;
        return new MaterialData(
                a.purity * wa + b.purity * wb,
                a.enrichment * wa + b.enrichment * wb,
                a.burnup * wa + b.burnup * wb,
                a.radioactivity * wa + b.radioactivity * wb,
                a.temperature * wa + b.temperature * wb,
                a.pressure * wa + b.pressure * wb);
    }

    /** Vrai quand l'assemblage a atteint son burnup maximal. */
    public boolean isDepleted() {
        return burnup >= MAX_BURNUP;
    }

    public double getPurity() { return purity; }
    public double getEnrichment() { return enrichment; }
    public double getBurnup() { return burnup; }
    public double getRadioactivity() { return radioactivity; }
    public double getTemperature() { return temperature; }
    public double getPressure() { return pressure; }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
