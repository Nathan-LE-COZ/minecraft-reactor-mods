package com.newreactors.sim.reactor;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class NebriumBoostTest {

    private static final int CAP = NebriumBoost.CAPACITY_MB;

    @Test
    public void sansEnrichiPasDeBoost() {
        assertEquals(1.0, NebriumBoost.factor(0, 0), 1e-9);
    }

    @Test
    public void boostProportionnelAuRemplissage() {
        assertEquals(2.0, NebriumBoost.factor(CAP / 2, 0), 1e-9);
        assertEquals(3.0, NebriumBoost.factor(CAP, 0), 1e-9);
    }

    @Test
    public void appauvriPleinCoupeLeBoost() {
        assertEquals(1.0, NebriumBoost.factor(CAP, CAP), 1e-9);
        assertEquals(3.0, NebriumBoost.factor(CAP, CAP - 1), 1e-9);
    }

    @Test
    public void usureInterpolee() {
        assertEquals(1.0, NebriumBoost.wearFactor(1.0), 1e-9);
        assertEquals(1.25, NebriumBoost.wearFactor(2.0), 1e-9);
        assertEquals(1.5, NebriumBoost.wearFactor(3.0), 1e-9);
    }
}
