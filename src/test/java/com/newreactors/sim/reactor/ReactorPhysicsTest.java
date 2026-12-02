package com.newreactors.sim.reactor;

import com.newreactors.sim.material.MaterialData;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReactorPhysicsTest {

    @Test
    public void outputStaysInMk1Range() {
        for (int v = 1; v <= StructureRules.MAX_INTERIOR_VOLUME; v += 97) {
            for (double q = 0; q <= 1.0; q += 0.25) {
                for (double w = 0; w <= 1.0; w += 0.25) {
                    int rf = ReactorPhysics.outputRf(v, q, w);
                    assertTrue(rf >= ReactorPhysics.MK1_MIN_RF && rf <= ReactorPhysics.MK1_MAX_RF);
                }
            }
        }
    }

    @Test
    public void fullCoreFreshPureFuelReachesMax() {
        assertEquals(ReactorPhysics.MK1_MAX_RF, ReactorPhysics.outputRf(343, 1.0, 0.0));
    }

    @Test
    public void outputGrowsWithSizeAndQualityAndDropsWithWear() {
        int small = ReactorPhysics.outputRf(27, 0.8, 0.0);
        int big = ReactorPhysics.outputRf(200, 0.8, 0.0);
        assertTrue(big > small);
        assertTrue(ReactorPhysics.outputRf(200, 0.9, 0.0) > ReactorPhysics.outputRf(200, 0.5, 0.0));
        assertTrue(ReactorPhysics.outputRf(200, 0.8, 0.5) < ReactorPhysics.outputRf(200, 0.8, 0.0));
    }

    @Test
    public void durationBetween5And20MinutesAndPurerIsFaster() {
        assertEquals(5.0, ReactorPhysics.durationMinutes(1.0), 1e-9);
        assertEquals(20.0, ReactorPhysics.durationMinutes(0.0), 1e-9);
        assertTrue(ReactorPhysics.durationMinutes(0.95) < ReactorPhysics.durationMinutes(0.5));
    }

    @Test
    public void qualityUsesPurityAndEnrichmentRelativeToMk1Reference() {
        MaterialData mk1 = new MaterialData(0.88, 2.0, 0, 0, 20, 1);
        assertEquals(0.88, ReactorPhysics.quality(mk1), 1e-9);
        MaterialData low = new MaterialData(0.88, 1.0, 0, 0, 20, 1);
        assertEquals(0.44, ReactorPhysics.quality(low), 1e-9);
        // enrichissement au-dessus de la référence ne dépasse pas la qualité pleine
        MaterialData hi = new MaterialData(1.0, 5.0, 0, 0, 20, 1);
        assertEquals(1.0, ReactorPhysics.quality(hi), 1e-9);
    }

    @Test
    public void structureLimits() {
        assertTrue(StructureRules.isWithinLimits(15, 15, 15));
        assertFalse(StructureRules.isWithinLimits(16, 1, 1));
        assertFalse(StructureRules.isWithinLimits(0, 1, 1));
        assertTrue(StructureRules.isValidVolume(1));
        assertFalse(StructureRules.isValidVolume(StructureRules.MAX_INTERIOR_VOLUME + 1));
    }
}
