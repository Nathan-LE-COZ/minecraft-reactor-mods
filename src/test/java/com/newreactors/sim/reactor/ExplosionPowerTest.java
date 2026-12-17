package com.newreactors.sim.reactor;

import org.junit.Test;

import static org.junit.Assert.*;

public class ExplosionPowerTest {

    @Test
    public void rayonsParPalier() {
        assertEquals(10, ReactorPhysics.explosionRadius(ReactorTier.MK1, 1));
        assertEquals(15, ReactorPhysics.explosionRadius(ReactorTier.MK1, ReactorTier.MK1.maxVolume()));
        assertEquals(30, ReactorPhysics.explosionRadius(ReactorTier.MK2, 1));
        assertEquals(45, ReactorPhysics.explosionRadius(ReactorTier.MK2, ReactorTier.MK2.maxVolume()));
        assertEquals(50, ReactorPhysics.explosionRadius(ReactorTier.MK3, 1));
        assertEquals(75, ReactorPhysics.explosionRadius(ReactorTier.MK3, ReactorTier.MK3.maxVolume()));
    }

    @Test
    public void croitAvecLaTaille() {
        assertTrue(ReactorPhysics.explosionRadius(ReactorTier.MK1, 27) < ReactorPhysics.explosionRadius(ReactorTier.MK1, 343));
        assertEquals(13, ReactorPhysics.explosionRadius(ReactorTier.MK1, 125)); // 5×5×5 : 10 + 5 × 4/8
    }

    @Test
    public void coquillesCouvrentLeCube() {
        for (int k = 0; k <= 6; k++) {
            int expected = (2 * k + 1) * (2 * k + 1) * (2 * k + 1) - (k == 0 ? 0 : (2 * k - 1) * (2 * k - 1) * (2 * k - 1));
            final int kk = k;
            int n = CraterShape.shell(k, (dx, dy, dz) ->
                    assertEquals(kk, Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz)))));
            assertEquals(expected, n);
        }
    }

    @Test
    public void bordDechiquete() {
        assertTrue(CraterShape.inside(0, 0, 0, 10, 0, 0, 0));
        assertTrue(CraterShape.inside(8, 0, 0, 10, 8, 0, 0));   // < 85 % : toujours dedans
        assertFalse(CraterShape.inside(11, 0, 0, 10, 11, 0, 0)); // > R : jamais
        int in = 0, n = 0;
        for (int z = 0; z < 200; z++) { n++; if (CraterShape.inside(0, 0, 9, 10, 0, 5, z)) in++; }
        assertTrue(in > 0 && in < n); // 90 % de R : parfois dedans
    }
}
