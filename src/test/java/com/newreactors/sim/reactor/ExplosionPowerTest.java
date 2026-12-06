package com.newreactors.sim.reactor;

import org.junit.Test;

import static org.junit.Assert.*;

public class ExplosionPowerTest {

    @Test
    public void bornesParPalier() {
        assertEquals(4f, ReactorPhysics.explosionPower(ReactorTier.MK1, 1), 1e-4);
        assertEquals(8f, ReactorPhysics.explosionPower(ReactorTier.MK1, ReactorTier.MK1.maxVolume()), 1e-4);
        assertEquals(8f, ReactorPhysics.explosionPower(ReactorTier.MK2, 1), 1e-4);
        assertEquals(14f, ReactorPhysics.explosionPower(ReactorTier.MK2, ReactorTier.MK2.maxVolume()), 1e-4);
        assertEquals(14f, ReactorPhysics.explosionPower(ReactorTier.MK3, 1), 1e-4);
        assertEquals(24f, ReactorPhysics.explosionPower(ReactorTier.MK3, ReactorTier.MK3.maxVolume()), 1e-4);
    }

    @Test
    public void croitAvecLaTailleEtLePalier() {
        float mk1 = ReactorPhysics.explosionPower(ReactorTier.MK1, 125);   // 5×5×5
        assertEquals(6f, mk1, 1e-3);
        assertTrue(ReactorPhysics.explosionPower(ReactorTier.MK1, 27) < mk1);
        assertTrue(ReactorPhysics.explosionPower(ReactorTier.MK2, 125) > mk1);
        assertTrue(ReactorPhysics.explosionPower(ReactorTier.MK3, 125) > ReactorPhysics.explosionPower(ReactorTier.MK2, 125));
    }
}
