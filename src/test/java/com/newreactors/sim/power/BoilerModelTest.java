package com.newreactors.sim.power;

import com.newreactors.sim.reactor.SteamCycle;
import com.newreactors.sim.reactor.TurbineTier;
import org.junit.Test;

import static org.junit.Assert.*;

public class BoilerModelTest {

    @Test
    public void charbonDonne400TicksDeChauffe() {
        assertEquals(400, BoilerModel.burnTicks(1600));
        assertEquals(40_000, BoilerModel.steamPerFuel(1600));
        assertEquals(0, BoilerModel.burnTicks(0));
        assertEquals(1, BoilerModel.burnTicks(2)); // combustible minuscule : au moins 1 tick
    }

    @Test
    public void chauffeSeulementAvecEauEtPlace() {
        assertTrue(BoilerModel.canBoil(10, 100));
        assertFalse(BoilerModel.canBoil(9, 100));
        assertFalse(BoilerModel.canBoil(1000, 99));
    }

    @Test
    public void uneChaudiereFaitTournerUneMachineMk1() {
        // turbine MK1 → alternateur cuivre → sous-station : de quoi alimenter une machine MK1 (100 RF/t)
        int turbineRf = SteamCycle.rfForSteam(BoilerModel.STEAM_PER_TICK);
        double net = turbineRf * PowerChain.Coil.COPPER.efficiency * PowerChain.SUBSTATION_EFFICIENCY;
        assertTrue(net >= 100);
        assertTrue(BoilerModel.STEAM_PER_TICK <= TurbineTier.MK1.maxSteamPerTick);
    }
}
