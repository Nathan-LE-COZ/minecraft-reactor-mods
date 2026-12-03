package com.newreactors.sim.power;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.newreactors.sim.reactor.ReactorTier;
import org.junit.Test;

public class PowerChainPortTest {

    @Test
    public void bobineDuPortSelonLePalier() {
        assertEquals(PowerChain.Coil.COPPER, PowerChain.portCoil(ReactorTier.MK1));
        assertEquals(PowerChain.Coil.ELECTRUM, PowerChain.portCoil(ReactorTier.MK2));
        assertEquals(PowerChain.Coil.SUPERCONDUCTOR, PowerChain.portCoil(ReactorTier.MK3));
    }

    @Test
    public void portCommeAlternateurVersLigneHT() {
        // le port électrique est classé ALTERNATOR : ligne HT et sous-station en aval, rien d'autre
        assertTrue(EnergyRoute.canFeed(EnergyRoute.Node.ALTERNATOR, EnergyRoute.Node.HV));
        assertTrue(EnergyRoute.canFeed(EnergyRoute.Node.ALTERNATOR, EnergyRoute.Node.SUBSTATION));
        assertFalse(EnergyRoute.canFeed(EnergyRoute.Node.ALTERNATOR, EnergyRoute.Node.LV));
        assertFalse(EnergyRoute.canFeed(EnergyRoute.Node.ALTERNATOR, EnergyRoute.Node.CONSUMER));
    }
}
