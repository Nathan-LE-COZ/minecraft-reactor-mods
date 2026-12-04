package com.newreactors.sim.reactor;

import org.junit.Test;

import static org.junit.Assert.*;

public class ReactorTierTest {

    @Test
    public void outputsStayInTierRange() {
        for (ReactorTier t : ReactorTier.values()) {
            assertTrue(ReactorPhysics.outputRf(t, t.maxVolume(), 1.0, 0.0) <= t.maxRf);
            assertTrue(ReactorPhysics.outputRf(t, 1, 0.0, 0.0) >= t.minRf);
        }
        assertEquals(ReactorTier.MK3.maxRf, ReactorPhysics.outputRf(ReactorTier.MK3, ReactorTier.MK3.maxVolume(), 1.0, 0.0));
    }

    @Test
    public void durationRangesPerTier() {
        assertEquals(30.0, ReactorPhysics.durationMinutes(ReactorTier.MK3, 1.0), 1e-9);
        assertEquals(60.0, ReactorPhysics.durationMinutes(ReactorTier.MK3, 0.0), 1e-9);
        assertEquals(20.0, ReactorPhysics.durationMinutes(ReactorTier.MK2, 1.0), 1e-9);
        assertEquals(30.0, ReactorPhysics.durationMinutes(ReactorTier.MK2, 0.0), 1e-9);
    }

    @Test
    public void thermalScalesWithTierMaximum() {
        ReactorThermal mk3 = new ReactorThermal();
        mk3.setMaxRf(ReactorTier.MK3.maxRf);
        // Pleine puissance MK3 sans refroidissement : même vitesse de montée que MK1
        for (int i = 0; i < 100; i++) mk3.step(ReactorTier.MK3.maxRf, false);
        assertTrue(mk3.getHeat() > 4.5 && mk3.getHeat() < 5.5); // 0.05 %/tick × 100 (pas de passif sans eau)
    }

    @Test
    public void mk3HasCoreCatcherOnly() {
        assertTrue(ReactorTier.MK3.hasCoreCatcher());
        assertFalse(ReactorTier.MK2.hasCoreCatcher());
    }
}
