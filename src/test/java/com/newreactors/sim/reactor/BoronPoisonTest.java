package com.newreactors.sim.reactor;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class BoronPoisonTest {

    @Test
    public void sansBoreAucuneReduction() {
        assertEquals(1.0, BoronPoison.factor(0), 1e-12);
        assertEquals(1.0, BoronPoison.factor(-5), 1e-12);
    }

    @Test
    public void moitieAuSeuilDeDemiPuissance() {
        assertEquals(0.5, BoronPoison.factor((int) BoronPoison.BORON_HALF_MB), 1e-9);
    }

    @Test
    public void decroissantSansAtteindreZero() {
        double prev = 1.0;
        for (int mb = 100; mb <= 4000; mb += 100) {
            double f = BoronPoison.factor(mb);
            assertTrue(f < prev);
            assertTrue(f > 0.0);
            prev = f;
        }
    }
}
