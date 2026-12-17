package com.newreactors.sim.rad;

import org.junit.Test;

import static org.junit.Assert.*;

public class FalloutModelTest {

    @Test
    public void zoneALaTailleDuCratere() {
        assertEquals(24.0, FalloutModel.zoneRadius(10), 1e-9);   // MK1 min : plancher 24
        assertEquals(45.0, FalloutModel.zoneRadius(30), 1e-9);
        assertEquals(112.5, FalloutModel.zoneRadius(75), 1e-9);
        assertEquals(150.0, ContaminationModel.rateAt(56.25, 112.5), 1e-9); // mi-rayon : moitié du pic
        assertEquals(0.0, ContaminationModel.rateAt(112.5, 112.5), 1e-9);
    }

    @Test
    public void terreContamineeAutourDuCratere() {
        assertEquals(0.0, FalloutModel.soilChance(9, 10), 1e-9);    // dans le cratère
        assertEquals(0.5, FalloutModel.soilChance(10, 10), 1e-9);   // bord
        assertEquals(0.25, FalloutModel.soilChance(15, 10), 1e-9);
        assertEquals(0.0, FalloutModel.soilChance(20, 10), 1e-9);   // 2 R
    }

    @Test
    public void debitDesBlocs() {
        assertEquals(20.0, FalloutModel.blockRate(20, 0), 1e-9);
        assertEquals(10.0, FalloutModel.blockRate(20, 1), 1e-9);
        assertTrue(FalloutModel.blockRate(20, 16) < 1.2);
    }
}
