package com.newreactors.sim.rad;

import org.junit.Test;

import static org.junit.Assert.*;

public class RadiationModelTest {

    @Test
    public void fuelRateGrowsWithBurnupAndEnrichment() {
        assertTrue(RadiationModel.fuelRate(40, 3) > RadiationModel.fuelRate(10, 3));
        assertTrue(RadiationModel.fuelRate(10, 5) > RadiationModel.fuelRate(10, 2));
    }

    @Test
    public void hazmatAndIodineReduceExposure() {
        double none = RadiationModel.exposure(100, false, false, 3600);
        assertEquals(100.0, none, 1e-9); // 100 mSv/h pendant 1 h
        assertEquals(10.0, RadiationModel.exposure(100, true, false, 3600), 1e-9);
        assertEquals(50.0, RadiationModel.exposure(100, false, true, 3600), 1e-9);
        assertEquals(5.0, RadiationModel.exposure(100, true, true, 3600), 1e-9);
    }

    @Test
    public void filtreHepaEtCombinaisonSeule() {
        assertEquals(30.0, RadiationModel.exposure(100, true, false, false, 3600), 1e-9); // sans HEPA ×0,3
        assertEquals(10.0, RadiationModel.exposure(100, true, true, false, 3600), 1e-9);  // avec HEPA ×0,1
        assertEquals(100.0, RadiationModel.exposure(100, false, true, false, 3600), 1e-9); // HEPA seul sans combinaison : rien
        assertEquals(15.0, RadiationModel.exposure(100, true, false, true, 3600), 1e-9);  // iode + combinaison seule
    }

    @Test
    public void sicknessThresholds() {
        assertEquals(0, RadiationModel.sicknessLevel(249));
        assertEquals(1, RadiationModel.sicknessLevel(250));
        assertEquals(1, RadiationModel.sicknessLevel(999));
        assertEquals(2, RadiationModel.sicknessLevel(1000));
    }

    @Test
    public void tenueIncompleteProtegeUnPeu() {
        assertEquals(1.0, RadiationModel.suitFactor(0, false), 1e-9);
        assertEquals(0.85, RadiationModel.suitFactor(1, true), 1e-9); // HEPA sans effet si tenue incomplète
        assertEquals(0.55, RadiationModel.suitFactor(3, false), 1e-9);
        assertEquals(0.3, RadiationModel.suitFactor(4, false), 1e-9);
        assertEquals(0.1, RadiationModel.suitFactor(4, true), 1e-9);
        assertEquals(55.0, RadiationModel.exposure(100, 3, false, false, 3600), 1e-9);
    }

    @Test
    public void nauseesPassentEnQuelquesMinutes() {
        // 300 mSv, plus aucune exposition : sous le seuil de 250 en moins de 5 min (avant : 100 min)
        double dose = 300;
        int s = 0;
        while (RadiationModel.sicknessLevel(dose) >= 1) { dose -= RadiationModel.recovery(dose, 1); s++; }
        assertTrue("secondes : " + s, s < 300);
        assertEquals(0.0, RadiationModel.recovery(0, 60), 0.0);
        assertEquals(1.0, RadiationModel.recovery(1, 60), 1e-9); // jamais sous zéro
    }

    @Test
    public void tenueCompleteAvecHepaNeRendPasMaladeAuPresDuCombustible() {
        // assemblage neuf (≈ 0,2 × fuelRate) × 64 en inventaire, tenue + HEPA : l'équilibre reste sous le seuil
        double rate = 64 * 0.2 * RadiationModel.fuelRate(0, 4.5);
        double dose = 0;
        for (int s = 0; s < 3 * 3600; s++) {
            dose += RadiationModel.exposure(rate, 4, true, false, 1) - RadiationModel.recovery(dose, 1);
        }
        assertEquals(0, RadiationModel.sicknessLevel(dose));
    }

    @Test
    public void noNegativeExposure() {
        assertEquals(0.0, RadiationModel.exposure(-5, false, false, 10), 0.0);
    }
}
