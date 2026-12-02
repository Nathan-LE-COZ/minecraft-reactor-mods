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
    public void noNegativeExposure() {
        assertEquals(0.0, RadiationModel.exposure(-5, false, false, 10), 0.0);
    }
}
