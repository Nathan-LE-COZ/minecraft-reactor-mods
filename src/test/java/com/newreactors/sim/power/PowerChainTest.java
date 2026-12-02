package com.newreactors.sim.power;

import org.junit.Test;

import static org.junit.Assert.*;

public class PowerChainTest {

    @Test
    public void coilEfficienciesIncreaseWithTier() {
        assertTrue(PowerChain.Coil.ELECTRUM.efficiency > PowerChain.Coil.COPPER.efficiency);
        assertTrue(PowerChain.Coil.SUPERCONDUCTOR.efficiency > PowerChain.Coil.ELECTRUM.efficiency);
    }

    @Test
    public void alternatorAndSubstationLoseEnergy() {
        assertEquals(900, PowerChain.alternatorOutput(1000, PowerChain.Coil.COPPER));
        assertEquals(980, PowerChain.substationOutput(1000));
        assertTrue(PowerChain.substationOutput(1000) < 1000);
    }

    @Test
    public void negativeInputGivesZero() {
        assertEquals(0, PowerChain.alternatorOutput(-5, PowerChain.Coil.ELECTRUM));
        assertEquals(0, PowerChain.substationOutput(-5));
    }
}
