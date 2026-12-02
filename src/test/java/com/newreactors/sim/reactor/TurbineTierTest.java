package com.newreactors.sim.reactor;

import org.junit.Test;

import static org.junit.Assert.*;

public class TurbineTierTest {

    @Test
    public void turbineCanCarryItsReactorMaximum() {
        // RF max du palier réacteur doit être atteignable par la turbine du même palier
        assertTrue(SteamCycle.rfForSteam(TurbineTier.MK1.maxSteamPerTick) >= ReactorTier.MK1.maxRf);
        assertTrue(SteamCycle.rfForSteam(TurbineTier.MK2.maxSteamPerTick) >= ReactorTier.MK2.maxRf);
        assertTrue(SteamCycle.rfForSteam(TurbineTier.MK3.maxSteamPerTick) >= ReactorTier.MK3.maxRf);
    }
}
