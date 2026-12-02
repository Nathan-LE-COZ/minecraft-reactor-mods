package com.newreactors.sim.reactor;

import org.junit.Test;

import static org.junit.Assert.*;

public class SteamCycleTest {

    @Test
    public void steamAndPowerRoundTrip() {
        assertEquals(1000, SteamCycle.steamForRf(2000));
        assertEquals(2000, SteamCycle.rfForSteam(1000));
        assertTrue(SteamCycle.rfForSteam(SteamCycle.steamForRf(999)) >= 999);
    }

    @Test
    public void zeroAndNegativeAreZero() {
        assertEquals(0, SteamCycle.steamForRf(0));
        assertEquals(0, SteamCycle.rfForSteam(-5));
    }
}
