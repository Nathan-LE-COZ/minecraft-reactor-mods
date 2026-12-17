package com.newreactors.sim.reactor;

import com.newreactors.sim.material.MaterialData;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReactorPhysicsTest {

    @Test
    public void outputStaysInMk1Range() {
        for (int v = 1; v <= ReactorTier.MK1.maxVolume(); v += 97) {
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
        assertEquals(ReactorPhysics.MK1_MAX_RF, ReactorPhysics.outputRf(ReactorTier.MK1.maxVolume(), 1.0, 0.0));
    }

    @Test
    public void outputGrowsWithSizeAndQualityAndDropsWithWear() {
        int small = ReactorPhysics.outputRf(27, 0.8, 0.0);
        int big = ReactorPhysics.outputRf(200, 0.8, 0.0);
        assertTrue(big > small);
        assertTrue(ReactorPhysics.outputRf(200, 0.9, 0.0) > ReactorPhysics.outputRf(200, 0.5, 0.0));
        assertTrue(ReactorPhysics.outputRf(200, 0.8, 0.9) < ReactorPhysics.outputRf(200, 0.8, 0.0));
    }

    @Test
    public void sizeUsesSideLengthNotVolume() {
        assertEquals(1.0 / 3.0, ReactorPhysics.sizeFactor(ReactorTier.MK1, 27), 1e-9);
        assertEquals(1.0, ReactorPhysics.sizeFactor(ReactorTier.MK1, 729), 1e-9);
        assertEquals(0.1, ReactorPhysics.sizeFactor(ReactorTier.MK3, 27), 1e-9);
        // MK1 3×3×3, combustible MK1 (pureté 0,88, 2 %) neuf : ~657 RF/t (avant : ~162)
        assertEquals(657, ReactorPhysics.outputRf(ReactorTier.MK1, 27, 0.88, 0.0));
    }

    @Test
    public void wearKeepsFullPowerUntil70PercentThenDropsToHalf() {
        assertEquals(1.0, ReactorPhysics.wearFactor(0.0), 1e-9);
        assertEquals(1.0, ReactorPhysics.wearFactor(0.7), 1e-9);
        assertEquals(0.75, ReactorPhysics.wearFactor(0.85), 1e-9);
        assertEquals(0.5, ReactorPhysics.wearFactor(1.0), 1e-9);
        assertEquals(ReactorPhysics.outputRf(ReactorTier.MK2, 1000, 0.9, 0.0),
                ReactorPhysics.outputRf(ReactorTier.MK2, 1000, 0.9, 0.6));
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
        assertTrue(StructureRules.isWithinLimits(ReactorTier.MK1, 9, 9, 9));
        assertFalse(StructureRules.isWithinLimits(ReactorTier.MK1, 10, 1, 1));
        assertTrue(StructureRules.isWithinLimits(ReactorTier.MK2, 15, 15, 15));
        assertFalse(StructureRules.isWithinLimits(ReactorTier.MK2, 16, 1, 1));
        assertTrue(StructureRules.isWithinLimits(ReactorTier.MK3, 30, 30, 30));
        assertFalse(StructureRules.isWithinLimits(ReactorTier.MK3, 31, 1, 1));
        assertFalse(StructureRules.isWithinLimits(ReactorTier.MK1, 0, 1, 1));
        assertTrue(StructureRules.isValidVolume(ReactorTier.MK1, 1));
        assertFalse(StructureRules.isValidVolume(ReactorTier.MK1, ReactorTier.MK1.maxVolume() + 1));
        assertTrue(StructureRules.isValidVolume(ReactorTier.MK3, ReactorTier.MK3.maxVolume()));
    }
}
