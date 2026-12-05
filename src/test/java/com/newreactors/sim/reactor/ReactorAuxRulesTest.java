package com.newreactors.sim.reactor;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ReactorAuxRulesTest {

    @Test
    public void pressurizerNeedsSwitchAndEnergy() {
        int rf = ReactorAuxRules.PRESSURIZER_RF_PER_TICK;
        assertTrue(ReactorAuxRules.pressurizerActive(true, rf));
        assertFalse(ReactorAuxRules.pressurizerActive(true, rf - 1));
        assertFalse(ReactorAuxRules.pressurizerActive(false, ReactorAuxRules.PRESSURIZER_BUFFER));
    }

    @Test
    public void coriumOnlyBelowThirtyPercent() {
        assertTrue(ReactorAuxRules.canExtractCorium(29.9));
        assertFalse(ReactorAuxRules.canExtractCorium(30.0));
        assertFalse(ReactorAuxRules.canExtractCorium(100.0));
    }
}
